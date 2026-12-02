package io.appfactory.reefgauge.data.repository

import androidx.room.withTransaction
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.local.toDomain
import io.appfactory.reefgauge.data.local.toEntity
import io.appfactory.reefgauge.domain.engine.BackupAndReportEngine
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.MaintenanceTaskType
import io.appfactory.reefgauge.domain.model.ReefGaugeBackupPayload
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankStockItem
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private const val DAY_MS = 86_400_000L

@Suppress("TooManyFunctions")
class AquariumRepository(private val database: ReefGaugeDatabase) {
    val tanks: Flow<List<TankProfile>> =
        database.tankDao().observeAll().map { list -> list.map { it.toDomain() } }

    val waterTests: Flow<List<WaterTestLog>> =
        database.waterTestDao().observeAll().map { list -> list.map { it.toDomain() } }

    val maintenanceTasks: Flow<List<MaintenanceTask>> =
        database.maintenanceTaskDao().observeAll().map { list -> list.map { it.toDomain() } }

    val stockItems: Flow<List<TankStockItem>> =
        database.tankStockDao().observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun seedStarterTankIfEmpty(nowEpochMs: Long = System.currentTimeMillis()) {
        if (database.tankDao().getAll().isNotEmpty()) return
        val seed = buildStarterSeed(nowEpochMs)
        database.tankDao().upsert(seed.tank.toEntity())
        database.waterTestDao().upsertAll(seed.tests.map { it.toEntity() })
        database.maintenanceTaskDao().upsertAll(seed.tasks.map { it.toEntity() })
        database.tankStockDao().upsertAll(seed.stock.map { it.toEntity() })
    }

    suspend fun saveTank(tank: TankProfile) {
        val withId = if (tank.id.isBlank()) tank.copy(id = UUID.randomUUID().toString()) else tank
        database.tankDao().upsert(withId.toEntity())
        val existingTasks = database.maintenanceTaskDao().getForTank(withId.id)
        if (existingTasks.isEmpty()) {
            database.maintenanceTaskDao().upsert(
                MaintenanceTask(
                    id = "task-wc-${withId.id}",
                    tankId = withId.id,
                    title = "${withId.waterChangePercent}% Water Change",
                    taskType = MaintenanceTaskType.WATER_CHANGE,
                    intervalDays = withId.waterChangeIntervalDays,
                    lastDoneEpochMs = withId.lastWaterChangeEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                ).toEntity(),
            )
        }
    }

    suspend fun deleteTank(tankId: String) {
        database.tankDao().deleteById(tankId)
    }

    suspend fun logWaterTest(log: WaterTestLog) {
        val withId = if (log.id.isBlank()) log.copy(id = UUID.randomUUID().toString()) else log
        database.waterTestDao().upsert(withId.toEntity())
    }

    suspend fun deleteWaterTest(logId: String) {
        database.waterTestDao().deleteById(logId)
    }

    suspend fun markTaskDone(taskId: String, nowEpochMs: Long = System.currentTimeMillis()) {
        val existing = database.maintenanceTaskDao().getById(taskId) ?: return
        val updated = existing.copy(lastDoneEpochMs = nowEpochMs, snoozedUntilEpochMs = 0L)
        database.maintenanceTaskDao().upsert(updated)
        if (existing.taskType == MaintenanceTaskType.WATER_CHANGE.name) {
            database.tankDao().updateLastWaterChange(existing.tankId, nowEpochMs)
        }
    }

    suspend fun snoozeTask(taskId: String, days: Int = 1, nowEpochMs: Long = System.currentTimeMillis()) {
        val existing = database.maintenanceTaskDao().getById(taskId) ?: return
        val updated = existing.copy(snoozedUntilEpochMs = nowEpochMs + (days.toLong() * DAY_MS))
        database.maintenanceTaskDao().upsert(updated)
    }

    suspend fun addStockItem(tankId: String, speciesId: String, quantity: Int = 1) {
        val item =
            TankStockItem(
                id = "stock-$tankId-$speciesId",
                tankId = tankId,
                speciesId = speciesId,
                quantity = quantity.coerceAtLeast(1),
            )
        database.tankStockDao().upsert(item.toEntity())
    }

    suspend fun removeStockItem(stockId: String) {
        database.tankStockDao().deleteById(stockId)
    }

    suspend fun exportBackupJson(nowEpochMs: Long = System.currentTimeMillis()): String {
        val payload =
            ReefGaugeBackupPayload(
                exportedAtEpochMs = nowEpochMs,
                tanks = database.tankDao().getAll().map { it.toDomain() },
                waterTests = database.waterTestDao().getAll().map { it.toDomain() },
                maintenanceTasks = database.maintenanceTaskDao().getAll().map { it.toDomain() },
                stockItems = database.tankStockDao().getAll().map { it.toDomain() },
            )
        return BackupAndReportEngine.encodeBackup(payload)
    }

    suspend fun exportBoundedBackupSnapshot(
        maxBytes: Int = 480_000,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Pair<String, Int> {
        val tanks = database.tankDao().getAll().map { it.toDomain() }
        var tests = database.waterTestDao().getAll().map { it.toDomain() }
            .sortedByDescending { it.timestampEpochMs }
        val tasks = database.maintenanceTaskDao().getAll().map { it.toDomain() }
        val stock = database.tankStockDao().getAll().map { it.toDomain() }

        var encoded =
            BackupAndReportEngine.encodeBackup(
                ReefGaugeBackupPayload(
                    exportedAtEpochMs = nowEpochMs,
                    tanks = tanks,
                    waterTests = tests,
                    maintenanceTasks = tasks,
                    stockItems = stock,
                ),
            )
        while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && tests.isNotEmpty()) {
            val nextLimit = (tests.size * 3) / 4
            tests = tests.take(nextLimit)
            encoded =
                BackupAndReportEngine.encodeBackup(
                    ReefGaugeBackupPayload(
                        exportedAtEpochMs = nowEpochMs,
                        tanks = tanks,
                        waterTests = tests,
                        maintenanceTasks = tasks,
                        stockItems = stock,
                    ),
                )
        }
        val itemCount = tanks.size + tests.size + tasks.size + stock.size
        return encoded to itemCount
    }

    suspend fun snapshotItemCount(): Int =
        database.tankDao().getAll().size +
            database.waterTestDao().getAll().size +
            database.maintenanceTaskDao().getAll().size +
            database.tankStockDao().getAll().size

    suspend fun mergeBackupJson(rawJson: String): Result<Int> =
        BackupAndReportEngine.decodeBackup(rawJson).mapCatching { payload ->
            val existingTankIds = database.tankDao().getAll().map { it.id }.toSet()
            val allTankIds = existingTankIds + payload.tanks.map { it.id }.toSet()
            val validTests = payload.waterTests.filter { it.tankId in allTankIds }
            val validTasks = payload.maintenanceTasks.filter { it.tankId in allTankIds }
            val validStock = payload.stockItems.filter { it.tankId in allTankIds }
            database.withTransaction {
                database.tankDao().upsertAll(payload.tanks.map { it.toEntity() })
                database.waterTestDao().upsertAll(validTests.map { it.toEntity() })
                database.maintenanceTaskDao().upsertAll(validTasks.map { it.toEntity() })
                database.tankStockDao().upsertAll(validStock.map { it.toEntity() })
            }
            payload.tanks.size
        }

    suspend fun restoreBackupJson(rawJson: String): Result<Int> =
        BackupAndReportEngine.decodeBackup(rawJson).mapCatching { payload ->
            val validTankIds = payload.tanks.map { it.id }.toSet()
            val validTests = payload.waterTests.filter { it.tankId in validTankIds }
            val validTasks = payload.maintenanceTasks.filter { it.tankId in validTankIds }
            val validStock = payload.stockItems.filter { it.tankId in validTankIds }
            database.withTransaction {
                database.tankStockDao().deleteAll()
                database.maintenanceTaskDao().deleteAll()
                database.waterTestDao().deleteAll()
                database.tankDao().deleteAll()
                database.tankDao().upsertAll(payload.tanks.map { it.toEntity() })
                database.waterTestDao().upsertAll(validTests.map { it.toEntity() })
                database.maintenanceTaskDao().upsertAll(validTasks.map { it.toEntity() })
                database.tankStockDao().upsertAll(validStock.map { it.toEntity() })
            }
            payload.tanks.size
        }
}

private data class StarterSeed(
    val tank: TankProfile,
    val tests: List<WaterTestLog>,
    val tasks: List<MaintenanceTask>,
    val stock: List<TankStockItem>,
)

private fun buildStarterSeed(nowEpochMs: Long): StarterSeed {
    val tankId = "tank-planted-main"
    val tank =
        TankProfile(
            id = tankId,
            name = "Nature Aquascape 75L",
            tankType = TankType.PLANTED_HIGH_TECH,
            shape = TankShape.RECTANGULAR,
            volumeLiters = 75.0,
            waterChangeIntervalDays = 7,
            waterChangePercent = 30,
            lastWaterChangeEpochMs = nowEpochMs - (5L * DAY_MS),
            createdEpochMs = nowEpochMs - (21L * DAY_MS),
        )
    val tests = buildStarterTests(tankId, nowEpochMs)
    val tasks =
        listOf(
            MaintenanceTask(
                id = "task-wc-main",
                tankId = tankId,
                title = "Weekly 30% Water Change",
                taskType = MaintenanceTaskType.WATER_CHANGE,
                intervalDays = 7,
                lastDoneEpochMs = nowEpochMs - (5L * DAY_MS),
            ),
            MaintenanceTask(
                id = "task-filter-main",
                tankId = tankId,
                title = "Canister Filter Media Rinse",
                taskType = MaintenanceTaskType.FILTER_RINSE,
                intervalDays = 30,
                lastDoneEpochMs = nowEpochMs - (18L * DAY_MS),
            ),
        )
    val stock =
        listOf(
            TankStockItem(id = "stock-1", tankId = tankId, speciesId = "neon_tetra", quantity = 10),
            TankStockItem(id = "stock-2", tankId = tankId, speciesId = "amano_shrimp", quantity = 6),
        )
    return StarterSeed(tank, tests, tasks, stock)
}

private fun buildStarterTests(tankId: String, nowEpochMs: Long): List<WaterTestLog> = listOf(
    WaterTestLog(
        id = "log-seed-1",
        tankId = tankId,
        timestampEpochMs = nowEpochMs - (14L * DAY_MS),
        ammoniaPpm = 0.5,
        nitritePpm = 0.25,
        nitratePpm = 5.0,
        ph = 6.8,
        khDkh = 4.0,
        ghDgh = 6.0,
        tempC = 24.5,
        notes = "Mid-cycle check",
    ),
    WaterTestLog(
        id = "log-seed-2",
        tankId = tankId,
        timestampEpochMs = nowEpochMs - (7L * DAY_MS),
        ammoniaPpm = 0.0,
        nitritePpm = 0.1,
        nitratePpm = 12.0,
        ph = 6.7,
        khDkh = 4.0,
        ghDgh = 6.0,
        tempC = 24.6,
        notes = "Nitrite clearing",
    ),
    WaterTestLog(
        id = "log-seed-3",
        tankId = tankId,
        timestampEpochMs = nowEpochMs - (1L * DAY_MS),
        ammoniaPpm = 0.0,
        nitritePpm = 0.0,
        nitratePpm = 15.0,
        ph = 6.6,
        khDkh = 4.0,
        ghDgh = 6.0,
        tempC = 24.5,
        notes = "Cycled & stable",
    ),
)
