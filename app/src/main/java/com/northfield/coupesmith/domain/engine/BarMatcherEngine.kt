package com.northfield.coupesmith.domain.engine

import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.OneBottleUnlock
import com.northfield.coupesmith.domain.model.SpecMatchResult

object BarMatcherEngine {

    private val keyAliases: Map<String, Set<String>> = mapOf(
        "london_dry_gin" to setOf("gin", "dry_gin", "london_dry_gin"),
        "bourbon" to setOf("bourbon", "whiskey", "american_whiskey"),
        "rye_whiskey" to setOf("rye", "rye_whiskey", "whiskey"),
        "white_rum" to setOf("white_rum", "light_rum", "rum"),
        "jamaican_rum" to setOf("jamaican_rum", "dark_rum", "aged_rum"),
        "blanco_tequila" to setOf("tequila", "blanco_tequila"),
        "scotch_blended" to setOf("scotch", "scotch_blended"),
        "cognac" to setOf("cognac", "brandy"),
        "vodka" to setOf("vodka"),
        "campari" to setOf("campari", "red_bitter"),
        "aperol" to setOf("aperol"),
        "sweet_vermouth" to setOf("sweet_vermouth", "rosso_vermouth"),
        "dry_vermouth" to setOf("dry_vermouth"),
        "cointreau" to setOf("cointreau", "triple_sec", "orange_liqueur"),
        "maraschino" to setOf("maraschino"),
        "green_chartreuse" to setOf("green_chartreuse"),
        "amaro_nonino" to setOf("amaro_nonino", "amaro"),
        "amaro_montenegro" to setOf("amaro_montenegro", "amaro"),
        "coffee_liqueur" to setOf("coffee_liqueur", "kahlua"),
        "zero_proof_aperitif" to setOf("zero_proof_aperitif", "na_aperitif"),
        "botanical_na_spirit" to setOf("botanical_na_spirit", "na_gin", "na_spirit"),
        "verjus_blanc" to setOf("verjus_blanc", "verjus"),
        "lime_juice" to setOf("lime_juice", "lime", "lime_super_juice"),
        "lemon_juice" to setOf("lemon_juice", "lemon", "lemon_super_juice"),
        "grapefruit_juice" to setOf("grapefruit_juice", "grapefruit"),
        "pineapple_juice" to setOf("pineapple_juice", "pineapple"),
        "simple_syrup" to setOf("simple_syrup", "simple_1_1"),
        "demerara_syrup" to setOf("demerara_syrup", "rich_simple"),
        "honey_syrup" to setOf("honey_syrup"),
        "ginger_syrup" to setOf("ginger_syrup"),
        "cherry_shrub" to setOf("cherry_shrub"),
        "tamarind_syrup" to setOf("tamarind_syrup"),
        "angostura_bitters" to setOf("angostura_bitters", "aromatic_bitters"),
        "soda_water" to setOf("soda_water", "club_soda", "sparkling_water"),
        "espresso" to setOf("espresso", "cold_brew_concentrate"),
    )

    fun canonicalKey(raw: String): String {
        val norm = raw.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        return keyAliases.entries.firstOrNull { (_, aliases) -> norm in aliases }?.key ?: norm
    }

    fun matchAll(
        specs: List<CocktailSpec>,
        ownedBottles: List<BarBottle>,
    ): List<SpecMatchResult> {
        val ownedKeys = ownedBottles
            .filter { it.inStock }
            .map { canonicalKey(it.ingredientKey) }
            .toSet()

        return specs.map { spec ->
            val uniqueIngredients = spec.ingredients.distinctBy { canonicalKey(it.ingredientKey) }
            val missing = uniqueIngredients.filter { ing ->
                val key = canonicalKey(ing.ingredientKey)
                key !in ownedKeys
            }
            SpecMatchResult(
                spec = spec,
                matchedCount = uniqueIngredients.size - missing.size,
                totalRequiredCount = uniqueIngredients.size,
                missingKeys = missing.map { canonicalKey(it.ingredientKey) },
                missingNames = missing.map { it.name },
            )
        }.sortedWith(
            compareBy<SpecMatchResult> { it.missingKeys.size }
                .thenByDescending { it.matchedCount }
                .thenBy { it.spec.name },
        )
    }

    fun oneBottleUnlocks(matchResults: List<SpecMatchResult>): List<OneBottleUnlock> {
        val oneAway = matchResults.filter { it.missingKeys.size == 1 }
        return oneAway
            .groupBy { it.missingKeys.first() }
            .map { (key, results) ->
                OneBottleUnlock(
                    missingKey = key,
                    missingDisplayName = results.first().missingNames.first(),
                    unlockedSpecs = results.map { it.spec },
                )
            }
            .sortedByDescending { it.unlockedSpecs.size }
    }
}
