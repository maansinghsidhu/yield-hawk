package com.northfield.yieldhawk.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.RehabLineItem
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class PortfolioBackupPayload(
    val version: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val deals: List<PropertyDeal>,
    val rehabItems: List<RehabLineItem>,
)

object DealExporter {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_DEALS = 500
    const val MAX_IMPORT_REHAB_ITEMS = 2500

    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun buildTextSnapshot(details: DealWithDetails): String {
        val d = details.deal
        val m = details.metrics
        return buildString {
            appendLine("YIELDHAWK UNDERWRITING SNAPSHOT")
            appendLine("${d.title} (${d.strategy.name})")
            appendLine(d.address)
            appendLine("----------------------------------------")
            appendLine("Purchase Price: ${formatCurrency(d.purchasePrice)}")
            appendLine("After Repair Value (ARV): ${formatCurrency(d.afterRepairValue)}")
            appendLine("Rehab Budget: ${formatCurrency(d.rehabCost)}")
            appendLine("Gross Monthly Rent: ${formatCurrency(d.monthlyGrossRent)}")
            appendLine("NOI (Annual): ${formatCurrency(m.netOperatingIncome)}")
            appendLine("Cap Rate: ${formatPct(m.capRatePct)}")
            appendLine("Cash-on-Cash Return: ${formatPct(m.cashOnCashPct)}")
            appendLine("DSCR: ${formatRatio(m.dscr)} (${m.dscrHealth.name})")
            appendLine("Monthly Cash Flow: ${formatCurrency(m.monthlyCashFlow)}")
            appendLine("BRRRR Refi Loan (${formatPct(d.refiLtvPct)} LTV): ${formatCurrency(m.refiMaxLoan)}")
            appendLine("BRRRR Refi Cash-Out: ${formatCurrency(m.refiCashOutNet)}")
            appendLine("Cash Left in Deal: ${formatCurrency(m.cashLeftInDeal)}")
        }
    }

    fun buildCsv(deals: List<DealWithDetails>): String {
        val header =
            listOf(
                "ID",
                "Title",
                "Address",
                "Strategy",
                "PurchasePrice",
                "ARV",
                "RehabCost",
                "MonthlyRent",
                "VacancyPct",
                "AnnualTax",
                "AnnualInsurance",
                "NOI",
                "CapRatePct",
                "CashOnCashPct",
                "DSCR",
                "MonthlyCashFlow",
                "RefiCashOut",
                "CashLeftInDeal",
            )
        val lines = mutableListOf(CsvSanitizer.sanitizeRow(header))
        deals.forEach { item ->
            val d = item.deal
            val m = item.metrics
            lines +=
                CsvSanitizer.sanitizeRow(
                    listOf(
                        d.id,
                        d.title,
                        d.address,
                        d.strategy.name,
                        formatPlainNumber(d.purchasePrice),
                        formatPlainNumber(d.afterRepairValue),
                        formatPlainNumber(d.rehabCost),
                        formatPlainNumber(d.monthlyGrossRent),
                        formatPlainNumber(d.vacancyPct),
                        formatPlainNumber(d.annualPropertyTax),
                        formatPlainNumber(d.annualInsurance),
                        formatPlainNumber(m.netOperatingIncome),
                        formatPlainNumber(m.capRatePct),
                        formatPlainNumber(m.cashOnCashPct),
                        formatPlainNumber(m.dscr),
                        formatPlainNumber(m.monthlyCashFlow),
                        formatPlainNumber(m.refiCashOutNet),
                        formatPlainNumber(m.cashLeftInDeal),
                    ),
                )
        }
        return lines.joinToString("\n")
    }

    fun buildJsonBackup(
        deals: List<PropertyDeal>,
        rehabItems: List<RehabLineItem>,
    ): String =
        json.encodeToString(
            PortfolioBackupPayload(
                deals = deals,
                rehabItems = rehabItems,
            ),
        )

    fun parseJsonBackup(rawBytes: ByteArray): Result<PortfolioBackupPayload> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup file exceeds 2 MB safety limit."))
        }
        return runCatching {
            val payload = json.decodeFromString<PortfolioBackupPayload>(rawBytes.decodeToString())
            require(payload.deals.size <= MAX_IMPORT_DEALS) {
                "Backup exceeds $MAX_IMPORT_DEALS deals limit."
            }
            require(payload.rehabItems.size <= MAX_IMPORT_REHAB_ITEMS) {
                "Backup exceeds $MAX_IMPORT_REHAB_ITEMS rehab items limit."
            }
            payload
        }
    }

    fun buildInvestmentMemoPdfBytes(details: DealWithDetails): ByteArray {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint =
                Paint().apply {
                    color = Color.parseColor("#0F766E")
                    style = Paint.Style.FILL
                }
            canvas.drawRect(0f, 0f, 612f, 84f, headerPaint)

            val titlePaint =
                Paint().apply {
                    color = Color.WHITE
                    textSize = 20f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            val subPaint =
                Paint().apply {
                    color = Color.parseColor("#CCFBF1")
                    textSize = 11f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
            val sectionPaint =
                Paint().apply {
                    color = Color.parseColor("#0F171E")
                    textSize = 13f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            val bodyPaint =
                Paint().apply {
                    color = Color.parseColor("#1E293B")
                    textSize = 10.5f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                }

            val d = details.deal
            val m = details.metrics
            canvas.drawText("YIELDHAWK INVESTMENT MEMO", 36f, 38f, titlePaint)
            canvas.drawText("${d.title}  |  ${d.address}", 36f, 60f, subPaint)

            var y = 118f
            canvas.drawText("1. EXECUTIVE UNDERWRITING SUMMARY", 36f, y, sectionPaint)
            y += 20f
            val summaryLines =
                listOf(
                    "Purchase Price : ${formatCurrency(d.purchasePrice)} | ARV: ${formatCurrency(d.afterRepairValue)}",
                    "Rehab Scope    : ${formatCurrency(d.rehabCost)} | Strategy: ${d.strategy.name}",
                    "Gross Rent/Mo  : ${formatCurrency(d.monthlyGrossRent)} | Vacancy: ${formatPct(d.vacancyPct)}",
                    "Annual NOI     : ${formatCurrency(m.netOperatingIncome)} | Cap Rate: ${formatPct(m.capRatePct)}",
                    "DSCR           : ${formatRatio(m.dscr)} (${m.dscrHealth.name}) | " +
                        "CoC: ${formatPct(m.cashOnCashPct)}",
                    "Monthly CF     : ${formatCurrency(m.monthlyCashFlow)} | " +
                        "Refi Cash-Out: ${formatCurrency(m.refiCashOutNet)}",
                )
            summaryLines.forEach { line ->
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 16f
            }

            y += 14f
            canvas.drawText("2. 5-YEAR AMORTIZATION SCHEDULE", 36f, y, sectionPaint)
            y += 18f
            m.amortizationFiveYear.forEach { yr ->
                val line =
                    "Year ${yr.year}: Principal ${formatCurrency(yr.annualPrincipal)} | " +
                        "Interest ${formatCurrency(yr.annualInterest)} | Bal ${formatCurrency(yr.endingBalance)}"
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 16f
            }

            y += 14f
            canvas.drawText("3. RATE & OFFER SENSITIVITY MATRIX (DSCR)", 36f, y, sectionPaint)
            y += 18f
            val matrix = UnderwritingEngine.computeSensitivityMatrix(d)
            matrix.rows.forEach { row ->
                val rowLabel =
                    row.firstOrNull()?.let { String.format(Locale.US, "%5.2f%%", it.adjustedRatePct) } ?: ""
                val cells = row.joinToString("  ") { String.format(Locale.US, "%.2fx", it.dscr) }
                canvas.drawText("$rowLabel : $cells", 36f, y, bodyPaint)
                y += 16f
            }

            if (details.rehabItems.isNotEmpty()) {
                y += 14f
                canvas.drawText("4. ITEMIZED REHAB SCOPE (${details.rehabItems.size} ITEMS)", 36f, y, sectionPaint)
                y += 18f
                details.rehabItems.take(8).forEach { item ->
                    val namePart = item.title.take(28).padEnd(30)
                    val line = "${item.category.name.padEnd(11)} $namePart ${formatCurrency(item.lineTotal)}"
                    canvas.drawText(line, 36f, y, bodyPaint)
                    y += 15f
                }
            }

            document.finishPage(page)
            val stream = ByteArrayOutputStream()
            document.writeTo(stream)
            return stream.toByteArray()
        } finally {
            document.close()
        }
    }

    fun writeCacheExportFile(
        context: Context,
        filename: String,
        bytes: ByteArray,
    ): File {
        val safeName = filename.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, safeName)
        file.writeBytes(bytes)
        return file
    }

    fun readBoundedBytes(
        inputStream: java.io.InputStream,
        maxBytes: Int,
    ): ByteArray? {
        val buffer = ByteArray(8 * 1024)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = inputStream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    fun formatCurrency(value: Double): String {
        val rounded = kotlin.math.round(value).toLong()
        val absVal = kotlin.math.abs(rounded)
        val formatted = String.format(Locale.US, "%,d", absVal)
        return if (rounded < 0) "-$$formatted" else "$$formatted"
    }

    fun formatPct(value: Double): String = String.format(Locale.US, "%.1f%%", value)

    fun formatRatio(value: Double): String = String.format(Locale.US, "%.2fx", value)

    private fun formatPlainNumber(value: Double): String = String.format(Locale.US, "%.2f", value)
}
