package com.northfield.coupesmith.data.seed

import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec

object SeedBarCatalog {
    val starterBottles: List<BarBottle> get() = SeedBottles.all
    val librarySpecs: List<CocktailSpec> get() = SeedClassicSpecs.all + SeedZeroProofSpecs.all
}
