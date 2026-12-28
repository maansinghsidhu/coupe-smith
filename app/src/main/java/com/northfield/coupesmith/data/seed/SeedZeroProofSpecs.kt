package com.northfield.coupesmith.data.seed

import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.ShakeTechnique

internal object SeedZeroProofSpecs {
    private val naBotanical = SeedChem(0.0, 1.0, 0.2, cost750 = 30.0)
    private val verjus = SeedChem(0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
    private val lime = SeedChem(0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
    private val lemon = SeedChem(0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
    private val simple = SeedChem(0.0, 50.0, 0.0, cost750 = 4.0)
    private val soda = SeedChem(0.0, 0.0, 0.2, cost750 = 2.0)
    private val naAperitif = SeedChem(0.0, 18.0, 0.4, cost750 = 32.0)
    private val cherryShrub = SeedChem(0.0, 36.0, 2.8, AcidProfile.MALIC, 18.0)
    private val ginger = SeedChem(0.0, 44.0, 0.3, cost750 = 14.0)
    private val grapefruit = SeedChem(0.0, 9.0, 1.6, AcidProfile.CITRIC, 6.0)

    val all: List<CocktailSpec> = listOf(
        CocktailSpec(
            id = "spec_verjus_garden",
            name = "Verjus Garden Gimlet",
            styleTag = "Zero-Proof Craft",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Zero-proof botanical sour balancing green verjus tartaric acidity with lime lift.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng(
                    "vg1",
                    "botanical_na_spirit",
                    "Botanical Garden NA Spirit",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    50.0,
                    naBotanical,
                ),
                seedIng("vg2", "verjus_blanc", "Verjus Blanc", IngredientCategory.VERJUS_ZERO_PROOF, 30.0, verjus),
                seedIng("vg3", "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 12.0, lime),
                seedIng("vg4", "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 16.0, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_verjus_spritz",
            name = "Botanical Verjus Highball",
            styleTag = "Zero-Proof Highball",
            technique = ShakeTechnique.BUILT_ON_ROCKS,
            glassware = "Highball",
            notes = "Crisp zero-proof aperitif built over clear spear ice.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng(
                    "vs1",
                    "botanical_na_spirit",
                    "Botanical Garden NA Spirit",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    45.0,
                    naBotanical,
                ),
                seedIng("vs2", "verjus_blanc", "Verjus Blanc", IngredientCategory.VERJUS_ZERO_PROOF, 35.0, verjus),
                seedIng("vs3", "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 10.0, lemon),
                seedIng("vs4", "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 14.0, simple),
                seedIng("vs5", "soda_water", "Chilled Club Soda", IngredientCategory.MIXER_CARBONATED, 60.0, soda),
            ),
        ),
        CocktailSpec(
            id = "spec_phony_negroni",
            name = "Zero-Proof Bitter Coupe",
            styleTag = "Zero-Proof Bitter",
            technique = ShakeTechnique.STIRRED,
            glassware = "Rocks",
            notes = "Bitter botanical NA aperitif anchored with verjus tannin and spice.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng(
                    "pn1",
                    "zero_proof_aperitif",
                    "Zero-Proof Bitter Aperitif",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    45.0,
                    naAperitif,
                ),
                seedIng(
                    "pn2",
                    "botanical_na_spirit",
                    "Botanical Garden NA Spirit",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    30.0,
                    naBotanical,
                ),
                seedIng("pn3", "verjus_blanc", "Verjus Blanc", IngredientCategory.VERJUS_ZERO_PROOF, 20.0, verjus),
            ),
        ),
        CocktailSpec(
            id = "spec_cherry_shrub_sour",
            name = "Tart Cherry Shrub Sour",
            styleTag = "Zero-Proof Shrub",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Vinegar-lifted stone fruit shrub balanced against lemon & botanicals.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng(
                    "cs1",
                    "botanical_na_spirit",
                    "Botanical Garden NA Spirit",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    45.0,
                    naBotanical,
                ),
                seedIng(
                    "cs2",
                    "cherry_shrub",
                    "Tart Cherry Shrub",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    30.0,
                    cherryShrub,
                ),
                seedIng("cs3", "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 15.0, lemon),
            ),
        ),
        CocktailSpec(
            id = "spec_ginger_verjus_mule",
            name = "Smoked Ginger Zero-Proof",
            styleTag = "Zero-Proof Highball",
            technique = ShakeTechnique.BUILT_ON_ROCKS,
            glassware = "Highball",
            notes = "Spicy cold-pressed ginger balanced by green verjus and lime.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng("gm1", "verjus_blanc", "Verjus Blanc", IngredientCategory.VERJUS_ZERO_PROOF, 45.0, verjus),
                seedIng("gm2", "ginger_syrup", "Pressed Ginger Syrup", IngredientCategory.SYRUP_SUGAR, 22.5, ginger),
                seedIng("gm3", "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 15.0, lime),
                seedIng("gm4", "soda_water", "Chilled Club Soda", IngredientCategory.MIXER_CARBONATED, 65.0, soda),
            ),
        ),
        CocktailSpec(
            id = "spec_grapefruit_verjus_spritz",
            name = "Ruby Verjus Spritz",
            styleTag = "Zero-Proof Aperitivo",
            technique = ShakeTechnique.BUILT_ON_ROCKS,
            glassware = "Wine / Spritz",
            notes = "Dry pink grapefruit & verjus bitter spritz with vibrant sparkling lift.",
            isZeroProof = true,
            ingredients = listOf(
                seedIng(
                    "gr1",
                    "zero_proof_aperitif",
                    "Zero-Proof Bitter Aperitif",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    40.0,
                    naAperitif,
                ),
                seedIng(
                    "gr2",
                    "grapefruit_juice",
                    "Ruby Grapefruit Juice",
                    IngredientCategory.CITRUS_ACID,
                    35.0,
                    grapefruit,
                ),
                seedIng("gr3", "verjus_blanc", "Verjus Blanc", IngredientCategory.VERJUS_ZERO_PROOF, 20.0, verjus),
                seedIng("gr4", "soda_water", "Chilled Club Soda", IngredientCategory.MIXER_CARBONATED, 60.0, soda),
            ),
        ),
    )
}
