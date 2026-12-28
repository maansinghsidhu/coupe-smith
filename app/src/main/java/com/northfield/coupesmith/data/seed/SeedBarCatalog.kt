package com.northfield.coupesmith.data.seed

import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique

object SeedBarCatalog {

    private fun ing(
        id: String,
        key: String,
        name: String,
        cat: IngredientCategory,
        ml: Double,
        abv: Double,
        brix: Double,
        ta: Double,
        acid: AcidProfile = AcidProfile.NONE,
        cost750: Double = 24.0,
    ) = IngredientInput(
        id = id,
        ingredientKey = key,
        name = name,
        category = cat,
        volumeMl = ml,
        abvPercent = abv,
        brix = brix,
        titratableAcidPercent = ta,
        acidProfile = acid,
        costPer750MlUsd = cost750,
    )

    val starterBottles: List<BarBottle> = listOf(
        BarBottle("b_gin", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 45.0, inStock = true),
        BarBottle("b_bourbon", "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 45.0, inStock = true),
        BarBottle("b_white_rum", "white_rum", "White Cuban-Style Rum", IngredientCategory.SPIRIT, 40.0, inStock = true),
        BarBottle("b_campari", "campari", "Campari Bitter", IngredientCategory.LIQUEUR, 25.0, 24.0, inStock = true),
        BarBottle(
            "b_sweet_verm",
            "sweet_vermouth",
            "Sweet Rosso Vermouth",
            IngredientCategory.FORTIFIED_WINE,
            16.5,
            14.5,
            0.5,
            inStock = true,
        ),
        BarBottle(
            "b_lime", "lime_juice", "Fresh Lime / Super Juice",
                IngredientCategory.CITRUS_ACID, 0.0, 8.0, 6.0, inStock = true)
        ),
        BarBottle(
            "b_lemon", "lemon_juice", "Fresh Lemon / Super Juice",
                IngredientCategory.CITRUS_ACID, 0.0, 8.0, 5.8, inStock = true)
        ),
        BarBottle(
            "b_simple", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 0.0, 50.0, 0.0, inStock = true)
        ),
        BarBottle(
            "b_ango", "angostura_bitters", "Angostura Bitters",
                IngredientCategory.BITTERS_MODIFIER, 44.7, 5.0, 0.0, inStock = true)
        ),
        BarBottle(
            "b_verjus", "verjus_blanc", "Verjus Blanc (0.0%)",
                IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 7.5, 1.4, inStock = true)
        ),
        BarBottle(
            "b_botanical_na", "botanical_na_spirit", "Botanical Garden NA Spirit",
                IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 1.0, 0.2, inStock = true)
        ),
        BarBottle(
            "b_soda", "soda_water", "Chilled Club Soda",
                IngredientCategory.MIXER_CARBONATED, 0.0, 0.0, 0.2, inStock = true)
        ),
        // Unstocked bottles ready for 1-click toggle & 1-bottle-away recommendations
        BarBottle("b_rye", "rye_whiskey", "100-Proof Rye Whiskey", IngredientCategory.SPIRIT, 50.0, inStock = false),
        BarBottle("b_tequila", "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, 40.0, inStock = false),
        BarBottle(
            "b_cointreau", "cointreau", "Cointreau / Triple Sec",
                IngredientCategory.LIQUEUR, 40.0, 25.0, inStock = false)
        ),
        BarBottle(
            "b_maraschino", "maraschino", "Maraschino Liqueur", IngredientCategory.LIQUEUR, 32.0, 30.0, inStock = false)
        ),
        BarBottle(
            "b_chartreuse", "green_chartreuse", "Green Chartreuse",
                IngredientCategory.LIQUEUR, 55.0, 25.0, inStock = false)
        ),
        BarBottle("b_aperol", "aperol", "Aperol Aperitivo", IngredientCategory.LIQUEUR, 11.0, 27.0, inStock = false),
        BarBottle("b_nonino", "amaro_nonino", "Amaro Nonino", IngredientCategory.LIQUEUR, 35.0, 24.0, inStock = false),
        BarBottle(
            "b_demerara", "demerara_syrup", "2:1 Demerara Syrup",
                IngredientCategory.SYRUP_SUGAR, 0.0, 66.0, inStock = false)
        ),
        BarBottle(
            "b_honey", "honey_syrup", "2:1 Honey Syrup", IngredientCategory.SYRUP_SUGAR, 0.0, 52.0, inStock = false)
        ),
        BarBottle("b_cognac", "cognac", "VSOP Cognac", IngredientCategory.SPIRIT, 40.0, inStock = false),
        BarBottle(
            "b_jamaican_rum", "jamaican_rum", "Aged Jamaican Rum", IngredientCategory.SPIRIT, 43.0, inStock = false)
        ),
        BarBottle(
            "b_na_aperitif", "zero_proof_aperitif", "Zero-Proof Bitter Aperitif",
                IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 18.0, 0.4, inStock = false)
        ),
        BarBottle(
            "b_cherry_shrub", "cherry_shrub", "Tart Cherry Shrub",
                IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 36.0, 2.8, inStock = false)
        ),
        BarBottle(
            "b_ginger", "ginger_syrup", "Pressed Ginger Syrup",
                IngredientCategory.SYRUP_SUGAR, 0.0, 44.0, 0.3, inStock = false)
        ),
        BarBottle(
            "b_grapefruit", "grapefruit_juice", "Ruby Grapefruit Juice",
                IngredientCategory.CITRUS_ACID, 0.0, 9.0, 1.6, inStock = false)
        ),
        BarBottle(
            "b_pineapple", "pineapple_juice", "Fresh Pineapple Juice",
                IngredientCategory.CITRUS_ACID, 0.0, 13.0, 0.7, inStock = false)
        ),
        BarBottle(
            "b_dry_verm", "dry_vermouth", "Dry French Vermouth",
                IngredientCategory.FORTIFIED_WINE, 17.5, 4.0, 0.6, inStock = false)
        ),
        BarBottle("b_vodka", "vodka", "Grain Vodka", IngredientCategory.SPIRIT, 40.0, inStock = false),
        BarBottle(
            "b_coffee", "coffee_liqueur", "Craft Coffee Liqueur",
                IngredientCategory.LIQUEUR, 20.0, 32.0, inStock = false)
        ),
        BarBottle(
            "b_espresso", "espresso", "Double Ristretto Espresso",
                IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 1.0, 0.5, inStock = false)
        ),
    )

    val librarySpecs: List<CocktailSpec> = listOf(
        CocktailSpec(
            id = "spec_daiquiri",
            name = "Daiquiri No. 1",
            styleTag = "Classic Sour",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Chilled Coupe",
            notes = "Benchmark 8:3:2 balance — target ~10:1 Brix-to-Acid ratio after hard shake.",
            isZeroProof = false,
            ingredients = listOf(
                ing("d1", "white_rum", "White Rum", IngredientCategory.SPIRIT, 60.0, 40.0, 0.0, 0.0, cost750 = 26.0),
                ing(
            "d2", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "d3", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 17.5, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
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
                ing(
            "n1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 30.0, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing("n2", "campari", "Campari", IngredientCategory.LIQUEUR, 30.0, 25.0, 24.0, 0.1, cost750 = 34.0),
                ing(
            "n3", "sweet_vermouth", "Sweet Vermouth",
                IngredientCategory.FORTIFIED_WINE, 30.0, 16.5, 14.5, 0.5, AcidProfile.TARTARIC, 22.0)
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
                ing(
            "w1", "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 60.0, 45.0, 0.0, 0.0, cost750 = 35.0)
        ),
                ing(
            "w2", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 25.0, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "w3", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 20.0, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
                ing(
            "w4", "angostura_bitters", "Angostura Bitters",
                IngredientCategory.BITTERS_MODIFIER, 2.0, 44.7, 5.0, 0.0, cost750 = 45.0)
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
                ing(
            "g1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 60.0, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing(
            "g2", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "g3", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 18.0, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
            ),
        ),
        CocktailSpec(
            id = "spec_verjus_garden",
            name = "Verjus Garden Gimlet",
            styleTag = "Zero-Proof Craft",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Zero-proof botanical sour balancing green verjus tartaric acidity with lime lift.",
            isZeroProof = true,
            ingredients = listOf(
                ing(
            "vg1", "botanical_na_spirit", "Botanical Garden NA Spirit",
                IngredientCategory.VERJUS_ZERO_PROOF, 50.0, 0.0, 1.0, 0.2, cost750 = 30.0)
        ),
                ing(
            "vg2", "verjus_blanc", "Verjus Blanc",
                IngredientCategory.VERJUS_ZERO_PROOF, 30.0, 0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
        ),
                ing(
            "vg3", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 12.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "vg4", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 16.0, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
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
                ing(
            "vs1", "botanical_na_spirit", "Botanical Garden NA Spirit",
                IngredientCategory.VERJUS_ZERO_PROOF, 45.0, 0.0, 1.0, 0.2, cost750 = 30.0)
        ),
                ing(
            "vs2", "verjus_blanc", "Verjus Blanc",
                IngredientCategory.VERJUS_ZERO_PROOF, 35.0, 0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
        ),
                ing(
            "vs3", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 10.0, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "vs4", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 14.0, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
                ing(
            "vs5", "soda_water", "Chilled Club Soda",
                IngredientCategory.MIXER_CARBONATED, 60.0, 0.0, 0.0, 0.2, cost750 = 2.0)
        ),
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
                ing(
            "m1", "rye_whiskey", "100-Proof Rye Whiskey",
                IngredientCategory.SPIRIT, 60.0, 50.0, 0.0, 0.0, cost750 = 36.0)
        ),
                ing(
            "m2", "sweet_vermouth", "Sweet Vermouth",
                IngredientCategory.FORTIFIED_WINE, 30.0, 16.5, 14.5, 0.5, AcidProfile.TARTARIC, 22.0)
        ),
                ing(
            "m3", "angostura_bitters", "Angostura Bitters",
                IngredientCategory.BITTERS_MODIFIER, 2.0, 44.7, 5.0, 0.0, cost750 = 45.0)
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
                ing(
            "bv1", "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 45.0, 45.0, 0.0, 0.0, cost750 = 35.0)
        ),
                ing("bv2", "campari", "Campari", IngredientCategory.LIQUEUR, 30.0, 25.0, 24.0, 0.1, cost750 = 34.0),
                ing(
            "bv3", "sweet_vermouth", "Sweet Vermouth",
                IngredientCategory.FORTIFIED_WINE, 30.0, 16.5, 14.5, 0.5, AcidProfile.TARTARIC, 22.0)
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
                ing(
            "mg1", "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, 55.0, 40.0, 0.0, 0.0, cost750 = 38.0)
        ),
                ing("mg2", "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 22.5, 40.0, 25.0, 0.0, cost750 = 36.0),
                ing(
            "mg3", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 25.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "mg4", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 7.5, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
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
                ing(
            "lw1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 22.5, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing(
            "lw2", "green_chartreuse", "Green Chartreuse",
                IngredientCategory.LIQUEUR, 22.5, 55.0, 25.0, 0.0, cost750 = 65.0)
        ),
                ing(
            "lw3", "maraschino", "Maraschino Liqueur",
                IngredientCategory.LIQUEUR, 22.5, 32.0, 30.0, 0.0, cost750 = 38.0)
        ),
                ing(
            "lw4", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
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
                ing(
            "pp1", "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 22.5, 45.0, 0.0, 0.0, cost750 = 35.0)
        ),
                ing("pp2", "aperol", "Aperol", IngredientCategory.LIQUEUR, 22.5, 11.0, 27.0, 0.2, cost750 = 28.0),
                ing(
            "pp3", "amaro_nonino", "Amaro Nonino", IngredientCategory.LIQUEUR, 22.5, 35.0, 24.0, 0.0, cost750 = 52.0)
        ),
                ing(
            "pp4", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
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
                ing(
            "bk1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 60.0, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing(
            "bk2", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "bk3", "honey_syrup", "2:1 Honey Syrup",
                IngredientCategory.SYRUP_SUGAR, 20.0, 0.0, 52.0, 0.0, cost750 = 12.0)
        ),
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
                ing("sc1", "cognac", "VSOP Cognac", IngredientCategory.SPIRIT, 55.0, 40.0, 0.0, 0.0, cost750 = 48.0),
                ing("sc2", "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 25.0, 40.0, 25.0, 0.0, cost750 = 36.0),
                ing(
            "sc3", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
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
                ing(
            "of1", "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, 60.0, 45.0, 0.0, 0.0, cost750 = 35.0)
        ),
                ing(
            "of2", "demerara_syrup", "2:1 Demerara Syrup",
                IngredientCategory.SYRUP_SUGAR, 7.5, 0.0, 66.0, 0.0, cost750 = 8.0)
        ),
                ing(
            "of3", "angostura_bitters", "Angostura Bitters",
                IngredientCategory.BITTERS_MODIFIER, 2.0, 44.7, 5.0, 0.0, cost750 = 45.0)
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
                ing(
            "jb1", "jamaican_rum", "Aged Jamaican Rum", IngredientCategory.SPIRIT, 45.0, 43.0, 0.0, 0.0, cost750 = 34.0)
        ),
                ing("jb2", "campari", "Campari", IngredientCategory.LIQUEUR, 22.5, 25.0, 24.0, 0.1, cost750 = 34.0),
                ing(
            "jb3", "pineapple_juice", "Pineapple Juice",
                IngredientCategory.CITRUS_ACID, 45.0, 0.0, 13.0, 0.7, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "jb4", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 15.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "jb5", "demerara_syrup", "2:1 Demerara Syrup",
                IngredientCategory.SYRUP_SUGAR, 10.0, 0.0, 66.0, 0.0, cost750 = 8.0)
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
                ing(
            "pa1", "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, 50.0, 40.0, 0.0, 0.0, cost750 = 38.0)
        ),
                ing(
            "pa2", "grapefruit_juice", "Ruby Grapefruit Juice",
                IngredientCategory.CITRUS_ACID, 45.0, 0.0, 9.0, 1.6, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "pa3", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 15.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "pa4", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 12.0, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
                ing(
            "pa5", "soda_water", "Chilled Club Soda",
                IngredientCategory.MIXER_CARBONATED, 60.0, 0.0, 0.0, 0.2, cost750 = 2.0)
        ),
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
                ing(
            "dm1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 62.5, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing(
            "dm2", "dry_vermouth", "Dry French Vermouth",
                IngredientCategory.FORTIFIED_WINE, 12.5, 17.5, 4.0, 0.6, AcidProfile.TARTARIC, 22.0)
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
                ing("em1", "vodka", "Grain Vodka", IngredientCategory.SPIRIT, 50.0, 40.0, 0.0, 0.0, cost750 = 24.0),
                ing(
            "em2", "coffee_liqueur", "Craft Coffee Liqueur",
                IngredientCategory.LIQUEUR, 22.5, 20.0, 32.0, 0.0, cost750 = 30.0)
        ),
                ing(
            "em3", "espresso", "Double Ristretto Espresso",
                IngredientCategory.VERJUS_ZERO_PROOF, 30.0, 0.0, 1.0, 0.5, cost750 = 10.0)
        ),
                ing(
            "em4", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 7.5, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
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
                ing("hm1", "white_rum", "White Rum", IngredientCategory.SPIRIT, 60.0, 40.0, 0.0, 0.0, cost750 = 26.0),
                ing(
            "hm2", "grapefruit_juice", "Ruby Grapefruit Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 9.0, 1.6, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "hm3", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 20.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "hm4", "maraschino", "Maraschino Liqueur",
                IngredientCategory.LIQUEUR, 15.0, 32.0, 30.0, 0.0, cost750 = 38.0)
        ),
                ing(
            "hm5", "simple_syrup", "1:1 Simple Syrup",
                IngredientCategory.SYRUP_SUGAR, 7.5, 0.0, 50.0, 0.0, cost750 = 4.0)
        ),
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
                ing(
            "cr1", "london_dry_gin", "London Dry Gin", IngredientCategory.SPIRIT, 22.5, 45.0, 0.0, 0.0, cost750 = 32.0)
        ),
                ing("cr2", "cointreau", "Cointreau", IngredientCategory.LIQUEUR, 22.5, 40.0, 25.0, 0.0, cost750 = 36.0),
                ing(
            "cr3", "dry_vermouth", "Dry Vermouth",
                IngredientCategory.FORTIFIED_WINE, 22.5, 17.5, 4.0, 0.6, AcidProfile.TARTARIC, 22.0)
        ),
                ing(
            "cr4", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 22.5, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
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
                ing(
            "pn1", "zero_proof_aperitif", "Zero-Proof Bitter Aperitif",
                IngredientCategory.VERJUS_ZERO_PROOF, 45.0, 0.0, 18.0, 0.4, cost750 = 32.0)
        ),
                ing(
            "pn2", "botanical_na_spirit", "Botanical Garden NA Spirit",
                IngredientCategory.VERJUS_ZERO_PROOF, 30.0, 0.0, 1.0, 0.2, cost750 = 30.0)
        ),
                ing(
            "pn3", "verjus_blanc", "Verjus Blanc",
                IngredientCategory.VERJUS_ZERO_PROOF, 20.0, 0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
        ),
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
                ing(
            "cs1", "botanical_na_spirit", "Botanical Garden NA Spirit",
                IngredientCategory.VERJUS_ZERO_PROOF, 45.0, 0.0, 1.0, 0.2, cost750 = 30.0)
        ),
                ing(
            "cs2", "cherry_shrub", "Tart Cherry Shrub",
                IngredientCategory.VERJUS_ZERO_PROOF, 30.0, 0.0, 36.0, 2.8, AcidProfile.MALIC, 18.0)
        ),
                ing(
            "cs3", "lemon_juice", "Fresh Lemon Juice",
                IngredientCategory.CITRUS_ACID, 15.0, 0.0, 8.0, 5.8, AcidProfile.CITRIC, 6.0)
        ),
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
                ing(
            "gm1", "verjus_blanc", "Verjus Blanc",
                IngredientCategory.VERJUS_ZERO_PROOF, 45.0, 0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
        ),
                ing(
            "gm2", "ginger_syrup", "Pressed Ginger Syrup",
                IngredientCategory.SYRUP_SUGAR, 22.5, 0.0, 44.0, 0.3, cost750 = 14.0)
        ),
                ing(
            "gm3", "lime_juice", "Fresh Lime Juice",
                IngredientCategory.CITRUS_ACID, 15.0, 0.0, 8.0, 6.0, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "gm4", "soda_water", "Chilled Club Soda",
                IngredientCategory.MIXER_CARBONATED, 65.0, 0.0, 0.0, 0.2, cost750 = 2.0)
        ),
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
                ing(
            "gr1", "zero_proof_aperitif", "Zero-Proof Bitter Aperitif",
                IngredientCategory.VERJUS_ZERO_PROOF, 40.0, 0.0, 18.0, 0.4, cost750 = 32.0)
        ),
                ing(
            "gr2", "grapefruit_juice", "Ruby Grapefruit Juice",
                IngredientCategory.CITRUS_ACID, 35.0, 0.0, 9.0, 1.6, AcidProfile.CITRIC, 6.0)
        ),
                ing(
            "gr3", "verjus_blanc", "Verjus Blanc",
                IngredientCategory.VERJUS_ZERO_PROOF, 20.0, 0.0, 7.5, 1.4, AcidProfile.TARTARIC, 18.0)
        ),
                ing(
            "gr4", "soda_water", "Chilled Club Soda",
                IngredientCategory.MIXER_CARBONATED, 60.0, 0.0, 0.0, 0.2, cost750 = 2.0)
        ),
            ),
        ),
    )
}
