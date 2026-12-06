package io.appfactory.reefgauge.domain.model

import androidx.annotation.StringRes
import io.appfactory.reefgauge.R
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
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                FRESHWATER_COMMUNITY -> R.string.tank_type_freshwater_community
                PLANTED_HIGH_TECH -> R.string.tank_type_planted_high_tech
                SHRIMP_CARIDINA -> R.string.tank_type_shrimp_caridina
                SHRIMP_NEOCARIDINA -> R.string.tank_type_shrimp_neocaridina
                REEF_MIXED -> R.string.tank_type_reef_mixed
                REEF_SPS -> R.string.tank_type_reef_sps
                MARINE_FOWLR -> R.string.tank_type_marine_fowlr
                CICHLID_AFRICAN -> R.string.tank_type_cichlid_african
            }
}

@Serializable
enum class TankShape(val displayName: String) {
    RECTANGULAR("Rectangular"),
    BOWFRONT("Bowfront"),
    CYLINDER("Cylinder"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                RECTANGULAR -> R.string.tank_shape_rectangular
                BOWFRONT -> R.string.tank_shape_bowfront
                CYLINDER -> R.string.tank_shape_cylinder
            }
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
    ;

    @get:StringRes
    val shortLabelRes: Int
        get() =
            when (this) {
                AMMONIA -> R.string.param_ammonia_short
                NITRITE -> R.string.param_nitrite_short
                NITRATE -> R.string.param_nitrate_short
                PH -> R.string.param_ph_short
                KH -> R.string.param_kh_short
                GH -> R.string.param_gh_short
                TEMP -> R.string.param_temp_short
                SALINITY -> R.string.param_salinity_short
                CALCIUM -> R.string.param_calcium_short
                ALKALINITY -> R.string.param_alkalinity_short
                MAGNESIUM -> R.string.param_magnesium_short
            }

    @get:StringRes
    val fullNameRes: Int
        get() =
            when (this) {
                AMMONIA -> R.string.param_ammonia_full
                NITRITE -> R.string.param_nitrite_full
                NITRATE -> R.string.param_nitrate_full
                PH -> R.string.param_ph_full
                KH -> R.string.param_kh_full
                GH -> R.string.param_gh_full
                TEMP -> R.string.param_temp_full
                SALINITY -> R.string.param_salinity_full
                CALCIUM -> R.string.param_calcium_full
                ALKALINITY -> R.string.param_alkalinity_full
                MAGNESIUM -> R.string.param_magnesium_full
            }
}

@Serializable
enum class ParameterStatus {
    OPTIMAL,
    CAUTION,
    DANGER,
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                OPTIMAL -> R.string.status_optimal
                CAUTION -> R.string.status_caution
                DANGER -> R.string.status_danger
            }
}

@Serializable
enum class NitrogenCycleStage(val displayName: String, val progressPercent: Int) {
    NOT_STARTED("Not Started", 5),
    AMMONIA_SPIKE("Ammonia Spike", 25),
    NITRITE_SPIKE("Nitrite Spike", 55),
    NITRATE_BUILDING("Nitrate Rising", 80),
    CYCLED("Fully Cycled", 100),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                NOT_STARTED -> R.string.cycle_not_started
                AMMONIA_SPIKE -> R.string.cycle_ammonia_spike
                NITRITE_SPIKE -> R.string.cycle_nitrite_spike
                NITRATE_BUILDING -> R.string.cycle_nitrate_building
                CYCLED -> R.string.cycle_cycled
            }
}

@Serializable
enum class MaintenanceTaskType(val displayName: String) {
    WATER_CHANGE("Water Change"),
    FILTER_RINSE("Filter Maintenance"),
    GLASS_CLEAN("Glass & Algae"),
    DOSING_REFILL("Dosing Refill"),
    SUBSTRATE_VAC("Substrate Vac"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                WATER_CHANGE -> R.string.task_type_water_change
                FILTER_RINSE -> R.string.task_type_filter_rinse
                GLASS_CLEAN -> R.string.task_type_glass_clean
                DOSING_REFILL -> R.string.task_type_dosing_refill
                SUBSTRATE_VAC -> R.string.task_type_substrate_vac
            }
}

@Serializable
enum class WaterType(val displayName: String) {
    FRESHWATER("Freshwater"),
    MARINE("Marine / Reef"),
    BRACKISH("Brackish"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                FRESHWATER -> R.string.water_type_freshwater
                MARINE -> R.string.water_type_marine
                BRACKISH -> R.string.water_type_brackish
            }
}

@Serializable
enum class Temperament(val displayName: String) {
    PEACEFUL("Peaceful"),
    SEMI_AGGRESSIVE("Semi-Aggressive"),
    AGGRESSIVE("Aggressive"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                PEACEFUL -> R.string.temperament_peaceful
                SEMI_AGGRESSIVE -> R.string.temperament_semi_aggressive
                AGGRESSIVE -> R.string.temperament_aggressive
            }
}

@Serializable
enum class CareLevel(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                BEGINNER -> R.string.care_level_beginner
                INTERMEDIATE -> R.string.care_level_intermediate
                ADVANCED -> R.string.care_level_advanced
            }
}

@Serializable
enum class DosingMethod(val displayName: String) {
    ESTIMATIVE_INDEX("Planted EI (Weekly)"),
    PPS_PRO("Planted PPS-Pro (Daily)"),
    REEF_TWO_PART("Reef Two-Part (Ca/Alk/Mg)"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                ESTIMATIVE_INDEX -> R.string.dosing_method_ei
                PPS_PRO -> R.string.dosing_method_pps_pro
                REEF_TWO_PART -> R.string.dosing_method_reef_two_part
            }
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SYSTEM -> R.string.theme_system
                LIGHT -> R.string.theme_light
                DARK -> R.string.theme_dark
            }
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
data class TankStockItem(val id: String, val tankId: String, val speciesId: String, val quantity: Int)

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
enum class SpikeAlertKind {
    AMMONIA_SPIKE,
    NITRITE_SPIKE,
    FREE_NH3_TOXIC,
}

@Serializable
data class SpikeAlert(val kind: SpikeAlertKind, val value: Double, val ph: Double = 7.0)

@Serializable
data class TankHealthSummary(
    val score: Int,
    val status: ParameterStatus,
    val headline: String,
    val spikeAlerts: List<String>,
    val assessments: List<ParameterReadingAssessment>,
    val structuredAlerts: List<SpikeAlert> = emptyList(),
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
data class DosingScheduleEntry(val dayLabel: String, val supplement: String, val doseAmount: String, val notes: String)

@Serializable
data class DosingPlanResult(
    val method: DosingMethod,
    val headline: String,
    val safetyNote: String,
    val schedule: List<DosingScheduleEntry>,
)

@Serializable
enum class CompatibilityIssueCode {
    WATER_SALINITY_CONFLICT,
    WATER_TYPE_MISMATCH,
    NOT_REEF_SAFE,
    TANK_TOO_SMALL,
    TEMP_MISMATCH,
    PH_MISMATCH,
    AGGRESSION_RISK,
    GENERIC,
}

@Serializable
data class CompatibilityIssue(
    val severity: ParameterStatus,
    val title: String,
    val detail: String,
    val code: CompatibilityIssueCode = CompatibilityIssueCode.GENERIC,
    val args: List<String> = emptyList(),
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
