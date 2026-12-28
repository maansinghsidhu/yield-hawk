package com.northfield.yieldhawk.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.domain.model.BillingPlan
import com.northfield.yieldhawk.domain.model.CloudSyncState
import com.northfield.yieldhawk.domain.model.DealStrategy
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.EntitlementState
import com.northfield.yieldhawk.ui.AiWorkbenchState
import com.northfield.yieldhawk.ui.theme.TabularMetricStyle

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NewDealDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, DealStrategy, Double, Double, Double) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var strategy by remember { mutableStateOf(DealStrategy.BRRRR) }
    var priceText by remember { mutableStateOf("210000") }
    var rentText by remember { mutableStateOf("2450") }
    var arvText by remember { mutableStateOf("295000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_deal_title),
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
                    DealStrategy.entries.forEach { st ->
                        FilterChip(
                            selected = strategy == st,
                            onClick = { strategy = st },
                            label = { Text(st.name.replace('_', ' ')) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.hint_deal_title)) },
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_new_deal_title"),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(R.string.hint_deal_address)) },
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_new_deal_address"),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(stringResource(R.string.hint_purchase_price)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_new_deal_price"),
                )
                OutlinedTextField(
                    value = rentText,
                    onValueChange = { rentText = it },
                    label = { Text(stringResource(R.string.hint_monthly_rent)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_new_deal_rent"),
                )
                OutlinedTextField(
                    value = arvText,
                    onValueChange = { arvText = it },
                    label = { Text(stringResource(R.string.hint_arv)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("input_new_deal_arv"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.replace(",", "").toDoubleOrNull() ?: 210_000.0
                    val rent = rentText.replace(",", "").toDoubleOrNull() ?: 2_450.0
                    val arv = arvText.replace(",", "").toDoubleOrNull() ?: (price * 1.3)
                    onCreate(title, address, strategy, price, rent, arv)
                },
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_new_deal"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiAnalyzerSheet(
    aiState: AiWorkbenchState,
    onUpdateInput: (String) -> Unit,
    onSelectImage: (Uri?) -> Unit,
    onRunAnalyze: () -> Unit,
    onApplyResult: () -> Unit,
    onDismiss: () -> Unit,
) {
    val photoPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
        ) { uri ->
            onSelectImage(uri)
        }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.ai_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = aiState.inputText,
                onValueChange = onUpdateInput,
                label = { Text(stringResource(R.string.hint_ai_input)) },
                minLines = 3,
                maxLines = 6,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("input_ai_listing_text"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_pick_bid_photo"),
                ) {
                    Text(
                        text =
                            if (aiState.selectedImageUri != null) {
                                stringResource(R.string.btn_clear_photo)
                            } else {
                                stringResource(R.string.btn_pick_bid_photo)
                            },
                    )
                }

                Button(
                    onClick = onRunAnalyze,
                    enabled = !aiState.isLoading,
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_run_ai_analysis"),
                ) {
                    if (aiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.btn_analyze_listing))
                    }
                }
            }

            if (aiState.errorMessage != null) {
                Text(
                    text = aiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            aiState.result?.let { result ->
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("card_ai_result"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = result.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text =
                                    stringResource(
                                        if (result.usedCloudAi) R.string.ai_cloud_badge else R.string.ai_offline_badge,
                                    ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }

                        Text(
                            text =
                                "Price ${DealExporter.formatCurrency(result.purchasePrice)} · " +
                                    "ARV ${DealExporter.formatCurrency(result.afterRepairValue)} · " +
                                    "Rent ${DealExporter.formatCurrency(result.monthlyGrossRent)}/mo",
                            style = TabularMetricStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )

                        if (result.riskFlags.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.ai_risk_flags_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            result.riskFlags.forEach { flag ->
                                Text(
                                    text = "• $flag",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Button(
                            onClick = onApplyResult,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_apply_ai_deal"),
                        ) {
                            Text(stringResource(R.string.btn_import_ai_deal))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.padding(bottom = 12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CompareDealsSheet(
    deals: List<DealWithDetails>,
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onDismiss: () -> Unit,
) {
    val topFour = deals.take(4)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.compare_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (!isPro) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.compare_pro_gate_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.compare_pro_gate_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenPro()
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.btn_unlock_pro))
                        }
                    }
                }
            } else {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    topFour.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = item.deal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                CompareLine("Price", DealExporter.formatCurrency(item.deal.purchasePrice))
                                CompareLine("ARV", DealExporter.formatCurrency(item.deal.afterRepairValue))
                                CompareLine("NOI", DealExporter.formatCurrency(item.metrics.netOperatingIncome))
                                CompareLine("Cap", DealExporter.formatPct(item.metrics.capRatePct))
                                CompareLine("CoC", DealExporter.formatPct(item.metrics.cashOnCashPct))
                                CompareLine("DSCR", DealExporter.formatRatio(item.metrics.dscr))
                                CompareLine("Cash Out", DealExporter.formatCurrency(item.metrics.refiCashOutNet))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.padding(bottom = 12.dp))
        }
    }
}

@Composable
private fun CompareLine(
    label: String,
    value: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = TabularMetricStyle.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProSettingsSheet(
    entitlement: EntitlementState,
    cloudSync: CloudSyncState,
    dynamicColorEnabled: Boolean,
    onPurchasePlan: (Activity, BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color =
                    if (entitlement.isPro) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text =
                            when {
                                entitlement.isDebugPreview -> stringResource(R.string.settings_pro_preview_active)
                                entitlement.isPro -> stringResource(R.string.settings_pro_active)
                                else -> stringResource(R.string.settings_free_active)
                            },
                        style = MaterialTheme.typography.titleMedium,
                        color =
                            if (entitlement.isPro) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        modifier = Modifier.testTag("txt_entitlement_status"),
                    )
                    Text(
                        text = stringResource(R.string.pro_feature_list),
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            if (entitlement.isPro) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                    entitlement.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            entitlement.offers.forEach { offer ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border =
                        BorderStroke(
                            if (offer.isBestValue) 2.dp else 1.dp,
                            if (offer.isBestValue) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (offer.isBestValue) {
                                    Text(
                                        text = stringResource(R.string.badge_best_value),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier =
                                            Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${offer.formattedPrice} ${offer.billingPeriodLabel}",
                                style = TabularMetricStyle.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Button(
                            onClick = {
                                if (activity != null) {
                                    onPurchasePlan(activity, offer.plan)
                                }
                            },
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_plan_${offer.plan.productId}"),
                        ) {
                            Text(stringResource(R.string.btn_subscribe_choose))
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.btn_restore_purchases))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_debug_pro_preview),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.desc_debug_pro_preview),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = entitlement.isDebugPreview,
                    onCheckedChange = onToggleDebugPro,
                    modifier = Modifier.testTag("switch_debug_pro"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = stringResource(R.string.section_cloud_sync),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text =
                    if (cloudSync.isSignedIn) {
                        stringResource(
                            R.string.desc_cloud_sync_signed_in,
                            cloudSync.userEmail ?: "Google Account",
                        )
                    } else {
                        stringResource(R.string.desc_cloud_sync_signed_out)
                    },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            cloudSync.statusMessage?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!cloudSync.isSignedIn) {
                    OutlinedButton(
                        onClick = onSignInGoogle,
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.btn_google_signin))
                    }
                } else {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSync.isSyncing,
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.btn_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_sign_out"),
                    ) {
                        Text(stringResource(R.string.btn_sign_out))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = stringResource(R.string.section_appearance_backup),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_dynamic_color),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.desc_dynamic_color),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJsonBackup,
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_json"),
                ) {
                    Text(stringResource(R.string.btn_export_json))
                }
                OutlinedButton(
                    onClick = onImportJsonBackup,
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_import_json"),
                ) {
                    Text(stringResource(R.string.btn_import_json))
                }
            }

            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_privacy_policy))
            }

            Spacer(modifier = Modifier.padding(bottom = 12.dp))
        }
    }
}
