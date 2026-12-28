package com.northfield.coupesmith.ui.state

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.coupesmith.data.CoupesmithRepository
import com.northfield.coupesmith.data.ai.ShelfScanResult
import com.northfield.coupesmith.data.ai.ShelfScannerRepository
import com.northfield.coupesmith.data.billing.BillingRepository
import com.northfield.coupesmith.data.billing.BillingSnapshot
import com.northfield.coupesmith.data.billing.ProPlan
import com.northfield.coupesmith.data.local.BatchPrepEntity
import com.northfield.coupesmith.data.prefs.UserPreferences
import com.northfield.coupesmith.data.prefs.UserPreferencesRepository
import com.northfield.coupesmith.data.sync.CloudAccountState
import com.northfield.coupesmith.data.sync.CloudSyncRepository
import com.northfield.coupesmith.domain.engine.BarMatcherEngine
import com.northfield.coupesmith.domain.engine.BatchScalerEngine
import com.northfield.coupesmith.domain.engine.CocktailThermodynamicsEngine
import com.northfield.coupesmith.domain.engine.SuperJuiceCalculator
import com.northfield.coupesmith.domain.export.PdfMenuExporter
import com.northfield.coupesmith.domain.export.SpecParseResult
import com.northfield.coupesmith.domain.export.SpecTransferEngine
import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.BatchScaleResult
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.CocktailThermodynamics
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.OneBottleUnlock
import com.northfield.coupesmith.domain.model.ShakeTechnique
import com.northfield.coupesmith.domain.model.SpecMatchResult
import com.northfield.coupesmith.domain.model.SuperJuiceCitrus
import com.northfield.coupesmith.domain.model.SuperJuiceResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class MatrixTab {
    SPEC_LAB,
    BAR_MATRIX,
    BATCH_PREP,
}

enum class InspectorSheetMode {
    NONE,
    SPEC_BOOK,
    THERMO_MATRIX,
    SHARE_IMPORT,
    PRO_AI_HUB,
    PAYWALL,
    SETTINGS,
}

data class CoupesmithUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activeTab: MatrixTab = MatrixTab.SPEC_LAB,
    val sheetMode: InspectorSheetMode = InspectorSheetMode.NONE,
    val specs: List<CocktailSpec> = emptyList(),
    val activeSpec: CocktailSpec? = null,
    val activeThermo: CocktailThermodynamics = CocktailThermodynamicsEngine.analyzeIngredients(
        emptyList(),
        ShakeTechnique.SHAKEN,
    ),
    val bottles: List<BarBottle> = emptyList(),
    val matchResults: List<SpecMatchResult> = emptyList(),
    val oneBottleUnlocks: List<OneBottleUnlock> = emptyList(),
    val zeroProofOnlyFilter: Boolean = false,
    val barSearchQuery: String = "",
    val batchServings: Int = 8,
    val includePreDilutionWater: Boolean = true,
    val batchResult: BatchScaleResult? = null,
    val superJuiceCitrus: SuperJuiceCitrus = SuperJuiceCitrus.LIME,
    val superJuicePeelGrams: Double = 60.0,
    val superJuiceTargetAcid: Double = 6.0,
    val superJuiceResult: SuperJuiceResult = SuperJuiceCalculator.calculate(
        SuperJuiceCitrus.LIME,
        60.0,
        6.0,
    ),
    val prefs: UserPreferences = UserPreferences(),
    val billing: BillingSnapshot = BillingSnapshot(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val isScanningShelf: Boolean = false,
    val lastShelfScan: ShelfScanResult? = null,
    val pendingImportText: String = "",
    val importFeedback: String? = null,
    val exportedPdfFile: File? = null,
    val exportedTextPayload: String? = null,
    val exportedCsvPayload: String? = null,
    val statusBanner: String? = null,
) {
    val isProActive: Boolean
        get() = billing.hasPlayProEntitlement || prefs.proPreviewEnabled
}

class CoupesmithViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val repository = CoupesmithRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val billingRepo = BillingRepository(application)
    private val scannerRepo = ShelfScannerRepository(application)
    private val syncRepo = CloudSyncRepository(application)

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<CoupesmithUiState> = _uiState.asStateFlow()

    private fun restoreInitialState(): CoupesmithUiState {
        val tabName = savedStateHandle.get<String>("active_tab")
        val sheetName = savedStateHandle.get<String>("sheet_mode")
        return CoupesmithUiState(
            activeTab = tabName?.let { runCatching { MatrixTab.valueOf(it) }.getOrNull() } ?: MatrixTab.SPEC_LAB,
            sheetMode = sheetName?.let { runCatching { InspectorSheetMode.valueOf(it) }.getOrNull() }
                ?: InspectorSheetMode.NONE,
            zeroProofOnlyFilter = savedStateHandle.get<Boolean>("zp_filter") ?: false,
            barSearchQuery = savedStateHandle.get<String>("bar_query") ?: "",
            batchServings = savedStateHandle.get<Int>("batch_servings") ?: 8,
            pendingImportText = savedStateHandle.get<String>("pending_import") ?: "",
        )
    }

    init {
        billingRepo.connectAndRefresh()
        syncRepo.refreshSession()
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage) }
                }
        }
        observeStreams()
    }

    private fun observeStreams() {
        viewModelScope.launch {
            combine(
                repository.specsFlow,
                repository.bottlesFlow,
                prefsRepo.preferencesFlow,
                billingRepo.snapshot,
                syncRepo.accountState,
            ) { specs, bottles, prefs, billing, cloud ->
                CombinedSnapshot(specs, bottles, prefs, billing, cloud)
            }.collect { data ->
                val current = _uiState.value
                val active = data.specs.firstOrNull { it.id == data.prefs.selectedSpecId }
                    ?: current.activeSpec?.let { existing -> data.specs.firstOrNull { it.id == existing.id } }
                    ?: data.specs.firstOrNull()

                val thermo = active?.let { CocktailThermodynamicsEngine.analyze(it) }
                    ?: CocktailThermodynamicsEngine.analyzeIngredients(emptyList(), ShakeTechnique.SHAKEN)

                val matches = BarMatcherEngine.matchAll(data.specs, data.bottles)
                val unlocks = BarMatcherEngine.oneBottleUnlocks(matches)
                val batch = active?.let {
                    BatchScalerEngine.scaleByServings(
                        spec = it,
                        servings = current.batchServings,
                        includePreDilutionWater = current.includePreDilutionWater,
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        specs = data.specs,
                        activeSpec = active,
                        activeThermo = thermo,
                        bottles = data.bottles,
                        matchResults = matches,
                        oneBottleUnlocks = unlocks,
                        batchResult = batch,
                        prefs = data.prefs,
                        billing = data.billing,
                        cloudAccount = data.cloud,
                    )
                }
            }
        }
    }

    private data class CombinedSnapshot(
        val specs: List<CocktailSpec>,
        val bottles: List<BarBottle>,
        val prefs: UserPreferences,
        val billing: BillingSnapshot,
        val cloud: CloudAccountState,
    )

    fun onResumeLifecycle() {
        billingRepo.onResumeRefresh()
        syncRepo.refreshSession()
    }

    fun selectTab(tab: MatrixTab) {
        savedStateHandle["active_tab"] = tab.name
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openSheet(mode: InspectorSheetMode) {
        savedStateHandle["sheet_mode"] = mode.name
        _uiState.update { it.copy(sheetMode = mode, importFeedback = null) }
    }

    fun closeSheet() {
        savedStateHandle["sheet_mode"] = InspectorSheetMode.NONE.name
        _uiState.update { it.copy(sheetMode = InspectorSheetMode.NONE, importFeedback = null) }
    }

    fun clearExportedPdf() {
        _uiState.update { it.copy(exportedPdfFile = null) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null, exportedTextPayload = null, exportedCsvPayload = null) }
        billingRepo.clearNotice()
    }

    fun selectSpec(specId: String) {
        viewModelScope.launch {
            prefsRepo.setSelectedSpecId(specId)
        }
        val found = _uiState.value.specs.firstOrNull { it.id == specId } ?: return
        _uiState.update {
            it.copy(
                activeSpec = found,
                activeThermo = CocktailThermodynamicsEngine.analyze(found),
                batchResult = BatchScalerEngine.scaleByServings(
                    found,
                    it.batchServings,
                    it.includePreDilutionWater,
                ),
                sheetMode = InspectorSheetMode.NONE,
            )
        }
    }

    fun setTechnique(technique: ShakeTechnique) {
        val spec = _uiState.value.activeSpec ?: return
        updateActiveSpec(spec.copy(technique = technique))
    }

    fun setIceWetness(factor: Double) {
        val spec = _uiState.value.activeSpec ?: return
        updateActiveSpec(spec.copy(iceWetnessFactor = factor.coerceIn(0.8, 1.2)))
    }

    fun adjustIngredientVolume(ingredientId: String, deltaMl: Double) {
        val spec = _uiState.value.activeSpec ?: return
        val updatedIngs = spec.ingredients.map { ing ->
            if (ing.id == ingredientId) {
                ing.copy(volumeMl = (ing.volumeMl + deltaMl).coerceIn(0.0, 300.0))
            } else {
                ing
            }
        }
        updateActiveSpec(spec.copy(ingredients = updatedIngs))
    }

    fun applyTernaryProbe(acidNorm: Float, brixNorm: Float, dilutionNorm: Float) {
        val spec = _uiState.value.activeSpec ?: return
        val updatedIngs = spec.ingredients.map { ing ->
            when {
                ing.titratableAcidPercent >= 1.0 -> {
                    val target = (ing.volumeMl * (0.7 + acidNorm * 1.4)).coerceIn(5.0, 60.0)
                    ing.copy(volumeMl = kotlin.math.round(target))
                }
                ing.brix >= 20.0 -> {
                    val target = (ing.volumeMl * (0.7 + brixNorm * 1.4)).coerceIn(5.0, 50.0)
                    ing.copy(volumeMl = kotlin.math.round(target))
                }
                else -> ing
            }
        }
        val nextWetness = (0.85 + dilutionNorm * 0.55).coerceIn(0.80, 1.20)
        updateActiveSpec(spec.copy(ingredients = updatedIngs, iceWetnessFactor = nextWetness))
    }

    fun addIngredientToActiveSpec(name: String, volumeMl: Double, abv: Double, brix: Double, ta: Double) {
        val spec = _uiState.value.activeSpec ?: return
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val newIng = IngredientInput(
            id = UUID.randomUUID().toString(),
            ingredientKey = BarMatcherEngine.canonicalKey(trimmed),
            name = trimmed,
            category = when {
                ta >= 1.0 -> IngredientCategory.CITRUS_ACID
                brix >= 20.0 -> IngredientCategory.SYRUP_SUGAR
                abv >= 1.0 -> IngredientCategory.SPIRIT
                else -> IngredientCategory.VERJUS_ZERO_PROOF
            },
            volumeMl = volumeMl.coerceIn(1.0, 250.0),
            abvPercent = abv.coerceIn(0.0, 100.0),
            brix = brix.coerceIn(0.0, 85.0),
            titratableAcidPercent = ta.coerceIn(0.0, 15.0),
            acidProfile = if (ta > 0.5) AcidProfile.CITRIC else AcidProfile.NONE,
        )
        updateActiveSpec(spec.copy(ingredients = spec.ingredients + newIng))
    }

    fun createNewCustomSpec(name: String, isZeroProof: Boolean) {
        val cleanName = name.trim().ifEmpty { if (isZeroProof) "Zero-Proof Lab Spec" else "House Lab Spec" }
        val newSpec = CocktailSpec(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            styleTag = if (isZeroProof) "Zero-Proof Custom" else "Custom Lab",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Created in Coupesmith Lab",
            isZeroProof = isZeroProof,
            isCustom = true,
            version = 1,
            ingredients = if (isZeroProof) {
                listOf(
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "botanical_na_spirit",
                        "Botanical Garden NA Spirit",
                        IngredientCategory.VERJUS_ZERO_PROOF,
                        50.0,
                        0.0,
                        1.0,
                        0.2,
                    ),
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "verjus_blanc",
                        "Verjus Blanc",
                        IngredientCategory.VERJUS_ZERO_PROOF,
                        25.0,
                        0.0,
                        7.5,
                        1.4,
                        AcidProfile.TARTARIC,
                    ),
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "simple_syrup",
                        "1:1 Simple Syrup",
                        IngredientCategory.SYRUP_SUGAR,
                        15.0,
                        0.0,
                        50.0,
                        0.0,
                    ),
                )
            } else {
                listOf(
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "london_dry_gin",
                        "London Dry Gin",
                        IngredientCategory.SPIRIT,
                        55.0,
                        45.0,
                        0.0,
                        0.0,
                    ),
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "lemon_juice",
                        "Fresh Lemon Juice",
                        IngredientCategory.CITRUS_ACID,
                        22.5,
                        0.0,
                        8.0,
                        5.8,
                        AcidProfile.CITRIC,
                    ),
                    IngredientInput(
                        UUID.randomUUID().toString(),
                        "simple_syrup",
                        "1:1 Simple Syrup",
                        IngredientCategory.SYRUP_SUGAR,
                        17.5,
                        0.0,
                        50.0,
                        0.0,
                    ),
                )
            },
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveSpec(newSpec)
            prefsRepo.setSelectedSpecId(newSpec.id)
            _uiState.update { it.copy(sheetMode = InspectorSheetMode.NONE, statusBanner = "Saved ${newSpec.name}") }
        }
    }

    fun duplicateActiveAsVersion() {
        val spec = _uiState.value.activeSpec ?: return
        val nextVer = spec.version + 1
        val cloned = spec.copy(
            id = "ver_${UUID.randomUUID().toString().take(8)}",
            name = "${spec.name.substringBefore(" v")} v$nextVer",
            isCustom = true,
            version = nextVer,
            ingredients = spec.ingredients.map { it.copy(id = UUID.randomUUID().toString()) },
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveSpec(cloned)
            prefsRepo.setSelectedSpecId(cloned.id)
            _uiState.update { it.copy(statusBanner = "Versioned ${cloned.name}") }
        }
    }

    private fun updateActiveSpec(updated: CocktailSpec) {
        val recalculatedZeroProof = updated.ingredients.all { it.abvPercent < 0.5 }
        val finalSpec = updated.copy(isZeroProof = recalculatedZeroProof, updatedAtEpochMs = System.currentTimeMillis())
        _uiState.update {
            it.copy(
                activeSpec = finalSpec,
                activeThermo = CocktailThermodynamicsEngine.analyze(finalSpec),
                batchResult = BatchScalerEngine.scaleByServings(
                    finalSpec,
                    it.batchServings,
                    it.includePreDilutionWater,
                ),
            )
        }
        viewModelScope.launch {
            repository.saveSpec(finalSpec)
        }
    }

    fun toggleBottleStock(bottleId: String) {
        val bottle = _uiState.value.bottles.firstOrNull { it.id == bottleId } ?: return
        val next = bottle.copy(inStock = !bottle.inStock)
        viewModelScope.launch {
            repository.upsertBottle(next)
        }
    }

    fun addCustomBottle(name: String, abv: Double, category: IngredientCategory) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val bottle = BarBottle(
            id = "bottle_${UUID.randomUUID().toString().take(8)}",
            ingredientKey = BarMatcherEngine.canonicalKey(clean),
            name = clean,
            category = category,
            abvPercent = abv.coerceIn(0.0, 96.0),
            isZeroProof = abv < 0.5,
            inStock = true,
        )
        viewModelScope.launch {
            repository.upsertBottle(bottle)
            _uiState.update { it.copy(statusBanner = "Added $clean to Home Bar") }
        }
    }

    fun setZeroProofOnlyFilter(onlyZeroProof: Boolean) {
        savedStateHandle["zp_filter"] = onlyZeroProof
        _uiState.update { it.copy(zeroProofOnlyFilter = onlyZeroProof) }
    }

    fun setBarSearchQuery(query: String) {
        savedStateHandle["bar_query"] = query
        _uiState.update { it.copy(barSearchQuery = query) }
    }

    fun setBatchServings(servings: Int) {
        val clamped = servings.coerceIn(1, 200)
        savedStateHandle["batch_servings"] = clamped
        val spec = _uiState.value.activeSpec
        _uiState.update {
            it.copy(
                batchServings = clamped,
                batchResult = spec?.let { s ->
                    BatchScalerEngine.scaleByServings(s, clamped, it.includePreDilutionWater)
                },
            )
        }
    }

    fun scaleToBottleVolume(bottleMl: Double) {
        val spec = _uiState.value.activeSpec ?: return
        val count = BatchScalerEngine.servingsForBottleSize(spec, bottleMl, _uiState.value.includePreDilutionWater)
        setBatchServings(count)
    }

    fun setIncludePreDilutionWater(include: Boolean) {
        val spec = _uiState.value.activeSpec
        _uiState.update {
            it.copy(
                includePreDilutionWater = include,
                batchResult = spec?.let { s ->
                    BatchScalerEngine.scaleByServings(s, it.batchServings, include)
                },
            )
        }
    }

    fun saveCurrentBatchPrep() {
        val spec = _uiState.value.activeSpec ?: return
        val batch = _uiState.value.batchResult ?: return
        viewModelScope.launch {
            repository.logBatchPrep(
                BatchPrepEntity(
                    id = UUID.randomUUID().toString(),
                    specId = spec.id,
                    specName = spec.name,
                    servings = batch.servings,
                    totalBatchMl = batch.totalBatchVolumeMl,
                    preDilutionWaterMl = batch.preDilutionWaterMl,
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            _uiState.update { it.copy(statusBanner = "Logged ${batch.servings}x batch prep for ${spec.name}") }
        }
    }

    fun updateSuperJuice(citrus: SuperJuiceCitrus, peelGrams: Double, targetAcid: Double) {
        _uiState.update {
            it.copy(
                superJuiceCitrus = citrus,
                superJuicePeelGrams = peelGrams.coerceIn(5.0, 2000.0),
                superJuiceTargetAcid = targetAcid.coerceIn(0.8, 10.0),
                superJuiceResult = SuperJuiceCalculator.calculate(citrus, peelGrams, targetAcid),
            )
        }
    }

    fun handleIncomingSharedText(sharedText: String) {
        savedStateHandle["pending_import"] = sharedText
        savedStateHandle["sheet_mode"] = InspectorSheetMode.SHARE_IMPORT.name
        _uiState.update {
            it.copy(
                pendingImportText = sharedText,
                sheetMode = InspectorSheetMode.SHARE_IMPORT,
                importFeedback = null,
            )
        }
    }

    fun updatePendingImportText(text: String) {
        savedStateHandle["pending_import"] = text
        _uiState.update { it.copy(pendingImportText = text, importFeedback = null) }
    }

    fun commitPendingImport() {
        when (val result = SpecTransferEngine.parseSharedInput(_uiState.value.pendingImportText)) {
            is SpecParseResult.Error -> {
                _uiState.update { it.copy(importFeedback = result.reason) }
            }
            is SpecParseResult.Success -> {
                savedStateHandle["pending_import"] = ""
                savedStateHandle["sheet_mode"] = InspectorSheetMode.NONE.name
                savedStateHandle["active_tab"] = MatrixTab.SPEC_LAB.name
                viewModelScope.launch {
                    repository.saveSpec(result.spec)
                    prefsRepo.setSelectedSpecId(result.spec.id)
                    _uiState.update {
                        it.copy(
                            activeSpec = result.spec,
                            activeThermo = CocktailThermodynamicsEngine.analyze(result.spec),
                            pendingImportText = "",
                            importFeedback = null,
                            sheetMode = InspectorSheetMode.NONE,
                            activeTab = MatrixTab.SPEC_LAB,
                            statusBanner = "Imported ${result.spec.name}",
                        )
                    }
                }
            }
        }
    }

    fun prepareShareTextCard() {
        val spec = _uiState.value.activeSpec ?: return
        val card = SpecTransferEngine.exportSpecAsTextCard(spec, 1)
        _uiState.update { it.copy(exportedTextPayload = card) }
    }

    fun prepareExportCsv() {
        val csv = SpecTransferEngine.exportSpecsAsCsv(_uiState.value.specs)
        _uiState.update { it.copy(exportedCsvPayload = csv) }
    }

    fun exportBrandedPdfMenu() {
        if (!_uiState.value.isProActive) {
            openSheet(InspectorSheetMode.PAYWALL)
            return
        }
        viewModelScope.launch {
            runCatching {
                PdfMenuExporter.exportMenuBooklet(
                    context = getApplication(),
                    specs = _uiState.value.specs,
                    batchServings = _uiState.value.batchServings,
                )
            }.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        exportedPdfFile = file,
                        statusBanner = "Generated PDF booklet (${file.length()} B)",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "PDF export failed") }
            }
        }
    }

    fun analyzeShelfWithAi(bitmap: Bitmap?, hint: String) {
        if (!_uiState.value.isProActive) {
            openSheet(InspectorSheetMode.PAYWALL)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningShelf = true) }
            val result = scannerRepo.analyzeShelf(bitmap, hint)
            if (result.bottles.isNotEmpty()) {
                repository.upsertBottles(result.bottles)
            }
            if (result.suggestedSpecs.isNotEmpty()) {
                repository.saveSpecs(result.suggestedSpecs)
            }
            _uiState.update {
                it.copy(
                    isScanningShelf = false,
                    lastShelfScan = result,
                    statusBanner = result.summaryNote,
                )
            }
        }
    }

    fun signInGoogleForSync(activity: Activity) {
        viewModelScope.launch {
            syncRepo.signInWithGoogle(activity)
        }
    }

    fun signOutCloud() {
        syncRepo.signOut()
    }

    fun syncNowToCloud() {
        if (!_uiState.value.isProActive) {
            openSheet(InspectorSheetMode.PAYWALL)
            return
        }
        viewModelScope.launch {
            val state = _uiState.value
            val ok = syncRepo.pushBackupSnapshot(
                bottles = state.bottles,
                specs = state.specs,
                useDynamicColor = state.prefs.useDynamicColor,
                preferOz = state.prefs.preferOzUnits,
            )
            if (ok) {
                prefsRepo.setLastSyncEpochMs(System.currentTimeMillis())
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun setPreferOzUnits(preferOz: Boolean) {
        viewModelScope.launch { prefsRepo.setPreferOzUnits(preferOz) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setProPreviewEnabled(enabled) }
    }

    fun purchaseProPlan(activity: Activity, plan: ProPlan) {
        billingRepo.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    override fun onCleared() {
        billingRepo.endConnection()
        super.onCleared()
    }
}
