package com.northfield.yieldhawk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.DealMetrics
import com.northfield.yieldhawk.domain.model.HeatmapMetricMode
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.SensitivityCell
import com.northfield.yieldhawk.domain.model.SensitivityMatrix
import com.northfield.yieldhawk.ui.components.SensitivityHeatmapCanvas
import com.northfield.yieldhawk.ui.components.UnderwritingSliderRow
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

@Composable
fun MatrixWorkbenchScreen(
    deal: PropertyDeal,
    metrics: DealMetrics,
    matrix: SensitivityMatrix,
    selectedCell: SensitivityCell?,
    heatmapMode: HeatmapMetricMode,
    onSelectHeatmapMode: (HeatmapMetricMode) -> Unit,
    onSelectCell: (SensitivityCell) -> Unit,
    onApplyCell: () -> Unit,
    onUpdateDeal: ((PropertyDeal) -> PropertyDeal) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("matrix_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "heatmap") {
            SensitivityHeatmapCanvas(
                matrix = matrix,
                selectedCell = selectedCell,
                metricMode = heatmapMode,
                onSelectMode = onSelectHeatmapMode,
                onSelectCell = onSelectCell,
                onApplyCell = onApplyCell,
            )
        }
        item(key = "brrrr_summary") {
            BrrrrRefiSummaryCard(metrics = metrics)
        }
        item(key = "slider_deck_header") {
            Text(
                text = stringResource(R.string.section_brrrr_sliders),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        brrrrSliderDeckItems(deal = deal, onUpdateDeal = onUpdateDeal)
    }
}

private fun LazyListScope.brrrrSliderDeckItems(
    deal: PropertyDeal,
    onUpdateDeal: ((PropertyDeal) -> PropertyDeal) -> Unit,
) {
    item(key = "slider_purchase_price") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_purchase_price),
            value = deal.purchasePrice,
            formattedValue = DealExporter.formatCurrency(deal.purchasePrice),
            range = 50_000f..1_000_000f,
            stepAmount = 2_500.0,
            onValueChange = { v -> onUpdateDeal { it.copy(purchasePrice = v) } },
            testTagPrefix = "slider_purchase",
        )
    }
    item(key = "slider_arv") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_arv),
            value = deal.afterRepairValue,
            formattedValue = DealExporter.formatCurrency(deal.afterRepairValue),
            range = 60_000f..1_250_000f,
            stepAmount = 2_500.0,
            onValueChange = { v -> onUpdateDeal { it.copy(afterRepairValue = v) } },
            testTagPrefix = "slider_arv",
        )
    }
    item(key = "slider_rehab") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_rehab_budget),
            value = deal.rehabCost,
            formattedValue = DealExporter.formatCurrency(deal.rehabCost),
            range = 0f..250_000f,
            stepAmount = 1_000.0,
            onValueChange = { v -> onUpdateDeal { it.copy(rehabCost = v) } },
            testTagPrefix = "slider_rehab",
        )
    }
    item(key = "slider_rent") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_monthly_rent),
            value = deal.monthlyGrossRent,
            formattedValue = DealExporter.formatCurrency(deal.monthlyGrossRent),
            range = 500f..15_000f,
            stepAmount = 50.0,
            onValueChange = { v -> onUpdateDeal { it.copy(monthlyGrossRent = v) } },
            testTagPrefix = "slider_rent",
        )
    }
    item(key = "slider_rate") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_interest_rate),
            value = deal.interestRatePct,
            formattedValue = DealExporter.formatPct(deal.interestRatePct),
            range = 3.0f..13.0f,
            stepAmount = 0.125,
            onValueChange = { v -> onUpdateDeal { it.copy(interestRatePct = v) } },
            testTagPrefix = "slider_rate",
        )
    }
    item(key = "slider_refi_ltv") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_refi_ltv),
            value = deal.refiLtvPct,
            formattedValue = DealExporter.formatPct(deal.refiLtvPct),
            range = 50.0f..85.0f,
            stepAmount = 1.0,
            onValueChange = { v -> onUpdateDeal { it.copy(refiLtvPct = v) } },
            testTagPrefix = "slider_refi_ltv",
        )
    }
    item(key = "slider_vacancy") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_vacancy),
            value = deal.vacancyPct,
            formattedValue = DealExporter.formatPct(deal.vacancyPct),
            range = 0.0f..20.0f,
            stepAmount = 0.5,
            onValueChange = { v -> onUpdateDeal { it.copy(vacancyPct = v) } },
            testTagPrefix = "slider_vacancy",
        )
    }
    item(key = "slider_down_payment") {
        UnderwritingSliderRow(
            label = stringResource(R.string.label_down_payment),
            value = deal.downPaymentPct,
            formattedValue = DealExporter.formatPct(deal.downPaymentPct),
            range = 0.0f..50.0f,
            stepAmount = 1.0,
            onValueChange = { v -> onUpdateDeal { it.copy(downPaymentPct = v) } },
            testTagPrefix = "slider_down",
        )
    }
}

@Composable
private fun BrrrrRefiSummaryCard(metrics: DealMetrics) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("card_brrrr_summary"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.card_brrrr_summary),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (metrics.infiniteReturn) {
                    Text(
                        text = stringResource(R.string.badge_infinite_return),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("badge_infinite_return"),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatBox(
                    label = stringResource(R.string.label_refi_loan),
                    value = DealExporter.formatCurrency(metrics.refiMaxLoan),
                    modifier = Modifier.weight(1f),
                )
                MiniStatBox(
                    label = stringResource(R.string.label_refi_cash_out),
                    value = DealExporter.formatCurrency(metrics.refiCashOutNet),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("metric_refi_cash_out"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatBox(
                    label = stringResource(R.string.label_cash_left),
                    value = DealExporter.formatCurrency(metrics.cashLeftInDeal),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("metric_cash_left"),
                )
                MiniStatBox(
                    label = stringResource(R.string.label_monthly_cf),
                    value = DealExporter.formatCurrency(metrics.monthlyCashFlow),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("metric_monthly_cf"),
                )
            }
        }
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularMetricStyle.copy(fontSize = 15.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
