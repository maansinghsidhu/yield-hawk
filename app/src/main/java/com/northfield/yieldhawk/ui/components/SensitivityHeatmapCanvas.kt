package com.northfield.yieldhawk.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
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

private data class HeatmapPalette(
    val safeFill: Color,
    val safeInk: Color,
    val watchFill: Color,
    val watchInk: Color,
    val dangerFill: Color,
    val dangerInk: Color,
    val selectedStroke: Color,
    val axisInk: Color,
    val cellStyle: TextStyle,
    val axisStyle: TextStyle,
)

private const val LEFT_AXIS_WIDTH_PX = 112f
private const val TOP_AXIS_HEIGHT_PX = 46f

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
    val palette =
        HeatmapPalette(
            safeFill = MaterialTheme.colorScheme.primaryContainer,
            safeInk = MaterialTheme.colorScheme.onPrimaryContainer,
            watchFill = MaterialTheme.colorScheme.secondaryContainer,
            watchInk = MaterialTheme.colorScheme.onSecondaryContainer,
            dangerFill = MaterialTheme.colorScheme.errorContainer,
            dangerInk = MaterialTheme.colorScheme.onErrorContainer,
            selectedStroke = MaterialTheme.colorScheme.onSurface,
            axisInk = MaterialTheme.colorScheme.onSurfaceVariant,
            cellStyle = TabularMetricStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
            axisStyle = TabularMetricStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
        )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HeatmapHeaderRow(metricMode = metricMode, onSelectMode = onSelectMode)
            HeatmapGridCanvas(
                matrix = matrix,
                selectedCell = selectedCell,
                metricMode = metricMode,
                palette = palette,
                onSelectCell = onSelectCell,
            )
            HeatmapLegendRow(palette = palette)
            selectedCell?.let { cell ->
                SelectedScenarioCard(selectedCell = cell, onApplyCell = onApplyCell)
            }
        }
    }
}

@Composable
private fun HeatmapHeaderRow(
    metricMode: HeatmapMetricMode,
    onSelectMode: (HeatmapMetricMode) -> Unit,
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
}

@Composable
private fun HeatmapGridCanvas(
    matrix: SensitivityMatrix,
    selectedCell: SensitivityCell?,
    metricMode: HeatmapMetricMode,
    palette: HeatmapPalette,
    onSelectCell: (SensitivityCell) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val fontScale = LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
    val sampleRowWidth = textMeasurer.measure("-1.50%", palette.axisStyle).size.width.toFloat()
    val sampleHeaderHeight = textMeasurer.measure("+10%", palette.axisStyle).size.height.toFloat()
    val leftAxisWidthPx = (sampleRowWidth + 16f).coerceAtLeast(108f)
    val topAxisHeightPx = (sampleHeaderHeight + 16f).coerceAtLeast(44f)
    val canvasHeight = (228f * fontScale).dp

    Canvas(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .testTag("heatmap_canvas")
                .pointerInput(matrix, leftAxisWidthPx, topAxisHeightPx) {
                    detectTapGestures { offset ->
                        pickCellAtOffset(offset, size, matrix, leftAxisWidthPx, topAxisHeightPx)?.let { cell ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCell(cell)
                        }
                    }
                }
                .pointerInput(matrix, leftAxisWidthPx, topAxisHeightPx) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        pickCellAtOffset(change.position, size, matrix, leftAxisWidthPx, topAxisHeightPx)?.let { cell ->
                            if (cell != selectedCell) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCell(cell)
                            }
                        }
                    }
                },
    ) {
        drawMatrixGrid(
            matrix = matrix,
            selectedCell = selectedCell,
            metricMode = metricMode,
            drawStyle = MatrixDrawStyle(palette, textMeasurer, Offset(leftAxisWidthPx, topAxisHeightPx)),
        )
    }
}

private data class MatrixDrawStyle(
    val palette: HeatmapPalette,
    val textMeasurer: TextMeasurer,
    val axisInsets: Offset = Offset(LEFT_AXIS_WIDTH_PX, TOP_AXIS_HEIGHT_PX),
)

private fun DrawScope.drawMatrixGrid(
    matrix: SensitivityMatrix,
    selectedCell: SensitivityCell?,
    metricMode: HeatmapMetricMode,
    drawStyle: MatrixDrawStyle,
) {
    val rowCount = matrix.rows.size
    val colCount = matrix.priceOffsetsPct.size
    if (rowCount == 0 || colCount == 0) return

    val palette = drawStyle.palette
    val textMeasurer = drawStyle.textMeasurer
    val leftAxisWidthPx = drawStyle.axisInsets.x
    val topAxisHeightPx = drawStyle.axisInsets.y
    val gridWidth = (size.width - leftAxisWidthPx).coerceAtLeast(10f)
    val gridHeight = (size.height - topAxisHeightPx).coerceAtLeast(10f)
    val gap = 6f
    val cellWidth = (gridWidth - gap * (colCount - 1)) / colCount
    val cellHeight = (gridHeight - gap * (rowCount - 1)) / rowCount

    matrix.priceOffsetsPct.forEachIndexed { colIdx, priceOff ->
        val label =
            if (priceOff > 0) {
                String.format(Locale.US, "+%.0f%%", priceOff)
            } else {
                String.format(Locale.US, "%.0f%%", priceOff)
            }
        val layout = textMeasurer.measure(label, palette.axisStyle)
        val cx = leftAxisWidthPx + colIdx * (cellWidth + gap) + (cellWidth - layout.size.width) / 2f
        val cy = ((topAxisHeightPx - layout.size.height) / 2f).coerceAtLeast(0f)
        drawText(layout, color = palette.axisInk, topLeft = Offset(cx, cy))
    }

    matrix.rows.forEachIndexed { rowIdx, rowCells ->
        val rateOff = matrix.rateOffsetsPct.getOrElse(rowIdx) { 0.0 }
        val rowLabel =
            if (rateOff > 0) {
                String.format(Locale.US, "+%.2f%%", rateOff)
            } else {
                String.format(Locale.US, "%.2f%%", rateOff)
            }
        val rowLayout = textMeasurer.measure(rowLabel, palette.axisStyle)
        val ry = topAxisHeightPx + rowIdx * (cellHeight + gap) + (cellHeight - rowLayout.size.height) / 2f
        drawText(rowLayout, color = palette.axisInk, topLeft = Offset(4f, ry))

        rowCells.forEachIndexed { colIdx, cell ->
            val x = leftAxisWidthPx + colIdx * (cellWidth + gap)
            val y = topAxisHeightPx + rowIdx * (cellHeight + gap)
            val (fillColor, inkColor) = resolveCellColors(cell, metricMode, palette)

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
                    color = palette.selectedStroke,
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
            val measured = textMeasurer.measure(cellText, palette.cellStyle)
            val tx = x + (cellWidth - measured.size.width) / 2f
            val ty = y + (cellHeight - measured.size.height) / 2f
            drawText(measured, color = inkColor, topLeft = Offset(tx, ty))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeatmapLegendRow(palette: HeatmapPalette) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendSwatch(palette.safeFill, stringResource(R.string.heatmap_legend_safe))
        LegendSwatch(palette.watchFill, stringResource(R.string.heatmap_legend_watch))
        LegendSwatch(palette.dangerFill, stringResource(R.string.heatmap_legend_danger))
    }
}

@Composable
private fun SelectedScenarioCard(
    selectedCell: SensitivityCell,
    onApplyCell: () -> Unit,
) {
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

private fun pickCellAtOffset(
    offset: Offset,
    canvasSize: IntSize,
    matrix: SensitivityMatrix,
    leftMarginPx: Float = LEFT_AXIS_WIDTH_PX,
    topMarginPx: Float = TOP_AXIS_HEIGHT_PX,
): SensitivityCell? {
    val rowCount = matrix.rows.size
    val colCount = matrix.priceOffsetsPct.size
    if (rowCount == 0 || colCount == 0) return null
    val x = offset.x - leftMarginPx
    val y = offset.y - topMarginPx
    if (x < 0f || y < 0f) return null
    val gridW = (canvasSize.width - leftMarginPx).coerceAtLeast(1f)
    val gridH = (canvasSize.height - topMarginPx).coerceAtLeast(1f)
    val col = ((x / gridW) * colCount).toInt().coerceIn(0, colCount - 1)
    val row = ((y / gridH) * rowCount).toInt().coerceIn(0, rowCount - 1)
    return matrix.rows.getOrNull(row)?.getOrNull(col)
}

private fun resolveCellColors(
    cell: SensitivityCell,
    mode: HeatmapMetricMode,
    palette: HeatmapPalette,
): Pair<Color, Color> =
    if (mode == HeatmapMetricMode.DSCR) {
        when (cell.dscrHealth) {
            DscrHealth.SAFE -> palette.safeFill to palette.safeInk
            DscrHealth.WATCH -> palette.watchFill to palette.watchInk
            DscrHealth.DANGER -> palette.dangerFill to palette.dangerInk
        }
    } else {
        when {
            cell.cashOnCashPct >= 10.0 -> palette.safeFill to palette.safeInk
            cell.cashOnCashPct >= 5.0 -> palette.watchFill to palette.watchInk
            else -> palette.dangerFill to palette.dangerInk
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
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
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
