package com.northfield.yieldhawk.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle
import java.util.Locale
import kotlin.math.round

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun UnderwritingSliderRow(
    label: String,
    value: Double,
    formattedValue: String,
    range: ClosedFloatingPointRange<Float>,
    stepAmount: Double,
    onValueChange: (Double) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                IconButton(
                    onClick = {
                        val next = (value - stepAmount).coerceIn(range.start.toDouble(), range.endInclusive.toDouble())
                        onValueChange(next)
                    },
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_dec"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_value),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { showEditDialog = true }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("${testTagPrefix}_value"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = formattedValue,
                        style = TabularMetricStyle.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        val next = (value + stepAmount).coerceIn(range.start.toDouble(), range.endInclusive.toDouble())
                        onValueChange(next)
                    },
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_inc"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_increase_value),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Slider(
                value = value.toFloat().coerceIn(range.start, range.endInclusive),
                onValueChange = { raw ->
                    val snapped = round(raw.toDouble() / stepAmount) * stepAmount
                    onValueChange(snapped.coerceIn(range.start.toDouble(), range.endInclusive.toDouble()))
                },
                valueRange = range,
                modifier = Modifier.testTag("${testTagPrefix}_slider"),
            )
        }
    }

    if (showEditDialog) {
        NumericEditDialog(
            label = label,
            initialValue = value,
            onDismiss = { showEditDialog = false },
            onConfirm = { newVal ->
                showEditDialog = false
                onValueChange(newVal.coerceAtLeast(0.0))
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NumericFieldRow(
    label: String,
    value: Double,
    formattedValue: String,
    onValueChange: (Double) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { showEditDialog = true }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = formattedValue,
            style = TabularMetricStyle.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.primary,
        )
    }

    if (showEditDialog) {
        NumericEditDialog(
            label = label,
            initialValue = value,
            onDismiss = { showEditDialog = false },
            onConfirm = { newVal ->
                showEditDialog = false
                onValueChange(newVal.coerceAtLeast(0.0))
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NumericEditDialog(
    label: String,
    initialValue: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var text by rememberSaveable(initialValue) {
        val formatted =
            if (initialValue % 1.0 == 0.0) {
                initialValue.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", initialValue)
            }
        mutableStateOf(formatted)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_edit_value_title, label),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_numeric_dialog"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = text.replace(",", "").toDoubleOrNull() ?: initialValue
                    onConfirm(parsed)
                },
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_numeric_dialog"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
