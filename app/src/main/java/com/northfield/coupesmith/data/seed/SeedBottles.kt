package com.northfield.coupesmith.data.seed

import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput

internal data class SeedChem(
    val abv: Double,
    val brix: Double,
    val ta: Double,
    val acid: AcidProfile = AcidProfile.NONE,
    val cost750: Double = 24.0,
)

internal fun seedIng(
    idKey: Pair<String, String>,
    name: String,
    cat: IngredientCategory,
    ml: Double,
    chem: SeedChem,
) = IngredientInput(
    id = idKey.first,
    ingredientKey = idKey.second,
    name = name,
    category = cat,
    volumeMl = ml,
    abvPercent = chem.abv,
    brix = chem.brix,
    titratableAcidPercent = chem.ta,
    acidProfile = chem.acid,
    costPer750MlUsd = chem.cost750,
)

internal object SeedBottles {
    private fun bottle(
        idKey: Pair<String, String>,
        name: String,
        cat: IngredientCategory,
        chem: SeedChem,
        inStock: Boolean = false,
    ) = BarBottle(
        id = idKey.first,
        ingredientKey = idKey.second,
        name = name,
        category = cat,
        abvPercent = chem.abv,
        brix = chem.brix,
        titratableAcidPercent = chem.ta,
        isZeroProof = chem.abv < 0.5,
        inStock = inStock,
    )

    val all: List<BarBottle> = listOf(
        bottle(
            "b_gin" to "london_dry_gin",
            "London Dry Gin",
            IngredientCategory.SPIRIT,
            SeedChem(45.0, 0.0, 0.0),
            true,
        ),
        bottle("b_bourbon" to "bourbon", "Straight Bourbon", IngredientCategory.SPIRIT, SeedChem(45.0, 0.0, 0.0), true),
        bottle(
            "b_white_rum" to "white_rum",
            "White Cuban-Style Rum",
            IngredientCategory.SPIRIT,
            SeedChem(40.0, 0.0, 0.0),
            true,
        ),
        bottle("b_campari" to "campari", "Campari Bitter", IngredientCategory.LIQUEUR, SeedChem(25.0, 24.0, 0.0), true),
        bottle(
            "b_sweet_verm" to "sweet_vermouth",
            "Sweet Rosso Vermouth",
            IngredientCategory.FORTIFIED_WINE,
            SeedChem(16.5, 14.5, 0.5),
            true,
        ),
        bottle(
            "b_lime" to "lime_juice",
            "Fresh Lime / Super Juice",
            IngredientCategory.CITRUS_ACID,
            SeedChem(0.0, 8.0, 6.0),
            true,
        ),
        bottle(
            "b_lemon" to "lemon_juice",
            "Fresh Lemon / Super Juice",
            IngredientCategory.CITRUS_ACID,
            SeedChem(0.0, 8.0, 5.8),
            true,
        ),
        bottle(
            "b_simple" to "simple_syrup",
            "1:1 Simple Syrup",
            IngredientCategory.SYRUP_SUGAR,
            SeedChem(0.0, 50.0, 0.0),
            true,
        ),
        bottle(
            "b_ango" to "angostura_bitters",
            "Angostura Bitters",
            IngredientCategory.BITTERS_MODIFIER,
            SeedChem(44.7, 5.0, 0.0),
            true,
        ),
        bottle(
            "b_verjus" to "verjus_blanc",
            "Verjus Blanc (0.0%)",
            IngredientCategory.VERJUS_ZERO_PROOF,
            SeedChem(0.0, 7.5, 1.4),
            true,
        ),
        bottle(
            "b_botanical_na" to "botanical_na_spirit",
            "Botanical Garden NA Spirit",
            IngredientCategory.VERJUS_ZERO_PROOF,
            SeedChem(0.0, 1.0, 0.2),
            true,
        ),
        bottle(
            "b_soda" to "soda_water",
            "Chilled Club Soda",
            IngredientCategory.MIXER_CARBONATED,
            SeedChem(0.0, 0.0, 0.2),
            true,
        ),
        bottle("b_rye" to "rye_whiskey", "100-Proof Rye Whiskey", IngredientCategory.SPIRIT, SeedChem(50.0, 0.0, 0.0)),
        bottle("b_tequila" to "blanco_tequila", "Blanco Tequila", IngredientCategory.SPIRIT, SeedChem(40.0, 0.0, 0.0)),
        bottle(
            "b_cointreau" to "cointreau",
            "Cointreau / Triple Sec",
            IngredientCategory.LIQUEUR,
            SeedChem(40.0, 25.0, 0.0),
        ),
        bottle(
            "b_maraschino" to "maraschino",
            "Maraschino Liqueur",
            IngredientCategory.LIQUEUR,
            SeedChem(32.0, 30.0, 0.0),
        ),
        bottle(
            "b_chartreuse" to "green_chartreuse",
            "Green Chartreuse",
            IngredientCategory.LIQUEUR,
            SeedChem(55.0, 25.0, 0.0),
        ),
        bottle("b_aperol" to "aperol", "Aperol Aperitivo", IngredientCategory.LIQUEUR, SeedChem(11.0, 27.0, 0.0)),
        bottle("b_nonino" to "amaro_nonino", "Amaro Nonino", IngredientCategory.LIQUEUR, SeedChem(35.0, 24.0, 0.0)),
        bottle(
            "b_demerara" to "demerara_syrup",
            "2:1 Demerara Syrup",
            IngredientCategory.SYRUP_SUGAR,
            SeedChem(0.0, 66.0, 0.0),
        ),
        bottle("b_honey" to "honey_syrup", "2:1 Honey Syrup", IngredientCategory.SYRUP_SUGAR, SeedChem(0.0, 52.0, 0.0)),
        bottle("b_cognac" to "cognac", "VSOP Cognac", IngredientCategory.SPIRIT, SeedChem(40.0, 0.0, 0.0)),
        bottle(
            "b_jamaican_rum" to "jamaican_rum",
            "Aged Jamaican Rum",
            IngredientCategory.SPIRIT,
            SeedChem(43.0, 0.0, 0.0),
        ),
        bottle(
            "b_na_aperitif" to "zero_proof_aperitif",
            "Zero-Proof Bitter Aperitif",
            IngredientCategory.VERJUS_ZERO_PROOF,
            SeedChem(0.0, 18.0, 0.4),
        ),
        bottle(
            "b_cherry_shrub" to "cherry_shrub",
            "Tart Cherry Shrub",
            IngredientCategory.VERJUS_ZERO_PROOF,
            SeedChem(0.0, 36.0, 2.8),
        ),
        bottle(
            "b_ginger" to "ginger_syrup",
            "Pressed Ginger Syrup",
            IngredientCategory.SYRUP_SUGAR,
            SeedChem(0.0, 44.0, 0.3),
        ),
        bottle(
            "b_grapefruit" to "grapefruit_juice",
            "Ruby Grapefruit Juice",
            IngredientCategory.CITRUS_ACID,
            SeedChem(0.0, 9.0, 1.6),
        ),
        bottle(
            "b_pineapple" to "pineapple_juice",
            "Fresh Pineapple Juice",
            IngredientCategory.CITRUS_ACID,
            SeedChem(0.0, 13.0, 0.7),
        ),
        bottle(
            "b_dry_verm" to "dry_vermouth",
            "Dry French Vermouth",
            IngredientCategory.FORTIFIED_WINE,
            SeedChem(17.5, 4.0, 0.6),
        ),
        bottle("b_vodka" to "vodka", "Grain Vodka", IngredientCategory.SPIRIT, SeedChem(40.0, 0.0, 0.0)),
        bottle(
            "b_coffee" to "coffee_liqueur",
            "Craft Coffee Liqueur",
            IngredientCategory.LIQUEUR,
            SeedChem(20.0, 32.0, 0.0),
        ),
        bottle(
            "b_espresso" to "espresso",
            "Double Ristretto Espresso",
            IngredientCategory.VERJUS_ZERO_PROOF,
            SeedChem(0.0, 1.0, 0.5),
        ),
    )
}
