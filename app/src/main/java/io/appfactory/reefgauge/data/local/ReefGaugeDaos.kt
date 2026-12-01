package io.appfactory.reefgauge.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TankDao {
    @Query("SELECT * FROM tanks ORDER BY createdEpochMs ASC")
    fun observeAll(): Flow<List<TankEntity>>

    @Query("SELECT * FROM tanks ORDER BY createdEpochMs ASC")
    suspend fun getAll(): List<TankEntity>

    @Query("SELECT * FROM tanks WHERE id = :tankId LIMIT 1")
    suspend fun getById(tankId: String): TankEntity?

    @Upsert
    suspend fun upsert(entity: TankEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TankEntity>)

    @Query("UPDATE tanks SET lastWaterChangeEpochMs = :lastWaterChangeEpochMs WHERE id = :tankId")
    suspend fun updateLastWaterChange(tankId: String, lastWaterChangeEpochMs: Long)

    @Query("DELETE FROM tanks WHERE id = :tankId")
    suspend fun deleteById(tankId: String)

    @Query("DELETE FROM tanks")
    suspend fun deleteAll()
}

@Dao
interface WaterTestDao {
    @Query("SELECT * FROM water_tests ORDER BY timestampEpochMs DESC")
    fun observeAll(): Flow<List<WaterTestEntity>>

    @Query("SELECT * FROM water_tests WHERE tankId = :tankId ORDER BY timestampEpochMs DESC")
    fun observeForTank(tankId: String): Flow<List<WaterTestEntity>>

    @Query("SELECT * FROM water_tests ORDER BY timestampEpochMs DESC")
    suspend fun getAll(): List<WaterTestEntity>

    @Query("SELECT * FROM water_tests WHERE tankId = :tankId ORDER BY timestampEpochMs DESC LIMIT 1")
    suspend fun getLatestForTank(tankId: String): WaterTestEntity?

    @Upsert
    suspend fun upsert(entity: WaterTestEntity)

    @Upsert
    suspend fun upsertAll(entities: List<WaterTestEntity>)

    @Query("DELETE FROM water_tests WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM water_tests")
    suspend fun deleteAll()
}

@Dao
interface MaintenanceTaskDao {
    @Query("SELECT * FROM maintenance_tasks ORDER BY lastDoneEpochMs ASC")
    fun observeAll(): Flow<List<MaintenanceTaskEntity>>

    @Query("SELECT * FROM maintenance_tasks WHERE tankId = :tankId ORDER BY lastDoneEpochMs ASC")
    suspend fun getForTank(tankId: String): List<MaintenanceTaskEntity>

    @Query("SELECT * FROM maintenance_tasks ORDER BY lastDoneEpochMs ASC")
    suspend fun getAll(): List<MaintenanceTaskEntity>

    @Query("SELECT * FROM maintenance_tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MaintenanceTaskEntity?

    @Upsert
    suspend fun upsert(entity: MaintenanceTaskEntity)

    @Upsert
    suspend fun upsertAll(entities: List<MaintenanceTaskEntity>)

    @Query("DELETE FROM maintenance_tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM maintenance_tasks")
    suspend fun deleteAll()
}

@Dao
interface TankStockDao {
    @Query("SELECT * FROM tank_stock")
    fun observeAll(): Flow<List<TankStockEntity>>

    @Query("SELECT * FROM tank_stock")
    suspend fun getAll(): List<TankStockEntity>

    @Upsert
    suspend fun upsert(entity: TankStockEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TankStockEntity>)

    @Query("DELETE FROM tank_stock WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM tank_stock")
    suspend fun deleteAll()
}
