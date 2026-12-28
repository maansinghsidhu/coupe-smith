package com.northfield.coupesmith.domain.export

import com.northfield.coupesmith.domain.engine.BarMatcherEngine
import com.northfield.coupesmith.domain.engine.BatchScalerEngine
import com.northfield.coupesmith.domain.engine.CocktailThermodynamicsEngine
import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID

object CsvSanitizer {
    private val dangerousPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val trimmedLeading = raw.trimStart()
        val guarded = if (
            raw.isNotEmpty() &&
            (raw[0] in dangerousPrefixes || (trimmedLeading.isNotEmpty() && trimmedLeading[0] in dangerousPrefixes))
        ) {
            "'$raw"
        } else {
            raw
        }
        val escaped = guarded.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

@Serializable
data class SharedSpecPayload(
    val format: String = "coupesmith_spec_v1",
    val spec: CocktailSpec,
)

sealed interface SpecParseResult {
    data class Success(val spec: CocktailSpec) : SpecParseResult
    data class Error(val reason: String) : SpecParseResult
}

object SpecTransferEngine {

    private const val MAX_IMPORT_BYTES = 64 * 1024
    private const val MAX_INGREDIENTS = 24

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun exportSpecAsJson(spec: CocktailSpec): String =
        json.encodeToString(SharedSpecPayload(spec = spec))

    fun exportSpecAsTextCard(spec: CocktailSpec, servings: Int = 1): String {
        val thermo = CocktailThermodynamicsEngine.analyze(spec)
        val batch = BatchScalerEngine.scaleByServings(spec, servings)
        return buildString {
            appendLine("${spec.name} (${spec.styleTag})")
            appendLine("Technique: ${spec.technique.name} | Glass: ${spec.glassware}")
            appendLine(
                String.format(
                    Locale.US,
                    "Post-Dilution: %.1f%% ABV | Dilution: %.1f%% | Sugar: %.1f Bx | Acid: %.2f%% TA",
                    thermo.postDilutionAbvPercent,
                    thermo.predictedDilutionPercent,
                    thermo.finalBrix,
                    thermo.finalAcidPercent,
                ),
            )
            appendLine("--- Ingredients (${batch.servings}x) ---")
            batch.lines.forEach { line ->
                appendLine(String.format(Locale.US, "- %.1f mL (%.2f oz) %s", line.batchMl, line.batchOz, line.name))
            }
            if (batch.preDilutionWaterMl > 0.0) {
                appendLine(
                    String.format(
                        Locale.US,
                        "- %.1f mL Chilled Pre-Dilution Water",
                        batch.preDilutionWaterMl,
                    ),
                )
            }
            if (spec.notes.isNotBlank()) {
                appendLine("Notes: ${spec.notes}")
            }
        }.trim()
    }

    fun exportSpecsAsCsv(specs: List<CocktailSpec>): String = buildString {
        appendLine("Name,Style,Technique,ZeroProof,PreABV%,Dilution%,PostABV%,FinalBrix,FinalAcid%,Ingredients")
        specs.forEach { spec ->
            val t = CocktailThermodynamicsEngine.analyze(spec)
            val ingSummary = spec.ingredients.joinToString("; ") {
                String.format(Locale.US, "%.1fmL %s", it.volumeMl, it.name)
            }
            val cells = listOf(
                CsvSanitizer.escapeCell(spec.name),
                CsvSanitizer.escapeCell(spec.styleTag),
                CsvSanitizer.escapeCell(spec.technique.name),
                CsvSanitizer.escapeCell(t.isZeroProof.toString()),
                CsvSanitizer.escapeCell(String.format(Locale.US, "%.1f", t.preDilutionAbvPercent)),
                CsvSanitizer.escapeCell(String.format(Locale.US, "%.1f", t.predictedDilutionPercent)),
                CsvSanitizer.escapeCell(String.format(Locale.US, "%.1f", t.postDilutionAbvPercent)),
                CsvSanitizer.escapeCell(String.format(Locale.US, "%.1f", t.finalBrix)),
                CsvSanitizer.escapeCell(String.format(Locale.US, "%.2f", t.finalAcidPercent)),
                CsvSanitizer.escapeCell(ingSummary),
            )
            appendLine(cells.joinToString(","))
        }
    }

    fun parseSharedInput(raw: String): SpecParseResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return SpecParseResult.Error("Shared spec text is empty.")
        }
        if (trimmed.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return SpecParseResult.Error("Shared payload exceeds 64 KB safety limit.")
        }
        if (trimmed.startsWith("{")) {
            val decoded = runCatching {
                json.decodeFromString<SharedSpecPayload>(trimmed).spec
            }.recoverCatching {
                json.decodeFromString<CocktailSpec>(trimmed)
            }.getOrNull()

            if (decoded != null && decoded.ingredients.isNotEmpty()) {
                val safeIngredients = decoded.ingredients.take(MAX_INGREDIENTS).map { ing ->
                    ing.copy(
                        id = ing.id.ifBlank { UUID.randomUUID().toString() },
                        volumeMl = ing.volumeMl.coerceIn(0.5, 500.0),
                        abvPercent = ing.abvPercent.coerceIn(0.0, 100.0),
                        brix = ing.brix.coerceIn(0.0, 90.0),
                        titratableAcidPercent = ing.titratableAcidPercent.coerceIn(0.0, 20.0),
                    )
                }
                val spec = decoded.copy(
                    id = UUID.randomUUID().toString(),
                    isCustom = true,
                    ingredients = safeIngredients,
                )
                return SpecParseResult.Success(spec)
            }
        }
        return parsePlainTextRecipe(trimmed)
    }

    private fun parsePlainTextRecipe(text: String): SpecParseResult {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            return SpecParseResult.Error("No cocktail lines found.")
        }

        val lineRegex = Regex(
            """^[-*]?\s*(\d+(?:\.\d+)?)\s*(ml|mL|oz|cl|dash|dashes)\s+(.+)$""",
            RegexOption.IGNORE_CASE,
        )
        val parsedIngredients = mutableListOf<IngredientInput>()
        var title = "Imported Spec"
        var technique = ShakeTechnique.SHAKEN

        lines.forEachIndexed { index, line ->
            val lower = line.lowercase(Locale.US)
            when {
                lower.contains("stir") -> technique = ShakeTechnique.STIRRED
                lower.contains("built") || lower.contains("highball") -> technique = ShakeTechnique.BUILT_ON_ROCKS
                lower.contains("neat") || lower.contains("batch") -> technique = ShakeTechnique.NEAT_OR_BATCHED
            }
            val match = lineRegex.find(line)
            if (match != null && parsedIngredients.size < MAX_INGREDIENTS) {
                val qty = match.groupValues[1].toDoubleOrNull() ?: 0.0
                val unit = match.groupValues[2].lowercase(Locale.US)
                val label = match.groupValues[3].trim()
                val volMl = when (unit) {
                    "oz" -> CocktailThermodynamicsEngine.ozToMl(qty)
                    "cl" -> qty * 10.0
                    "dash", "dashes" -> qty * 0.9
                    else -> qty
                }.coerceIn(0.5, 500.0)
                parsedIngredients += inferIngredient(label, volMl)
            } else if (index == 0 && !line.startsWith("-") && line.length in 2..60) {
                title = line.substringBefore("(").trim()
            }
        }

        if (parsedIngredients.isEmpty()) {
            return SpecParseResult.Error("Could not detect ingredient quantities (use e.g. '45 ml Gin').")
        }

        val isZp = parsedIngredients.all { it.abvPercent < 0.5 }
        return SpecParseResult.Success(
            CocktailSpec(
                id = UUID.randomUUID().toString(),
                name = title,
                styleTag = if (isZp) "Zero-Proof Import" else "Imported Craft",
                technique = technique,
                glassware = if (technique == ShakeTechnique.BUILT_ON_ROCKS) "Highball" else "Coupe",
                notes = "Imported via Android Share Sheet",
                isZeroProof = isZp,
                isCustom = true,
                ingredients = parsedIngredients,
            ),
        )
    }

    private fun inferIngredient(name: String, volumeMl: Double): IngredientInput {
        val lower = name.lowercase(Locale.US)
        val (cat, abv, brix, ta, acid) = when {
            lower.contains("lime") -> Quint(IngredientCategory.CITRUS_ACID, 0.0, 8.0, 6.0, AcidProfile.CITRIC)
            lower.contains("lemon") -> Quint(IngredientCategory.CITRUS_ACID, 0.0, 8.0, 5.8, AcidProfile.CITRIC)
            lower.contains("grapefruit") -> Quint(IngredientCategory.CITRUS_ACID, 0.0, 9.0, 1.6, AcidProfile.CITRIC)
            lower.contains("verjus") -> Quint(IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 7.5, 1.4, AcidProfile.TARTARIC)
            lower.contains("rich") || lower.contains("2:1") || lower.contains("demerara") ->
                Quint(IngredientCategory.SYRUP_SUGAR, 0.0, 66.0, 0.0, AcidProfile.NONE)
            lower.contains("syrup") || lower.contains("honey") || lower.contains("agave") ->
                Quint(IngredientCategory.SYRUP_SUGAR, 0.0, 50.0, 0.0, AcidProfile.NONE)
            lower.contains("vermouth") ->
                Quint(IngredientCategory.FORTIFIED_WINE, 16.5, 14.0, 0.5, AcidProfile.TARTARIC)
            lower.contains("campari") || lower.contains("aperol") || lower.contains("liqueur") ||
                lower.contains("cointreau") || lower.contains("chartreuse") || lower.contains("amaro") ->
                Quint(IngredientCategory.LIQUEUR, 28.0, 26.0, 0.1, AcidProfile.NONE)
            lower.contains("bitters") ->
                Quint(IngredientCategory.BITTERS_MODIFIER, 44.7, 5.0, 0.0, AcidProfile.NONE)
            lower.contains("soda") || lower.contains("tonic") || lower.contains("water") ->
                Quint(IngredientCategory.MIXER_CARBONATED, 0.0, 0.0, 0.2, AcidProfile.NONE)
            lower.contains("zero") || lower.contains("non-alcoholic") || lower.contains("botanical") ->
                Quint(IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 4.0, 0.3, AcidProfile.NONE)
            else -> Quint(IngredientCategory.SPIRIT, 40.0, 0.0, 0.0, AcidProfile.NONE)
        }
        return IngredientInput(
            id = UUID.randomUUID().toString(),
            ingredientKey = BarMatcherEngine.canonicalKey(name),
            name = name,
            category = cat,
            volumeMl = volumeMl,
            abvPercent = abv,
            brix = brix,
            titratableAcidPercent = ta,
            acidProfile = acid,
        )
    }

    private data class Quint(
        val cat: IngredientCategory,
        val abv: Double,
        val brix: Double,
        val ta: Double,
        val acid: AcidProfile,
    )
}
