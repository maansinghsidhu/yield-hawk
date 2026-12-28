package com.northfield.yieldhawk.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class DealStrategy {
    BRRRR,
    BUY_AND_HOLD,
    HOUSE_HACK,
}

@Serializable
enum class RehabCategory {
    ROOF,
    HVAC,
    KITCHEN,
    BATH,
    FLOORING,
    ELECTRICAL,
    PLUMBING,
    EXTERIOR,
    CONTINGENCY,
}

enum class DscrHealth {
    SAFE,
    WATCH,
    DANGER,
}

enum class HeatmapMetricMode {
    DSCR,
    CASH_ON_CASH,
}

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingPlan(val productId: String) {
    MONTHLY("yieldhawk_pro_monthly"),
    YEARLY("yieldhawk_pro_yearly"),
    LIFETIME("yieldhawk_pro_lifetime"),
}

@Serializable
data class RehabLineItem(
    val id: String,
    val dealId: String,
    val category: RehabCategory,
    val title: String,
    val estimatedCost: Double,
    val quantity: Int = 1,
    val notes: String = "",
    val isCompleted: Boolean = false,
) {
    val lineTotal: Double
        get() = (estimatedCost * quantity.coerceAtLeast(1)).coerceAtLeast(0.0)
}

@Serializable
data class PropertyDeal(
    val id: String,
    val title: String,
    val address: String,
    val strategy: DealStrategy = DealStrategy.BRRRR,
    val purchasePrice: Double,
    val afterRepairValue: Double,
    val rehabCost: Double,
    val monthlyGrossRent: Double,
    val otherMonthlyIncome: Double = 0.0,
    val vacancyPct: Double = 6.0,
    val annualPropertyTax: Double,
    val annualInsurance: Double,
    val monthlyHoa: Double = 0.0,
    val capexReservePct: Double = 5.0,
    val propertyMgmtPct: Double = 8.0,
    val maintenancePct: Double = 5.0,
    val downPaymentPct: Double = 20.0,
    val interestRatePct: Double = 7.25,
    val loanTermYears: Int = 30,
    val closingCosts: Double = 4500.0,
    val holdingCosts: Double = 3200.0,
    val refiLtvPct: Double = 75.0,
    val refiInterestRatePct: Double = 6.85,
    val refiTermYears: Int = 30,
    val refiClosingCosts: Double = 3800.0,
    val sourceUrl: String = "",
    val notes: String = "",
    val isPinned: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

data class AmortizationYearSummary(
    val year: Int,
    val annualInterest: Double,
    val annualPrincipal: Double,
    val endingBalance: Double,
)

data class DealMetrics(
    val grossScheduledRentAnnual: Double,
    val effectiveGrossIncomeAnnual: Double,
    val propertyTaxAnnual: Double,
    val insuranceAnnual: Double,
    val hoaAnnual: Double,
    val capexAnnual: Double,
    val managementAnnual: Double,
    val maintenanceAnnual: Double,
    val totalOperatingExpensesAnnual: Double,
    val netOperatingIncome: Double,
    val initialLoanAmount: Double,
    val annualDebtService: Double,
    val monthlyPrincipalAndInterest: Double,
    val monthlyOperatingExpenses: Double,
    val monthlyCashFlow: Double,
    val capRatePct: Double,
    val totalCashInvested: Double,
    val cashOnCashPct: Double,
    val dscr: Double,
    val dscrHealth: DscrHealth,
    val refiMaxLoan: Double,
    val refiCashOutNet: Double,
    val cashLeftInDeal: Double,
    val postRefiAnnualDebtService: Double,
    val postRefiMonthlyCashFlow: Double,
    val postRefiDscr: Double,
    val infiniteReturn: Boolean,
    val amortizationFiveYear: List<AmortizationYearSummary>,
)

data class SensitivityCell(
    val rateOffsetPct: Double,
    val priceOffsetPct: Double,
    val adjustedRatePct: Double,
    val adjustedOfferPrice: Double,
    val dscr: Double,
    val cashOnCashPct: Double,
    val monthlyCashFlow: Double,
    val dscrHealth: DscrHealth,
)

data class SensitivityMatrix(
    val rateOffsetsPct: List<Double>,
    val priceOffsetsPct: List<Double>,
    val rows: List<List<SensitivityCell>>,
)

data class DealWithDetails(
    val deal: PropertyDeal,
    val rehabItems: List<RehabLineItem>,
    val metrics: DealMetrics,
)

@Serializable
data class TaxInsurancePreset(
    val id: String,
    val label: String,
    val propertyTaxRatePct: Double,
    val annualInsurancePer100k: Double,
    val vacancyPct: Double,
    val capexPct: Double,
    val mgmtPct: Double,
)

@Serializable
data class ExtractedRehabItem(
    val category: RehabCategory,
    val title: String,
    val estimatedCost: Double,
)

@Serializable
data class AiAnalysisResult(
    val title: String,
    val address: String,
    val purchasePrice: Double,
    val afterRepairValue: Double,
    val monthlyGrossRent: Double,
    val annualPropertyTax: Double,
    val annualInsurance: Double,
    val monthlyHoa: Double,
    val rehabItems: List<ExtractedRehabItem>,
    val riskFlags: List<String>,
    val summaryNote: String,
    val usedCloudAi: Boolean,
)

data class ProductOffer(
    val plan: BillingPlan,
    val title: String,
    val formattedPrice: String,
    val billingPeriodLabel: String,
    val isBestValue: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val activePlan: BillingPlan? = null,
    val isDebugPreview: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val offers: List<ProductOffer> = defaultProductOffers(),
    val statusMessage: String? = null,
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO
}

fun defaultProductOffers(): List<ProductOffer> =
    listOf(
        ProductOffer(
            plan = BillingPlan.YEARLY,
            title = "YieldHawk Pro Annual",
            formattedPrice = "$49.99",
            billingPeriodLabel = "/yr",
            isBestValue = true,
        ),
        ProductOffer(
            plan = BillingPlan.MONTHLY,
            title = "YieldHawk Pro Monthly",
            formattedPrice = "$6.99",
            billingPeriodLabel = "/mo",
        ),
        ProductOffer(
            plan = BillingPlan.LIFETIME,
            title = "YieldHawk Pro Lifetime",
            formattedPrice = "$79.99",
            billingPeriodLabel = "one-time",
        ),
    )

data class CloudSyncState(
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userDisplayName: String? = null,
    val isFirebaseConfigured: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long? = null,
    val statusMessage: String? = null,
)
