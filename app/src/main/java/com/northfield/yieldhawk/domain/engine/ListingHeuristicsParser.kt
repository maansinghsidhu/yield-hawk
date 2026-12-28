package com.northfield.yieldhawk.domain.engine

import com.northfield.yieldhawk.domain.model.AiAnalysisResult
import com.northfield.yieldhawk.domain.model.ExtractedRehabItem
import com.northfield.yieldhawk.domain.model.RehabCategory

object ListingHeuristicsParser {

    private val pricePattern =
        Regex("""(?i)(?:list(?:ing)?|asking|price|offer)?\s*\$\s*([0-9][0-9,]{4,10})(?:\.[0-9]{2})?""")
    private val rentPattern =
        Regex("""(?i)(?:rent|rental|lease|income|gross)[^$\n]{0,24}\$\s*([0-9][0-9,]{2,6})""")
    private val taxPattern =
        Regex("""(?i)(?:tax|taxes)[^$\n]{0,24}\$\s*([0-9][0-9,]{2,6})""")
    private val hoaPattern =
        Regex("""(?i)(?:hoa|condo fee|association)[^$\n]{0,24}\$\s*([0-9][0-9,]{1,5})""")
    private val arvPattern =
        Regex("""(?i)(?:arv|after repair|comps?|est\.?\s*value)[^$\n]{0,24}\$\s*([0-9][0-9,]{4,10})""")
    private val addressPattern =
        Regex("""(?m)^\s*(\d{2,6}\s+[A-Za-z0-9.\s'-]{4,48}(?:St|Ave|Rd|Dr|Ln|Blvd|Way|Ct|Pl)\b[^\n]{0,30})""")
    private val rehabLinePattern =
        Regex(
            "(?i)(roof|hvac|furnace|ac\\b|kitchen|bath|floor|paint|electric|plumb|siding|window|rehab|contingency)" +
                "[^\\n$]{0,35}\\$\\s*([0-9][0-9,]{2,6})",
        )

    fun parseListingOrBid(rawInput: String): AiAnalysisResult {
        val text = rawInput.trim()
        val address = addressPattern.find(text)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val title = resolveTitle(text, address)

        val rentMatch = extractDollar(rentPattern, text)
        val taxMatch = extractDollar(taxPattern, text)
        val rent = rentMatch ?: 2200.0
        val tax = taxMatch ?: 3600.0
        val hoa = extractDollar(hoaPattern, text) ?: 0.0
        val arvMatch = extractDollar(arvPattern, text)

        val purchasePrice =
            pricePattern.findAll(text)
                .mapNotNull { it.groupValues[1].replace(",", "").toDoubleOrNull() }
                .firstOrNull { it >= 25_000.0 }
                ?: 215_000.0

        val rehabItems = extractRehabItems(text)
        val rehabTotal = rehabItems.sumOf { it.estimatedCost }
        val arv = arvMatch ?: (purchasePrice + (rehabTotal * 1.65)).coerceAtLeast(purchasePrice * 1.15)
        val insurance = (purchasePrice * 0.0065).coerceIn(1100.0, 6000.0)

        return AiAnalysisResult(
            title = title,
            address = address.ifBlank { "Imported Property Lead" },
            purchasePrice = purchasePrice,
            afterRepairValue = arv,
            monthlyGrossRent = rent,
            annualPropertyTax = tax,
            annualInsurance = insurance,
            monthlyHoa = hoa,
            rehabItems = rehabItems,
            riskFlags = buildRiskFlags(text, rentMatch == null, taxMatch == null, hoa, rehabItems),
            summaryNote = "Offline heuristic extraction from pasted listing/bid text.",
            usedCloudAi = false,
        )
    }

    private fun resolveTitle(
        text: String,
        address: String,
    ): String {
        if (address.isNotBlank()) return address.take(36)
        return text.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && !it.startsWith("http", ignoreCase = true) }
            ?.take(42)
            ?: "Shared Listing Deal"
    }

    private fun buildRiskFlags(
        text: String,
        missingRent: Boolean,
        missingTax: Boolean,
        hoa: Double,
        rehabItems: List<ExtractedRehabItem>,
    ): List<String> =
        buildList {
            if (text.isBlank()) add("No listing text provided; baseline assumptions applied.")
            if (missingRent) add("Gross rent not detected; verify local rent comps.")
            if (missingTax) add("Annual taxes estimated; verify county assessor record.")
            if (hoa > 0.0) add("HOA dues detected ($${hoa.toInt()}/mo); check rental cap bylaws.")
            if (rehabItems.isEmpty()) add("No itemized contractor bid lines found; add walk-through scope.")
        }

    private fun extractDollar(
        regex: Regex,
        text: String,
    ): Double? =
        regex.find(text)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()

    private fun extractRehabItems(text: String): List<ExtractedRehabItem> {
        val matches =
            rehabLinePattern.findAll(text).mapNotNull { match ->
                val keyword = match.groupValues[1].lowercase()
                val cost = match.groupValues[2].replace(",", "").toDoubleOrNull() ?: return@mapNotNull null
                val category =
                    when {
                        "roof" in keyword -> RehabCategory.ROOF
                        "hvac" in keyword || "furnace" in keyword || keyword == "ac" -> RehabCategory.HVAC
                        "kitchen" in keyword -> RehabCategory.KITCHEN
                        "bath" in keyword -> RehabCategory.BATH
                        "floor" in keyword -> RehabCategory.FLOORING
                        "electric" in keyword -> RehabCategory.ELECTRICAL
                        "plumb" in keyword -> RehabCategory.PLUMBING
                        "contingency" in keyword -> RehabCategory.CONTINGENCY
                        else -> RehabCategory.EXTERIOR
                    }
                ExtractedRehabItem(
                    category = category,
                    title = "${category.name.lowercase().replaceFirstChar { it.uppercase() }} Scope",
                    estimatedCost = cost,
                )
            }.toList()

        return if (matches.isNotEmpty()) {
            matches.take(15)
        } else {
            listOf(
                ExtractedRehabItem(RehabCategory.KITCHEN, "Kitchen Refresh", 9500.0),
                ExtractedRehabItem(RehabCategory.FLOORING, "LVP Flooring & Paint", 6500.0),
                ExtractedRehabItem(RehabCategory.CONTINGENCY, "10% Contingency Reserve", 3500.0),
            )
        }
    }
}
