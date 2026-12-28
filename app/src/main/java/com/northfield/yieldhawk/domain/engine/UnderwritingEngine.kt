package com.northfield.yieldhawk.domain.engine

import com.northfield.yieldhawk.domain.model.AmortizationYearSummary
import com.northfield.yieldhawk.domain.model.DealMetrics
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.DscrHealth
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.SensitivityCell
import com.northfield.yieldhawk.domain.model.SensitivityMatrix
import kotlin.math.pow

object UnderwritingEngine {

    val DEFAULT_RATE_OFFSETS_PCT = listOf(-1.5, -0.75, 0.0, 0.75, 1.5)
    val DEFAULT_PRICE_OFFSETS_PCT = listOf(-15.0, -7.5, 0.0, 5.0, 10.0)

    const val DSCR_SAFE_THRESHOLD = 1.25
    const val DSCR_WATCH_THRESHOLD = 1.00
    const val FREE_DEAL_LIMIT = 5

    fun computeMetrics(deal: PropertyDeal): DealMetrics {
        val price = deal.purchasePrice.coerceAtLeast(0.0)
        val arv = deal.afterRepairValue.coerceAtLeast(0.0)
        val rehab = deal.rehabCost.coerceAtLeast(0.0)
        val grossRentAnnual = deal.monthlyGrossRent.coerceAtLeast(0.0) * 12.0
        val vacancyFactor = (1.0 - (deal.vacancyPct.coerceIn(0.0, 100.0) / 100.0))
        val effectiveRentAnnual = grossRentAnnual * vacancyFactor
        val effectiveGrossIncome = effectiveRentAnnual + (deal.otherMonthlyIncome.coerceAtLeast(0.0) * 12.0)

        val taxAnnual = deal.annualPropertyTax.coerceAtLeast(0.0)
        val insuranceAnnual = deal.annualInsurance.coerceAtLeast(0.0)
        val hoaAnnual = deal.monthlyHoa.coerceAtLeast(0.0) * 12.0
        val capexAnnual = effectiveRentAnnual * (deal.capexReservePct.coerceIn(0.0, 100.0) / 100.0)
        val mgmtAnnual = effectiveRentAnnual * (deal.propertyMgmtPct.coerceIn(0.0, 100.0) / 100.0)
        val maintAnnual = effectiveRentAnnual * (deal.maintenancePct.coerceIn(0.0, 100.0) / 100.0)

        val totalOpex = taxAnnual + insuranceAnnual + hoaAnnual + capexAnnual + mgmtAnnual + maintAnnual
        val noi = effectiveGrossIncome - totalOpex

        val downPct = deal.downPaymentPct.coerceIn(0.0, 100.0) / 100.0
        val initialLoan = (price * (1.0 - downPct)).coerceAtLeast(0.0)
        val annualDebt = computeAnnualDebtService(initialLoan, deal.interestRatePct, deal.loanTermYears)
        val monthlyPI = annualDebt / 12.0
        val monthlyOpex = totalOpex / 12.0
        val monthlyCashFlow = (noi - annualDebt) / 12.0

        val capRatePct = if (price > 0.0) (noi / price) * 100.0 else 0.0
        val totalCashInvested =
            (price * downPct) +
                rehab +
                deal.closingCosts.coerceAtLeast(0.0) +
                deal.holdingCosts.coerceAtLeast(0.0)
        val cashOnCashPct =
            if (totalCashInvested > 0.0) ((noi - annualDebt) / totalCashInvested) * 100.0 else 0.0

        val dscr = computeDscr(noi, annualDebt)
        val dscrHealth = classifyDscr(dscr)

        val refiMaxLoan = (arv * (deal.refiLtvPct.coerceIn(0.0, 100.0) / 100.0)).coerceAtLeast(0.0)
        // Formula per spec: (ARV * refi_ltv) - (purchase + rehab + holding_costs)
        val refiCashOutNet = refiMaxLoan - (price + rehab + deal.holdingCosts.coerceAtLeast(0.0))
        val allInBasis =
            price +
                rehab +
                deal.closingCosts.coerceAtLeast(0.0) +
                deal.holdingCosts.coerceAtLeast(0.0) +
                deal.refiClosingCosts.coerceAtLeast(0.0)
        val cashLeftInDeal = (allInBasis - refiMaxLoan).coerceAtLeast(0.0)
        val infiniteReturn = refiMaxLoan >= allInBasis && noi > 0.0

        val postRefiAnnualDebt =
            computeAnnualDebtService(
                principal = refiMaxLoan,
                annualRatePct = deal.refiInterestRatePct,
                termYears = deal.refiTermYears,
            )
        val postRefiMonthlyCashFlow = (noi - postRefiAnnualDebt) / 12.0
        val postRefiDscr = computeDscr(noi, postRefiAnnualDebt)
        val amort = computeAmortizationFiveYear(initialLoan, deal.interestRatePct, deal.loanTermYears)

        return DealMetrics(
            grossScheduledRentAnnual = grossRentAnnual,
            effectiveGrossIncomeAnnual = effectiveGrossIncome,
            propertyTaxAnnual = taxAnnual,
            insuranceAnnual = insuranceAnnual,
            hoaAnnual = hoaAnnual,
            capexAnnual = capexAnnual,
            managementAnnual = mgmtAnnual,
            maintenanceAnnual = maintAnnual,
            totalOperatingExpensesAnnual = totalOpex,
            netOperatingIncome = noi,
            initialLoanAmount = initialLoan,
            annualDebtService = annualDebt,
            monthlyPrincipalAndInterest = monthlyPI,
            monthlyOperatingExpenses = monthlyOpex,
            monthlyCashFlow = monthlyCashFlow,
            capRatePct = capRatePct,
            totalCashInvested = totalCashInvested,
            cashOnCashPct = cashOnCashPct,
            dscr = dscr,
            dscrHealth = dscrHealth,
            refiMaxLoan = refiMaxLoan,
            refiCashOutNet = refiCashOutNet,
            cashLeftInDeal = cashLeftInDeal,
            postRefiAnnualDebtService = postRefiAnnualDebt,
            postRefiMonthlyCashFlow = postRefiMonthlyCashFlow,
            postRefiDscr = postRefiDscr,
            infiniteReturn = infiniteReturn,
            amortizationFiveYear = amort,
        )
    }

    fun computeAnnualDebtService(
        principal: Double,
        annualRatePct: Double,
        termYears: Int,
    ): Double {
        if (principal <= 0.0 || termYears <= 0) return 0.0
        val safeRate = annualRatePct.coerceAtLeast(0.0)
        val months = termYears * 12
        if (safeRate == 0.0) {
            return principal / termYears.toDouble()
        }
        val monthlyRate = (safeRate / 100.0) / 12.0
        val factor = (1.0 + monthlyRate).pow(months)
        val monthlyPayment = principal * (monthlyRate * factor) / (factor - 1.0)
        return monthlyPayment * 12.0
    }

    fun computeAmortizationFiveYear(
        principal: Double,
        annualRatePct: Double,
        termYears: Int,
    ): List<AmortizationYearSummary> {
        if (principal <= 0.0 || termYears <= 0) return emptyList()
        val monthlyPayment = computeAnnualDebtService(principal, annualRatePct, termYears) / 12.0
        val monthlyRate = (annualRatePct.coerceAtLeast(0.0) / 100.0) / 12.0
        val yearsToCompute = minOf(5, termYears)
        var balance = principal
        val summaries = mutableListOf<AmortizationYearSummary>()
        for (year in 1..yearsToCompute) {
            var interestSum = 0.0
            var principalSum = 0.0
            repeat(12) {
                if (balance > 0.0) {
                    val interest = balance * monthlyRate
                    val paidPrincipal = (monthlyPayment - interest).coerceIn(0.0, balance)
                    interestSum += interest
                    principalSum += paidPrincipal
                    balance = (balance - paidPrincipal).coerceAtLeast(0.0)
                }
            }
            summaries +=
                AmortizationYearSummary(
                    year = year,
                    annualInterest = interestSum,
                    annualPrincipal = principalSum,
                    endingBalance = balance,
                )
        }
        return summaries
    }

    fun computeSensitivityMatrix(
        deal: PropertyDeal,
        rateOffsetsPct: List<Double> = DEFAULT_RATE_OFFSETS_PCT,
        priceOffsetsPct: List<Double> = DEFAULT_PRICE_OFFSETS_PCT,
    ): SensitivityMatrix {
        val rows =
            rateOffsetsPct.map { rateOffset ->
                priceOffsetsPct.map { priceOffset ->
                    val adjustedRate = (deal.interestRatePct + rateOffset).coerceIn(0.5, 25.0)
                    val adjustedPrice =
                        (deal.purchasePrice * (1.0 + priceOffset / 100.0)).coerceAtLeast(10_000.0)
                    val scenarioDeal =
                        deal.copy(
                            purchasePrice = adjustedPrice,
                            interestRatePct = adjustedRate,
                        )
                    val m = computeMetrics(scenarioDeal)
                    SensitivityCell(
                        rateOffsetPct = rateOffset,
                        priceOffsetPct = priceOffset,
                        adjustedRatePct = adjustedRate,
                        adjustedOfferPrice = adjustedPrice,
                        dscr = m.dscr,
                        cashOnCashPct = m.cashOnCashPct,
                        monthlyCashFlow = m.monthlyCashFlow,
                        dscrHealth = m.dscrHealth,
                    )
                }
            }
        return SensitivityMatrix(
            rateOffsetsPct = rateOffsetsPct,
            priceOffsetsPct = priceOffsetsPct,
            rows = rows,
        )
    }

    fun rankTopDealsForWidget(
        deals: List<DealWithDetails>,
        limit: Int = 3,
    ): List<DealWithDetails> =
        deals
            .sortedWith(
                compareByDescending<DealWithDetails> { it.deal.isPinned }
                    .thenByDescending { it.metrics.cashOnCashPct }
                    .thenByDescending { it.metrics.dscr },
            )
            .take(limit)

    fun classifyDscr(dscr: Double): DscrHealth =
        when {
            dscr >= DSCR_SAFE_THRESHOLD -> DscrHealth.SAFE
            dscr >= DSCR_WATCH_THRESHOLD -> DscrHealth.WATCH
            else -> DscrHealth.DANGER
        }

    private fun computeDscr(
        noi: Double,
        annualDebtService: Double,
    ): Double =
        when {
            annualDebtService <= 0.0 -> if (noi > 0.0) 9.99 else 0.0
            else -> (noi / annualDebtService).coerceIn(-9.99, 9.99)
        }
}
