package com.northfield.yieldhawk.domain.engine

import com.northfield.yieldhawk.domain.model.DscrHealth
import com.northfield.yieldhawk.domain.model.PropertyDeal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnderwritingEngineTest {

    @Test
    fun computeMetrics_calculatesNoiCapRateDscrAndBrrrrCashOutAccurately() {
        val deal =
            PropertyDeal(
                id = "test-1",
                title = "Test Duplex",
                address = "100 Main St",
                purchasePrice = 200_000.0,
                afterRepairValue = 300_000.0,
                rehabCost = 30_000.0,
                monthlyGrossRent = 2_500.0,
                otherMonthlyIncome = 0.0,
                vacancyPct = 10.0,
                annualPropertyTax = 3_000.0,
                annualInsurance = 1_200.0,
                monthlyHoa = 0.0,
                capexReservePct = 5.0,
                propertyMgmtPct = 10.0,
                maintenancePct = 5.0,
                downPaymentPct = 20.0,
                interestRatePct = 7.0,
                loanTermYears = 30,
                closingCosts = 4_000.0,
                holdingCosts = 2_000.0,
                refiLtvPct = 75.0,
                refiInterestRatePct = 6.5,
                refiTermYears = 30,
                refiClosingCosts = 3_000.0,
            )

        val metrics = UnderwritingEngine.computeMetrics(deal)

        // Gross = 30,000; Effective = 27,000; OpEx = 3000 + 1200 + 27000*(0.20) = 9,600; NOI = 17,400
        assertEquals(30_000.0, metrics.grossScheduledRentAnnual, 0.01)
        assertEquals(27_000.0, metrics.effectiveGrossIncomeAnnual, 0.01)
        assertEquals(9_600.0, metrics.totalOperatingExpensesAnnual, 0.01)
        assertEquals(17_400.0, metrics.netOperatingIncome, 0.01)
        assertEquals(8.7, metrics.capRatePct, 0.01)

        // BRRRR Refi Cash-Out = (300k * 0.75) - (200k + 30k + 2k) = 225k - 232k = -7,000
        assertEquals(225_000.0, metrics.refiMaxLoan, 0.01)
        assertEquals(-7_000.0, metrics.refiCashOutNet, 0.01)
        assertFalse(metrics.infiniteReturn)
        assertEquals(5, metrics.amortizationFiveYear.size)
        assertTrue(metrics.dscr > 1.25)
        assertEquals(DscrHealth.SAFE, metrics.dscrHealth)
    }

    @Test
    fun computeMetrics_detectsInfiniteReturnWhenRefiExceedsAllInBasis() {
        val deal = SampleDeals.defaultDeals().first().copy(
            purchasePrice = 140_000.0,
            afterRepairValue = 290_000.0,
            rehabCost = 30_000.0,
            refiLtvPct = 75.0,
        )
        val metrics = UnderwritingEngine.computeMetrics(deal)
        assertTrue(metrics.refiMaxLoan > 200_000.0)
        assertTrue(metrics.refiCashOutNet > 0.0)
        assertEquals(0.0, metrics.cashLeftInDeal, 0.01)
        assertTrue(metrics.infiniteReturn)
    }

    @Test
    fun computeMetrics_handlesZeroPriceAndZeroInterestSafely() {
        val deal =
            SampleDeals.defaultDeals().first().copy(
                purchasePrice = 0.0,
                interestRatePct = 0.0,
                downPaymentPct = 100.0,
            )
        val metrics = UnderwritingEngine.computeMetrics(deal)
        assertEquals(0.0, metrics.capRatePct, 0.001)
        assertEquals(0.0, metrics.annualDebtService, 0.001)
        assertEquals(9.99, metrics.dscr, 0.01)
    }

    @Test
    fun computeSensitivityMatrix_produces5x5GridWithMonotonicDscr() {
        val deal = SampleDeals.defaultDeals().first()
        val matrix = UnderwritingEngine.computeSensitivityMatrix(deal)

        assertEquals(5, matrix.rows.size)
        matrix.rows.forEach { row -> assertEquals(5, row.size) }

        val lowestRateLowestOffer = matrix.rows.first().first()
        val highestRateHighestOffer = matrix.rows.last().last()
        assertTrue(lowestRateLowestOffer.dscr > highestRateHighestOffer.dscr)
    }

    @Test
    fun classifyDscr_thresholdsMatchInstitutionalBands() {
        assertEquals(DscrHealth.SAFE, UnderwritingEngine.classifyDscr(1.25))
        assertEquals(DscrHealth.WATCH, UnderwritingEngine.classifyDscr(1.12))
        assertEquals(DscrHealth.DANGER, UnderwritingEngine.classifyDscr(0.95))
    }
}
