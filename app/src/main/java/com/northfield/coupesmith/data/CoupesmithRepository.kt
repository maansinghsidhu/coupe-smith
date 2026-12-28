package com.northfield.coupesmith.data

import android.content.Context
import androidx.room.Room
import com.northfield.coupesmith.data.local.BatchPrepEntity
import com.northfield.coupesmith.data.local.CoupesmithDatabase
import com.northfield.coupesmith.data.local.toDomain
import com.northfield.coupesmith.data.local.toEntity
import com.northfield.coupesmith.data.seed.SeedBarCatalog
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CoupesmithRepository(context: Context) {

    private val database: CoupesmithDatabase = Room.databaseBuilder(
        context.applicationContext,
        CoupesmithDatabase::class.java,
        "coupesmith.db",
    ).build()

    private val dao = database.dao()

    val bottlesFlow: Flow<List<BarBottle>> = dao.observeBottles().map { list ->
        list.map { it.toDomain() }
    }

    val specsFlow: Flow<List<CocktailSpec>> = dao.observeSpecsWithIngredients().map { list ->
        list.map { it.toDomain() }
    }

    val batchPrepsFlow: Flow<List<BatchPrepEntity>> = dao.observeBatchPreps()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countBottles() == 0) {
            dao.upsertBottles(SeedBarCatalog.starterBottles.map { it.toEntity() })
        }
        if (dao.countSpecs() == 0) {
            dao.upsertFullSpecs(SeedBarCatalog.librarySpecs)
        }
    }

    suspend fun upsertBottle(bottle: BarBottle) = withContext(Dispatchers.IO) {
        dao.upsertBottle(bottle.toEntity())
    }

    suspend fun upsertBottles(bottles: List<BarBottle>) = withContext(Dispatchers.IO) {
        dao.upsertBottles(bottles.map { it.toEntity() })
    }

    suspend fun deleteBottle(bottleId: String) = withContext(Dispatchers.IO) {
        dao.deleteBottle(bottleId)
    }

    suspend fun saveSpec(spec: CocktailSpec) = withContext(Dispatchers.IO) {
        dao.upsertFullSpec(spec.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun saveSpecs(specs: List<CocktailSpec>) = withContext(Dispatchers.IO) {
        dao.upsertFullSpecs(specs)
    }

    suspend fun deleteSpec(specId: String) = withContext(Dispatchers.IO) {
        dao.deleteSpec(specId)
    }

    suspend fun logBatchPrep(
        id: String,
        specId: String,
        specName: String,
        servings: Int,
        totalBatchMl: Double,
        preDilutionWaterMl: Double,
    ) = withContext(Dispatchers.IO) {
        dao.upsertBatchPrep(
            BatchPrepEntity(
                id = id,
                specId = specId,
                specName = specName,
                servings = servings,
                totalBatchMl = totalBatchMl,
                preDilutionWaterMl = preDilutionWaterMl,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }
}
