package com.northfield.yieldhawk.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.yieldhawk.BuildConfig
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.ui.components.TopKpiStrip
import com.northfield.yieldhawk.ui.screens.AiAnalyzerSheet
import com.northfield.yieldhawk.ui.screens.BrrrrDebtScreen
import com.northfield.yieldhawk.ui.screens.CompareDealsSheet
import com.northfield.yieldhawk.ui.screens.MatrixWorkbenchScreen
import com.northfield.yieldhawk.ui.screens.NewDealDialog
import com.northfield.yieldhawk.ui.screens.PipelineScreen
import com.northfield.yieldhawk.ui.screens.ProSettingsSheet
import com.northfield.yieldhawk.ui.screens.RehabScopeScreen
import com.northfield.yieldhawk.ui.theme.YieldHawkTheme
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun YieldHawkApp(viewModel: YieldHawkViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val jsonImportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val bytes =
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                val raw = stream.readBytes()
                                if (raw.size > DealExporter.MAX_IMPORT_BYTES) null else raw
                            }
                        }
                    if (bytes == null) {
                        snackbarHostState.showSnackbar("Selected file could not be read or exceeds 2 MB.")
                    } else {
                        viewModel.importBackupBytes(bytes)
                    }
                }
            }
        }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    YieldHawkTheme(dynamicColor = uiState.dynamicColorEnabled) {
        Scaffold(
            modifier =
                Modifier
                    .fillMaxSize()
                    .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .navigationBarsPadding()
                        .imePadding(),
            ) {
                TopKpiStrip(
                    activeDeal = uiState.activeDeal,
                    metrics = uiState.activeMetrics,
                    deals = uiState.deals,
                    activeDeck = uiState.activeDeck,
                    isPro = uiState.entitlement.isPro,
                    onSelectDeal = viewModel::selectDeal,
                    onSelectDeck = viewModel::selectDeck,
                    onOpenAi = { viewModel.openAiAnalyzer() },
                    onOpenCompare = viewModel::openCompareSheet,
                    onOpenSettings = viewModel::openSettingsSheet,
                )

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.activeDeck) {
                        WorkbenchDeck.MATRIX ->
                            MatrixWorkbenchScreen(
                                deal = uiState.activeDeal,
                                metrics = uiState.activeMetrics,
                                matrix = uiState.sensitivityMatrix,
                                selectedCell = uiState.selectedMatrixCell,
                                heatmapMode = uiState.heatmapMode,
                                onSelectHeatmapMode = viewModel::toggleHeatmapMode,
                                onSelectCell = viewModel::selectMatrixCell,
                                onApplyCell = viewModel::applySelectedMatrixCell,
                                onUpdateDeal = viewModel::updateActiveDeal,
                            )

                        WorkbenchDeck.BRRRR_DEBT ->
                            BrrrrDebtScreen(
                                deal = uiState.activeDeal,
                                metrics = uiState.activeMetrics,
                                taxPresets = uiState.taxPresets,
                                onApplyTaxPreset = viewModel::applyTaxPreset,
                                onUpdateDeal = viewModel::updateActiveDeal,
                            )

                        WorkbenchDeck.REHAB_SCOPE ->
                            RehabScopeScreen(
                                rehabTotal = uiState.activeDeal.rehabCost,
                                items = uiState.activeRehabItems,
                                onAddItem = viewModel::addRehabItem,
                                onToggleDone = viewModel::toggleRehabItemDone,
                                onDeleteItem = viewModel::deleteRehabItem,
                            )

                        WorkbenchDeck.PIPELINE ->
                            PipelineScreen(
                                deals = uiState.deals,
                                activeDealId = uiState.activeDeal.id,
                                isPro = uiState.entitlement.isPro,
                                onSelectDeal = { dealId ->
                                    viewModel.selectDeal(dealId)
                                    viewModel.selectDeck(WorkbenchDeck.MATRIX)
                                },
                                onTogglePin = viewModel::togglePinDeal,
                                onDeleteDeal = viewModel::deleteDeal,
                                onNewDeal = viewModel::openNewDealDialog,
                                onOpenAi = { viewModel.openAiAnalyzer() },
                                onOpenCompare = viewModel::openCompareSheet,
                                onShareSnapshot = {
                                    val snapshotText =
                                        DealExporter.buildTextSnapshot(
                                            DealWithDetails(
                                                deal = uiState.activeDeal,
                                                rehabItems = uiState.activeRehabItems,
                                                metrics = uiState.activeMetrics,
                                            ),
                                        )
                                    sharePlainText(context, uiState.activeDeal.title, snapshotText)
                                },
                                onExportCsv = {
                                    scope.launch {
                                        val file = viewModel.exportCsvToCache(context)
                                        shareCacheFile(context, file, "text/csv")
                                    }
                                },
                                onExportPdf = {
                                    if (!uiState.entitlement.isPro) {
                                        viewModel.openSettingsSheet()
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Branded PDF Investment Memo is a YieldHawk Pro feature.",
                                            )
                                        }
                                    } else {
                                        scope.launch {
                                            val file = viewModel.exportActivePdfToCache(context)
                                            if (file != null) {
                                                shareCacheFile(context, file, "application/pdf")
                                            }
                                        }
                                    }
                                },
                            )
                    }
                }
            }
        }

        if (uiState.showNewDealDialog) {
            NewDealDialog(
                onDismiss = viewModel::closeNewDealDialog,
                onCreate = viewModel::createDeal,
            )
        }

        if (uiState.showAiSheet) {
            AiAnalyzerSheet(
                aiState = uiState.aiState,
                onUpdateInput = viewModel::updateAiInputText,
                onSelectImage = viewModel::setAiImageUri,
                onRunAnalyze = viewModel::runAiAnalysis,
                onApplyResult = viewModel::applyAiResultAsNewDeal,
                onDismiss = viewModel::closeAiAnalyzer,
            )
        }

        if (uiState.showCompareSheet) {
            CompareDealsSheet(
                deals = uiState.deals,
                isPro = uiState.entitlement.isPro,
                onOpenPro = viewModel::openSettingsSheet,
                onDismiss = viewModel::closeCompareSheet,
            )
        }

        if (uiState.showSettingsSheet) {
            ProSettingsSheet(
                entitlement = uiState.entitlement,
                cloudSync = uiState.cloudSync,
                dynamicColorEnabled = uiState.dynamicColorEnabled,
                onPurchasePlan = viewModel::purchasePlan,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleDebugPro = viewModel::setDebugProPreview,
                onSignInGoogle = { viewModel.signInWithGoogle(context) },
                onSignOutGoogle = viewModel::signOutCloud,
                onSyncNow = viewModel::syncToCloud,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onExportJsonBackup = {
                    scope.launch {
                        val file = viewModel.exportJsonToCache(context)
                        shareCacheFile(context, file, "application/json")
                    }
                },
                onImportJsonBackup = {
                    jsonImportLauncher.launch(arrayOf("application/json", "text/plain"))
                },
                onOpenPrivacyPolicy = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                        context.startActivity(intent)
                    }
                },
                onDismiss = viewModel::closeSettingsSheet,
            )
        }
    }
}

private fun sharePlainText(
    context: Context,
    subject: String,
    body: String,
) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "YieldHawk: $subject")
            putExtra(Intent.EXTRA_TEXT, body)
        }
    runCatching {
        context.startActivity(Intent.createChooser(intent, subject))
    }
}

private fun shareCacheFile(
    context: Context,
    file: File,
    mimeType: String,
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    runCatching {
        context.startActivity(Intent.createChooser(intent, file.name))
    }
}
