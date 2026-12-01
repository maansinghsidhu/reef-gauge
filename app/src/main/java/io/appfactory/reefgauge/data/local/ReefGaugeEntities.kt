package io.appfactory.reefgauge.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.MaintenanceTaskType
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankStockItem
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog

@Entity(tableName = "tanks")
data class TankEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tankType: String,
    val shape: String,
    val volumeLiters: Double,
    val targetPhMin: Double,
    val targetPhMax: Double,
    val targetTempMinC: Double,
    val targetTempMaxC: Double,
    val targetKhMin: Double,
    val targetKhMax: Double,
    val targetGhMin: Double,
    val targetGhMax: Double,
    val targetSalinitySg: Double,
    val targetCaPpm: Double,
    val targetAlkDkh: Double,
    val targetMgPpm: Double,
    val waterChangeIntervalDays: Int,
    val waterChangePercent: Int,
    val lastWaterChangeEpochMs: Long,
    val createdEpochMs: Long,
)

@Entity(
    tableName = "water_tests",
    foreignKeys = [
        ForeignKey(
            entity = TankEntity::class,
            parentColumns = ["id"],
            childColumns = ["tankId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tankId", "timestampEpochMs"])],
)
data class WaterTestEntity(
    @PrimaryKey val id: String,
    val tankId: String,
    val timestampEpochMs: Long,
    val ammoniaPpm: Double,
    val nitritePpm: Double,
    val nitratePpm: Double,
    val ph: Double,
    val khDkh: Double,
    val ghDgh: Double,
    val tempC: Double,
    val salinitySg: Double?,
    val calciumPpm: Double?,
    val alkalinityDkh: Double?,
    val magnesiumPpm: Double?,
    val notes: String,
)

@Entity(
    tableName = "maintenance_tasks",
    foreignKeys = [
        ForeignKey(
            entity = TankEntity::class,
            parentColumns = ["id"],
            childColumns = ["tankId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tankId"])],
)
data class MaintenanceTaskEntity(
    @PrimaryKey val id: String,
    val tankId: String,
    val title: String,
    val taskType: String,
    val intervalDays: Int,
    val lastDoneEpochMs: Long,
    val snoozedUntilEpochMs: Long,
)

@Entity(
    tableName = "tank_stock",
    foreignKeys = [
        ForeignKey(
            entity = TankEntity::class,
            parentColumns = ["id"],
            childColumns = ["tankId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tankId"])],
)
data class TankStockEntity(
    @PrimaryKey val id: String,
    val tankId: String,
    val speciesId: String,
    val quantity: Int,
)

fun TankEntity.toDomain(): TankProfile =
    TankProfile(
        id = id,
        name = name,
        tankType = runCatching { TankType.valueOf(tankType) }.getOrDefault(TankType.FRESHWATER_COMMUNITY),
        shape = runCatching { TankShape.valueOf(shape) }.getOrDefault(TankShape.RECTANGULAR),
        volumeLiters = volumeLiters,
        targetPhMin = targetPhMin,
        targetPhMax = targetPhMax,
        targetTempMinC = targetTempMinC,
        targetTempMaxC = targetTempMaxC,
        targetKhMin = targetKhMin,
        targetKhMax = targetKhMax,
        targetGhMin = targetGhMin,
        targetGhMax = targetGhMax,
        targetSalinitySg = targetSalinitySg,
        targetCaPpm = targetCaPpm,
        targetAlkDkh = targetAlkDkh,
        targetMgPpm = targetMgPpm,
        waterChangeIntervalDays = waterChangeIntervalDays,
        waterChangePercent = waterChangePercent,
        lastWaterChangeEpochMs = lastWaterChangeEpochMs,
        createdEpochMs = createdEpochMs,
    )

fun TankProfile.toEntity(): TankEntity =
    TankEntity(
        id = id,
        name = name,
        tankType = tankType.name,
        shape = shape.name,
        volumeLiters = volumeLiters,
        targetPhMin = targetPhMin,
        targetPhMax = targetPhMax,
        targetTempMinC = targetTempMinC,
        targetTempMaxC = targetTempMaxC,
        targetKhMin = targetKhMin,
        targetKhMax = targetKhMax,
        targetGhMin = targetGhMin,
        targetGhMax = targetGhMax,
        targetSalinitySg = targetSalinitySg,
        targetCaPpm = targetCaPpm,
        targetAlkDkh = targetAlkDkh,
        targetMgPpm = targetMgPpm,
        waterChangeIntervalDays = waterChangeIntervalDays,
        waterChangePercent = waterChangePercent,
        lastWaterChangeEpochMs = lastWaterChangeEpochMs,
        createdEpochMs = createdEpochMs,
    )

fun WaterTestEntity.toDomain(): WaterTestLog =
    WaterTestLog(
        id = id,
        tankId = tankId,
        timestampEpochMs = timestampEpochMs,
        ammoniaPpm = ammoniaPpm,
        nitritePpm = nitritePpm,
        nitratePpm = nitratePpm,
        ph = ph,
        khDkh = khDkh,
        ghDgh = ghDgh,
        tempC = tempC,
        salinitySg = salinitySg,
        calciumPpm = calciumPpm,
        alkalinityDkh = alkalinityDkh,
        magnesiumPpm = magnesiumPpm,
        notes = notes,
    )

fun WaterTestLog.toEntity(): WaterTestEntity =
    WaterTestEntity(
        id = id,
        tankId = tankId,
        timestampEpochMs = timestampEpochMs,
        ammoniaPpm = ammoniaPpm,
        nitritePpm = nitritePpm,
        nitratePpm = nitratePpm,
        ph = ph,
        khDkh = khDkh,
        ghDgh = ghDgh,
        tempC = tempC,
        salinitySg = salinitySg,
        calciumPpm = calciumPpm,
        alkalinityDkh = alkalinityDkh,
        magnesiumPpm = magnesiumPpm,
        notes = notes,
    )

fun MaintenanceTaskEntity.toDomain(): MaintenanceTask =
    MaintenanceTask(
        id = id,
        tankId = tankId,
        title = title,
        taskType = runCatching { MaintenanceTaskType.valueOf(taskType) }.getOrDefault(MaintenanceTaskType.WATER_CHANGE),
        intervalDays = intervalDays,
        lastDoneEpochMs = lastDoneEpochMs,
        snoozedUntilEpochMs = snoozedUntilEpochMs,
    )

fun MaintenanceTask.toEntity(): MaintenanceTaskEntity =
    MaintenanceTaskEntity(
        id = id,
        tankId = tankId,
        title = title,
        taskType = taskType.name,
        intervalDays = intervalDays,
        lastDoneEpochMs = lastDoneEpochMs,
        snoozedUntilEpochMs = snoozedUntilEpochMs,
    )

fun TankStockEntity.toDomain(): TankStockItem =
    TankStockItem(
        id = id,
        tankId = tankId,
        speciesId = speciesId,
        quantity = quantity,
    )

fun TankStockItem.toEntity(): TankStockEntity =
    TankStockEntity(
        id = id,
        tankId = tankId,
        speciesId = speciesId,
        quantity = quantity,
    )
