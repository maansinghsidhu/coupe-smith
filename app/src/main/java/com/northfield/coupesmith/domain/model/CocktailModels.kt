package com.northfield.coupesmith.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class IngredientCategory {
    SPIRIT,
    FORTIFIED_WINE,
    LIQUEUR,
    CITRUS_ACID,
    SYRUP_SUGAR,
    VERJUS_ZERO_PROOF,
    BITTERS_MODIFIER,
    MIXER_CARBONATED,
}

@Serializable
enum class AcidProfile {
    NONE,
    CITRIC,
    MALIC,
    TARTARIC,
    LACTIC,
}

@Serializable
enum class ShakeTechnique(
    val baseDilutionRatio: Double,
    val minDilutionRatio: Double,
    val maxDilutionRatio: Double,
    val targetServeTempC: Double,
) {
    SHAKEN(0.34, 0.29, 0.40, -6.0),
    STIRRED(0.245, 0.20, 0.28, -4.0),
    BUILT_ON_ROCKS(0.15, 0.10, 0.20, 1.5),
    NEAT_OR_BATCHED(0.0, 0.0, 0.50, 4.0),
}

@Serializable
enum class BalanceZone {
    EMPTY,
    BALANCED_CRISP,
    TART_SHARP,
    SWEET_RICH,
    BOOZY_SPIRIT_FORWARD,
    ZERO_PROOF_CRISP,
}

@Serializable
data class IngredientInput(
    val id: String,
    val ingredientKey: String,
    val name: String,
    val category: IngredientCategory,
    val volumeMl: Double,
    val abvPercent: Double,
    val brix: Double,
    val titratableAcidPercent: Double,
    val acidProfile: AcidProfile = AcidProfile.NONE,
    val costPer750MlUsd: Double = 0.0,
)

@Serializable
data class CocktailSpec(
    val id: String,
    val name: String,
    val styleTag: String,
    val technique: ShakeTechnique,
    val glassware: String,
    val notes: String,
    val isZeroProof: Boolean,
    val isCustom: Boolean = false,
    val version: Int = 1,
    val iceWetnessFactor: Double = 1.0,
    val explicitWaterMl: Double = 0.0,
    val ingredients: List<IngredientInput>,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class CocktailThermodynamics(
    val preDilutionVolumeMl: Double,
    val pureAlcoholMl: Double,
    val preDilutionAbvPercent: Double,
    val predictedDilutionPercent: Double,
    val dilutionWaterMl: Double,
    val finalVolumeMl: Double,
    val postDilutionAbvPercent: Double,
    val finalBrix: Double,
    val finalAcidPercent: Double,
    val brixToAcidRatio: Double,
    val acidToBrixRatio: Double,
    val balanceZone: BalanceZone,
    val isZeroProof: Boolean,
    val targetServeTempC: Double,
    val estimatedPourCostUsd: Double,
    val ternaryAcidNorm: Float,
    val ternaryBrixNorm: Float,
    val ternaryDilutionNorm: Float,
)

@Serializable
data class BarBottle(
    val id: String,
    val ingredientKey: String,
    val name: String,
    val category: IngredientCategory,
    val abvPercent: Double,
    val brix: Double = 0.0,
    val titratableAcidPercent: Double = 0.0,
    val remainingMl: Double = 750.0,
    val isZeroProof: Boolean = abvPercent < 0.5,
    val inStock: Boolean = true,
)

enum class FreezerPourability {
    FREEZER_SILKY_POUR,
    SLUSHY_CHILL_RISK,
    FREEZES_SOLID_FRIDGE_ONLY,
}

data class ScaledIngredientLine(
    val name: String,
    val ingredientKey: String,
    val singleMl: Double,
    val batchMl: Double,
    val batchOz: Double,
    val lineCostUsd: Double,
)

data class BatchScaleResult(
    val servings: Int,
    val totalIngredientMl: Double,
    val preDilutionWaterMl: Double,
    val totalBatchVolumeMl: Double,
    val totalBatchVolumeOz: Double,
    val finalAbvPercent: Double,
    val finalBrix: Double,
    val estimatedFreezingPointC: Double,
    val freezerPourability: FreezerPourability,
    val totalCostUsd: Double,
    val costPerServeUsd: Double,
    val lines: List<ScaledIngredientLine>,
)

enum class SuperJuiceCitrus {
    LIME,
    LEMON,
    GRAPEFRUIT,
    VERJUS_FORTIFY,
}

data class SuperJuiceResult(
    val citrus: SuperJuiceCitrus,
    val peelOrBaseGrams: Double,
    val waterMl: Double,
    val citricAcidGrams: Double,
    val malicAcidGrams: Double,
    val tartaricAcidGrams: Double,
    val targetAcidPercent: Double,
    val totalYieldMl: Double,
)

data class SpecMatchResult(
    val spec: CocktailSpec,
    val matchedCount: Int,
    val totalRequiredCount: Int,
    val missingKeys: List<String>,
    val missingNames: List<String>,
)

data class OneBottleUnlock(
    val missingKey: String,
    val missingDisplayName: String,
    val unlockedSpecs: List<CocktailSpec>,
)
