package io.appfactory.reefgauge.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TankDao {
    @Query("SELECT * FROM tanks ORDER BY createdEpochMs ASC")
    fun observeAll(): Flow<List<TankEntity>>

    @Query("SELECT * FROM tanks ORDER BY createdEpochMs ASC")
    suspend fun getAll(): List<TankEntity>

    @Query("SELECT * FROM tanks WHERE id = :tankId LIMIT 1")
    suspend fun getById(tankId: String): TankEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TankEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<TankEntity>)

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WaterTestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MaintenanceTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TankStockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<TankStockEntity>)

    @Query("DELETE FROM tank_stock WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM tank_stock")
    suspend fun deleteAll()
}
