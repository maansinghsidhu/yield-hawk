package com.northfield.yieldhawk

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.HeatmapMetricMode
import com.northfield.yieldhawk.ui.YieldHawkApp
import com.northfield.yieldhawk.ui.YieldHawkViewModel
import com.northfield.yieldhawk.ui.components.SensitivityHeatmapCanvas
import com.northfield.yieldhawk.ui.theme.YieldHawkTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class YieldHawkUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matrixWorkbench_rendersKpisHeatmapAndNavigatesDecks() {
        val app = ApplicationProvider.getApplicationContext<YieldHawkApplication>()
        val viewModel = YieldHawkViewModel(app)

        composeRule.setContent {
            YieldHawkApp(viewModel = viewModel)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("heatmap_canvas").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("kpi_noi").assertIsDisplayed()
        composeRule.onNodeWithTag("kpi_dscr").assertIsDisplayed()
        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("card_brrrr_summary").assertIsDisplayed()

        // Toggle heatmap mode to CoC % and back
        composeRule.onNodeWithTag("btn_mode_coc").performClick()
        composeRule.onNodeWithTag("btn_mode_dscr").performClick()

        // Switch to Rehab deck and add a quick preset
        composeRule.onNodeWithTag("deck_rehab").performClick()
        composeRule.onNodeWithTag("card_rehab_total").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_preset_roof").performClick()

        // Switch to BRRRR & Debt deck
        composeRule.onNodeWithTag("deck_brrrr").performClick()
        composeRule.onNodeWithTag("field_annual_tax").assertIsDisplayed()

        // Open Pro & Settings modal and toggle Debug Pro Preview
        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.onNodeWithTag("switch_debug_pro").performClick()
        composeRule.onNodeWithText("Pro Preview Active (Debug/Test)").assertIsDisplayed()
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
        val app = ApplicationProvider.getApplicationContext<YieldHawkApplication>()
        val viewModel = YieldHawkViewModel(app)

        composeRule.setContent {
            YieldHawkApp(viewModel = viewModel)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("deck_rehab").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("deck_rehab").performClick()
        composeRule.onNodeWithTag("btn_add_rehab_item").performClick()
        composeRule.onNodeWithTag("input_rehab_title").performTextInput("Main Sewer Line")
        composeRule.onNodeWithTag("btn_save_rehab_item").performClick()
        composeRule.onNodeWithText("Main Sewer Line").assertIsDisplayed()
    }
}
