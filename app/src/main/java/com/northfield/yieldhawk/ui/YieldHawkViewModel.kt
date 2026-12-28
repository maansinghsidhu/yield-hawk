package com.northfield.yieldhawk.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.yieldhawk.YieldHawkApplication
import com.northfield.yieldhawk.data.DealRepository
import com.northfield.yieldhawk.data.ai.ListingBidAnalyzer
import com.northfield.yieldhawk.data.billing.BillingManager
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.data.sync.CloudSyncRepository
import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.AiAnalysisResult
import com.northfield.yieldhawk.domain.model.BillingPlan
import com.northfield.yieldhawk.domain.model.CloudSyncState
import com.northfield.yieldhawk.domain.model.DealMetrics
import com.northfield.yieldhawk.domain.model.DealStrategy
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.EntitlementState
import com.northfield.yieldhawk.domain.model.HeatmapMetricMode
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.RehabCategory
import com.northfield.yieldhawk.domain.model.RehabLineItem
import com.northfield.yieldhawk.domain.model.SensitivityCell
import com.northfield.yieldhawk.domain.model.SensitivityMatrix
import com.northfield.yieldhawk.domain.model.TaxInsurancePreset
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class WorkbenchDeck {
    MATRIX,
    BRRRR_DEBT,
    REHAB_SCOPE,
    PIPELINE,
}

data class NewDealDraft(
    val title: String,
    val address: String,
    val strategy: DealStrategy,
    val purchasePrice: Double,
    val monthlyRent: Double,
    val afterRepairValue: Double,
)

data class AiWorkbenchState(
    val inputText: String = "",
    val selectedImageUri: Uri? = null,
    val isLoading: Boolean = false,
    val result: AiAnalysisResult? = null,
    val errorMessage: String? = null,
)

data class YieldHawkUiState(
    val isLoaded: Boolean = false,
    val deals: List<DealWithDetails> = emptyList(),
    val activeDeal: PropertyDeal = SampleDeals.defaultDeals().first(),
    val activeMetrics: DealMetrics = UnderwritingEngine.computeMetrics(SampleDeals.defaultDeals().first()),
    val activeRehabItems: List<RehabLineItem> = emptyList(),
    val sensitivityMatrix: SensitivityMatrix =
        UnderwritingEngine.computeSensitivityMatrix(SampleDeals.defaultDeals().first()),
    val selectedMatrixCell: SensitivityCell? = null,
    val heatmapMode: HeatmapMetricMode = HeatmapMetricMode.DSCR,
    val activeDeck: WorkbenchDeck = WorkbenchDeck.MATRIX,
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val dynamicColorEnabled: Boolean = false,
    val taxPresets: List<TaxInsurancePreset> = SampleDeals.defaultTaxPresets(),
    val aiState: AiWorkbenchState = AiWorkbenchState(),
    val showAiSheet: Boolean = false,
    val showCompareSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showNewDealDialog: Boolean = false,
    val snackbarMessage: String? = null,
)

private const val KEY_ACTIVE_DECK = "active_deck"
private const val KEY_HEATMAP_MODE = "heatmap_mode"

class YieldHawkViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as YieldHawkApplication
    private val repository: DealRepository = app.dealRepository
    private val billingManager: BillingManager = app.billingManager
    private val analyzer: ListingBidAnalyzer = app.listingBidAnalyzer
    private val cloudSyncRepository: CloudSyncRepository = app.cloudSyncRepository

    private val localDraftDeal = MutableStateFlow<PropertyDeal?>(null)
    private val activeDeckFlow =
        MutableStateFlow(
            savedStateHandle.get<String>(KEY_ACTIVE_DECK)
                ?.let { raw -> WorkbenchDeck.entries.firstOrNull { it.name == raw } }
                ?: WorkbenchDeck.MATRIX,
        )
    private val heatmapModeFlow =
        MutableStateFlow(
            savedStateHandle.get<String>(KEY_HEATMAP_MODE)
                ?.let { raw -> HeatmapMetricMode.entries.firstOrNull { it.name == raw } }
                ?: HeatmapMetricMode.DSCR,
        )
    private val selectedCellFlow = MutableStateFlow<SensitivityCell?>(null)
    private val aiStateFlow = MutableStateFlow(AiWorkbenchState())
    private val showAiSheetFlow = MutableStateFlow(false)
    private val showCompareSheetFlow = MutableStateFlow(false)
    private val showSettingsSheetFlow = MutableStateFlow(false)
    private val showNewDealDialogFlow = MutableStateFlow(false)
    private val snackbarFlow = MutableStateFlow<String?>(null)

    private var persistDraftJob: Job? = null

    private val modalFlagsFlow =
        combine(
            showAiSheetFlow,
            showCompareSheetFlow,
            showSettingsSheetFlow,
            showNewDealDialogFlow,
            snackbarFlow,
        ) { ai, compare, settings, newDeal, snack ->
            ModalFlags(ai, compare, settings, newDeal, snack)
        }

    private val workbenchControlsFlow =
        combine(
            activeDeckFlow,
            heatmapModeFlow,
            selectedCellFlow,
            aiStateFlow,
            modalFlagsFlow,
        ) { deck, mode, cell, aiState, modals ->
            WorkbenchControls(deck, mode, cell, aiState, modals)
        }

    val uiState: StateFlow<YieldHawkUiState> =
        combine(
            repository.dealsWithDetailsFlow,
            repository.preferencesFlow,
            localDraftDeal,
            combine(billingManager.state, cloudSyncRepository.state, workbenchControlsFlow) { e, c, w ->
                Triple(e, c, w)
            },
        ) { deals, prefs, draft, triple ->
            val entitlement = triple.first
            val cloudSync = triple.second
            val controls = triple.third

            val resolvedDealItem =
                deals.firstOrNull { it.deal.id == prefs.activeDealId }
                    ?: deals.firstOrNull()
            val storedDeal = resolvedDealItem?.deal ?: SampleDeals.defaultDeals().first()
            val activeDeal =
                if (draft != null && draft.id == storedDeal.id) {
                    draft
                } else {
                    storedDeal
                }
            val activeRehabItems = resolvedDealItem?.rehabItems.orEmpty()
            val activeMetrics = UnderwritingEngine.computeMetrics(activeDeal)
            val matrix = UnderwritingEngine.computeSensitivityMatrix(activeDeal)
            val preservedCell =
                controls.selectedCell?.let { sel ->
                    matrix.rows.flatten().firstOrNull {
                        it.rateOffsetPct == sel.rateOffsetPct && it.priceOffsetPct == sel.priceOffsetPct
                    }
                } ?: matrix.rows.getOrNull(2)?.getOrNull(2)

            YieldHawkUiState(
                isLoaded = deals.isNotEmpty(),
                deals = deals,
                activeDeal = activeDeal,
                activeMetrics = activeMetrics,
                activeRehabItems = activeRehabItems,
                sensitivityMatrix = matrix,
                selectedMatrixCell = preservedCell,
                heatmapMode = controls.heatmapMode,
                activeDeck = controls.deck,
                entitlement = entitlement,
                cloudSync = cloudSync,
                dynamicColorEnabled = prefs.dynamicColorEnabled,
                taxPresets = SampleDeals.defaultTaxPresets(),
                aiState = controls.aiState,
                showAiSheet = controls.modals.showAi,
                showCompareSheet = controls.modals.showCompare,
                showSettingsSheet = controls.modals.showSettings,
                showNewDealDialog = controls.modals.showNewDeal,
                snackbarMessage = controls.modals.snackbar,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = YieldHawkUiState(),
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            billingManager.startConnection()
            repository.preferencesFlow.collect { prefs ->
                billingManager.setDebugProPreview(prefs.debugProPreview)
                cloudSyncRepository.refreshAuthState(prefs.lastSyncedEpochMs)
            }
        }
    }

    override fun onCleared() {
        persistDraftJob?.cancel()
        localDraftDeal.value?.let { draft ->
            CoroutineScope(NonCancellable + Dispatchers.IO).launch {
                repository.saveDeal(draft)
            }
        }
        billingManager.endConnection()
        super.onCleared()
    }

    fun onResume() {
        billingManager.refreshPurchases(userTriggeredRestore = false)
    }

    fun selectDeck(deck: WorkbenchDeck) {
        savedStateHandle[KEY_ACTIVE_DECK] = deck.name
        activeDeckFlow.value = deck
    }

    fun toggleHeatmapMode(mode: HeatmapMetricMode) {
        savedStateHandle[KEY_HEATMAP_MODE] = mode.name
        heatmapModeFlow.value = mode
    }

    fun selectMatrixCell(cell: SensitivityCell) {
        selectedCellFlow.value = cell
    }

    fun applySelectedMatrixCell() {
        val cell = uiState.value.selectedMatrixCell ?: return
        updateActiveDeal { deal ->
            deal.copy(
                purchasePrice = cell.adjustedOfferPrice,
                interestRatePct = cell.adjustedRatePct,
            )
        }
        snackbarFlow.value =
            "Applied ${DealExporter.formatCurrency(cell.adjustedOfferPrice)} @ " +
            "${DealExporter.formatPct(cell.adjustedRatePct)}"
    }

    fun updateActiveDeal(transform: (PropertyDeal) -> PropertyDeal) {
        val base = uiState.value.activeDeal
        val updated = transform(base).copy(updatedAtEpochMs = System.currentTimeMillis())
        localDraftDeal.value = updated
        persistDraftJob?.cancel()
        persistDraftJob =
            viewModelScope.launch {
                delay(180)
                repository.saveDeal(updated)
            }
    }

    fun selectDeal(dealId: String) {
        persistDraftJob?.cancel()
        val currentDraft = localDraftDeal.value
        localDraftDeal.value = null
        viewModelScope.launch {
            if (currentDraft != null) {
                repository.saveDeal(currentDraft)
            }
            repository.setActiveDealId(dealId)
        }
    }

    fun openNewDealDialog() {
        val state = uiState.value
        if (!state.entitlement.isPro && state.deals.size >= UnderwritingEngine.FREE_DEAL_LIMIT) {
            snackbarFlow.value = "Free tier supports up to 5 deals. Unlock Pro for unlimited deals."
            showSettingsSheetFlow.value = true
            return
        }
        showNewDealDialogFlow.value = true
    }

    fun closeNewDealDialog() {
        showNewDealDialogFlow.value = false
    }

    fun createDeal(draft: NewDealDraft) {
        val state = uiState.value
        if (!state.entitlement.isPro && state.deals.size >= UnderwritingEngine.FREE_DEAL_LIMIT) {
            showNewDealDialogFlow.value = false
            showSettingsSheetFlow.value = true
            snackbarFlow.value = "Upgrade to YieldHawk Pro for unlimited deals."
            return
        }
        val cleanTitle = draft.title.trim().ifBlank { "New Underwriting Deal" }
        val cleanPrice = draft.purchasePrice.coerceAtLeast(10_000.0)
        val cleanArv = draft.afterRepairValue.coerceAtLeast(cleanPrice)
        val deal =
            PropertyDeal(
                id = "deal-${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                address = draft.address.trim().ifBlank { "Field Walkthrough" },
                strategy = draft.strategy,
                purchasePrice = cleanPrice,
                afterRepairValue = cleanArv,
                rehabCost = 15_000.0,
                monthlyGrossRent = draft.monthlyRent.coerceAtLeast(0.0),
                annualPropertyTax = (cleanPrice * 0.015),
                annualInsurance = (cleanPrice * 0.0065).coerceAtLeast(900.0),
            )
        val starterRehab =
            listOf(
                RehabLineItem(
                    id = "rehab-${UUID.randomUUID().toString().take(8)}",
                    dealId = deal.id,
                    category = RehabCategory.CONTINGENCY,
                    title = "Initial Walk-Through Contingency",
                    estimatedCost = 15_000.0,
                ),
            )
        showNewDealDialogFlow.value = false
        localDraftDeal.value = null
        viewModelScope.launch {
            repository.saveDealWithRehabItems(deal, starterRehab)
            repository.setActiveDealId(deal.id)
            activeDeckFlow.value = WorkbenchDeck.MATRIX
            snackbarFlow.value = "Created $cleanTitle"
        }
    }

    fun deleteDeal(dealId: String) {
        val deals = uiState.value.deals
        if (deals.size <= 1) {
            snackbarFlow.value = "Keep at least one active deal in the workbench."
            return
        }
        val fallbackId = deals.firstOrNull { it.deal.id != dealId }?.deal?.id
        localDraftDeal.value = null
        viewModelScope.launch {
            repository.deleteDeal(dealId)
            if (fallbackId != null && uiState.value.activeDeal.id == dealId) {
                repository.setActiveDealId(fallbackId)
            }
            snackbarFlow.value = "Deal deleted"
        }
    }

    fun togglePinDeal(dealId: String) {
        val target = uiState.value.deals.firstOrNull { it.deal.id == dealId }?.deal ?: return
        viewModelScope.launch {
            repository.saveDeal(target.copy(isPinned = !target.isPinned))
        }
    }

    fun addRehabItem(
        category: RehabCategory,
        title: String,
        estimatedCost: Double,
        quantity: Int,
        notes: String,
    ) {
        val activeId = uiState.value.activeDeal.id
        val cleanTitle = title.trim().ifBlank { category.name }
        val item =
            RehabLineItem(
                id = "rehab-${UUID.randomUUID().toString().take(8)}",
                dealId = activeId,
                category = category,
                title = cleanTitle,
                estimatedCost = estimatedCost.coerceAtLeast(0.0),
                quantity = quantity.coerceAtLeast(1),
                notes = notes.trim(),
            )
        localDraftDeal.value = null
        viewModelScope.launch {
            repository.upsertRehabItem(item)
            snackbarFlow.value = "Added $cleanTitle"
        }
    }

    fun toggleRehabItemDone(item: RehabLineItem) {
        viewModelScope.launch {
            repository.upsertRehabItem(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun deleteRehabItem(item: RehabLineItem) {
        localDraftDeal.value = null
        viewModelScope.launch {
            repository.deleteRehabItem(item.dealId, item.id)
        }
    }

    fun applyTaxPreset(preset: TaxInsurancePreset) {
        updateActiveDeal { deal ->
            val tax = deal.purchasePrice * (preset.propertyTaxRatePct / 100.0)
            val ins = (deal.purchasePrice / 100_000.0) * preset.annualInsurancePer100k
            deal.copy(
                annualPropertyTax = tax,
                annualInsurance = ins,
                vacancyPct = preset.vacancyPct,
                capexReservePct = preset.capexPct,
                propertyMgmtPct = preset.mgmtPct,
            )
        }
        snackbarFlow.value = "Applied ${preset.label}"
    }

    fun openAiAnalyzer(prefillText: String? = null) {
        if (!prefillText.isNullOrBlank()) {
            aiStateFlow.update { it.copy(inputText = prefillText, errorMessage = null) }
        }
        showAiSheetFlow.value = true
    }

    fun closeAiAnalyzer() {
        showAiSheetFlow.value = false
    }

    fun updateAiInputText(text: String) {
        aiStateFlow.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun setAiImageUri(uri: Uri?) {
        aiStateFlow.update { it.copy(selectedImageUri = uri, errorMessage = null) }
    }

    fun runAiAnalysis() {
        val current = aiStateFlow.value
        if (current.inputText.isBlank() && current.selectedImageUri == null) {
            aiStateFlow.update { it.copy(errorMessage = "Paste listing text or pick a contractor bid photo.") }
            return
        }
        aiStateFlow.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = analyzer.analyze(current.inputText, current.selectedImageUri)
            aiStateFlow.update {
                it.copy(
                    isLoading = false,
                    result = result,
                    errorMessage = null,
                )
            }
        }
    }

    fun applyAiResultAsNewDeal() {
        val result = aiStateFlow.value.result ?: return
        val state = uiState.value
        if (!state.entitlement.isPro && state.deals.size >= UnderwritingEngine.FREE_DEAL_LIMIT) {
            showAiSheetFlow.value = false
            showSettingsSheetFlow.value = true
            snackbarFlow.value = "Free tier supports 5 saved deals. Unlock Pro to save more."
            return
        }
        val dealId = "deal-${UUID.randomUUID().toString().take(8)}"
        val items =
            result.rehabItems.mapIndexed { idx, line ->
                RehabLineItem(
                    id = "rehab-$dealId-$idx",
                    dealId = dealId,
                    category = line.category,
                    title = line.title,
                    estimatedCost = line.estimatedCost,
                )
            }
        val rehabSum = items.sumOf { it.lineTotal }
        val newDeal =
            PropertyDeal(
                id = dealId,
                title = result.title,
                address = result.address,
                strategy = DealStrategy.BRRRR,
                purchasePrice = result.purchasePrice,
                afterRepairValue = result.afterRepairValue,
                rehabCost = rehabSum,
                monthlyGrossRent = result.monthlyGrossRent,
                annualPropertyTax = result.annualPropertyTax,
                annualInsurance = result.annualInsurance,
                monthlyHoa = result.monthlyHoa,
                notes = result.summaryNote,
            )
        showAiSheetFlow.value = false
        localDraftDeal.value = null
        viewModelScope.launch {
            repository.saveDealWithRehabItems(newDeal, items)
            repository.setActiveDealId(dealId)
            activeDeckFlow.value = WorkbenchDeck.MATRIX
            snackbarFlow.value = "Imported ${result.title}"
        }
    }

    fun handleIncomingShareText(sharedText: String) {
        if (sharedText.isBlank()) return
        aiStateFlow.value = AiWorkbenchState(inputText = sharedText)
        showAiSheetFlow.value = true
        runAiAnalysis()
    }

    fun handleOpenMode(mode: String) {
        when (mode) {
            "new_deal" -> openNewDealDialog()
            "matrix" -> activeDeckFlow.value = WorkbenchDeck.MATRIX
        }
    }

    fun openCompareSheet() {
        showCompareSheetFlow.value = true
    }

    fun closeCompareSheet() {
        showCompareSheetFlow.value = false
    }

    fun openSettingsSheet() {
        showSettingsSheetFlow.value = true
    }

    fun closeSettingsSheet() {
        showSettingsSheetFlow.value = false
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDynamicColorEnabled(enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingManager.setDebugProPreview(enabled)
        viewModelScope.launch {
            repository.setDebugProPreview(enabled)
        }
    }

    fun purchasePlan(
        activity: Activity,
        plan: BillingPlan,
    ) {
        val error = billingManager.launchPurchase(activity, plan)
        if (error != null) {
            snackbarFlow.value = error
        }
    }

    fun restorePurchases() {
        billingManager.refreshPurchases(userTriggeredRestore = true)
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            val res = cloudSyncRepository.signInWithGoogle(activityContext)
            res.onFailure {
                snackbarFlow.value = it.localizedMessage ?: "Sign-in unavailable"
            }
        }
    }

    fun signOutCloud() {
        cloudSyncRepository.signOut()
    }

    fun syncToCloud() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            snackbarFlow.value = "Cloud Sync requires YieldHawk Pro."
            return
        }
        viewModelScope.launch {
            val snapshot = repository.getAllDealsSnapshot()
            val deals = snapshot.map { it.deal }
            val items = snapshot.flatMap { it.rehabItems }
            val res =
                cloudSyncRepository.syncPortfolioToCloud(
                    deals = deals,
                    rehabItems = items,
                    dynamicColorEnabled = state.dynamicColorEnabled,
                )
            res.onSuccess { ts ->
                repository.setLastSyncedEpochMs(ts)
                snackbarFlow.value = "Cloud backup complete"
            }.onFailure { err ->
                snackbarFlow.value = err.localizedMessage ?: "Cloud sync failed"
            }
        }
    }

    suspend fun exportCsvToCache(context: Context): File =
        withContext(Dispatchers.IO) {
            val snapshot = repository.getAllDealsSnapshot()
            val csv = DealExporter.buildCsv(snapshot)
            DealExporter.writeCacheExportFile(
                context = context,
                filename = "yieldhawk-deals.csv",
                bytes = csv.toByteArray(Charsets.UTF_8),
            )
        }

    suspend fun exportJsonToCache(context: Context): File =
        withContext(Dispatchers.IO) {
            val snapshot = repository.getAllDealsSnapshot()
            val jsonStr =
                DealExporter.buildJsonBackup(
                    deals = snapshot.map { it.deal },
                    rehabItems = snapshot.flatMap { it.rehabItems },
                )
            DealExporter.writeCacheExportFile(
                context = context,
                filename = "yieldhawk-backup.json",
                bytes = jsonStr.toByteArray(Charsets.UTF_8),
            )
        }

    suspend fun exportActivePdfToCache(context: Context): File? =
        withContext(Dispatchers.IO) {
            val state = uiState.value
            val details =
                DealWithDetails(
                    deal = state.activeDeal,
                    rehabItems = state.activeRehabItems,
                    metrics = state.activeMetrics,
                )
            val bytes = DealExporter.buildInvestmentMemoPdfBytes(details)
            DealExporter.writeCacheExportFile(
                context = context,
                filename = "yieldhawk-memo-${state.activeDeal.id}.pdf",
                bytes = bytes,
            )
        }

    fun importBackupBytes(rawBytes: ByteArray) {
        viewModelScope.launch {
            val parsed = DealExporter.parseJsonBackup(rawBytes)
            parsed.onSuccess { payload ->
                repository.restoreBackup(payload)
                snackbarFlow.value = "Imported ${payload.deals.size} deals"
            }.onFailure { err ->
                snackbarFlow.value = err.localizedMessage ?: "Invalid backup JSON"
            }
        }
    }

    fun consumeSnackbar() {
        snackbarFlow.value = null
    }

    private data class ModalFlags(
        val showAi: Boolean,
        val showCompare: Boolean,
        val showSettings: Boolean,
        val showNewDeal: Boolean,
        val snackbar: String?,
    )

    private data class WorkbenchControls(
        val deck: WorkbenchDeck,
        val heatmapMode: HeatmapMetricMode,
        val selectedCell: SensitivityCell?,
        val aiState: AiWorkbenchState,
        val modals: ModalFlags,
    )
}
