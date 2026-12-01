package io.appfactory.reefgauge.domain.model

import kotlinx.serialization.Serializable

@Serializable
@Suppress("LongParameterList")
enum class TankType(
    val displayName: String,
    val isMarine: Boolean,
    val defaultPhMin: Double,
    val defaultPhMax: Double,
    val defaultTempMinC: Double,
    val defaultTempMaxC: Double,
    val defaultKhMin: Double,
    val defaultKhMax: Double,
    val defaultGhMin: Double,
    val defaultGhMax: Double,
    val maxSafeNitratePpm: Double,
) {
    FRESHWATER_COMMUNITY(
        displayName = "Freshwater Community",
        isMarine = false,
        defaultPhMin = 6.5,
        defaultPhMax = 7.6,
        defaultTempMinC = 23.0,
        defaultTempMaxC = 26.5,
        defaultKhMin = 3.0,
        defaultKhMax = 8.0,
        defaultGhMin = 4.0,
        defaultGhMax = 12.0,
        maxSafeNitratePpm = 40.0,
    ),
    PLANTED_HIGH_TECH(
        displayName = "Planted Aquascape",
        isMarine = false,
        defaultPhMin = 6.2,
        defaultPhMax = 7.0,
        defaultTempMinC = 22.0,
        defaultTempMaxC = 25.5,
        defaultKhMin = 2.0,
        defaultKhMax = 6.0,
        defaultGhMin = 4.0,
        defaultGhMax = 8.0,
        maxSafeNitratePpm = 30.0,
    ),
    SHRIMP_CARIDINA(
        displayName = "Caridina Shrimp",
        isMarine = false,
        defaultPhMin = 5.8,
        defaultPhMax = 6.5,
        defaultTempMinC = 20.0,
        defaultTempMaxC = 23.0,
        defaultKhMin = 0.0,
        defaultKhMax = 1.5,
        defaultGhMin = 4.0,
        defaultGhMax = 6.0,
        maxSafeNitratePpm = 10.0,
    ),
    SHRIMP_NEOCARIDINA(
        displayName = "Neocaridina Shrimp",
        isMarine = false,
        defaultPhMin = 6.8,
        defaultPhMax = 7.6,
        defaultTempMinC = 20.0,
        defaultTempMaxC = 25.0,
        defaultKhMin = 2.0,
        defaultKhMax = 6.0,
        defaultGhMin = 6.0,
        defaultGhMax = 10.0,
        maxSafeNitratePpm = 20.0,
    ),
    REEF_MIXED(
        displayName = "Mixed Reef",
        isMarine = true,
        defaultPhMin = 8.0,
        defaultPhMax = 8.3,
        defaultTempMinC = 24.5,
        defaultTempMaxC = 26.0,
        defaultKhMin = 8.0,
        defaultKhMax = 9.5,
        defaultGhMin = 0.0,
        defaultGhMax = 0.0,
        maxSafeNitratePpm = 15.0,
    ),
    REEF_SPS(
        displayName = "SPS Reef",
        isMarine = true,
        defaultPhMin = 8.1,
        defaultPhMax = 8.4,
        defaultTempMinC = 24.5,
        defaultTempMaxC = 25.8,
        defaultKhMin = 7.8,
        defaultKhMax = 8.6,
        defaultGhMin = 0.0,
        defaultGhMax = 0.0,
        maxSafeNitratePpm = 5.0,
    ),
    MARINE_FOWLR(
        displayName = "Marine FOWLR",
        isMarine = true,
        defaultPhMin = 8.0,
        defaultPhMax = 8.4,
        defaultTempMinC = 24.0,
        defaultTempMaxC = 26.5,
        defaultKhMin = 7.0,
        defaultKhMax = 11.0,
        defaultGhMin = 0.0,
        defaultGhMax = 0.0,
        maxSafeNitratePpm = 30.0,
    ),
    CICHLID_AFRICAN(
        displayName = "African Cichlid",
        isMarine = false,
        defaultPhMin = 7.8,
        defaultPhMax = 8.6,
        defaultTempMinC = 24.0,
        defaultTempMaxC = 27.5,
        defaultKhMin = 10.0,
        defaultKhMax = 16.0,
        defaultGhMin = 10.0,
        defaultGhMax = 20.0,
        maxSafeNitratePpm = 40.0,
    ),
}

@Serializable
enum class TankShape(
    val displayName: String,
) {
    RECTANGULAR("Rectangular"),
    BOWFRONT("Bowfront"),
    CYLINDER("Cylinder"),
}

@Serializable
enum class ParameterKind(
    val shortLabel: String,
    val fullName: String,
    val unit: String,
    val marineOnly: Boolean = false,
) {
    AMMONIA("NH3", "Ammonia (TAN)", "ppm"),
    NITRITE("NO2", "Nitrite", "ppm"),
    NITRATE("NO3", "Nitrate", "ppm"),
    PH("pH", "Acidity (pH)", "pH"),
    KH("KH", "Carbonate Hardness", "dKH"),
    GH("GH", "General Hardness", "dGH"),
    TEMP("Temp", "Temperature", "°C"),
    SALINITY("SG", "Salinity (SG)", "SG", marineOnly = true),
    CALCIUM("Ca", "Calcium", "ppm", marineOnly = true),
    ALKALINITY("Alk", "Alkalinity", "dKH", marineOnly = true),
    MAGNESIUM("Mg", "Magnesium", "ppm", marineOnly = true),
}

@Serializable
enum class ParameterStatus {
    OPTIMAL,
    CAUTION,
    DANGER,
}

@Serializable
enum class NitrogenCycleStage(
    val displayName: String,
    val progressPercent: Int,
) {
    NOT_STARTED("Not Started", 5),
    AMMONIA_SPIKE("Ammonia Spike", 25),
    NITRITE_SPIKE("Nitrite Spike", 55),
    NITRATE_BUILDING("Nitrate Rising", 80),
    CYCLED("Fully Cycled", 100),
}

@Serializable
enum class MaintenanceTaskType(
    val displayName: String,
) {
    WATER_CHANGE("Water Change"),
    FILTER_RINSE("Filter Maintenance"),
    GLASS_CLEAN("Glass & Algae"),
    DOSING_REFILL("Dosing Refill"),
    SUBSTRATE_VAC("Substrate Vac"),
}

@Serializable
enum class WaterType(
    val displayName: String,
) {
    FRESHWATER("Freshwater"),
    MARINE("Marine / Reef"),
    BRACKISH("Brackish"),
}

@Serializable
enum class Temperament(
    val displayName: String,
) {
    PEACEFUL("Peaceful"),
    SEMI_AGGRESSIVE("Semi-Aggressive"),
    AGGRESSIVE("Aggressive"),
}

@Serializable
enum class CareLevel(
    val displayName: String,
) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
}

@Serializable
enum class DosingMethod(
    val displayName: String,
) {
    ESTIMATIVE_INDEX("Planted EI (Weekly)"),
    PPS_PRO("Planted PPS-Pro (Daily)"),
    REEF_TWO_PART("Reef Two-Part (Ca/Alk/Mg)"),
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
data class TankProfile(
    val id: String,
    val name: String,
    val tankType: TankType,
    val shape: TankShape = TankShape.RECTANGULAR,
    val volumeLiters: Double,
    val targetPhMin: Double = tankType.defaultPhMin,
    val targetPhMax: Double = tankType.defaultPhMax,
    val targetTempMinC: Double = tankType.defaultTempMinC,
    val targetTempMaxC: Double = tankType.defaultTempMaxC,
    val targetKhMin: Double = tankType.defaultKhMin,
    val targetKhMax: Double = tankType.defaultKhMax,
    val targetGhMin: Double = tankType.defaultGhMin,
    val targetGhMax: Double = tankType.defaultGhMax,
    val targetSalinitySg: Double = 1.025,
    val targetCaPpm: Double = 420.0,
    val targetAlkDkh: Double = 8.5,
    val targetMgPpm: Double = 1320.0,
    val waterChangeIntervalDays: Int = 7,
    val waterChangePercent: Int = 25,
    val lastWaterChangeEpochMs: Long = 0L,
    val createdEpochMs: Long = 0L,
)

@Serializable
data class WaterTestLog(
    val id: String,
    val tankId: String,
    val timestampEpochMs: Long,
    val ammoniaPpm: Double = 0.0,
    val nitritePpm: Double = 0.0,
    val nitratePpm: Double = 10.0,
    val ph: Double = 7.0,
    val khDkh: Double = 4.0,
    val ghDgh: Double = 6.0,
    val tempC: Double = 25.0,
    val salinitySg: Double? = null,
    val calciumPpm: Double? = null,
    val alkalinityDkh: Double? = null,
    val magnesiumPpm: Double? = null,
    val notes: String = "",
)

@Serializable
data class MaintenanceTask(
    val id: String,
    val tankId: String,
    val title: String,
    val taskType: MaintenanceTaskType,
    val intervalDays: Int,
    val lastDoneEpochMs: Long,
    val snoozedUntilEpochMs: Long = 0L,
)

@Serializable
data class SpeciesProfile(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val waterType: WaterType,
    val category: String,
    val tempMinC: Double,
    val tempMaxC: Double,
    val phMin: Double,
    val phMax: Double,
    val ghMin: Double,
    val ghMax: Double,
    val minTankLiters: Int,
    val temperament: Temperament,
    val reefSafe: Boolean,
    val schoolingMin: Int,
    val careLevel: CareLevel,
    val diet: String,
    val notes: String,
)

@Serializable
data class TankStockItem(
    val id: String,
    val tankId: String,
    val speciesId: String,
    val quantity: Int,
)

@Serializable
data class TankVolumeResult(
    val grossLiters: Double,
    val netWaterLiters: Double,
    val netUsGallons: Double,
    val netImperialGallons: Double,
    val substrateLiters: Double,
    val waterChangeLiters: Double,
    val waterChangeUsGallons: Double,
)

@Serializable
data class ToxicAmmoniaResult(
    val totalAmmoniaPpm: Double,
    val unIonizedNh3Ppm: Double,
    val unIonizedFractionPercent: Double,
    val status: ParameterStatus,
    val summary: String,
)

@Serializable
data class Co2DropCheckerResult(
    val co2Ppm: Double,
    val indicatorColor: String,
    val status: ParameterStatus,
    val summary: String,
)

@Serializable
data class ParameterReadingAssessment(
    val kind: ParameterKind,
    val value: Double,
    val safeMin: Double,
    val safeMax: Double,
    val gaugeMax: Double,
    val status: ParameterStatus,
    val label: String,
)

@Serializable
data class TankHealthSummary(
    val score: Int,
    val status: ParameterStatus,
    val headline: String,
    val spikeAlerts: List<String>,
    val assessments: List<ParameterReadingAssessment>,
)

@Serializable
data class NitrogenCycleAssessment(
    val stage: NitrogenCycleStage,
    val progressPercent: Int,
    val estimatedDaysRemaining: Int,
    val headline: String,
    val guidance: String,
    val latestAmmonia: Double,
    val latestNitrite: Double,
    val latestNitrate: Double,
)

@Serializable
data class DosingScheduleEntry(
    val dayLabel: String,
    val supplement: String,
    val doseAmount: String,
    val notes: String,
)

@Serializable
data class DosingPlanResult(
    val method: DosingMethod,
    val headline: String,
    val safetyNote: String,
    val schedule: List<DosingScheduleEntry>,
)

@Serializable
data class CompatibilityIssue(
    val severity: ParameterStatus,
    val title: String,
    val detail: String,
)

@Serializable
data class CompatibilityReport(
    val overallStatus: ParameterStatus,
    val score: Int,
    val summary: String,
    val sharedTempRangeC: String,
    val sharedPhRange: String,
    val issues: List<CompatibilityIssue>,
)

@Serializable
data class AdvisorReport(
    val headline: String,
    val severity: ParameterStatus,
    val summary: String,
    val actionSteps: List<String>,
    val dosingGuidance: String,
    val sourceLabel: String,
    val generatedAtEpochMs: Long,
)

@Serializable
data class ReefGaugeBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val tanks: List<TankProfile>,
    val waterTests: List<WaterTestLog>,
    val maintenanceTasks: List<MaintenanceTask>,
    val stockItems: List<TankStockItem>,
)
