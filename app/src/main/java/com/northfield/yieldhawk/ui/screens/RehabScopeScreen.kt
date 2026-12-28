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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.RehabCategory
import com.northfield.yieldhawk.domain.model.RehabLineItem
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

private data class RehabPreset(
    val category: RehabCategory,
    val title: String,
    val cost: Double,
    val tag: String,
)

private val quickRehabPresets =
    listOf(
        RehabPreset(RehabCategory.ROOF, "Architectural Roof", 9500.0, "chip_preset_roof"),
        RehabPreset(RehabCategory.HVAC, "HVAC Split System", 6200.0, "chip_preset_hvac"),
        RehabPreset(RehabCategory.KITCHEN, "Kitchen Cabinets & Tops", 11000.0, "chip_preset_kitchen"),
        RehabPreset(RehabCategory.BATH, "Full Bath Tile & Vanity", 5800.0, "chip_preset_bath"),
        RehabPreset(RehabCategory.CONTINGENCY, "10% Contingency", 3500.0, "chip_preset_contingency"),
    )

@Composable
fun RehabScopeScreen(
    rehabTotal: Double,
    items: List<RehabLineItem>,
    onAddItem: (RehabCategory, String, Double, Int, String) -> Unit,
    onToggleDone: (RehabLineItem) -> Unit,
    onDeleteItem: (RehabLineItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by rememberSaveable { mutableStateOf<RehabCategory?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val filteredItems =
        remember(items, selectedFilter) {
            if (selectedFilter == null) items else items.filter { it.category == selectedFilter }
        }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("rehab_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "rehab_header") {
            RehabSummaryCard(
                rehabTotal = rehabTotal,
                itemCount = items.size,
                onOpenAdd = { showAddDialog = true },
            )
        }
        item(key = "presets_label") {
            Text(
                text = stringResource(R.string.rehab_quick_presets),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item(key = "quick_presets_row") {
            RehabPresetsRow(onAddItem = onAddItem)
        }
        item(key = "category_filter_row") {
            RehabFilterChipsRow(selectedFilter = selectedFilter, onSelect = { selectedFilter = it })
        }
        if (filteredItems.isEmpty()) {
            item(key = "empty_rehab") { RehabEmptyStateCard() }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                RehabLineItemCard(item = item, onToggleDone = onToggleDone, onDeleteItem = onDeleteItem)
            }
        }
    }

    if (showAddDialog) {
        AddRehabItemDialog(
            onDismiss = { showAddDialog = false },
            onSave = { category, title, cost, qty, notes ->
                showAddDialog = false
                onAddItem(category, title, cost, qty, notes)
            },
        )
    }
}

@Composable
private fun RehabSummaryCard(
    rehabTotal: Double,
    itemCount: Int,
    onOpenAdd: () -> Unit,
) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("card_rehab_total"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.rehab_total_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = DealExporter.formatCurrency(rehabTotal),
                    style = TabularMetricStyle.copy(fontSize = 22.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_rehab_total"),
                )
                Text(
                    text = stringResource(R.string.rehab_item_count, itemCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onOpenAdd,
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_rehab_item"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.btn_add_rehab_item),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun RehabPresetsRow(
    onAddItem: (RehabCategory, String, Double, Int, String) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        quickRehabPresets.forEach { preset ->
            OutlinedButton(
                onClick = { onAddItem(preset.category, preset.title, preset.cost, 1, "") },
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag(preset.tag),
            ) {
                Text("${preset.title} (${DealExporter.formatCurrency(preset.cost)})")
            }
        }
    }
}

@Composable
private fun RehabFilterChipsRow(
    selectedFilter: RehabCategory?,
    onSelect: (RehabCategory?) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilterChip(
            selected = selectedFilter == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.rehab_filter_all)) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        RehabCategory.entries.forEach { cat ->
            FilterChip(
                selected = selectedFilter == cat,
                onClick = { onSelect(if (selectedFilter == cat) null else cat) },
                label = { Text(cat.name) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

@Composable
private fun RehabEmptyStateCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.rehab_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.rehab_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RehabLineItemCard(
    item: RehabLineItem,
    onToggleDone: (RehabLineItem) -> Unit,
    onDeleteItem: (RehabLineItem) -> Unit,
) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("rehab_item_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggleDone(item) },
                modifier = Modifier.size(48.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Text(
                    text = item.title,
                    style =
                        MaterialTheme.typography.titleSmall.copy(
                            textDecoration =
                                if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
            Text(
                text = DealExporter.formatCurrency(item.lineTotal),
                style = TabularMetricStyle.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(
                onClick = { onDeleteItem(item) },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddRehabItemDialog(
    onDismiss: () -> Unit,
    onSave: (RehabCategory, String, Double, Int, String) -> Unit,
) {
    var category by rememberSaveable { mutableStateOf(RehabCategory.KITCHEN) }
    var title by rememberSaveable { mutableStateOf("") }
    var costText by rememberSaveable { mutableStateOf("4500") }
    var qtyText by rememberSaveable { mutableStateOf("1") }
    var notes by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_add_rehab_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RehabCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.name) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.hint_rehab_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_rehab_title"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text(stringResource(R.string.hint_rehab_cost)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(2f).testTag("input_rehab_cost"),
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text(stringResource(R.string.hint_rehab_qty)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_rehab_qty"),
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.hint_rehab_notes)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_rehab_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costText.replace(",", "").toDoubleOrNull() ?: 0.0
                    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    onSave(category, title, cost, qty, notes)
                },
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_save_rehab_item"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
