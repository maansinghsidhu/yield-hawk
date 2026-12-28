package com.northfield.yieldhawk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.DscrHealth
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun PipelineScreen(
    deals: List<DealWithDetails>,
    activeDealId: String,
    isPro: Boolean,
    onSelectDeal: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteDeal: (String) -> Unit,
    onNewDeal: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenCompare: () -> Unit,
    onShareSnapshot: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteDeal by remember { mutableStateOf<PropertyDeal?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "pipeline_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pipeline_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text =
                                    if (isPro) {
                                        stringResource(R.string.pipeline_count_pro, deals.size)
                                    } else {
                                        stringResource(R.string.pipeline_count_free, deals.size)
                                    },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = onNewDeal,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_new_deal"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.btn_new_deal),
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenAi,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_pipeline_ai"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(R.string.btn_ai_import), modifier = Modifier.padding(start = 4.dp))
                        }
                        OutlinedButton(
                            onClick = onOpenCompare,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_pipeline_compare"),
                        ) {
                            Icon(
                                Icons.Rounded.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(stringResource(R.string.btn_compare_4), modifier = Modifier.padding(start = 4.dp))
                        }
                        OutlinedButton(
                            onClick = onShareSnapshot,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_share_snapshot"),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(R.string.btn_share_snapshot), modifier = Modifier.padding(start = 4.dp))
                        }
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_csv"),
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(R.string.btn_export_csv), modifier = Modifier.padding(start = 4.dp))
                        }
                        OutlinedButton(
                            onClick = onExportPdf,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_pdf"),
                        ) {
                            Icon(
                                Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(stringResource(R.string.btn_export_pdf), modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }

        items(deals, key = { it.deal.id }) { item ->
            val isActive = item.deal.id == activeDealId
            val borderColor =
                if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            val dscrColor =
                when (item.metrics.dscrHealth) {
                    DscrHealth.SAFE -> MaterialTheme.colorScheme.primary
                    DscrHealth.WATCH -> MaterialTheme.colorScheme.secondary
                    DscrHealth.DANGER -> MaterialTheme.colorScheme.error
                }

            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDeal(item.deal.id) }
                        .testTag("pipeline_deal_${item.deal.id}"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.deal.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.deal.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onTogglePin(item.deal.id) },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = stringResource(R.string.btn_pin_deal),
                                tint =
                                    if (item.deal.isPinned) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                            )
                        }
                        if (deals.size > 1) {
                            IconButton(
                                onClick = { pendingDeleteDeal = item.deal },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.btn_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = DealExporter.formatCurrency(item.deal.purchasePrice),
                            style = TabularMetricStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Cap ${DealExporter.formatPct(item.metrics.capRatePct)}",
                            style = TabularMetricStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "CoC ${DealExporter.formatPct(item.metrics.cashOnCashPct)}",
                            style = TabularMetricStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = DealExporter.formatRatio(item.metrics.dscr),
                            style = TabularMetricStyle.copy(fontSize = 12.sp),
                            color = dscrColor,
                        )
                    }
                }
            }
        }
    }

    pendingDeleteDeal?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDeal = null },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_deal_title, target.title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_deal_body),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteDeal = null
                        onDeleteDeal(target.id)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteDeal = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}
