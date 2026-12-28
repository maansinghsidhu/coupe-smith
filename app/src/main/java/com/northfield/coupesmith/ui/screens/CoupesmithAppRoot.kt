package com.northfield.coupesmith.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.coupesmith.R
import com.northfield.coupesmith.ui.state.CoupesmithUiState
import com.northfield.coupesmith.ui.state.CoupesmithViewModel
import com.northfield.coupesmith.ui.state.InspectorSheetMode
import com.northfield.coupesmith.ui.state.MatrixTab
import com.northfield.coupesmith.ui.theme.TabularMetricStyle
import java.util.Locale

@Composable
fun CoupesmithAppRoot(
    state: CoupesmithUiState,
    viewModel: CoupesmithViewModel,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    LaunchedEffect(state.exportedTextPayload) {
        val payload = state.exportedTextPayload ?: return@LaunchedEffect
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.action_share_card)))
        }
        viewModel.dismissBanner()
    }

    LaunchedEffect(state.exportedCsvPayload) {
        val csv = state.exportedCsvPayload ?: return@LaunchedEffect
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.action_export_csv)))
        }
        viewModel.dismissBanner()
    }

    LaunchedEffect(state.exportedPdfFile) {
        val file = state.exportedPdfFile ?: return@LaunchedEffect
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.action_export_pdf)))
        }
        viewModel.clearExportedPdf()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CoupesmithTopDeck(
                activeTab = state.activeTab,
                isProActive = state.isProActive,
                onSelectTab = viewModel::selectTab,
                onOpenSpecBook = { viewModel.openSheet(InspectorSheetMode.SPEC_BOOK) },
                onOpenProHub = { viewModel.openSheet(InspectorSheetMode.PRO_AI_HUB) },
                onOpenSettings = { viewModel.openSheet(InspectorSheetMode.SETTINGS) },
            )
        },
        bottomBar = {
            BottomInspectorDock(
                state = state,
                onOpenThermoMatrix = { viewModel.openSheet(InspectorSheetMode.THERMO_MATRIX) },
                onOpenShareImport = { viewModel.openSheet(InspectorSheetMode.SHARE_IMPORT) },
                onOpenPaywall = { viewModel.openSheet(InspectorSheetMode.PAYWALL) },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.loading_lab))
                    }
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }

                else -> {
                    when (state.activeTab) {
                        MatrixTab.SPEC_LAB -> SpecLabScreen(
                            spec = state.activeSpec,
                            thermo = state.activeThermo,
                            preferOz = state.prefs.preferOzUnits,
                            isProActive = state.isProActive,
                            onSelectTechnique = viewModel::setTechnique,
                            onIceWetnessChanged = viewModel::setIceWetness,
                            onAdjustVolume = viewModel::adjustIngredientVolume,
                            onTernaryProbe = viewModel::applyTernaryProbe,
                            onAddIngredient = viewModel::addIngredientToActiveSpec,
                            onOpenSpecBook = { viewModel.openSheet(InspectorSheetMode.SPEC_BOOK) },
                            onOpenThermoMatrix = { viewModel.openSheet(InspectorSheetMode.THERMO_MATRIX) },
                            onDuplicateVersion = viewModel::duplicateActiveAsVersion,
                            onCreateCustomSpec = viewModel::createNewCustomSpec,
                        )

                        MatrixTab.BAR_MATRIX -> BarMatrixScreen(
                            bottles = state.bottles,
                            matchResults = state.matchResults,
                            oneBottleUnlocks = state.oneBottleUnlocks,
                            zeroProofOnly = state.zeroProofOnlyFilter,
                            searchQuery = state.barSearchQuery,
                            onZeroProofFilterChange = viewModel::setZeroProofOnlyFilter,
                            onSearchQueryChange = viewModel::setBarSearchQuery,
                            onToggleBottle = viewModel::toggleBottleStock,
                            onAddCustomBottle = viewModel::addCustomBottle,
                            onLoadSpecInLab = { specId ->
                                viewModel.selectSpec(specId)
                                viewModel.selectTab(MatrixTab.SPEC_LAB)
                            },
                            onOpenProShelfScanner = { viewModel.openSheet(InspectorSheetMode.PRO_AI_HUB) },
                        )

                        MatrixTab.BATCH_PREP -> BatchPrepScreen(
                            spec = state.activeSpec,
                            batchResult = state.batchResult,
                            servings = state.batchServings,
                            includePreDilutionWater = state.includePreDilutionWater,
                            preferOz = state.prefs.preferOzUnits,
                            isProActive = state.isProActive,
                            superJuiceCitrus = state.superJuiceCitrus,
                            superJuicePeelGrams = state.superJuicePeelGrams,
                            superJuiceTargetAcid = state.superJuiceTargetAcid,
                            superJuiceResult = state.superJuiceResult,
                            onServingsChanged = viewModel::setBatchServings,
                            onScaleToBottle = viewModel::scaleToBottleVolume,
                            onIncludeWaterChanged = viewModel::setIncludePreDilutionWater,
                            onSaveBatchPrep = viewModel::saveCurrentBatchPrep,
                            onExportTextCard = viewModel::prepareShareTextCard,
                            onExportCsv = viewModel::prepareExportCsv,
                            onExportPdf = viewModel::exportBrandedPdfMenu,
                            onUpdateSuperJuice = viewModel::updateSuperJuice,
                        )
                    }
                }
            }
        }

        CoupesmithInspectorSheet(
            state = state,
            onDismiss = viewModel::closeSheet,
            onSelectSpec = viewModel::selectSpec,
            onCreateCustomSpec = viewModel::createNewCustomSpec,
            onUpdateImportText = viewModel::updatePendingImportText,
            onCommitImport = viewModel::commitPendingImport,
            onExportTextCard = viewModel::prepareShareTextCard,
            onAnalyzeShelf = viewModel::analyzeShelfWithAi,
            onSignInGoogle = viewModel::signInGoogleForSync,
            onSignOutCloud = viewModel::signOutCloud,
            onSyncNow = viewModel::syncNowToCloud,
            onPurchasePlan = viewModel::purchaseProPlan,
            onRestorePurchases = viewModel::restorePurchases,
            onSetProPreview = viewModel::setProPreviewEnabled,
            onSetDynamicColor = viewModel::setDynamicColor,
            onSetPreferOz = viewModel::setPreferOzUnits,
            onExportPdf = viewModel::exportBrandedPdfMenu,
            onOpenPaywall = { viewModel.openSheet(InspectorSheetMode.PAYWALL) },
        )
    }
}

@Composable
private fun CoupesmithTopDeck(
    activeTab: MatrixTab,
    isProActive: Boolean,
    onSelectTab: (MatrixTab) -> Unit,
    onOpenSpecBook: () -> Unit,
    onOpenProHub: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isProActive) {
                        stringResource(R.string.subtitle_pro_edition)
                    } else {
                        stringResource(R.string.subtitle_lab_edition)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = onOpenSpecBook,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_spec_book"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = stringResource(R.string.cd_open_spec_book),
                    )
                }
                IconButton(
                    onClick = onOpenProHub,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_pro_hub"),
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = stringResource(R.string.cd_open_pro_hub))
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_settings"),
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_open_settings))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MatrixTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val labelRes = when (tab) {
                    MatrixTab.SPEC_LAB -> R.string.tab_spec_lab
                    MatrixTab.BAR_MATRIX -> R.string.tab_bar_matrix
                    MatrixTab.BATCH_PREP -> R.string.tab_batch_prep
                }
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tab_${tab.name}"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun BottomInspectorDock(
    state: CoupesmithUiState,
    onOpenThermoMatrix: () -> Unit,
    onOpenShareImport: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f%% ABV · %.1f Bx / %.2f%% TA",
                        state.activeThermo.postDilutionAbvPercent,
                        state.activeThermo.finalBrix,
                        state.activeThermo.finalAcidPercent,
                    ),
                    style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!state.isProActive) {
                    TextButton(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_dock_upgrade"),
                    ) {
                        Text(stringResource(R.string.action_upgrade_pro))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onOpenShareImport,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_share_import"),
                ) {
                    Icon(
                        Icons.Outlined.UploadFile,
                        contentDescription = stringResource(R.string.cd_import_spec),
                    )
                }
                OutlinedButton(
                    onClick = onOpenThermoMatrix,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_dock_inspector"),
                ) {
                    Text(stringResource(R.string.action_inspect_deck))
                }
            }
        }
    }
}
