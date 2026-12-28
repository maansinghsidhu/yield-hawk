package com.northfield.yieldhawk.domain.engine

import com.northfield.yieldhawk.domain.model.RehabCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingHeuristicsParserTest {

    @Test
    fun parseListingOrBid_extractsPriceRentTaxHoaAndRehabLines() {
        val listing =
            """
            418 Oakridge Ave, Columbus OH
            Asking Price: $195,000
            ARV Est Value: $290,000
            Monthly Rent: $2,750
            Annual Taxes: $3,200
            HOA: $45
            Roof tear-off: $9,000
            Kitchen cabinets: $10,500
            HVAC unit: $5,500
            """.trimIndent()

        val result = ListingHeuristicsParser.parseListingOrBid(listing)

        assertFalse(result.usedCloudAi)
        assertEquals(195_000.0, result.purchasePrice, 0.01)
        assertEquals(290_000.0, result.afterRepairValue, 0.01)
        assertEquals(2_750.0, result.monthlyGrossRent, 0.01)
        assertEquals(3_200.0, result.annualPropertyTax, 0.01)
        assertEquals(45.0, result.monthlyHoa, 0.01)
        assertTrue(result.rehabItems.any { it.category == RehabCategory.ROOF })
        assertTrue(result.rehabItems.any { it.category == RehabCategory.KITCHEN })
        assertTrue(result.rehabItems.any { it.category == RehabCategory.HVAC })
        assertTrue(result.riskFlags.any { "HOA" in it })
    }

    @Test
    fun parseListingOrBid_handlesEmptyTextWithSafeDefaults() {
        val result = ListingHeuristicsParser.parseListingOrBid("   ")
        assertTrue(result.purchasePrice >= 25_000.0)
        assertTrue(result.rehabItems.isNotEmpty())
        assertTrue(result.riskFlags.isNotEmpty())
    }
}
