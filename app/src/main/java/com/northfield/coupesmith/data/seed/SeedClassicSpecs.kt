package com.northfield.coupesmith.data.seed

import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.ShakeTechnique

internal object SeedClassicSpecs {
    private val whiteRum = SeedChem(40.0, 0.0, 0.0, cost750 = 26.0)
    private val jamaicanRum = SeedChem(43.0, 0.0, 0.0, cost750 = 34.0)
    private val gin = SeedChem(45.0, 0.0, 0.0, cost750 = 32.0)
    private val bourbon = SeedChem(45.0, 0.0, 0.0, cost750 = 35.0)
    private val rye = SeedChem(50.0, 0.0, 0.0, cost750 = 36.0)
    private val tequila = SeedChem(40.0, 0.0, 0.0, cost750 = 38.0)
    private val cognac = SeedChem(40.0, 0.0, 0.0, cost750 = 48.0)
    private val vodka = SeedChem(40.0, 0.0, 0.0, cost750 = 24.0)
    private val campari = SeedChem(25.0, 24.0, 0.1, cost750 = 34.0)
    private val aperol = SeedChem(11.0, 27.0, 0.2, cost750 = 28.0)
    private val sweetVermouth = SeedChem(16.5, 14.5, 0.5, AcidProfile.TARTARIC, 22.0)
    private val dryVermouth = SeedChem(17.5, 4.0, 0.6, AcidProfile.TARTARIC, 22.0)
    private val cointreau = SeedChem(40.0, 25.0, 0.0, cost750 = 36.0)
    private val chartreuse = SeedChem(55.0, 25.0, 0.0, cost750 = 65.0)
    private val maraschino = SeedChem(32.0, 30.0, 0.0, cost750 = 38.0)
    private val nonino = SeedChem(35.0, 24.0, 0.0, cost750 = 52.0)
    private val coffeeLiq = SeedChem(20.0, 32.0, 0.0, cost750 = 30.0)
    private val espresso = SeedChem(0.0, 1.0, 0.5, cost750 = 10.0)
    private val lime = SeedChem(0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
    private val lemon = SeedChem(0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
    private val grapefruit = SeedChem(0.0, 9.0, 1.6, AcidProfile.CITRIC, 6.0)
    private val pineapple = SeedChem(0.0, 13.0, 0.7, AcidProfile.CITRIC, 6.0)
    private val simple = SeedChem(0.0, 50.0, 0.0, cost750 = 4.0)
    private val demerara = SeedChem(0.0, 66.0, 0.0, cost750 = 8.0)
    private val honey = SeedChem(0.0, 52.0, 0.0, cost750 = 12.0)
    private val ango = SeedChem(44.7, 5.0, 0.0, cost750 = 45.0)
    private val soda = SeedChem(0.0, 0.0, 0.2, cost750 = 2.0)

    val all: List<CocktailSpec> = listOf(
        CocktailSpec(
            id = "spec_daiquiri",
            name = "Daiquiri No. 1",
            styleTag = "Classic Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Chilled Coupe",
            notes = "Benchmark 8:3:2 balance — target ~10:1 Brix-to-Acid ratio after hard shake.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("d1" to "white_rum", "White Rum", IngredientCategory.SPIRIT, 60.0, whiteRum),
                seedIng("d2" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 22.5, lime),
                seedIng("d3" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 17.5, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_negroni",
            name = "Classic Negroni",
            styleTag = "Bitter Stirred",
            technique = ShakeTechnique.STIRRED,
            glassware = "Double Rocks",
            notes = "Equal-parts Italian bitter classic; ideal for freezer-door batching with 24% water.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("n1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 30.0, gin),
                seedIng("n2" to "campari", "Campari", IngredientCategory.LIQUEUR, 30.0, campari),
                seedIng(

                    "n3" to "sweet_vermouth",
                    "Sweet Vermouth",
                    IngredientCategory.FORTIFIED_WINE,
                    30.0,
                    sweetVermouth,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_whiskey_sour",
            name = "Boston Bourbon Sour",
            styleTag = "Classic Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Balanced bourbon backbone against bright citric acid.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("w1" to "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 60.0, bourbon),
                seedIng("w2" to "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 25.0, lemon),
                seedIng("w3" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 20.0, simple),
                seedIng(
                    "w4" to "angostura_bitters",
                    "Angostura Bitters",
                    IngredientCategory.BITTERS_MODIFIER,
                    2.0,
                    ango,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_gimlet",
            name = "London Dry Gimlet",
            styleTag = "Citrus Coupe",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Clean juniper lift with crisp lime acidity.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("g1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 60.0, gin),
                seedIng("g2" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 22.5, lime),
                seedIng("g3" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 18.0, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_manhattan",
            name = "2:1 Rye Manhattan",
            styleTag = "Spirit-Forward",
            technique = ShakeTechnique.STIRRED,
            glassware = "Nick & Nora",
            notes = "Silky stirred rye and vermouth; prime freezer-door batching spec.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("m1" to "rye_whiskey", "100-Proof Rye Whiskey", IngredientCategory.SPIRIT, 60.0, rye),
                seedIng(
                    "m2" to "sweet_vermouth",
                    "Sweet Vermouth",
                    IngredientCategory.FORTIFIED_WINE,
                    30.0,
                    sweetVermouth,
                ),
                seedIng(
                    "m3" to "angostura_bitters",
                    "Angostura Bitters",
                    IngredientCategory.BITTERS_MODIFIER,
                    2.0,
                    ango,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_boulevardier",
            name = "Bourbon Boulevardier",
            styleTag = "Bitter Stirred",
            technique = ShakeTechnique.STIRRED,
            glassware = "Rocks",
            notes = "Warming oak spice meets bitter gentian and vermouth.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("bv1" to "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 45.0, bourbon),
                seedIng("bv2" to "campari", "Campari", IngredientCategory.LIQUEUR, 30.0, campari),
                seedIng(

                    "bv3" to "sweet_vermouth",
                    "Sweet Vermouth",
                    IngredientCategory.FORTIFIED_WINE,
                    30.0,
                    sweetVermouth,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_margarita",
            name = "Tommy's / Cointreau Margarita",
            styleTag = "Agave Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Bright blanco agave sharpened with Cointreau and lime.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("mg1" to "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, 55.0, tequila),
                seedIng("mg2" to "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 22.5, cointreau),
                seedIng("mg3" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 25.0, lime),
                seedIng("mg4" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 7.5, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_last_word",
            name = "The Last Word",
            styleTag = "Equal-Parts Herbal",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Precision four-way equal parts: herbal, tart, nutty, juniper.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("lw1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 22.5, gin),
                seedIng("lw2" to "green_chartreuse", "Green Chartreuse", IngredientCategory.LIQUEUR, 22.5, chartreuse),
                seedIng("lw3" to "maraschino", "Maraschino Liqueur", IngredientCategory.LIQUEUR, 22.5, maraschino),
                seedIng("lw4" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 22.5, lime),
            ),
        ),
        CocktailSpec(
            id = "spec_paper_plane",
            name = "Paper Plane",
            styleTag = "Modern Equal-Parts",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Bourbon, Aperol, Nonino, and lemon at crisp equilibrium.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("pp1" to "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 22.5, bourbon),
                seedIng("pp2" to "aperol", "Aperol", IngredientCategory.LIQUEUR, 22.5, aperol),
                seedIng("pp3" to "amaro_nonino", "Amaro Nonino", IngredientCategory.LIQUEUR, 22.5, nonino),
                seedIng("pp4" to "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 22.5, lemon),
            ),
        ),
        CocktailSpec(
            id = "spec_bees_knees",
            name = "Bee's Knees",
            styleTag = "Honey Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Floral honey richness tempered with brisk lemon acid.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("bk1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 60.0, gin),
                seedIng("bk2" to "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 22.5, lemon),
                seedIng("bk3" to "honey_syrup", "2:1 Honey Syrup", IngredientCategory.SYRUP_SUGAR, 20.0, honey),
            ),
        ),
        CocktailSpec(
            id = "spec_sidecar",
            name = "Parisian Sidecar",
            styleTag = "Cognac Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Dry Cognac sour relying on orange liqueur for sweetness.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("sc1" to "cognac", "VSOP Cognac", IngredientCategory.SPIRIT, 55.0, cognac),
                seedIng("sc2" to "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 25.0, cointreau),
                seedIng("sc3" to "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 22.5, lemon),
            ),
        ),
        CocktailSpec(
            id = "spec_old_fashioned",
            name = "Demerara Old Fashioned",
            styleTag = "Spirit-Forward",
            technique = ShakeTechnique.STIRRED,
            glassware = "Rocks",
            notes = "Velvety 2:1 demerara cushions 45% bourbon over a single clear cube.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("of1" to "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 60.0, bourbon),
                seedIng("of2" to "demerara_syrup", "2:1 Demerara Syrup", IngredientCategory.SYRUP_SUGAR, 7.5, demerara),
                seedIng(
                    "of3" to "angostura_bitters",
                    "Angostura Bitters",
                    IngredientCategory.BITTERS_MODIFIER,
                    2.0,
                    ango,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_jungle_bird",
            name = "Jungle Bird",
            styleTag = "Bitter Tropical",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Rocks",
            notes = "Funky Jamaican rum and bitter Campari rounded by pineapple Brix.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("jb1" to "jamaican_rum", "Aged Jamaican Rum", IngredientCategory.SPIRIT, 45.0, jamaicanRum),
                seedIng("jb2" to "campari", "Campari", IngredientCategory.LIQUEUR, 22.5, campari),
                seedIng("jb3" to "pineapple_juice", "Pineapple Juice", IngredientCategory.CITRUS_ACID, 45.0, pineapple),
                seedIng("jb4" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 15.0, lime),
                seedIng(
                    "jb5" to "demerara_syrup",
                    "2:1 Demerara Syrup",
                    IngredientCategory.SYRUP_SUGAR,
                    10.0,
                    demerara,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_paloma",
            name = "Crisp Grapefruit Paloma",
            styleTag = "Agave Highball",
            technique = ShakeTechnique.BUILT_ON_ROCKS,
            glassware = "Highball",
            notes = "Bright grapefruit & lime lengthened with crisp soda.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("pa1" to "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, 50.0, tequila),
                seedIng(
                    "pa2" to "grapefruit_juice",
                    "Ruby Grapefruit Juice",
                    IngredientCategory.CITRUS_ACID,
                    45.0,
                    grapefruit,
                ),
                seedIng("pa3" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 15.0, lime),
                seedIng("pa4" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 12.0, simple),
                seedIng("pa5" to "soda_water", "Chilled Club Soda", IngredientCategory.MIXER_CARBONATED, 60.0, soda),
            ),
        ),
        CocktailSpec(
            id = "spec_dry_martini",
            name = "5:1 Dry Gin Martini",
            styleTag = "Spirit-Forward",
            technique = ShakeTechnique.STIRRED,
            glassware = "Chilled Coupe",
            notes = "High-proof stirred benchmark; silky at -18C freezer-door storage.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("dm1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 62.5, gin),
                seedIng(
                    "dm2" to "dry_vermouth",
                    "Dry French Vermouth",
                    IngredientCategory.FORTIFIED_WINE,
                    12.5,
                    dryVermouth,
                ),
            ),
        ),
        CocktailSpec(
            id = "spec_espresso_martini",
            name = "Lab Espresso Martini",
            styleTag = "Velvet Foam",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Hard shake creates stable crema foam; adjust syrup Brix to coffee roast.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("em1" to "vodka", "Grain Vodka", IngredientCategory.SPIRIT, 50.0, vodka),
                seedIng("em2" to "coffee_liqueur", "Craft Coffee Liqueur", IngredientCategory.LIQUEUR, 22.5, coffeeLiq),
                seedIng(
                    "em3" to "espresso",
                    "Double Ristretto Espresso",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    30.0,
                    espresso,
                ),
                seedIng("em4" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 7.5, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_hemingway",
            name = "Hemingway Daiquiri",
            styleTag = "Tart Citrus",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Dual-acid lime and ruby grapefruit smoothed by maraschino cherry pit.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("hm1" to "white_rum", "White Rum", IngredientCategory.SPIRIT, 60.0, whiteRum),
                seedIng(
                    "hm2" to "grapefruit_juice",
                    "Ruby Grapefruit Juice",
                    IngredientCategory.CITRUS_ACID,
                    22.5,
                    grapefruit,
                ),
                seedIng("hm3" to "lime_juice", "Fresh Lime Juice", IngredientCategory.CITRUS_ACID, 20.0, lime),
                seedIng("hm4" to "maraschino", "Maraschino Liqueur", IngredientCategory.LIQUEUR, 15.0, maraschino),
                seedIng("hm5" to "simple_syrup", "1:1 Simple Syrup", IngredientCategory.SYRUP_SUGAR, 7.5, simple),
            ),
        ),
        CocktailSpec(
            id = "spec_corpse_reviver",
            name = "Corpse Reviver No. 2",
            styleTag = "Equal-Parts Coupe",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Bright citrus-aperitif equal parts with dry aromatic finish.",
            isZeroProof = false,
            ingredients = listOf(
                seedIng("cr1" to "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 22.5, gin),
                seedIng("cr2" to "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 22.5, cointreau),
                seedIng("cr3" to "dry_vermouth", "Dry Vermouth", IngredientCategory.FORTIFIED_WINE, 22.5, dryVermouth),
                seedIng("cr4" to "lemon_juice", "Fresh Lemon Juice", IngredientCategory.CITRUS_ACID, 22.5, lemon),
            ),
        ),
    )
}
