package com.northfield.yieldhawk.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.DscrHealth
import com.northfield.yieldhawk.domain.model.HeatmapMetricMode
import com.northfield.yieldhawk.domain.model.SensitivityCell
import com.northfield.yieldhawk.domain.model.SensitivityMatrix
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SensitivityHeatmapCanvas(
    matrix: SensitivityMatrix,
    selectedCell: SensitivityCell?,
    metricMode: HeatmapMetricMode,
    onSelectMode: (HeatmapMetricMode) -> Unit,
    onSelectCell: (SensitivityCell) -> Unit,
    onApplyCell: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    val safeFill = MaterialTheme.colorScheme.primaryContainer
    val safeInk = MaterialTheme.colorScheme.onPrimaryContainer
    val watchFill = MaterialTheme.colorScheme.secondaryContainer
    val watchInk = MaterialTheme.colorScheme.onSecondaryContainer
    val dangerFill = MaterialTheme.colorScheme.errorContainer
    val dangerInk = MaterialTheme.colorScheme.onErrorContainer
    val selectedStrokeColor = MaterialTheme.colorScheme.onSurface
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant

    val cellTextStyle = TabularMetricStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    val axisTextStyle = TabularMetricStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Text(
                    text = stringResource(R.string.heatmap_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    HeatmapModePill(
                        label = stringResource(R.string.heatmap_mode_dscr),
                        selected = metricMode == HeatmapMetricMode.DSCR,
                        onClick = { onSelectMode(HeatmapMetricMode.DSCR) },
                        testTag = "btn_mode_dscr",
                    )
                    HeatmapModePill(
                        label = stringResource(R.string.heatmap_mode_coc),
                        selected = metricMode == HeatmapMetricMode.CASH_ON_CASH,
                        onClick = { onSelectMode(HeatmapMetricMode.CASH_ON_CASH) },
                        testTag = "btn_mode_coc",
                    )
                }
            }

            // Custom Compose Canvas 5x5 Sensitivity Grid
            val rowCount = matrix.rows.size
            val colCount = matrix.priceOffsetsPct.size
            val leftAxisWidthPx = 112f
            val topAxisHeightPx = 46f

            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(228.dp)
                        .testTag("heatmap_canvas")
                        .pointerInput(matrix) {
                            detectTapGestures { offset ->
                                pickCellAtOffset(
                                    offset = offset,
                                    canvasSize = size,
                                    leftMargin = leftAxisWidthPx,
                                    topMargin = topAxisHeightPx,
                                    rowCount = rowCount,
                                    colCount = colCount,
                                    matrix = matrix,
                                )?.let { cell ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectCell(cell)
                                }
                            }
                        }
                        .pointerInput(matrix) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                pickCellAtOffset(
                                    offset = change.position,
                                    canvasSize = size,
                                    leftMargin = leftAxisWidthPx,
                                    topMargin = topAxisHeightPx,
                                    rowCount = rowCount,
                                    colCount = colCount,
                                    matrix = matrix,
                                )?.let { cell ->
                                    if (cell != selectedCell) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectCell(cell)
                                    }
                                }
                            }
                        },
            ) {
                if (rowCount == 0 || colCount == 0) return@Canvas
                val gridWidth = (size.width - leftAxisWidthPx).coerceAtLeast(10f)
                val gridHeight = (size.height - topAxisHeightPx).coerceAtLeast(10f)
                val gap = 6f
                val cellWidth = (gridWidth - gap * (colCount - 1)) / colCount
                val cellHeight = (gridHeight - gap * (rowCount - 1)) / rowCount

                // Column Offer Offset Headers
                matrix.priceOffsetsPct.forEachIndexed { colIdx, priceOff ->
                    val label =
                        if (priceOff > 0) {
                            String.format(Locale.US, "+%.0f%%", priceOff)
                        } else {
                            String.format(Locale.US, "%.0f%%", priceOff)
                        }
                    val layout = textMeasurer.measure(label, axisTextStyle)
                    val cx = leftAxisWidthPx + colIdx * (cellWidth + gap) + (cellWidth - layout.size.width) / 2f
                    val cy = (topAxisHeightPx - layout.size.height) / 2f
                    drawText(layout, color = axisColor, topLeft = Offset(cx, cy))
                }

                // Rows + Cells
                matrix.rows.forEachIndexed { rowIdx, rowCells ->
                    val rateOff = matrix.rateOffsetsPct.getOrElse(rowIdx) { 0.0 }
                    val rowLabel =
                        if (rateOff > 0) {
                            String.format(Locale.US, "+%.2f%%", rateOff)
                        } else {
                            String.format(Locale.US, "%.2f%%", rateOff)
                        }
                    val rowLayout = textMeasurer.measure(rowLabel, axisTextStyle)
                    val ry = topAxisHeightPx + rowIdx * (cellHeight + gap) + (cellHeight - rowLayout.size.height) / 2f
                    drawText(rowLayout, color = axisColor, topLeft = Offset(4f, ry))

                    rowCells.forEachIndexed { colIdx, cell ->
                        val x = leftAxisWidthPx + colIdx * (cellWidth + gap)
                        val y = topAxisHeightPx + rowIdx * (cellHeight + gap)

                        val (fillColor, inkColor) =
                            resolveCellColors(
                                cell = cell,
                                mode = metricMode,
                                safeFill = safeFill,
                                safeInk = safeInk,
                                watchFill = watchFill,
                                watchInk = watchInk,
                                dangerFill = dangerFill,
                                dangerInk = dangerInk,
                            )

                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset(x, y),
                            size = Size(cellWidth, cellHeight),
                            cornerRadius = CornerRadius(12f, 12f),
                        )

                        val isSelected =
                            selectedCell != null &&
                                selectedCell.rateOffsetPct == cell.rateOffsetPct &&
                                selectedCell.priceOffsetPct == cell.priceOffsetPct

                        if (isSelected) {
                            drawRoundRect(
                                color = selectedStrokeColor,
                                topLeft = Offset(x, y),
                                size = Size(cellWidth, cellHeight),
                                cornerRadius = CornerRadius(12f, 12f),
                                style = Stroke(width = 4.5f),
                            )
                        }

                        val cellText =
                            if (metricMode == HeatmapMetricMode.DSCR) {
                                String.format(Locale.US, "%.2fx", cell.dscr)
                            } else {
                                String.format(Locale.US, "%.1f%%", cell.cashOnCashPct)
                            }
                        val measured = textMeasurer.measure(cellText, cellTextStyle)
                        val tx = x + (cellWidth - measured.size.width) / 2f
                        val ty = y + (cellHeight - measured.size.height) / 2f
                        drawText(measured, color = inkColor, topLeft = Offset(tx, ty))
                    }
                }
            }

            // Legend row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LegendSwatch(safeFill, stringResource(R.string.heatmap_legend_safe))
                LegendSwatch(watchFill, stringResource(R.string.heatmap_legend_watch))
                LegendSwatch(dangerFill, stringResource(R.string.heatmap_legend_danger))
            }

            // Selected Scenario Callout + 1-Tap Apply
            if (selectedCell != null) {
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("card_selected_scenario"),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text =
                                    stringResource(
                                        R.string.heatmap_selected_offer,
                                        DealExporter.formatCurrency(selectedCell.adjustedOfferPrice),
                                        DealExporter.formatPct(selectedCell.adjustedRatePct),
                                    ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text =
                                    stringResource(
                                        R.string.heatmap_selected_metrics,
                                        DealExporter.formatCurrency(selectedCell.monthlyCashFlow),
                                        DealExporter.formatPct(selectedCell.cashOnCashPct),
                                        DealExporter.formatRatio(selectedCell.dscr),
                                    ),
                                style = TabularMetricStyle.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                        Button(
                            onClick = onApplyCell,
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_apply_matrix_cell"),
                        ) {
                            Text(
                                text = stringResource(R.string.btn_apply_scenario),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun pickCellAtOffset(
    offset: Offset,
    canvasSize: androidx.compose.ui.unit.IntSize,
    leftMargin: Float,
    topMargin: Float,
    rowCount: Int,
    colCount: Int,
    matrix: SensitivityMatrix,
): SensitivityCell? {
    if (rowCount == 0 || colCount == 0) return null
    val x = offset.x - leftMargin
    val y = offset.y - topMargin
    if (x < 0f || y < 0f) return null
    val gridW = (canvasSize.width - leftMargin).coerceAtLeast(1f)
    val gridH = (canvasSize.height - topMargin).coerceAtLeast(1f)
    val col = ((x / gridW) * colCount).toInt().coerceIn(0, colCount - 1)
    val row = ((y / gridH) * rowCount).toInt().coerceIn(0, rowCount - 1)
    return matrix.rows.getOrNull(row)?.getOrNull(col)
}

private fun resolveCellColors(
    cell: SensitivityCell,
    mode: HeatmapMetricMode,
    safeFill: Color,
    safeInk: Color,
    watchFill: Color,
    watchInk: Color,
    dangerFill: Color,
    dangerInk: Color,
): Pair<Color, Color> =
    if (mode == HeatmapMetricMode.DSCR) {
        when (cell.dscrHealth) {
            DscrHealth.SAFE -> safeFill to safeInk
            DscrHealth.WATCH -> watchFill to watchInk
            DscrHealth.DANGER -> dangerFill to dangerInk
        }
    } else {
        when {
            cell.cashOnCashPct >= 10.0 -> safeFill to safeInk
            cell.cashOnCashPct >= 5.0 -> watchFill to watchInk
            else -> dangerFill to dangerInk
        }
    }

@Composable
private fun HeatmapModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier =
            Modifier
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color =
                if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
    }
}

@Composable
private fun LegendSwatch(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
                    .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(3.dp)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
