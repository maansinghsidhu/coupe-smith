package com.northfield.coupesmith.domain.engine

import com.northfield.coupesmith.domain.model.BalanceZone
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.CocktailThermodynamics
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique
import kotlin.math.max

object CocktailThermodynamicsEngine {

    private const val ML_PER_LITER = 1000.0
    private const val PERCENT_SCALE = 100.0

    fun analyze(spec: CocktailSpec): CocktailThermodynamics = analyzeIngredients(
        ingredients = spec.ingredients,
        technique = spec.technique,
        iceWetnessFactor = spec.iceWetnessFactor,
        explicitWaterMl = spec.explicitWaterMl,
    )

    fun analyzeIngredients(
        ingredients: List<IngredientInput>,
        technique: ShakeTechnique,
        iceWetnessFactor: Double = 1.0,
        explicitWaterMl: Double = 0.0,
    ): CocktailThermodynamics {
        val valid = ingredients.filter { it.volumeMl > 0.0 }
        val preVolume = valid.sumOf { it.volumeMl }
        if (preVolume <= 0.0) {
            return CocktailThermodynamics(
                preDilutionVolumeMl = 0.0,
                pureAlcoholMl = 0.0,
                preDilutionAbvPercent = 0.0,
                predictedDilutionPercent = 0.0,
                dilutionWaterMl = 0.0,
                finalVolumeMl = 0.0,
                postDilutionAbvPercent = 0.0,
                finalBrix = 0.0,
                finalAcidPercent = 0.0,
                brixToAcidRatio = 0.0,
                acidToBrixRatio = 0.0,
                balanceZone = BalanceZone.EMPTY,
                isZeroProof = true,
                targetServeTempC = technique.targetServeTempC,
                estimatedPourCostUsd = 0.0,
                ternaryAcidNorm = 0.33f,
                ternaryBrixNorm = 0.33f,
                ternaryDilutionNorm = 0.34f,
            )
        }

        val pureAlcohol = valid.sumOf { it.volumeMl * (it.abvPercent.coerceIn(0.0, 100.0) / PERCENT_SCALE) }
        val totalSugarUnits = valid.sumOf { it.volumeMl * (it.brix.coerceIn(0.0, 90.0) / PERCENT_SCALE) }
        val totalAcidUnits = valid.sumOf {
            it.volumeMl * (it.titratableAcidPercent.coerceIn(0.0, 20.0) / PERCENT_SCALE)
        }
        val pourCost = valid.sumOf { item ->
            if (item.costPer750MlUsd > 0.0) (item.volumeMl / 750.0) * item.costPer750MlUsd else 0.0
        }

        val preAbv = (pureAlcohol / preVolume) * PERCENT_SCALE
        val preBrix = (totalSugarUnits / preVolume) * PERCENT_SCALE
        val clampedWetness = iceWetnessFactor.coerceIn(0.75, 1.25)
        val safeExplicitWater = explicitWaterMl.coerceAtLeast(0.0)

        val iceDilutionWater = if (technique == ShakeTechnique.NEAT_OR_BATCHED) {
            0.0
        } else {
            val viscosityDampening = (1.0 - (preBrix * 0.0028)).coerceIn(0.85, 1.05)
            val ratio = (technique.baseDilutionRatio * viscosityDampening * clampedWetness)
                .coerceIn(technique.minDilutionRatio, technique.maxDilutionRatio)
            preVolume * ratio
        }

        val dilutionWater = iceDilutionWater + safeExplicitWater
        val predictedDilutionPercent = (dilutionWater / preVolume) * PERCENT_SCALE
        val finalVolume = preVolume + dilutionWater
        val postAbv = (pureAlcohol / finalVolume) * PERCENT_SCALE
        val finalBrix = (totalSugarUnits / finalVolume) * PERCENT_SCALE
        val finalAcid = (totalAcidUnits / finalVolume) * PERCENT_SCALE

        val brixToAcid = if (finalAcid > 0.05) finalBrix / finalAcid else 0.0
        val acidToBrix = if (finalBrix > 0.05) finalAcid / finalBrix else 0.0
        val isZeroProof = postAbv < 0.5

        val zone = classifyZone(
            postAbv = postAbv,
            finalBrix = finalBrix,
            finalAcid = finalAcid,
            brixToAcid = brixToAcid,
            isZeroProof = isZeroProof,
        )

        val acidScore = (finalAcid / 1.5).coerceIn(0.05, 1.2)
        val brixScore = (finalBrix / 14.0).coerceIn(0.05, 1.2)
        val dilutionScore = (predictedDilutionPercent / 40.0).coerceIn(0.05, 1.2)
        val sumScore = max(0.001, acidScore + brixScore + dilutionScore)

        return CocktailThermodynamics(
            preDilutionVolumeMl = preVolume,
            pureAlcoholMl = pureAlcohol,
            preDilutionAbvPercent = preAbv,
            predictedDilutionPercent = predictedDilutionPercent,
            dilutionWaterMl = dilutionWater,
            finalVolumeMl = finalVolume,
            postDilutionAbvPercent = postAbv,
            finalBrix = finalBrix,
            finalAcidPercent = finalAcid,
            brixToAcidRatio = brixToAcid,
            acidToBrixRatio = acidToBrix,
            balanceZone = zone,
            isZeroProof = isZeroProof,
            targetServeTempC = technique.targetServeTempC,
            estimatedPourCostUsd = pourCost,
            ternaryAcidNorm = (acidScore / sumScore).toFloat(),
            ternaryBrixNorm = (brixScore / sumScore).toFloat(),
            ternaryDilutionNorm = (dilutionScore / sumScore).toFloat(),
        )
    }

    private fun classifyZone(
        postAbv: Double,
        finalBrix: Double,
        finalAcid: Double,
        brixToAcid: Double,
        isZeroProof: Boolean,
    ): BalanceZone = when {
        finalAcid < 0.25 && postAbv >= 16.0 && finalBrix <= 11.5 -> BalanceZone.BOOZY_SPIRIT_FORWARD
        finalAcid >= 0.25 && brixToAcid < 7.8 -> BalanceZone.TART_SHARP
        finalBrix > 13.5 || (finalAcid >= 0.25 && brixToAcid > 13.5) -> BalanceZone.SWEET_RICH
        isZeroProof -> BalanceZone.ZERO_PROOF_CRISP
        else -> BalanceZone.BALANCED_CRISP
    }

    fun mlToOz(ml: Double): Double = ml / 29.5735

    fun ozToMl(oz: Double): Double = oz * 29.5735

    fun totalLiters(ml: Double): Double = ml / ML_PER_LITER
}
