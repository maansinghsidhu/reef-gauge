package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.CompatibilityIssue
import io.appfactory.reefgauge.domain.model.CompatibilityIssueCode
import io.appfactory.reefgauge.domain.model.CompatibilityReport
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.Temperament
import io.appfactory.reefgauge.domain.model.WaterType
import kotlin.math.max
import kotlin.math.min

object SpeciesCompatibilityEngine {
    /**
     * Evaluates compatibility across a list of livestock species for a given tank profile.
     */
    fun evaluate(tank: TankProfile, speciesList: List<SpeciesProfile>): CompatibilityReport {
        if (speciesList.isEmpty()) {
            return CompatibilityReport(
                overallStatus = ParameterStatus.OPTIMAL,
                score = 100,
                summary = "Select 2 or more species to check water-chemistry & temperament compatibility.",
                sharedTempRangeC = "${tank.targetTempMinC}–${tank.targetTempMaxC}°C",
                sharedPhRange = "${tank.targetPhMin}–${tank.targetPhMax}",
                issues = emptyList(),
            )
        }

        val issues = mutableListOf<CompatibilityIssue>()
        checkWaterAndTankRules(tank, speciesList, issues)
        val tempLabel = checkTempOverlap(speciesList, issues)
        val phLabel = checkPhOverlap(speciesList, issues)
        checkTemperament(speciesList, issues)

        val penalty: Int =
            issues.sumOf {
                when (it.severity) {
                    ParameterStatus.DANGER -> 30
                    ParameterStatus.CAUTION -> 12
                    ParameterStatus.OPTIMAL -> 0
                }.toInt()
            }
        val score = max(0, min(100, 100 - penalty))
        val overall =
            when {
                issues.any { it.severity == ParameterStatus.DANGER } -> ParameterStatus.DANGER
                issues.any { it.severity == ParameterStatus.CAUTION } -> ParameterStatus.CAUTION
                else -> ParameterStatus.OPTIMAL
            }
        val summary =
            when (overall) {
                ParameterStatus.OPTIMAL -> "All ${speciesList.size} species share safe chemistry & temperament."
                ParameterStatus.CAUTION -> "Compatible with caveats — review reef-safe or care notes below."
                ParameterStatus.DANGER -> "Critical incompatibilities found — adjust stocking before adding fish."
            }

        return CompatibilityReport(
            overallStatus = overall,
            score = score,
            summary = summary,
            sharedTempRangeC = tempLabel,
            sharedPhRange = phLabel,
            issues = issues,
        )
    }

    private fun checkWaterAndTankRules(
        tank: TankProfile,
        speciesList: List<SpeciesProfile>,
        issues: MutableList<CompatibilityIssue>,
    ) {
        val expectedWaterType = if (tank.tankType.isMarine) WaterType.MARINE else WaterType.FRESHWATER
        val isReefTank = tank.tankType == TankType.REEF_MIXED || tank.tankType == TankType.REEF_SPS

        val waterTypes = speciesList.map { it.waterType }.distinct()
        if (waterTypes.size > 1) {
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "Water Salinity Conflict",
                    detail = "Mixed water types (${waterTypes.joinToString { it.displayName }}) cannot share a tank.",
                    code = CompatibilityIssueCode.WATER_SALINITY_CONFLICT,
                    args = waterTypes.map { it.name },
                )
        }
        speciesList.filter { it.waterType != expectedWaterType && it.waterType != WaterType.BRACKISH }.forEach { sp ->
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "${sp.commonName} mismatches tank water",
                    detail =
                    "${sp.commonName} requires ${sp.waterType.displayName}, " +
                        "but ${tank.name} is ${tank.tankType.displayName}.",
                    code = CompatibilityIssueCode.WATER_TYPE_MISMATCH,
                    args = listOf(sp.commonName, sp.waterType.name, tank.name, tank.tankType.name),
                )
        }
        if (isReefTank) {
            speciesList.filter { !it.reefSafe }.forEach { sp ->
                issues +=
                    CompatibilityIssue(
                        severity = ParameterStatus.CAUTION,
                        title = "${sp.commonName} is not strictly reef-safe",
                        detail = "May nip LPS/SPS corals or invertebrates in a ${tank.tankType.displayName}.",
                        code = CompatibilityIssueCode.NOT_REEF_SAFE,
                        args = listOf(sp.commonName, tank.tankType.name),
                    )
            }
        }
        speciesList.filter { tank.volumeLiters < it.minTankLiters }.forEach { sp ->
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "Tank too small for ${sp.commonName}",
                    detail =
                    "Requires at least ${sp.minTankLiters} L; current tank is " +
                        "${AquariumChemistryEngine.round1(tank.volumeLiters)} L.",
                    code = CompatibilityIssueCode.TANK_TOO_SMALL,
                    args = listOf(
                        sp.commonName,
                        sp.minTankLiters.toString(),
                        AquariumChemistryEngine.round1(tank.volumeLiters).toString(),
                    ),
                )
        }
    }

    private fun checkTempOverlap(speciesList: List<SpeciesProfile>, issues: MutableList<CompatibilityIssue>): String {
        val overlapMin = speciesList.maxOf { it.tempMinC }
        val overlapMax = speciesList.minOf { it.tempMaxC }
        return if (overlapMin <= overlapMax) {
            val tMin = AquariumChemistryEngine.round1(overlapMin)
            val tMax = AquariumChemistryEngine.round1(overlapMax)
            "$tMin–$tMax°C"
        } else {
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "Temperature Range Mismatch",
                    detail =
                    "No overlapping temperature band across selected species " +
                        "(min $overlapMin°C > max $overlapMax°C).",
                    code = CompatibilityIssueCode.TEMP_MISMATCH,
                    args = listOf(overlapMin.toString(), overlapMax.toString()),
                )
            "No overlap"
        }
    }

    private fun checkPhOverlap(speciesList: List<SpeciesProfile>, issues: MutableList<CompatibilityIssue>): String {
        val overlapMin = speciesList.maxOf { it.phMin }
        val overlapMax = speciesList.minOf { it.phMax }
        return if (overlapMin <= overlapMax) {
            "${AquariumChemistryEngine.round1(overlapMin)}–${AquariumChemistryEngine.round1(overlapMax)}"
        } else {
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "pH Range Mismatch",
                    detail = "Selected species require incompatible pH ranges ($overlapMin vs $overlapMax).",
                    code = CompatibilityIssueCode.PH_MISMATCH,
                    args = listOf(overlapMin.toString(), overlapMax.toString()),
                )
            "No overlap"
        }
    }

    private fun checkTemperament(speciesList: List<SpeciesProfile>, issues: MutableList<CompatibilityIssue>) {
        val hasAggressive = speciesList.any { it.temperament == Temperament.AGGRESSIVE }
        val hasPeaceful = speciesList.any { it.temperament == Temperament.PEACEFUL }
        if (hasAggressive && hasPeaceful) {
            issues +=
                CompatibilityIssue(
                    severity = ParameterStatus.DANGER,
                    title = "Aggression Risk",
                    detail = "Aggressive species paired with peaceful tankmates will cause fin nipping or predation.",
                    code = CompatibilityIssueCode.AGGRESSION_RISK,
                )
        }
    }
}
