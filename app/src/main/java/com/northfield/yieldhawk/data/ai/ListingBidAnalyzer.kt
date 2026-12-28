package com.northfield.yieldhawk.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.engine.ListingHeuristicsParser
import com.northfield.yieldhawk.domain.model.AiAnalysisResult
import com.northfield.yieldhawk.domain.model.ExtractedRehabItem
import com.northfield.yieldhawk.domain.model.RehabCategory
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ListingBidAnalyzer(
    private val context: Context,
) {

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    suspend fun analyze(
        listingOrBidText: String,
        imageUri: Uri? = null,
    ): AiAnalysisResult =
        withContext(Dispatchers.IO) {
            val bitmap = imageUri?.let { decodeSampledBitmap(it) }
            val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
            if (firebaseReady && (listingOrBidText.isNotBlank() || bitmap != null)) {
                val cloudResult = runGeminiAnalysis(listingOrBidText, bitmap)
                if (cloudResult != null) {
                    return@withContext cloudResult
                }
            }
            val fallback = ListingHeuristicsParser.parseListingOrBid(listingOrBidText)
            val extraFlag =
                if (bitmap != null && !firebaseReady) {
                    listOf("Image bid selected; cloud Gemini AI offline — review rehab line-items manually.")
                } else {
                    emptyList()
                }
            fallback.copy(riskFlags = (extraFlag + fallback.riskFlags).distinct())
        }

    private suspend fun runGeminiAnalysis(
        rawText: String,
        bitmap: Bitmap?,
    ): AiAnalysisResult? {
        return try {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val prompt =
                """
                You are a conservative institutional real estate underwriting analyst.
                Extract rental property and contractor bid assumptions from the provided listing text and/or bid photo.
                Respond with ONLY valid raw JSON matching this exact schema (no markdown fences):
                {
                  "title": "short property label",
                  "address": "street, city state",
                  "purchasePrice": 215000.0,
                  "afterRepairValue": 295000.0,
                  "monthlyGrossRent": 2400.0,
                  "annualPropertyTax": 3400.0,
                  "annualInsurance": 1450.0,
                  "monthlyHoa": 0.0,
                  "rehabItems": [
                    {"category": "ROOF|HVAC|KITCHEN|BATH|FLOORING|ELECTRICAL|PLUMBING|EXTERIOR|CONTINGENCY", "title": "item", "estimatedCost": 5000.0}
                  ],
                  "riskFlags": ["concise underwriting risk note"],
                  "summaryNote": "one sentence summary",
                  "usedCloudAi": true
                }
                Listing / Contractor Bid Input:
                $rawText
                """.trimIndent()

            val response =
                if (bitmap != null) {
                    model.generateContent(
                        content {
                            image(bitmap)
                            text(prompt)
                        },
                    )
                } else {
                    model.generateContent(prompt)
                }

            val rawJson = cleanJsonFence(response.text.orEmpty())
            if (rawJson.isBlank()) return null
            val parsed = json.decodeFromString<AiAnalysisResult>(rawJson)
            parsed.copy(
                purchasePrice = parsed.purchasePrice.coerceAtLeast(10_000.0),
                afterRepairValue = parsed.afterRepairValue.coerceAtLeast(10_000.0),
                monthlyGrossRent = parsed.monthlyGrossRent.coerceAtLeast(0.0),
                rehabItems =
                    parsed.rehabItems.ifEmpty {
                        listOf(ExtractedRehabItem(RehabCategory.CONTINGENCY, "General Rehab Reserve", 5000.0))
                    },
                usedCloudAi = true,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            null
        }
    }

    private fun decodeSampledBitmap(uri: Uri): Bitmap? =
        runCatching {
            val bytes =
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    DealExporter.readBoundedBytes(stream, MAX_IMAGE_BYTES)
                } ?: return null

            val bounds =
                BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            val sampleSize =
                generateSequence(1) { it * 2 }
                    .first { maxDim / it <= 1280 }
            val decodeOpts =
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
        }.getOrNull()

    private fun cleanJsonFence(text: String): String {
        val trimmed = text.trim()
        return trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private companion object {
        const val MAX_IMAGE_BYTES = 8 * 1024 * 1024
    }
}
