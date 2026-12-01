package io.appfactory.reefgauge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TankEntity::class,
        WaterTestEntity::class,
        MaintenanceTaskEntity::class,
        TankStockEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class ReefGaugeDatabase : RoomDatabase() {
    abstract fun tankDao(): TankDao

    abstract fun waterTestDao(): WaterTestDao

    abstract fun maintenanceTaskDao(): MaintenanceTaskDao

    abstract fun tankStockDao(): TankStockDao

    companion object {
        @Volatile
        private var instance: ReefGaugeDatabase? = null

        fun getInstance(context: Context): ReefGaugeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        ReefGaugeDatabase::class.java,
                        "reefgauge.db",
                    ).build()
                    .also { instance = it }
            }
    }
}
