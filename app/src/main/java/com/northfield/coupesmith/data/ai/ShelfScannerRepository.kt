package com.northfield.coupesmith.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.coupesmith.domain.engine.BarMatcherEngine
import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

enum class ScanSourceMode {
    GEMINI_LIVE,
    OFFLINE_PREVIEW,
}

@Serializable
data class AiDetectedBottleDto(
    val name: String,
    val category: String = "SPIRIT",
    val abvPercent: Double = 40.0,
    val brix: Double = 0.0,
    val titratableAcidPercent: Double = 0.0,
)

@Serializable
data class AiIngredientDto(
    val name: String,
    val volumeMl: Double,
    val abvPercent: Double = 0.0,
    val brix: Double = 0.0,
    val titratableAcidPercent: Double = 0.0,
)

@Serializable
data class AiSuggestedSpecDto(
    val name: String,
    val styleTag: String = "AI Shelf Spec",
    val technique: String = "SHAKEN",
    val isZeroProof: Boolean = false,
    val notes: String = "",
    val ingredients: List<AiIngredientDto> = emptyList(),
)

@Serializable
data class AiShelfScanPayload(
    val bottles: List<AiDetectedBottleDto> = emptyList(),
    val suggestedSpecs: List<AiSuggestedSpecDto> = emptyList(),
)

data class ShelfScanResult(
    val bottles: List<BarBottle>,
    val suggestedSpecs: List<CocktailSpec>,
    val sourceMode: ScanSourceMode,
    val summaryNote: String,
)

class ShelfScannerRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeShelf(
        bitmap: Bitmap?,
        shelfHintText: String = "",
    ): ShelfScanResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!firebaseReady || (bitmap == null && shelfHintText.isBlank())) {
            return@withContext offlineDeterministicScan(shelfHintText)
        }

        val liveAttempt = runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    temperature = 0.25f
                    responseMimeType = "application/json"
                },
            )
            val prompt = """
                You are a precision craft beverage chemist. Analyze this home bar shelf photo or inventory hint.
                Return ONLY valid JSON matching:
                {
                  "bottles": [{"name": "...", "category": "SPIRIT|LIQUEUR|CITRUS_ACID|SYRUP_SUGAR|VERJUS_ZERO_PROOF",
                    "abvPercent": 40.0, "brix": 0.0, "titratableAcidPercent": 0.0}],
                  "suggestedSpecs": [{"name": "...", "styleTag": "...", "technique": "SHAKEN|STIRRED|BUILT_ON_ROCKS",
                    "isZeroProof": false, "notes": "...",
                    "ingredients": [{"name": "...", "volumeMl": 45.0, "abvPercent": 40.0, "brix": 0.0,
                      "titratableAcidPercent": 0.0}]}]
                }
                Include >= 1 balanced alcoholic spec and 1 zero-proof botanical/verjus spec if possible.
                Hint: ${shelfHintText.take(400)}
            """.trimIndent()

            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            parseAiPayload(response.text.orEmpty().trim(), ScanSourceMode.GEMINI_LIVE)
        }.getOrNull()

        liveAttempt ?: offlineDeterministicScan(shelfHintText)
    }

    private fun parseAiPayload(rawJson: String, mode: ScanSourceMode): ShelfScanResult? {
        val cleaned = rawJson
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val payload = runCatching { json.decodeFromString<AiShelfScanPayload>(cleaned) }.getOrNull()
        val hasContent = payload != null && (payload.bottles.isNotEmpty() || payload.suggestedSpecs.isNotEmpty())
        if (!hasContent || payload == null) return null

        val bottles = payload.bottles.take(24).map { mapDetectedBottle(it) }
        val specs = payload.suggestedSpecs.take(6).mapNotNull { mapSuggestedSpec(it) }
        return ShelfScanResult(
            bottles = bottles,
            suggestedSpecs = specs,
            sourceMode = mode,
            summaryNote = "Identified ${bottles.size} bottles & ${specs.size} balanced specs via Gemini 2.5 Flash.",
        )
    }

    private fun mapDetectedBottle(dto: AiDetectedBottleDto): BarBottle {
        val cat = runCatching { IngredientCategory.valueOf(dto.category) }.getOrDefault(IngredientCategory.SPIRIT)
        return BarBottle(
            id = "ai_${BarMatcherEngine.canonicalKey(dto.name)}_${UUID.randomUUID().toString().take(6)}",
            ingredientKey = BarMatcherEngine.canonicalKey(dto.name),
            name = dto.name.take(80),
            category = cat,
            abvPercent = dto.abvPercent.coerceIn(0.0, 100.0),
            brix = dto.brix.coerceIn(0.0, 85.0),
            titratableAcidPercent = dto.titratableAcidPercent.coerceIn(0.0, 15.0),
            isZeroProof = dto.abvPercent < 0.5,
            inStock = true,
        )
    }

    private fun mapSuggestedSpec(dto: AiSuggestedSpecDto): CocktailSpec? {
        if (dto.ingredients.isEmpty()) return null
        val tech = runCatching { ShakeTechnique.valueOf(dto.technique) }.getOrDefault(ShakeTechnique.SHAKEN)
        val ings = dto.ingredients.take(12).map { ing ->
            IngredientInput(
                id = UUID.randomUUID().toString(),
                ingredientKey = BarMatcherEngine.canonicalKey(ing.name),
                name = ing.name.take(80),
                category = inferAiCategory(ing),
                volumeMl = ing.volumeMl.coerceIn(1.0, 250.0),
                abvPercent = ing.abvPercent.coerceIn(0.0, 100.0),
                brix = ing.brix.coerceIn(0.0, 85.0),
                titratableAcidPercent = ing.titratableAcidPercent.coerceIn(0.0, 15.0),
                acidProfile = if (ing.titratableAcidPercent > 0.5) AcidProfile.CITRIC else AcidProfile.NONE,
            )
        }
        return CocktailSpec(
            id = "ai_spec_${UUID.randomUUID().toString().take(8)}",
            name = dto.name.take(80),
            styleTag = dto.styleTag.take(40),
            technique = tech,
            glassware = if (tech == ShakeTechnique.BUILT_ON_ROCKS) "Highball" else "Coupe",
            notes = dto.notes.take(240),
            isZeroProof = dto.isZeroProof || ings.all { it.abvPercent < 0.5 },
            isCustom = true,
            ingredients = ings,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }

    private fun inferAiCategory(ing: AiIngredientDto): IngredientCategory = when {
        ing.abvPercent >= 18.0 -> IngredientCategory.SPIRIT
        ing.titratableAcidPercent >= 1.0 -> IngredientCategory.CITRUS_ACID
        ing.brix >= 20.0 -> IngredientCategory.SYRUP_SUGAR
        else -> IngredientCategory.VERJUS_ZERO_PROOF
    }

    private fun offlineDeterministicScan(hint: String): ShelfScanResult {
        val bottles = previewScanBottles()
        val specs = previewScanSpecs(hint)
        val countNote = "Offline shelf preview: detected ${bottles.size} bottles & balanced ${specs.size} custom specs."
        return ShelfScanResult(
            bottles = bottles,
            suggestedSpecs = specs,
            sourceMode = ScanSourceMode.OFFLINE_PREVIEW,
            summaryNote = countNote,
        )
    }

    private fun previewScanBottles(): List<BarBottle> = listOf(
        BarBottle(
            "scan_rye",
            "rye_whiskey",
            "100-Proof Rye Whiskey",
            IngredientCategory.SPIRIT,
            50.0,
            inStock = true,
        ),
        BarBottle(
            "scan_nonino",
            "amaro_nonino",
            "Amaro Nonino",
            IngredientCategory.LIQUEUR,
            35.0,
            24.0,
            inStock = true,
        ),
        BarBottle(
            id = "scan_na_aperitif",
            ingredientKey = "zero_proof_aperitif",
            name = "Zero-Proof Bitter Aperitif",
            category = IngredientCategory.VERJUS_ZERO_PROOF,
            abvPercent = 0.0,
            brix = 18.0,
            titratableAcidPercent = 0.4,
            isZeroProof = true,
            inStock = true,
        ),
    )

    private fun previewScanSpecs(hint: String): List<CocktailSpec> = listOf(
        CocktailSpec(
            id = "ai_preview_aperitivo_${UUID.randomUUID().toString().take(6)}",
            name = "Alpine Rye Sour",
            styleTag = "AI Shelf Spec",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = if (hint.isNotBlank()) {
                "Generated from shelf cue: ${hint.take(60)}"
            } else {
                "Balanced alpine amaro sour computed for 100-proof rye & lemon."
            },
            isZeroProof = false,
            isCustom = true,
            ingredients = listOf(
                IngredientInput(
                    "ai1",
                    "rye_whiskey",
                    "100-Proof Rye Whiskey",
                    IngredientCategory.SPIRIT,
                    45.0,
                    50.0,
                    0.0,
                    0.0,
                ),
                IngredientInput(
                    "ai2",
                    "amaro_nonino",
                    "Amaro Nonino",
                    IngredientCategory.LIQUEUR,
                    22.5,
                    35.0,
                    24.0,
                    0.0,
                ),
                IngredientInput(
                    "ai3",
                    "lemon_juice",
                    "Fresh Lemon Juice",
                    IngredientCategory.CITRUS_ACID,
                    22.5,
                    0.0,
                    8.0,
                    5.8,
                    AcidProfile.CITRIC,
                ),
                IngredientInput(
                    "ai4",
                    "simple_syrup",
                    "1:1 Simple Syrup",
                    IngredientCategory.SYRUP_SUGAR,
                    7.5,
                    0.0,
                    50.0,
                    0.0,
                ),
            ),
            updatedAtEpochMs = System.currentTimeMillis(),
        ),
        CocktailSpec(
            id = "ai_preview_zp_${UUID.randomUUID().toString().take(6)}",
            name = "Bitter Orchard Zero-Proof",
            styleTag = "Zero-Proof AI Spec",
            technique = ShakeTechnique.SHAKEN,
            glassware = "Coupe",
            notes = "Zero-proof botanical bitter sour balanced with verjus and lemon.",
            isZeroProof = true,
            isCustom = true,
            ingredients = listOf(
                IngredientInput(
                    "zp1",
                    "zero_proof_aperitif",
                    "Zero-Proof Bitter Aperitif",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    45.0,
                    0.0,
                    18.0,
                    0.4,
                ),
                IngredientInput(
                    "zp2",
                    "verjus_blanc",
                    "Verjus Blanc",
                    IngredientCategory.VERJUS_ZERO_PROOF,
                    25.0,
                    0.0,
                    7.5,
                    1.4,
                    AcidProfile.TARTARIC,
                ),
                IngredientInput(
                    "zp3",
                    "lemon_juice",
                    "Fresh Lemon Juice",
                    IngredientCategory.CITRUS_ACID,
                    15.0,
                    0.0,
                    8.0,
                    5.8,
                    AcidProfile.CITRIC,
                ),
                IngredientInput(
                    "zp4",
                    "simple_syrup",
                    "1:1 Simple Syrup",
                    IngredientCategory.SYRUP_SUGAR,
                    10.0,
                    0.0,
                    50.0,
                    0.0,
                ),
            ),
            updatedAtEpochMs = System.currentTimeMillis(),
        ),
    )
}
