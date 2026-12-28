package com.northfield.yieldhawk

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.AppTier
import com.northfield.yieldhawk.domain.model.CloudSyncState
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.EntitlementState
import com.northfield.yieldhawk.domain.model.HeatmapMetricMode
import com.northfield.yieldhawk.domain.model.RehabLineItem
import com.northfield.yieldhawk.ui.WorkbenchDeck
import com.northfield.yieldhawk.ui.components.SensitivityHeatmapCanvas
import com.northfield.yieldhawk.ui.components.TopKpiStrip
import com.northfield.yieldhawk.ui.screens.BrrrrDebtScreen
import com.northfield.yieldhawk.ui.screens.MatrixWorkbenchScreen
import com.northfield.yieldhawk.ui.screens.ProSettingsSheet
import com.northfield.yieldhawk.ui.screens.RehabScopeScreen
import com.northfield.yieldhawk.ui.theme.YieldHawkTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp-mdpi")
class YieldHawkUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun matrixWorkbench_rendersKpisHeatmapAndNavigatesDecks() {
        val sampleDeal = SampleDeals.defaultDeals().first()
        val sampleRehab = SampleDeals.defaultRehabItems().filter { it.dealId == sampleDeal.id }

        composeRule.setContent {
            var deal by remember { mutableStateOf(sampleDeal) }
            var rehabItems by remember { mutableStateOf(sampleRehab) }
            var deck by remember { mutableStateOf(WorkbenchDeck.MATRIX) }
            var mode by remember { mutableStateOf(HeatmapMetricMode.DSCR) }
            val metrics = UnderwritingEngine.computeMetrics(deal)
            val matrix = UnderwritingEngine.computeSensitivityMatrix(deal)
            var selectedCell by remember { mutableStateOf(matrix.rows[2][2]) }
            val dealsList = listOf(DealWithDetails(deal, rehabItems, metrics))

            YieldHawkTheme {
                Surface(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TopKpiStrip(
                            activeDeal = deal,
                            metrics = metrics,
                            deals = dealsList,
                            activeDeck = deck,
                            isPro = false,
                            onSelectDeal = {},
                            onSelectDeck = { deck = it },
                            onOpenAi = {},
                            onOpenCompare = {},
                            onOpenSettings = {},
                        )
                        when (deck) {
                            WorkbenchDeck.MATRIX ->
                                MatrixWorkbenchScreen(
                                    deal = deal,
                                    metrics = metrics,
                                    matrix = matrix,
                                    selectedCell = selectedCell,
                                    heatmapMode = mode,
                                    onSelectHeatmapMode = { mode = it },
                                    onSelectCell = { selectedCell = it },
                                    onApplyCell = {
                                        deal =
                                            deal.copy(
                                                purchasePrice = selectedCell.adjustedOfferPrice,
                                                interestRatePct = selectedCell.adjustedRatePct,
                                            )
                                    },
                                    onUpdateDeal = { transform -> deal = transform(deal) },
                                )
                            WorkbenchDeck.REHAB_SCOPE ->
                                RehabScopeScreen(
                                    rehabTotal = deal.rehabCost,
                                    items = rehabItems,
                                    onAddItem = { cat, title, cost, qty, notes ->
                                        val next =
                                            rehabItems +
                                                RehabLineItem(
                                                    id = "item-${rehabItems.size + 1}",
                                                    dealId = deal.id,
                                                    category = cat,
                                                    title = title,
                                                    estimatedCost = cost,
                                                    quantity = qty,
                                                    notes = notes,
                                                )
                                        rehabItems = next
                                        deal = deal.copy(rehabCost = next.sumOf { it.lineTotal })
                                    },
                                    onToggleDone = {},
                                    onDeleteItem = {},
                                )
                            WorkbenchDeck.BRRRR_DEBT ->
                                BrrrrDebtScreen(
                                    deal = deal,
                                    metrics = metrics,
                                    taxPresets = SampleDeals.defaultTaxPresets(),
                                    onApplyTaxPreset = {},
                                    onUpdateDeal = { transform -> deal = transform(deal) },
                                )
                            WorkbenchDeck.PIPELINE -> Unit
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("kpi_noi").assertIsDisplayed()
        composeRule.onNodeWithTag("kpi_dscr").assertIsDisplayed()
        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("card_brrrr_summary"))
        composeRule.onNodeWithTag("card_brrrr_summary").assertIsDisplayed()

        composeRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("heatmap_canvas"))
        composeRule.onNodeWithTag("btn_mode_coc").performClick()
        composeRule.onNodeWithTag("btn_mode_dscr").performClick()

        composeRule.onNodeWithTag("deck_rehab").performClick()
        composeRule.onNodeWithTag("card_rehab_total").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_preset_roof").performClick()

        composeRule.onNodeWithTag("deck_brrrr").performClick()
        composeRule.onNodeWithTag("brrrr_list").performScrollToNode(hasTestTag("field_annual_tax"))
        composeRule.onNodeWithTag("field_annual_tax").assertIsDisplayed()
    }

    @Test
    fun proSettingsSheet_togglesDebugProPreview() {
        composeRule.setContent {
            var debugPro by remember { mutableStateOf(false) }
            val entitlement =
                EntitlementState(
                    tier = if (debugPro) AppTier.PRO else AppTier.FREE,
                    isDebugPreview = debugPro,
                )
            YieldHawkTheme {
                ProSettingsSheet(
                    entitlement = entitlement,
                    cloudSync = CloudSyncState(),
                    dynamicColorEnabled = false,
                    onPurchasePlan = { _, _ -> },
                    onRestorePurchases = {},
                    onToggleDebugPro = { debugPro = it },
                    onSignInGoogle = {},
                    onSignOutGoogle = {},
                    onSyncNow = {},
                    onToggleDynamicColor = {},
                    onExportJsonBackup = {},
                    onImportJsonBackup = {},
                    onOpenPrivacyPolicy = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithTag("switch_debug_pro").performScrollTo().performClick()
        composeRule.onNodeWithText("Pro Preview Active (Debug/Test)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun darkTheme_heatmapCanvas_rendersCleanly() {
        val deal = SampleDeals.defaultDeals().first()
        val matrix = UnderwritingEngine.computeSensitivityMatrix(deal)
        val centerCell = matrix.rows[2][2]

        composeRule.setContent {
            YieldHawkTheme(darkTheme = true) {
                SensitivityHeatmapCanvas(
                    matrix = matrix,
                    selectedCell = centerCell,
                    metricMode = HeatmapMetricMode.DSCR,
                    onSelectMode = {},
                    onSelectCell = {},
                    onApplyCell = {},
                )
            }
        }

        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_apply_matrix_cell").assertIsDisplayed()
    }

    @Test
    fun rehabDialog_allowsAddingCustomLineItem() {
        composeRule.setContent {
            var items by remember { mutableStateOf(emptyList<RehabLineItem>()) }
            YieldHawkTheme {
                RehabScopeScreen(
                    rehabTotal = items.sumOf { it.lineTotal },
                    items = items,
                    onAddItem = { cat, title, cost, qty, notes ->
                        items =
                            items +
                            RehabLineItem(
                                id = "item-${items.size + 1}",
                                dealId = "deal-1",
                                category = cat,
                                title = title,
                                estimatedCost = cost,
                                quantity = qty,
                                notes = notes,
                            )
                    },
                    onToggleDone = {},
                    onDeleteItem = {},
                )
            }
        }

        composeRule.onNodeWithTag("btn_add_rehab_item").performClick()
        composeRule.onNodeWithTag("input_rehab_title").performTextInput("Main Sewer Line")
        composeRule.onNodeWithTag("btn_save_rehab_item").performClick()
        composeRule.onNodeWithText("Main Sewer Line").assertIsDisplayed()
    }
}
