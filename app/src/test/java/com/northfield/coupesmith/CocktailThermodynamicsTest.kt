package com.northfield.coupesmith

import com.northfield.coupesmith.data.seed.SeedBarCatalog
import com.northfield.coupesmith.domain.engine.BarMatcherEngine
import com.northfield.coupesmith.domain.engine.BatchScalerEngine
import com.northfield.coupesmith.domain.engine.CocktailThermodynamicsEngine
import com.northfield.coupesmith.domain.engine.SuperJuiceCalculator
import com.northfield.coupesmith.domain.export.CsvSanitizer
import com.northfield.coupesmith.domain.export.SpecParseResult
import com.northfield.coupesmith.domain.export.SpecTransferEngine
import com.northfield.coupesmith.domain.model.BalanceZone
import com.northfield.coupesmith.domain.model.FreezerPourability
import com.northfield.coupesmith.domain.model.ShakeTechnique
import com.northfield.coupesmith.domain.model.SuperJuiceCitrus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CocktailThermodynamicsTest {

    @Test
    fun daiquiri_shaken_producesRealisticDilutionAndBalancedZone() {
        val daiquiri = SeedBarCatalog.librarySpecs.first { it.id == "spec_daiquiri" }
        val thermo = CocktailThermodynamicsEngine.analyze(daiquiri)

        assertEquals(100.0, thermo.preDilutionVolumeMl, 0.01)
        assertTrue(thermo.predictedDilutionPercent in 29.0..38.0)
        assertTrue(thermo.postDilutionAbvPercent in 16.0..20.5)
        assertTrue(thermo.preDilutionAbvPercent > thermo.postDilutionAbvPercent)
        assertEquals(BalanceZone.BALANCED_CRISP, thermo.balanceZone)
        assertFalse(thermo.isZeroProof)
    }

    @Test
    fun negroni_stirred_isBoozySpiritForwardAndFreezerDoorSafe() {
        val negroni = SeedBarCatalog.librarySpecs.first { it.id == "spec_negroni" }
        val thermo = CocktailThermodynamicsEngine.analyze(negroni)
        val batch = BatchScalerEngine.scaleByServings(negroni, servings = 8, includePreDilutionWater = true)

        assertTrue(thermo.predictedDilutionPercent in 20.0..28.0)
        assertEquals(BalanceZone.BOOZY_SPIRIT_FORWARD, thermo.balanceZone)
        assertEquals(8, batch.servings)
        assertTrue(batch.preDilutionWaterMl > 140.0)
        assertTrue(batch.finalAbvPercent in 20.0..25.0)
        assertEquals(FreezerPourability.SLUSHY_CHILL_RISK, batch.freezerPourability)
    }

    @Test
    fun martini_batched_staysSilkyAtMinus18C() {
        val martini = SeedBarCatalog.librarySpecs.first { it.id == "spec_dry_martini" }
        val batch = BatchScalerEngine.scaleByServings(martini, servings = 6, includePreDilutionWater = true)
        assertEquals(FreezerPourability.FREEZER_SILKY_POUR, batch.freezerPourability)
    }

    @Test
    fun zeroProofSpec_maintainsZeroAbvAndZeroProofZone() {
        val verjusGimlet = SeedBarCatalog.librarySpecs.first { it.id == "spec_verjus_garden" }
        val thermo = CocktailThermodynamicsEngine.analyze(verjusGimlet)

        assertTrue(thermo.isZeroProof)
        assertEquals(0.0, thermo.postDilutionAbvPercent, 0.001)
        assertEquals(BalanceZone.ZERO_PROOF_CRISP, thermo.balanceZone)
    }

    @Test
    fun superJuiceCalculator_limeAndVerjusProduceAccurateAcidMass() {
        val lime = SuperJuiceCalculator.calculate(SuperJuiceCitrus.LIME, 60.0, 6.0)
        assertEquals(60.0 * 16.66, lime.waterMl, 0.5)
        assertTrue(lime.citricAcidGrams > lime.malicAcidGrams)
        assertEquals(0.0, lime.tartaricAcidGrams, 0.01)

        val verjus = SuperJuiceCalculator.calculate(SuperJuiceCitrus.VERJUS_FORTIFY, 500.0, 5.5)
        assertTrue(verjus.tartaricAcidGrams > 0.0)
        assertTrue(verjus.malicAcidGrams > 0.0)
    }

    @Test
    fun barMatcher_findsStarterMakeablesAndOneBottleUnlocks() {
        val results = BarMatcherEngine.matchAll(SeedBarCatalog.librarySpecs, SeedBarCatalog.starterBottles)
        val makeNow = results.filter { it.missingKeys.isEmpty() }
        val unlocks = BarMatcherEngine.oneBottleUnlocks(results)

        assertTrue(makeNow.size >= 5)
        assertTrue(makeNow.any { it.spec.isZeroProof })
        assertTrue(unlocks.isNotEmpty())
    }

    @Test
    fun csvSanitizer_guardsFormulaPrefixesAndQuotes() {
        assertEquals("\"'=SUM(A1:A2)\"", CsvSanitizer.escapeCell("=SUM(A1:A2)"))
        assertEquals("\"'+1+1\"", CsvSanitizer.escapeCell("+1+1"))
        assertEquals("\"'-cmd\"", CsvSanitizer.escapeCell("-cmd"))
        assertEquals("\"'@IMPORTXML\"", CsvSanitizer.escapeCell("@IMPORTXML"))
        assertEquals("\"Daiquiri \"\"Lab\"\"\"", CsvSanitizer.escapeCell("Daiquiri \"Lab\""))
    }

    @Test
    fun shareSheetParser_handlesTextJsonAndOversizedRejections() {
        val textRes = SpecTransferEngine.parseSharedInput(
            "Smoky Paper Plane\n1.5 oz Bourbon\n22 ml Aperol\n22 ml Lemon Juice\nShake",
        )
        assertTrue(textRes is SpecParseResult.Success)
        val parsed = (textRes as SpecParseResult.Success).spec
        assertEquals("Smoky Paper Plane", parsed.name)
        assertEquals(ShakeTechnique.SHAKEN, parsed.technique)
        assertEquals(3, parsed.ingredients.size)

        val daiquiri = SeedBarCatalog.librarySpecs.first { it.id == "spec_daiquiri" }
        val exportedJson = SpecTransferEngine.exportSpecAsJson(daiquiri)
        val jsonRes = SpecTransferEngine.parseSharedInput(exportedJson)
        assertTrue(jsonRes is SpecParseResult.Success)

        val oversized = "a".repeat(70 * 1024)
        val errRes = SpecTransferEngine.parseSharedInput(oversized)
        assertTrue(errRes is SpecParseResult.Error)
    }
}
