package com.northfield.yieldhawk.data.export

import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.DealWithDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DealExporterTest {

    @Test
    fun csvSanitizer_neutralizesFormulaInjectionPrefixes() {
        assertEquals("\"'=cmd|' /C calc'!A0\"", CsvSanitizer.sanitizeCell("=cmd|' /C calc'!A0"))
        assertEquals("\"'+SUM(A1:A2)\"", CsvSanitizer.sanitizeCell("+SUM(A1:A2)"))
        assertEquals("\"'-1+1\"", CsvSanitizer.sanitizeCell("-1+1"))
        assertEquals("\"'@SUM(1,2)\"", CsvSanitizer.sanitizeCell("@SUM(1,2)"))
        assertEquals("\"Safe \"\"Duplex\"\"\"", CsvSanitizer.sanitizeCell("Safe \"Duplex\""))
    }

    @Test
    fun jsonBackup_roundTripsAndRejectsOversizedPayloads() {
        val deals = SampleDeals.defaultDeals()
        val items = SampleDeals.defaultRehabItems()
        val json = DealExporter.buildJsonBackup(deals, items)
        val parsed = DealExporter.parseJsonBackup(json.toByteArray(Charsets.UTF_8))

        assertTrue(parsed.isSuccess)
        assertEquals(deals.size, parsed.getOrThrow().deals.size)
        assertEquals(items.size, parsed.getOrThrow().rehabItems.size)

        val oversized = ByteArray(DealExporter.MAX_IMPORT_BYTES + 10)
        val rejected = DealExporter.parseJsonBackup(oversized)
        assertTrue(rejected.isFailure)
    }

    @Test
    fun buildCsv_includesHeadersAndSanitizedDealTitle() {
        val deal = SampleDeals.defaultDeals().first().copy(title = "=MALICIOUS_TITLE")
        val details =
            DealWithDetails(
                deal = deal,
                rehabItems = emptyList(),
                metrics = UnderwritingEngine.computeMetrics(deal),
            )
        val csv = DealExporter.buildCsv(listOf(details))
        assertTrue(csv.contains("\"'=MALICIOUS_TITLE\""))
    }
}
