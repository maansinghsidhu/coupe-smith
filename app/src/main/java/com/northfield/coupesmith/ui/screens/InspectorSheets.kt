package com.northfield.coupesmith.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.coupesmith.R
import com.northfield.coupesmith.data.billing.BillingNotice
import com.northfield.coupesmith.data.billing.ProPlan
import com.northfield.coupesmith.domain.model.BalanceZone
import com.northfield.coupesmith.ui.state.CoupesmithUiState
import com.northfield.coupesmith.ui.state.InspectorSheetMode
import com.northfield.coupesmith.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoupesmithInspectorSheet(
    state: CoupesmithUiState,
    onDismiss: () -> Unit,
    onSelectSpec: (String) -> Unit,
    onCreateCustomSpec: (String, Boolean) -> Unit,
    onUpdateImportText: (String) -> Unit,
    onCommitImport: () -> Unit,
    onExportTextCard: () -> Unit,
    onAnalyzeShelf: (Bitmap?, String) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
    onPurchasePlan: (Activity, ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetPreferOz: (Boolean) -> Unit,
    onExportPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    if (state.sheetMode == InspectorSheetMode.NONE) return

    val context = LocalContext.current
    val activity = context as? Activity

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state.sheetMode) {
                InspectorSheetMode.SPEC_BOOK -> SpecBookSheetContent(
                    state = state,
                    onSelectSpec = onSelectSpec,
                    onCreateCustomSpec = onCreateCustomSpec,
                )

                InspectorSheetMode.THERMO_MATRIX -> ThermoMatrixSheetContent(state = state)

                InspectorSheetMode.SHARE_IMPORT -> ShareImportSheetContent(
                    state = state,
                    onUpdateImportText = onUpdateImportText,
                    onCommitImport = onCommitImport,
                    onExportTextCard = onExportTextCard,
                )

                InspectorSheetMode.PRO_AI_HUB -> ProAiHubSheetContent(
                    state = state,
                    activity = activity,
                    onAnalyzeShelf = onAnalyzeShelf,
                    onSignInGoogle = onSignInGoogle,
                    onSignOutCloud = onSignOutCloud,
                    onSyncNow = onSyncNow,
                    onExportPdf = onExportPdf,
                    onOpenPaywall = onOpenPaywall,
                )

                InspectorSheetMode.PAYWALL -> PaywallSheetContent(
                    state = state,
                    activity = activity,
                    onPurchasePlan = onPurchasePlan,
                    onRestorePurchases = onRestorePurchases,
                    onSetProPreview = onSetProPreview,
                )

                InspectorSheetMode.SETTINGS -> SettingsSheetContent(
                    state = state,
                    onSetDynamicColor = onSetDynamicColor,
                    onSetPreferOz = onSetPreferOz,
                    onSetProPreview = onSetProPreview,
                    onRestorePurchases = onRestorePurchases,
                )

                InspectorSheetMode.NONE -> Unit
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_sheet"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpecBookSheetContent(
    state: CoupesmithUiState,
    onSelectSpec: (String) -> Unit,
    onCreateCustomSpec: (String, Boolean) -> Unit,
) {
    var filterZp by rememberSaveable { mutableStateOf(false) }
    var customName by rememberSaveable { mutableStateOf("") }

    Text(
        text = stringResource(R.string.sheet_spec_book_title),
        style = MaterialTheme.typography.headlineSmall,
    )

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !filterZp,
            onClick = { filterZp = false },
            label = { Text(stringResource(R.string.filter_all_specs)) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        FilterChip(
            selected = filterZp,
            onClick = { filterZp = true },
            label = { Text(stringResource(R.string.filter_zero_proof_only)) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = customName,
            onValueChange = { customName = it },
            label = { Text(stringResource(R.string.field_custom_spec_name)) },
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_custom_spec_name"),
        )
        Button(
            onClick = {
                onCreateCustomSpec(customName, filterZp)
                customName = ""
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_create_custom_spec"),
        ) {
            Text(stringResource(R.string.action_new))
        }
    }

    val visibleSpecs = state.specs.filter { !filterZp || it.isZeroProof }
    visibleSpecs.forEach { spec ->
        val isActive = spec.id == state.activeSpec?.id
        Surface(
            onClick = { onSelectSpec(spec.id) },
            shape = RoundedCornerShape(12.dp),
            color = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .testTag("spec_item_${spec.id}"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${spec.styleTag} · ${spec.glassware}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (spec.isZeroProof) {
                    Text(
                        text = stringResource(R.string.badge_zero_proof_short),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThermoMatrixSheetContent(state: CoupesmithUiState) {
    val thermo = state.activeThermo
    val spec = state.activeSpec

    Text(
        text = stringResource(R.string.sheet_thermo_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    if (spec != null) {
        Text(
            text = spec.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    val rows = listOf(
        stringResource(R.string.thermo_pre_vol) to String.format(Locale.US, "%.1f mL", thermo.preDilutionVolumeMl),
        stringResource(R.string.thermo_pre_abv) to String.format(Locale.US, "%.1f%%", thermo.preDilutionAbvPercent),
        stringResource(R.string.thermo_dilution_water) to String.format(Locale.US, "%.1f mL", thermo.dilutionWaterMl),
        stringResource(R.string.thermo_post_abv) to String.format(Locale.US, "%.1f%%", thermo.postDilutionAbvPercent),
        stringResource(R.string.thermo_brix_acid) to String.format(Locale.US, "%.1f : 1", thermo.brixToAcidRatio),
        stringResource(R.string.thermo_serve_temp) to String.format(Locale.US, "%.1f °C", thermo.targetServeTempC),
        stringResource(R.string.thermo_pour_cost) to String.format(Locale.US, "$%.2f", thermo.estimatedPourCostUsd),
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { (label, valText) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        valText,
                        style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
                    )
                }
            }
        }
    }

    val hintRes = when (thermo.balanceZone) {
        BalanceZone.TART_SHARP -> R.string.rebalance_tart
        BalanceZone.SWEET_RICH -> R.string.rebalance_sweet
        BalanceZone.BOOZY_SPIRIT_FORWARD -> R.string.rebalance_boozy
        BalanceZone.ZERO_PROOF_CRISP -> R.string.rebalance_zero_proof
        BalanceZone.BALANCED_CRISP -> R.string.rebalance_balanced
        BalanceZone.EMPTY -> R.string.rebalance_empty
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(hintRes),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
        )
    }

    if (spec != null && spec.notes.isNotBlank()) {
        Text(
            text = spec.notes,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ShareImportSheetContent(
    state: CoupesmithUiState,
    onUpdateImportText: (String) -> Unit,
    onCommitImport: () -> Unit,
    onExportTextCard: () -> Unit,
) {
    Text(
        text = stringResource(R.string.sheet_share_import_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        text = stringResource(R.string.sheet_share_import_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedTextField(
        value = state.pendingImportText,
        onValueChange = onUpdateImportText,
        label = { Text(stringResource(R.string.field_paste_spec)) },
        minLines = 4,
        maxLines = 8,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_import_spec_text"),
    )
    if (state.importFeedback != null) {
        Text(
            text = state.importFeedback,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = {
                onUpdateImportText("Lab Paper Plane\n30 ml Bourbon\n22 ml Aperol\n22 ml Lemon Juice\nShake")
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_fill_sample_import"),
        ) {
            Text(stringResource(R.string.action_sample_spec))
        }
        Button(
            onClick = onCommitImport,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_commit_import"),
        ) {
            Text(stringResource(R.string.action_import_spec))
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    OutlinedButton(
        onClick = onExportTextCard,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_sheet_share_active"),
    ) {
        Text(stringResource(R.string.action_share_active_spec))
    }
}

@Composable
private fun ProAiHubSheetContent(
    state: CoupesmithUiState,
    activity: Activity?,
    onAnalyzeShelf: (Bitmap?, String) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val context = LocalContext.current
    var shelfHint by rememberSaveable { mutableStateOf("Rye, Amaro Nonino, Lemon, Zero-Proof Aperitif") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            val bmp = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
            onAnalyzeShelf(bmp, shelfHint)
        }
    }

    Text(
        text = stringResource(R.string.sheet_pro_hub_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        text = if (state.isProActive) {
            stringResource(R.string.pro_status_unlocked)
        } else {
            stringResource(R.string.pro_status_locked)
        },
        style = MaterialTheme.typography.labelLarge,
        color = if (state.isProActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("txt_pro_hub_status"),
    )

    OutlinedTextField(
        value = shelfHint,
        onValueChange = { shelfHint = it },
        label = { Text(stringResource(R.string.field_shelf_hint)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_shelf_hint"),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = {
                if (!state.isProActive) {
                    onOpenPaywall()
                } else {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                }
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_pick_shelf_photo"),
        ) {
            Text(stringResource(R.string.action_pick_photo))
        }
        Button(
            onClick = {
                if (!state.isProActive) {
                    onOpenPaywall()
                } else {
                    onAnalyzeShelf(null, shelfHint)
                }
            },
            enabled = !state.isScanningShelf,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_run_ai_shelf_scan"),
        ) {
            if (state.isScanningShelf) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.action_analyze_shelf))
            }
        }
    }

    state.lastShelfScan?.let { scan ->
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_ai_scan_result"),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(scan.summaryNote, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = scan.bottles.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (scan.suggestedSpecs.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.ai_specs_added,
                            scan.suggestedSpecs.joinToString(", ") { it.name },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    Text(
        text = stringResource(R.string.section_cloud_sync_title),
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        text = state.cloudAccount.statusText.ifBlank {
            stringResource(
                R.string.cloud_sync_meta,
                state.cloudAccount.tenantId,
                state.cloudAccount.databaseId,
            )
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!state.cloudAccount.isSignedIn) {
            OutlinedButton(
                onClick = { if (activity != null) onSignInGoogle(activity) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_google_signin"),
            ) {
                Text(stringResource(R.string.action_google_signin))
            }
        } else {
            OutlinedButton(
                onClick = onSignOutCloud,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
        Button(
            onClick = onSyncNow,
            enabled = !state.cloudAccount.isSyncing,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_cloud_sync_now"),
        ) {
            Text(stringResource(R.string.action_sync_now))
        }
    }

    OutlinedButton(
        onClick = onExportPdf,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_hub_export_pdf"),
    ) {
        Text(stringResource(R.string.action_export_pdf))
    }
}

@Composable
private fun PaywallSheetContent(
    state: CoupesmithUiState,
    activity: Activity?,
    onPurchasePlan: (Activity, ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetProPreview: (Boolean) -> Unit,
) {
    Text(
        text = stringResource(R.string.paywall_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        text = stringResource(R.string.paywall_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    ProPlan.entries.forEach { plan ->
        val titleRes = when (plan) {
            ProPlan.MONTHLY -> R.string.plan_monthly
            ProPlan.YEARLY -> R.string.plan_yearly
            ProPlan.LIFETIME -> R.string.plan_lifetime
        }
        val price = state.billing.priceByProductId[plan.productId] ?: plan.fallbackPriceLabel
        val isHighlighted = plan == ProPlan.YEARLY
        Surface(
            onClick = { if (activity != null) onPurchasePlan(activity, plan) },
            shape = RoundedCornerShape(12.dp),
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .border(
                    width = if (isHighlighted) 2.dp else 1.dp,
                    color = if (isHighlighted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = RoundedCornerShape(12.dp),
                )
                .testTag("btn_plan_${plan.productId}"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
                    if (isHighlighted) {
                        Text(
                            stringResource(R.string.plan_best_value),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(price, style = TabularMetricStyle)
            }
        }
    }

    if (state.billing.notice != BillingNotice.NONE) {
        val noticeRes = when (state.billing.notice) {
            BillingNotice.PURCHASE_PENDING -> R.string.billing_pending
            BillingNotice.PURCHASE_VERIFIED -> R.string.billing_verified
            BillingNotice.RESTORED_PRO -> R.string.billing_restored
            BillingNotice.NOTHING_TO_RESTORE -> R.string.billing_nothing_to_restore
            BillingNotice.STORE_UNAVAILABLE -> R.string.billing_unavailable
            BillingNotice.USER_CANCELED -> R.string.billing_canceled
            BillingNotice.NONE -> R.string.billing_unavailable
        }
        Text(
            text = stringResource(noticeRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    OutlinedButton(
        onClick = onRestorePurchases,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_restore_purchases"),
    ) {
        Text(stringResource(R.string.action_restore_purchases))
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.label_pro_preview_toggle), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.desc_pro_preview_toggle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = state.prefs.proPreviewEnabled,
            onCheckedChange = onSetProPreview,
            modifier = Modifier.testTag("switch_pro_preview"),
        )
    }
}

@Composable
private fun SettingsSheetContent(
    state: CoupesmithUiState,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetPreferOz: (Boolean) -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    Text(
        text = stringResource(R.string.sheet_settings_title),
        style = MaterialTheme.typography.headlineSmall,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.setting_oz_units), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.setting_oz_units_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = state.prefs.preferOzUnits,
            onCheckedChange = onSetPreferOz,
            modifier = Modifier.testTag("switch_oz_units"),
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.setting_dynamic_color), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.setting_dynamic_color_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = state.prefs.useDynamicColor,
            onCheckedChange = onSetDynamicColor,
            modifier = Modifier.testTag("switch_dynamic_color"),
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.label_pro_preview_toggle), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.desc_pro_preview_toggle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = state.prefs.proPreviewEnabled,
            onCheckedChange = onSetProPreview,
            modifier = Modifier.testTag("switch_settings_pro_preview"),
        )
    }

    OutlinedButton(
        onClick = onRestorePurchases,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_settings_restore"),
    ) {
        Text(stringResource(R.string.action_restore_purchases))
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Text(
        text = stringResource(R.string.privacy_footer_note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
