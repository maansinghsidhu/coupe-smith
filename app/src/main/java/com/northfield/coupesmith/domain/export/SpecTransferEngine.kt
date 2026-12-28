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
        val firstRaw = raw.firstOrNull()
        val firstTrimmed = raw.trimStart().firstOrNull()
        val guarded = if (firstRaw in dangerousPrefixes || firstTrimmed in dangerousPrefixes) {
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

    private data class IngredientPreset(
        val keywords: List<String>,
        val category: IngredientCategory,
        val abv: Double,
        val brix: Double,
        val ta: Double,
        val acid: AcidProfile = AcidProfile.NONE,
    )

    private val presets = listOf(
        IngredientPreset(listOf("lime"), IngredientCategory.CITRUS_ACID, 0.0, 8.0, 6.0, AcidProfile.CITRIC),
        IngredientPreset(listOf("lemon"), IngredientCategory.CITRUS_ACID, 0.0, 8.0, 5.8, AcidProfile.CITRIC),
        IngredientPreset(listOf("grapefruit"), IngredientCategory.CITRUS_ACID, 0.0, 9.0, 1.6, AcidProfile.CITRIC),
        IngredientPreset(listOf("verjus"), IngredientCategory.VERJUS_ZERO_PROOF, 0.0, 7.5, 1.4, AcidProfile.TARTARIC),
        IngredientPreset(listOf("rich", "2:1", "demerara"), IngredientCategory.SYRUP_SUGAR, 0.0, 66.0, 0.0),
        IngredientPreset(listOf("syrup", "honey", "agave"), IngredientCategory.SYRUP_SUGAR, 0.0, 50.0, 0.0),
        IngredientPreset(listOf("vermouth"), IngredientCategory.FORTIFIED_WINE, 16.5, 14.0, 0.5, AcidProfile.TARTARIC),
        IngredientPreset(
            listOf("campari", "aperol", "liqueur", "cointreau", "chartreuse", "amaro"),
            IngredientCategory.LIQUEUR,
            28.0,
            26.0,
            0.1,
        ),
        IngredientPreset(listOf("bitters"), IngredientCategory.BITTERS_MODIFIER, 44.7, 5.0, 0.0),
        IngredientPreset(listOf("soda", "tonic", "water"), IngredientCategory.MIXER_CARBONATED, 0.0, 0.0, 0.2),
        IngredientPreset(
            listOf("zero", "non-alcoholic", "botanical"),
            IngredientCategory.VERJUS_ZERO_PROOF,
            0.0,
            4.0,
            0.3,
        ),
    )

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
                appendLine(String.format(Locale.US, "- %.1f mL Chilled Pre-Dilution Water", batch.preDilutionWaterMl))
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
        return when {
            trimmed.isEmpty() -> SpecParseResult.Error("Shared spec text is empty.")
            trimmed.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES ->
                SpecParseResult.Error("Shared payload exceeds 64 KB safety limit.")
            else -> {
                val jsonSpec = if (trimmed.startsWith("{")) decodeJsonSpec(trimmed) else null
                if (jsonSpec != null) SpecParseResult.Success(jsonSpec) else parsePlainTextRecipe(trimmed)
            }
        }
    }

    private fun decodeJsonSpec(trimmed: String): CocktailSpec? {
        val decoded = runCatching {
            json.decodeFromString<SharedSpecPayload>(trimmed).spec
        }.recoverCatching {
            json.decodeFromString<CocktailSpec>(trimmed)
        }.getOrNull()
        return if (decoded == null || decoded.ingredients.isEmpty()) {
            null
        } else {
            val safeIngredients = decoded.ingredients.take(MAX_INGREDIENTS).map { ing ->
                ing.copy(
                    id = ing.id.ifBlank { UUID.randomUUID().toString() },
                    name = ing.name.take(80).ifBlank { "Ingredient" },
                    volumeMl = ing.volumeMl.coerceIn(0.5, 500.0),
                    abvPercent = ing.abvPercent.coerceIn(0.0, 100.0),
                    brix = ing.brix.coerceIn(0.0, 90.0),
                    titratableAcidPercent = ing.titratableAcidPercent.coerceIn(0.0, 20.0),
                    costPer750MlUsd = ing.costPer750MlUsd.coerceIn(0.0, 5000.0),
                )
            }
            decoded.copy(
                id = UUID.randomUUID().toString(),
                name = decoded.name.take(80).ifBlank { "Imported Spec" },
                styleTag = decoded.styleTag.take(40),
                glassware = decoded.glassware.take(40),
                notes = decoded.notes.take(240),
                iceWetnessFactor = decoded.iceWetnessFactor.coerceIn(0.75, 1.25),
                explicitWaterMl = decoded.explicitWaterMl.coerceIn(0.0, 500.0),
                isCustom = true,
                ingredients = safeIngredients,
            )
        }
    }

    private fun parsePlainTextRecipe(text: String): SpecParseResult {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val lineRegex = Regex(
            """^[-*]?\s*(\d+(?:\.\d+)?)\s*(ml|mL|oz|cl|dash|dashes)\s+(.+)$""",
            RegexOption.IGNORE_CASE,
        )
        val parsedIngredients = mutableListOf<IngredientInput>()
        var title = "Imported Spec"
        val technique = detectTechnique(lines)

        lines.forEachIndexed { index, line ->
            val match = lineRegex.find(line)
            if (match != null && parsedIngredients.size < MAX_INGREDIENTS) {
                parsedIngredients += buildMatchedIngredient(match)
            } else if (index == 0 && !line.startsWith("-") && line.length in 2..60) {
                title = line.substringBefore("(").trim()
            }
        }

        return if (parsedIngredients.isEmpty()) {
            SpecParseResult.Error("Could not detect ingredient quantities (use e.g. '45 ml Gin').")
        } else {
            val isZp = parsedIngredients.all { it.abvPercent < 0.5 }
            SpecParseResult.Success(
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
    }

    private fun detectTechnique(lines: List<String>): ShakeTechnique {
        val joined = lines.joinToString(" ").lowercase(Locale.US)
        return when {
            joined.contains("stir") -> ShakeTechnique.STIRRED
            joined.contains("built") || joined.contains("highball") -> ShakeTechnique.BUILT_ON_ROCKS
            joined.contains("neat") || joined.contains("batch") -> ShakeTechnique.NEAT_OR_BATCHED
            else -> ShakeTechnique.SHAKEN
        }
    }

    private fun buildMatchedIngredient(match: MatchResult): IngredientInput {
        val qty = match.groupValues[1].toDoubleOrNull() ?: 0.0
        val unit = match.groupValues[2].lowercase(Locale.US)
        val label = match.groupValues[3].trim()
        val volMl = when (unit) {
            "oz" -> CocktailThermodynamicsEngine.ozToMl(qty)
            "cl" -> qty * 10.0
            "dash", "dashes" -> qty * 0.9
            else -> qty
        }.coerceIn(0.5, 500.0)
        return inferIngredient(label, volMl)
    }

    private fun inferIngredient(name: String, volumeMl: Double): IngredientInput {
        val lower = name.lowercase(Locale.US)
        val preset = presets.firstOrNull { p -> p.keywords.any { kw -> lower.contains(kw) } }
        return IngredientInput(
            id = UUID.randomUUID().toString(),
            ingredientKey = BarMatcherEngine.canonicalKey(name),
            name = name,
            category = preset?.category ?: IngredientCategory.SPIRIT,
            volumeMl = volumeMl,
            abvPercent = preset?.abv ?: 40.0,
            brix = preset?.brix ?: 0.0,
            titratableAcidPercent = preset?.ta ?: 0.0,
            acidProfile = preset?.acid ?: AcidProfile.NONE,
        )
    }
}
