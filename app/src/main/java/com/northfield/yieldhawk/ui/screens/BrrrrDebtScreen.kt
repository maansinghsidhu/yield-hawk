package com.northfield.yieldhawk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.DealMetrics
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.TaxInsurancePreset
import com.northfield.yieldhawk.ui.components.NumericFieldRow
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

@Composable
fun BrrrrDebtScreen(
    deal: PropertyDeal,
    metrics: DealMetrics,
    taxPresets: List<TaxInsurancePreset>,
    onApplyTaxPreset: (TaxInsurancePreset) -> Unit,
    onUpdateDeal: ((PropertyDeal) -> PropertyDeal) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "post_refi_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.card_brrrr_summary),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PostRefiStat(
                            label = stringResource(R.string.label_total_cash_in),
                            value = DealExporter.formatCurrency(metrics.totalCashInvested),
                            modifier = Modifier.weight(1f),
                        )
                        PostRefiStat(
                            label = stringResource(R.string.label_post_refi_dscr),
                            value = DealExporter.formatRatio(metrics.postRefiDscr),
                            modifier = Modifier.weight(1f),
                        )
                        PostRefiStat(
                            label = stringResource(R.string.label_post_refi_cf),
                            value = DealExporter.formatCurrency(metrics.postRefiMonthlyCashFlow),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item(key = "presets_header") {
            Text(
                text = stringResource(R.string.section_opex_presets),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item(key = "presets_row") {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                taxPresets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onApplyTaxPreset(preset) },
                        label = { Text(preset.label) },
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_preset_${preset.id}"),
                    )
                }
            }
        }

        item(key = "income_opex_header") {
            Text(
                text = stringResource(R.string.section_income_opex),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item(key = "field_other_income") {
            NumericFieldRow(
                label = stringResource(R.string.label_other_income),
                value = deal.otherMonthlyIncome,
                formattedValue = DealExporter.formatCurrency(deal.otherMonthlyIncome),
                onValueChange = { v -> onUpdateDeal { it.copy(otherMonthlyIncome = v) } },
                testTag = "field_other_income",
            )
        }
        item(key = "field_annual_tax") {
            NumericFieldRow(
                label = stringResource(R.string.label_annual_tax),
                value = deal.annualPropertyTax,
                formattedValue = DealExporter.formatCurrency(deal.annualPropertyTax),
                onValueChange = { v -> onUpdateDeal { it.copy(annualPropertyTax = v) } },
                testTag = "field_annual_tax",
            )
        }
        item(key = "field_annual_ins") {
            NumericFieldRow(
                label = stringResource(R.string.label_annual_insurance),
                value = deal.annualInsurance,
                formattedValue = DealExporter.formatCurrency(deal.annualInsurance),
                onValueChange = { v -> onUpdateDeal { it.copy(annualInsurance = v) } },
                testTag = "field_annual_insurance",
            )
        }
        item(key = "field_hoa") {
            NumericFieldRow(
                label = stringResource(R.string.label_monthly_hoa),
                value = deal.monthlyHoa,
                formattedValue = DealExporter.formatCurrency(deal.monthlyHoa),
                onValueChange = { v -> onUpdateDeal { it.copy(monthlyHoa = v) } },
                testTag = "field_monthly_hoa",
            )
        }
        item(key = "field_capex") {
            NumericFieldRow(
                label = stringResource(R.string.label_capex_pct),
                value = deal.capexReservePct,
                formattedValue = DealExporter.formatPct(deal.capexReservePct),
                onValueChange = { v -> onUpdateDeal { it.copy(capexReservePct = v.coerceIn(0.0, 50.0)) } },
                testTag = "field_capex_pct",
            )
        }
        item(key = "field_mgmt") {
            NumericFieldRow(
                label = stringResource(R.string.label_mgmt_pct),
                value = deal.propertyMgmtPct,
                formattedValue = DealExporter.formatPct(deal.propertyMgmtPct),
                onValueChange = { v -> onUpdateDeal { it.copy(propertyMgmtPct = v.coerceIn(0.0, 30.0)) } },
                testTag = "field_mgmt_pct",
            )
        }
        item(key = "field_maint") {
            NumericFieldRow(
                label = stringResource(R.string.label_maint_pct),
                value = deal.maintenancePct,
                formattedValue = DealExporter.formatPct(deal.maintenancePct),
                onValueChange = { v -> onUpdateDeal { it.copy(maintenancePct = v.coerceIn(0.0, 30.0)) } },
                testTag = "field_maint_pct",
            )
        }

        item(key = "debt_refi_header") {
            Text(
                text = stringResource(R.string.section_debt_refi),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        item(key = "field_loan_term") {
            NumericFieldRow(
                label = stringResource(R.string.label_loan_term),
                value = deal.loanTermYears.toDouble(),
                formattedValue = "${deal.loanTermYears}",
                onValueChange = { v -> onUpdateDeal { it.copy(loanTermYears = v.toInt().coerceIn(1, 40)) } },
                testTag = "field_loan_term",
            )
        }
        item(key = "field_closing") {
            NumericFieldRow(
                label = stringResource(R.string.label_closing_costs),
                value = deal.closingCosts,
                formattedValue = DealExporter.formatCurrency(deal.closingCosts),
                onValueChange = { v -> onUpdateDeal { it.copy(closingCosts = v) } },
                testTag = "field_closing_costs",
            )
        }
        item(key = "field_holding") {
            NumericFieldRow(
                label = stringResource(R.string.label_holding_costs),
                value = deal.holdingCosts,
                formattedValue = DealExporter.formatCurrency(deal.holdingCosts),
                onValueChange = { v -> onUpdateDeal { it.copy(holdingCosts = v) } },
                testTag = "field_holding_costs",
            )
        }
        item(key = "field_refi_rate") {
            NumericFieldRow(
                label = stringResource(R.string.label_refi_rate),
                value = deal.refiInterestRatePct,
                formattedValue = DealExporter.formatPct(deal.refiInterestRatePct),
                onValueChange = { v -> onUpdateDeal { it.copy(refiInterestRatePct = v.coerceIn(1.0, 20.0)) } },
                testTag = "field_refi_rate",
            )
        }
        item(key = "field_refi_term") {
            NumericFieldRow(
                label = stringResource(R.string.label_refi_term),
                value = deal.refiTermYears.toDouble(),
                formattedValue = "${deal.refiTermYears}",
                onValueChange = { v -> onUpdateDeal { it.copy(refiTermYears = v.toInt().coerceIn(1, 40)) } },
                testTag = "field_refi_term",
            )
        }
        item(key = "field_refi_closing") {
            NumericFieldRow(
                label = stringResource(R.string.label_refi_closing),
                value = deal.refiClosingCosts,
                formattedValue = DealExporter.formatCurrency(deal.refiClosingCosts),
                onValueChange = { v -> onUpdateDeal { it.copy(refiClosingCosts = v) } },
                testTag = "field_refi_closing",
            )
        }

        item(key = "amortization_table") {
            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.section_amortization),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.amort_col_year),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.5f),
                        )
                        Text(
                            text = stringResource(R.string.amort_col_principal),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(R.string.amort_col_interest),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(R.string.amort_col_balance),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.1f),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    metrics.amortizationFiveYear.forEach { yr ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${yr.year}",
                                style = TabularMetricStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(0.5f),
                            )
                            Text(
                                text = DealExporter.formatCurrency(yr.annualPrincipal),
                                style = TabularMetricStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = DealExporter.formatCurrency(yr.annualInterest),
                                style = TabularMetricStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = DealExporter.formatCurrency(yr.endingBalance),
                                style = TabularMetricStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1.1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostRefiStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = TabularMetricStyle.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}
