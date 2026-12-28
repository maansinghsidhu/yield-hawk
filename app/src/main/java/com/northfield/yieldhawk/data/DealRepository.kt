package com.northfield.yieldhawk.data

import android.content.Context
import com.northfield.yieldhawk.data.export.PortfolioBackupPayload
import com.northfield.yieldhawk.data.local.DealDao
import com.northfield.yieldhawk.data.local.PreferencesStore
import com.northfield.yieldhawk.data.local.UserPreferencesSnapshot
import com.northfield.yieldhawk.data.local.YieldHawkDatabase
import com.northfield.yieldhawk.data.local.toDomain
import com.northfield.yieldhawk.data.local.toEntity
import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.RehabLineItem
import com.northfield.yieldhawk.domain.model.TaxInsurancePreset
import com.northfield.yieldhawk.widget.YieldHawkWidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DealRepository(
    private val context: Context,
    private val dealDao: DealDao = YieldHawkDatabase.getInstance(context).dealDao(),
    private val preferencesStore: PreferencesStore = PreferencesStore(context),
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    val dealsWithDetailsFlow: Flow<List<DealWithDetails>> =
        combine(
            dealDao.observeDeals(),
            dealDao.observeAllRehabItems(),
        ) { dealEntities, rehabEntities ->
            val rehabByDeal = rehabEntities.map { it.toDomain() }.groupBy { it.dealId }
            dealEntities.map { entity ->
                val deal = entity.toDomain()
                val items = rehabByDeal[deal.id].orEmpty()
                DealWithDetails(
                    deal = deal,
                    rehabItems = items,
                    metrics = UnderwritingEngine.computeMetrics(deal),
                )
            }
        }

    val preferencesFlow: Flow<UserPreferencesSnapshot> = preferencesStore.preferencesFlow

    suspend fun ensureSeeded() {
        val snapshot = preferencesStore.getSnapshot()
        if (!snapshot.hasSeededSamples && dealDao.countDeals() == 0) {
            val samples = SampleDeals.defaultDeals()
            val rehabItems = SampleDeals.defaultRehabItems()
            dealDao.upsertDeals(samples.map { it.toEntity() })
            dealDao.upsertRehabItems(rehabItems.map { it.toEntity() })
            preferencesStore.setActiveDealId(samples.first().id)
            preferencesStore.markSamplesSeeded()
            YieldHawkWidgetUpdater.requestUpdate(context)
        }
    }

    suspend fun getAllDealsSnapshot(): List<DealWithDetails> {
        val deals = dealDao.getAllDealsOnce().map { it.toDomain() }
        return deals.map { deal ->
            val items = dealDao.getRehabItemsForDeal(deal.id).map { it.toDomain() }
            DealWithDetails(
                deal = deal,
                rehabItems = items,
                metrics = UnderwritingEngine.computeMetrics(deal),
            )
        }
    }

    suspend fun saveDeal(deal: PropertyDeal) {
        dealDao.upsertDeal(deal.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun saveDealWithRehabItems(
        deal: PropertyDeal,
        items: List<RehabLineItem>,
    ) {
        val totalRehab = items.sumOf { it.lineTotal }
        val updatedDeal =
            deal.copy(
                rehabCost = if (items.isNotEmpty()) totalRehab else deal.rehabCost,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        dealDao.upsertDeal(updatedDeal.toEntity())
        dealDao.replaceRehabItemsForDeal(updatedDeal.id, items.map { it.toEntity() })
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun deleteDeal(dealId: String) {
        dealDao.deleteDealById(dealId)
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun upsertRehabItem(item: RehabLineItem) {
        dealDao.upsertRehabItem(item.toEntity())
        syncDealRehabTotal(item.dealId)
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun deleteRehabItem(
        dealId: String,
        itemId: String,
    ) {
        dealDao.deleteRehabItemById(itemId)
        syncDealRehabTotal(dealId)
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun restoreBackup(payload: PortfolioBackupPayload) {
        dealDao.restorePortfolio(
            deals = payload.deals.map { it.toEntity() },
            items = payload.rehabItems.map { it.toEntity() },
        )
        payload.deals.firstOrNull()?.let { preferencesStore.setActiveDealId(it.id) }
        YieldHawkWidgetUpdater.requestUpdate(context)
    }

    suspend fun setActiveDealId(dealId: String) {
        preferencesStore.setActiveDealId(dealId)
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        preferencesStore.setDynamicColorEnabled(enabled)
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        preferencesStore.setDebugProPreview(enabled)
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) {
        preferencesStore.setLastSyncedEpochMs(epochMs)
    }

    suspend fun getTaxPresets(snapshot: UserPreferencesSnapshot): List<TaxInsurancePreset> {
        if (snapshot.customPresetsJson.isBlank()) {
            return SampleDeals.defaultTaxPresets()
        }
        return runCatching {
            json.decodeFromString<List<TaxInsurancePreset>>(snapshot.customPresetsJson)
        }.getOrDefault(SampleDeals.defaultTaxPresets())
    }

    suspend fun saveCustomTaxPresets(presets: List<TaxInsurancePreset>) {
        preferencesStore.setCustomPresetsJson(json.encodeToString(presets))
    }

    private suspend fun syncDealRehabTotal(dealId: String) {
        val deals = dealDao.getAllDealsOnce()
        val current = deals.firstOrNull { it.id == dealId }?.toDomain() ?: return
        val items = dealDao.getRehabItemsForDeal(dealId).map { it.toDomain() }
        val newTotal = items.sumOf { it.lineTotal }
        val updatedEntity =
            current.copy(
                rehabCost = newTotal,
                updatedAtEpochMs = System.currentTimeMillis(),
            ).toEntity()
        dealDao.upsertDeal(updatedEntity)
    }
}
