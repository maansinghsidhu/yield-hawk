package com.northfield.yieldhawk.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.DscrHealth
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.ui.WorkbenchDeck
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

@Composable
fun TopKpiStrip(
    activeDeal: PropertyDeal,
    metrics: DealMetrics,
    deals: List<DealWithDetails>,
    activeDeck: WorkbenchDeck,
    isPro: Boolean,
    onSelectDeal: (String) -> Unit,
    onSelectDeck: (WorkbenchDeck) -> Unit,
    onOpenAi: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var switcherExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { switcherExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("btn_deal_switcher"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeDeal.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = activeDeal.strategy.name.replace('_', ' '),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = stringResource(R.string.cd_switch_deal),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = switcherExpanded,
                        onDismissRequest = { switcherExpanded = false },
                    ) {
                        deals.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${item.deal.title} (${DealExporter.formatRatio(item.metrics.dscr)})",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                onClick = {
                                    switcherExpanded = false
                                    onSelectDeal(item.deal.id)
                                },
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenAi,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("btn_open_ai"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_ai_import),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                IconButton(
                    onClick = onOpenCompare,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("btn_open_compare"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CompareArrows,
                        contentDescription = stringResource(R.string.cd_compare_deals),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color =
                        if (isPro) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSettings)
                            .testTag("btn_open_settings"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings_pro),
                            tint =
                                if (isPro) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text =
                                stringResource(
                                    if (isPro) R.string.pro_badge else R.string.free_badge,
                                ),
                            style = MaterialTheme.typography.labelMedium,
                            color =
                                if (isPro) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                        )
                    }
                }
            }

            // Tabular 4-Metric Terminal KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                KpiMetricTile(
                    label = stringResource(R.string.kpi_noi),
                    value = DealExporter.formatCurrency(metrics.netOperatingIncome),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("kpi_noi"),
                )
                KpiMetricTile(
                    label = stringResource(R.string.kpi_cap_rate),
                    value = DealExporter.formatPct(metrics.capRatePct),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("kpi_cap_rate"),
                )
                KpiMetricTile(
                    label = stringResource(R.string.kpi_coc),
                    value = DealExporter.formatPct(metrics.cashOnCashPct),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("kpi_coc"),
                )
                DscrKpiTile(
                    dscr = metrics.dscr,
                    health = metrics.dscrHealth,
                    modifier =
                        Modifier
                            .weight(1.1f)
                            .testTag("kpi_dscr"),
                )
            }

            // Workbench Deck Rail
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DeckTabChip(
                    label = stringResource(R.string.deck_matrix),
                    selected = activeDeck == WorkbenchDeck.MATRIX,
                    onClick = { onSelectDeck(WorkbenchDeck.MATRIX) },
                    testTag = "deck_matrix",
                )
                DeckTabChip(
                    label = stringResource(R.string.deck_brrrr),
                    selected = activeDeck == WorkbenchDeck.BRRRR_DEBT,
                    onClick = { onSelectDeck(WorkbenchDeck.BRRRR_DEBT) },
                    testTag = "deck_brrrr",
                )
                DeckTabChip(
                    label = stringResource(R.string.deck_rehab),
                    selected = activeDeck == WorkbenchDeck.REHAB_SCOPE,
                    onClick = { onSelectDeck(WorkbenchDeck.REHAB_SCOPE) },
                    testTag = "deck_rehab",
                )
                DeckTabChip(
                    label = stringResource(R.string.deck_pipeline),
                    selected = activeDeck == WorkbenchDeck.PIPELINE,
                    onClick = { onSelectDeck(WorkbenchDeck.PIPELINE) },
                    testTag = "deck_pipeline",
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun KpiMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularMetricStyle.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DscrKpiTile(
    dscr: Double,
    health: DscrHealth,
    modifier: Modifier = Modifier,
) {
    val bgColor =
        when (health) {
            DscrHealth.SAFE -> MaterialTheme.colorScheme.primaryContainer
            DscrHealth.WATCH -> MaterialTheme.colorScheme.secondaryContainer
            DscrHealth.DANGER -> MaterialTheme.colorScheme.errorContainer
        }
    val fgColor =
        when (health) {
            DscrHealth.SAFE -> MaterialTheme.colorScheme.onPrimaryContainer
            DscrHealth.WATCH -> MaterialTheme.colorScheme.onSecondaryContainer
            DscrHealth.DANGER -> MaterialTheme.colorScheme.onErrorContainer
        }
    val statusText =
        when (health) {
            DscrHealth.SAFE -> stringResource(R.string.dscr_safe)
            DscrHealth.WATCH -> stringResource(R.string.dscr_watch)
            DscrHealth.DANGER -> stringResource(R.string.dscr_risk)
        }
    val statusIcon =
        when (health) {
            DscrHealth.SAFE -> Icons.Rounded.CheckCircle
            DscrHealth.WATCH -> Icons.Rounded.Warning
            DscrHealth.DANGER -> Icons.Rounded.Error
        }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = statusText,
                tint = fgColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "${stringResource(R.string.kpi_dscr)} $statusText",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = DealExporter.formatRatio(dscr),
            style = TabularMetricStyle.copy(fontSize = 14.sp),
            color = fgColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun DeckTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bg =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val fg =
        if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    val borderColor =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }

    Box(
        modifier =
            Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(2.dp))
        }
    }
}
