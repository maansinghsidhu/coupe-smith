package com.northfield.coupesmith.data.local

import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Upsert
import com.northfield.coupesmith.domain.model.AcidProfile
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bar_bottles")
data class BarBottleEntity(
    @PrimaryKey val id: String,
    val ingredientKey: String,
    val name: String,
    val category: String,
    val abvPercent: Double,
    val brix: Double,
    val titratableAcidPercent: Double,
    val remainingMl: Double,
    val isZeroProof: Boolean,
    val inStock: Boolean,
)

@Entity(tableName = "cocktail_specs")
data class CocktailSpecEntity(
    @PrimaryKey val id: String,
    val name: String,
    val styleTag: String,
    val technique: String,
    val glassware: String,
    val notes: String,
    val isZeroProof: Boolean,
    val isCustom: Boolean,
    val version: Int,
    val iceWetnessFactor: Double,
    val explicitWaterMl: Double,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "spec_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = CocktailSpecEntity::class,
            parentColumns = ["id"],
            childColumns = ["specId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("specId")],
)
data class SpecIngredientEntity(
    @PrimaryKey val id: String,
    val specId: String,
    val sortOrder: Int,
    val ingredientKey: String,
    val name: String,
    val category: String,
    val volumeMl: Double,
    val abvPercent: Double,
    val brix: Double,
    val titratableAcidPercent: Double,
    val acidProfile: String,
    val costPer750MlUsd: Double,
)

@Entity(tableName = "batch_preps")
data class BatchPrepEntity(
    @PrimaryKey val id: String,
    val specId: String,
    val specName: String,
    val servings: Int,
    val totalBatchMl: Double,
    val preDilutionWaterMl: Double,
    val createdAtEpochMs: Long,
)

data class SpecWithIngredients(
    @Embedded val spec: CocktailSpecEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "specId",
    )
    val ingredients: List<SpecIngredientEntity>,
)

@Dao
interface CoupesmithDao {

    @Query("SELECT * FROM bar_bottles ORDER BY inStock DESC, name ASC")
    fun observeBottles(): Flow<List<BarBottleEntity>>

    @Query("SELECT COUNT(*) FROM bar_bottles")
    suspend fun countBottles(): Int

    @Upsert
    suspend fun upsertBottles(bottles: List<BarBottleEntity>)

    @Upsert
    suspend fun upsertBottle(bottle: BarBottleEntity)

    @Query("DELETE FROM bar_bottles WHERE id = :bottleId")
    suspend fun deleteBottle(bottleId: String)

    @Transaction
    @Query("SELECT * FROM cocktail_specs ORDER BY isCustom DESC, name ASC")
    fun observeSpecsWithIngredients(): Flow<List<SpecWithIngredients>>

    @Query("SELECT COUNT(*) FROM cocktail_specs")
    suspend fun countSpecs(): Int

    @Upsert
    suspend fun upsertSpecEntity(spec: CocktailSpecEntity)

    @Upsert
    suspend fun upsertIngredientEntities(ingredients: List<SpecIngredientEntity>)

    @Query("DELETE FROM spec_ingredients WHERE specId = :specId")
    suspend fun deleteIngredientsForSpec(specId: String)

    @Transaction
    suspend fun upsertFullSpec(spec: CocktailSpec) {
        upsertSpecEntity(spec.toEntity())
        deleteIngredientsForSpec(spec.id)
        upsertIngredientEntities(
            spec.ingredients.mapIndexed { idx, ing -> ing.toEntity(spec.id, idx) },
        )
    }

    @Transaction
    suspend fun upsertFullSpecs(specs: List<CocktailSpec>) {
        specs.forEach { upsertFullSpec(it) }
    }

    @Query("DELETE FROM cocktail_specs WHERE id = :specId")
    suspend fun deleteSpec(specId: String)

    @Query("SELECT * FROM batch_preps ORDER BY createdAtEpochMs DESC LIMIT 20")
    fun observeBatchPreps(): Flow<List<BatchPrepEntity>>

    @Upsert
    suspend fun upsertBatchPrep(prep: BatchPrepEntity)
}

@Database(
    entities = [
        BarBottleEntity::class,
        CocktailSpecEntity::class,
        SpecIngredientEntity::class,
        BatchPrepEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CoupesmithDatabase : RoomDatabase() {
    abstract fun dao(): CoupesmithDao
}

fun BarBottleEntity.toDomain(): BarBottle = BarBottle(
    id = id,
    ingredientKey = ingredientKey,
    name = name,
    category = runCatching { IngredientCategory.valueOf(category) }.getOrDefault(IngredientCategory.SPIRIT),
    abvPercent = abvPercent,
    brix = brix,
    titratableAcidPercent = titratableAcidPercent,
    remainingMl = remainingMl,
    isZeroProof = isZeroProof,
    inStock = inStock,
)

fun BarBottle.toEntity(): BarBottleEntity = BarBottleEntity(
    id = id,
    ingredientKey = ingredientKey,
    name = name,
    category = category.name,
    abvPercent = abvPercent,
    brix = brix,
    titratableAcidPercent = titratableAcidPercent,
    remainingMl = remainingMl,
    isZeroProof = isZeroProof,
    inStock = inStock,
)

fun SpecWithIngredients.toDomain(): CocktailSpec = CocktailSpec(
    id = spec.id,
    name = spec.name,
    styleTag = spec.styleTag,
    technique = runCatching { ShakeTechnique.valueOf(spec.technique) }.getOrDefault(ShakeTechnique.SHAKEN),
    glassware = spec.glassware,
    notes = spec.notes,
    isZeroProof = spec.isZeroProof,
    isCustom = spec.isCustom,
    version = spec.version,
    iceWetnessFactor = spec.iceWetnessFactor,
    explicitWaterMl = spec.explicitWaterMl,
    updatedAtEpochMs = spec.updatedAtEpochMs,
    ingredients = ingredients.sortedBy { it.sortOrder }.map { it.toDomain() },
)

fun SpecIngredientEntity.toDomain(): IngredientInput = IngredientInput(
    id = id,
    ingredientKey = ingredientKey,
    name = name,
    category = runCatching { IngredientCategory.valueOf(category) }.getOrDefault(IngredientCategory.SPIRIT),
    volumeMl = volumeMl,
    abvPercent = abvPercent,
    brix = brix,
    titratableAcidPercent = titratableAcidPercent,
    acidProfile = runCatching { AcidProfile.valueOf(acidProfile) }.getOrDefault(AcidProfile.NONE),
    costPer750MlUsd = costPer750MlUsd,
)

fun CocktailSpec.toEntity(): CocktailSpecEntity = CocktailSpecEntity(
    id = id,
    name = name,
    styleTag = styleTag,
    technique = technique.name,
    glassware = glassware,
    notes = notes,
    isZeroProof = isZeroProof,
    isCustom = isCustom,
    version = version,
    iceWetnessFactor = iceWetnessFactor,
    explicitWaterMl = explicitWaterMl,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun IngredientInput.toEntity(specId: String, sortOrder: Int): SpecIngredientEntity = SpecIngredientEntity(
    id = id,
    specId = specId,
    sortOrder = sortOrder,
    ingredientKey = ingredientKey,
    name = name,
    category = category.name,
    volumeMl = volumeMl,
    abvPercent = abvPercent,
    brix = brix,
    titratableAcidPercent = titratableAcidPercent,
    acidProfile = acidProfile.name,
    costPer750MlUsd = costPer750MlUsd,
)
