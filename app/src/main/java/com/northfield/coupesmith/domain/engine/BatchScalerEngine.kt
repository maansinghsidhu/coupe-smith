package com.northfield.coupesmith.domain.engine

import com.northfield.coupesmith.domain.model.BatchScaleResult
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.FreezerPourability
import com.northfield.coupesmith.domain.model.ScaledIngredientLine
import com.northfield.coupesmith.domain.model.ShakeTechnique
import com.northfield.coupesmith.domain.model.SuperJuiceCitrus
import com.northfield.coupesmith.domain.model.SuperJuiceResult

object BatchScalerEngine {

    fun scaleByServings(
        spec: CocktailSpec,
        servings: Int,
        includePreDilutionWater: Boolean = true,
        targetDilutionPercentOverride: Double? = null,
    ): BatchScaleResult {
        val safeServings = servings.coerceIn(1, 500)
        val singleThermo = CocktailThermodynamicsEngine.analyze(spec)
        val preVolSingle = singleThermo.preDilutionVolumeMl
        val dilutionRatio = if (!includePreDilutionWater) {
            0.0
        } else {
            val pct = targetDilutionPercentOverride ?: when (spec.technique) {
                ShakeTechnique.NEAT_OR_BATCHED -> singleThermo.predictedDilutionPercent
                else -> singleThermo.predictedDilutionPercent
            }
            (pct / 100.0).coerceIn(0.0, 0.60)
        }

        val lines = spec.ingredients.map { ing ->
            val batchMl = ing.volumeMl * safeServings
            val lineCost = if (ing.costPer750MlUsd > 0.0) (batchMl / 750.0) * ing.costPer750MlUsd else 0.0
            ScaledIngredientLine(
                name = ing.name,
                ingredientKey = ing.ingredientKey,
                singleMl = ing.volumeMl,
                batchMl = batchMl,
                batchOz = CocktailThermodynamicsEngine.mlToOz(batchMl),
                lineCostUsd = lineCost,
            )
        }

        val totalIngredientMl = preVolSingle * safeServings
        val preDilutionWaterMl = totalIngredientMl * dilutionRatio
        val totalBatchMl = totalIngredientMl + preDilutionWaterMl
        val pureAlcoholTotal = singleThermo.pureAlcoholMl * safeServings
        val finalAbv = if (totalBatchMl > 0.0) (pureAlcoholTotal / totalBatchMl) * 100.0 else 0.0
        val totalSugarUnits = spec.ingredients.sumOf { it.volumeMl * (it.brix / 100.0) } * safeServings
        val finalBrix = if (totalBatchMl > 0.0) (totalSugarUnits / totalBatchMl) * 100.0 else 0.0

        // Empirical ethanol + sugar freezing point depression approximation (C)
        val estimatedFreezeC = -(finalAbv * 0.58 + finalAbv * finalAbv * 0.004 + finalBrix * 0.15)
        val pourability = when {
            estimatedFreezeC <= -18.0 -> FreezerPourability.FREEZER_SILKY_POUR
            estimatedFreezeC <= -10.5 -> FreezerPourability.SLUSHY_CHILL_RISK
            else -> FreezerPourability.FREEZES_SOLID_FRIDGE_ONLY
        }

        val totalCost = lines.sumOf { it.lineCostUsd }
        val costPerServe = totalCost / safeServings

        return BatchScaleResult(
            servings = safeServings,
            totalIngredientMl = totalIngredientMl,
            preDilutionWaterMl = preDilutionWaterMl,
            totalBatchVolumeMl = totalBatchMl,
            totalBatchVolumeOz = CocktailThermodynamicsEngine.mlToOz(totalBatchMl),
            finalAbvPercent = finalAbv,
            finalBrix = finalBrix,
            estimatedFreezingPointC = estimatedFreezeC,
            freezerPourability = pourability,
            totalCostUsd = totalCost,
            costPerServeUsd = costPerServe,
            lines = lines,
        )
    }

    fun servingsForBottleSize(
        spec: CocktailSpec,
        bottleTargetMl: Double,
        includePreDilutionWater: Boolean = true,
    ): Int {
        val singleThermo = CocktailThermodynamicsEngine.analyze(spec)
        val singleFinal = if (includePreDilutionWater) {
            singleThermo.finalVolumeMl
        } else {
            singleThermo.preDilutionVolumeMl
        }
        if (singleFinal <= 0.0) return 1
        return (bottleTargetMl / singleFinal).toInt().coerceIn(1, 500)
    }
}

object SuperJuiceCalculator {

    fun calculate(
        citrus: SuperJuiceCitrus,
        peelOrBaseGrams: Double,
        targetAcidPercent: Double,
    ): SuperJuiceResult {
        val safeGrams = peelOrBaseGrams.coerceIn(5.0, 2000.0)
        val safeTargetAcid = targetAcidPercent.coerceIn(0.8, 10.0)
        return when (citrus) {
            SuperJuiceCitrus.LIME -> {
                val scale = safeTargetAcid / 6.0
                val water = safeGrams * 16.66
                val citric = safeGrams * 0.666 * scale
                val malic = safeGrams * 0.333 * scale
                SuperJuiceResult(
                    citrus = citrus,
                    peelOrBaseGrams = safeGrams,
                    waterMl = water,
                    citricAcidGrams = citric,
                    malicAcidGrams = malic,
                    tartaricAcidGrams = 0.0,
                    targetAcidPercent = safeTargetAcid,
                    totalYieldMl = water + citric + malic,
                )
            }

            SuperJuiceCitrus.LEMON -> {
                val scale = safeTargetAcid / 5.8
                val water = safeGrams * 16.66
                val citric = safeGrams * 0.966 * scale
                SuperJuiceResult(
                    citrus = citrus,
                    peelOrBaseGrams = safeGrams,
                    waterMl = water,
                    citricAcidGrams = citric,
                    malicAcidGrams = 0.0,
                    tartaricAcidGrams = 0.0,
                    targetAcidPercent = safeTargetAcid,
                    totalYieldMl = water + citric,
                )
            }

            SuperJuiceCitrus.GRAPEFRUIT -> {
                val scale = safeTargetAcid / 1.6
                val water = safeGrams * 16.66
                val citric = safeGrams * 0.25 * scale
                val malic = safeGrams * 0.05 * scale
                SuperJuiceResult(
                    citrus = citrus,
                    peelOrBaseGrams = safeGrams,
                    waterMl = water,
                    citricAcidGrams = citric,
                    malicAcidGrams = malic,
                    tartaricAcidGrams = 0.0,
                    targetAcidPercent = safeTargetAcid,
                    totalYieldMl = water + citric + malic,
                )
            }

            SuperJuiceCitrus.VERJUS_FORTIFY -> {
                // Fortifies ~0.8% TA grape verjus up to targetAcidPercent
                val deltaPct = (safeTargetAcid - 0.8).coerceAtLeast(0.0)
                val addedTotalGrams = safeGrams * (deltaPct / 100.0)
                val tartaric = addedTotalGrams * 0.60
                val malic = addedTotalGrams * 0.40
                SuperJuiceResult(
                    citrus = citrus,
                    peelOrBaseGrams = safeGrams,
                    waterMl = 0.0,
                    citricAcidGrams = 0.0,
                    malicAcidGrams = malic,
                    tartaricAcidGrams = tartaric,
                    targetAcidPercent = safeTargetAcid,
                    totalYieldMl = safeGrams + addedTotalGrams,
                )
            }
        }
    }
}
