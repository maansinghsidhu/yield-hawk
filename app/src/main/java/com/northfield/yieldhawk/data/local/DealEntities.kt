package com.northfield.yieldhawk.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.yieldhawk.domain.model.DealStrategy
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.RehabCategory
import com.northfield.yieldhawk.domain.model.RehabLineItem

@Entity(tableName = "property_deals")
data class DealEntity(
    @PrimaryKey val id: String,
    val title: String,
    val address: String,
    val strategy: String,
    val purchasePrice: Double,
    val afterRepairValue: Double,
    val rehabCost: Double,
    val monthlyGrossRent: Double,
    val otherMonthlyIncome: Double,
    val vacancyPct: Double,
    val annualPropertyTax: Double,
    val annualInsurance: Double,
    val monthlyHoa: Double,
    val capexReservePct: Double,
    val propertyMgmtPct: Double,
    val maintenancePct: Double,
    val downPaymentPct: Double,
    val interestRatePct: Double,
    val loanTermYears: Int,
    val closingCosts: Double,
    val holdingCosts: Double,
    val refiLtvPct: Double,
    val refiInterestRatePct: Double,
    val refiTermYears: Int,
    val refiClosingCosts: Double,
    val sourceUrl: String,
    val notes: String,
    val isPinned: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "rehab_items",
    foreignKeys = [
        ForeignKey(
            entity = DealEntity::class,
            parentColumns = ["id"],
            childColumns = ["dealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["dealId"])],
)
data class RehabItemEntity(
    @PrimaryKey val id: String,
    val dealId: String,
    val category: String,
    val title: String,
    val estimatedCost: Double,
    val quantity: Int,
    val notes: String,
    val isCompleted: Boolean,
)

fun DealEntity.toDomain(): PropertyDeal =
    PropertyDeal(
        id = id,
        title = title,
        address = address,
        strategy = runCatching { DealStrategy.valueOf(strategy) }.getOrDefault(DealStrategy.BRRRR),
        purchasePrice = purchasePrice,
        afterRepairValue = afterRepairValue,
        rehabCost = rehabCost,
        monthlyGrossRent = monthlyGrossRent,
        otherMonthlyIncome = otherMonthlyIncome,
        vacancyPct = vacancyPct,
        annualPropertyTax = annualPropertyTax,
        annualInsurance = annualInsurance,
        monthlyHoa = monthlyHoa,
        capexReservePct = capexReservePct,
        propertyMgmtPct = propertyMgmtPct,
        maintenancePct = maintenancePct,
        downPaymentPct = downPaymentPct,
        interestRatePct = interestRatePct,
        loanTermYears = loanTermYears,
        closingCosts = closingCosts,
        holdingCosts = holdingCosts,
        refiLtvPct = refiLtvPct,
        refiInterestRatePct = refiInterestRatePct,
        refiTermYears = refiTermYears,
        refiClosingCosts = refiClosingCosts,
        sourceUrl = sourceUrl,
        notes = notes,
        isPinned = isPinned,
        updatedAtEpochMs = updatedAtEpochMs,
    )

fun PropertyDeal.toEntity(): DealEntity =
    DealEntity(
        id = id,
        title = title,
        address = address,
        strategy = strategy.name,
        purchasePrice = purchasePrice,
        afterRepairValue = afterRepairValue,
        rehabCost = rehabCost,
        monthlyGrossRent = monthlyGrossRent,
        otherMonthlyIncome = otherMonthlyIncome,
        vacancyPct = vacancyPct,
        annualPropertyTax = annualPropertyTax,
        annualInsurance = annualInsurance,
        monthlyHoa = monthlyHoa,
        capexReservePct = capexReservePct,
        propertyMgmtPct = propertyMgmtPct,
        maintenancePct = maintenancePct,
        downPaymentPct = downPaymentPct,
        interestRatePct = interestRatePct,
        loanTermYears = loanTermYears,
        closingCosts = closingCosts,
        holdingCosts = holdingCosts,
        refiLtvPct = refiLtvPct,
        refiInterestRatePct = refiInterestRatePct,
        refiTermYears = refiTermYears,
        refiClosingCosts = refiClosingCosts,
        sourceUrl = sourceUrl,
        notes = notes,
        isPinned = isPinned,
        updatedAtEpochMs = updatedAtEpochMs,
    )

fun RehabItemEntity.toDomain(): RehabLineItem =
    RehabLineItem(
        id = id,
        dealId = dealId,
        category = runCatching { RehabCategory.valueOf(category) }.getOrDefault(RehabCategory.CONTINGENCY),
        title = title,
        estimatedCost = estimatedCost,
        quantity = quantity,
        notes = notes,
        isCompleted = isCompleted,
    )

fun RehabLineItem.toEntity(): RehabItemEntity =
    RehabItemEntity(
        id = id,
        dealId = dealId,
        category = category.name,
        title = title,
        estimatedCost = estimatedCost,
        quantity = quantity,
        notes = notes,
        isCompleted = isCompleted,
    )
