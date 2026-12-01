package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog

/**
 * 100% offline deterministic water-chemistry & aquascape advisor engine.
 * Used directly by the `foss` flavor (zero cloud/GMS dependencies) and as the automatic
 * local preview fallback in the `play` flavor when Firebase AI Logic is unprovisioned or offline.
 */
object OfflineChemistryAdvisorEngine {
    fun analyze(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
        sourceLabel: String = "Offline Smart Heuristic Engine",
        nowEpochMs: Long = System.currentTimeMillis(),
    ): AdvisorReport {
        val sorted = recentLogs.sortedBy { it.timestampEpochMs }
        val latest = sorted.lastOrNull() ?: return emptyLogsReport(tank, sourceLabel, nowEpochMs)
        val previous = sorted.dropLast(1).lastOrNull()

        val health = AquariumChemistryEngine.evaluateTankHealth(tank, latest)
        val cycle = NitrogenCycleEngine.assessCycle(sorted)
        val steps = buildActionSteps(tank, latest, previous, stockedSpecies, health.score, cycle.stage.displayName)
        val dosingGuidance = buildDosingGuidance(tank, latest)

        val headline =
            when (health.status) {
                ParameterStatus.DANGER -> "Urgent Chemistry Intervention Needed"
                ParameterStatus.CAUTION -> "Chemistry Tuning Recommended"
                ParameterStatus.OPTIMAL -> "Aquascape Parameters Thriving"
            }
        val summary =
            "${tank.name} (${tank.tankType.displayName}) scores ${health.score}/100. " +
                "Cycle status: ${cycle.stage.displayName}. " +
                "NH3 ${latest.ammoniaPpm} | NO2 ${latest.nitritePpm} | " +
                "NO3 ${latest.nitratePpm} ppm, pH ${latest.ph}."

        return AdvisorReport(
            headline = headline,
            severity = health.status,
            summary = summary,
            actionSteps = steps,
            dosingGuidance = dosingGuidance,
            sourceLabel = sourceLabel,
            generatedAtEpochMs = nowEpochMs,
        )
    }

    private fun emptyLogsReport(
        tank: TankProfile,
        sourceLabel: String,
        nowEpochMs: Long,
    ): AdvisorReport =
        AdvisorReport(
            headline = "Log Your First Water Test",
            severity = ParameterStatus.CAUTION,
            summary =
                "No water chemistry logs exist yet for ${tank.name}. " +
                    "Log NH3, NO2, NO3, pH, and KH to unlock tailored trend analysis.",
            actionSteps =
                listOf(
                    "Measure Ammonia (NH3), Nitrite (NO2), Nitrate (NO3), pH, and Temperature.",
                    "Record baseline readings before dosing fertilizers or adding new livestock.",
                ),
            dosingGuidance = "Hold all optional dosing until baseline KH and NO3 are recorded.",
            sourceLabel = sourceLabel,
            generatedAtEpochMs = nowEpochMs,
        )

    @Suppress("LongParameterList")
    private fun buildActionSteps(
        tank: TankProfile,
        latest: WaterTestLog,
        previous: WaterTestLog?,
        stockedSpecies: List<SpeciesProfile>,
        healthScore: Int,
        cycleStageName: String,
    ): List<String> {
        val steps = mutableListOf<String>()
        if (latest.ammoniaPpm >= 0.25 || latest.nitritePpm >= 0.25) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * 0.4)
            steps += "Perform an immediate 40% ($wcVol L) temperature-matched water change."
            steps += "Pause feeding for 48 hours and dose a detoxifying water conditioner."
            steps += "Verify filter flow and avoid rinsing biological media in tap water."
        }
        if (latest.nitratePpm > tank.tankType.maxSafeNitratePpm) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * 0.3)
            steps += "Nitrate (${latest.nitratePpm} ppm) exceeds target (${tank.tankType.maxSafeNitratePpm} ppm) — " +
                "perform a 30% ($wcVol L) water change and vacuum detritus."
        } else if (previous != null && (latest.nitratePpm - previous.nitratePpm) >= 10.0) {
            val rise = AquariumChemistryEngine.round1(latest.nitratePpm - previous.nitratePpm)
            steps += "Nitrate rose +$rise ppm since last test — consider shortening your water-change interval."
        }
        if (latest.ph < tank.targetPhMin || latest.ph > tank.targetPhMax) {
            steps += "pH (${latest.ph}) is outside target ${tank.targetPhMin}–${tank.targetPhMax}. " +
                "Adjust gradually (<= 0.2 pH/day) using KH buffer or RO water blending."
        }
        if (latest.khDkh < 2.0 && !tank.tankType.isMarine && tank.targetKhMin >= 2.0) {
            steps += "Low KH (${latest.khDkh} dKH) risks a sudden pH crash — buffer with potassium bicarbonate."
        }
        if (stockedSpecies.isNotEmpty()) {
            val compat = SpeciesCompatibilityEngine.evaluate(tank, stockedSpecies)
            compat.issues.firstOrNull()?.let { first ->
                steps += "Stocking advisory: ${first.title} — ${first.detail}"
            }
        }
        if (steps.isEmpty()) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * tank.waterChangePercent / 100.0)
            steps += "All core parameters are stable (Health Score $healthScore/100, $cycleStageName)."
            steps += "Maintain your regular ${tank.waterChangePercent}% ($wcVol L) water change every " +
                "${tank.waterChangeIntervalDays} days."
        }
        return steps
    }

    private fun buildDosingGuidance(
        tank: TankProfile,
        latest: WaterTestLog,
    ): String {
        if (tank.tankType.isMarine) {
            val alk = latest.alkalinityDkh ?: latest.khDkh
            val ca = latest.calciumPpm ?: tank.targetCaPpm
            return "Reef balance: Alk $alk dKH (target ${tank.targetAlkDkh}), " +
                "Ca $ca ppm (target ${tank.targetCaPpm}). " +
                "Never raise Alk more than 1.0 dKH in 24 hours."
        }
        val co2 = AquariumChemistryEngine.calculateCo2DropChecker(latest.ph, latest.khDkh)
        val toxicNh3 = AquariumChemistryEngine.calculateToxicAmmonia(latest.ammoniaPpm, latest.ph, latest.tempC)
        return "Estimated CO2: ${co2.co2Ppm} ppm (${co2.indicatorColor}). " +
            "Free NH3: ${toxicNh3.unIonizedNh3Ppm} ppm (${toxicNh3.unIonizedFractionPercent}% of TAN)."
    }

    fun buildPrompt(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
    ): String {
        val logLines =
            recentLogs.sortedBy { it.timestampEpochMs }.takeLast(5).joinToString("\n") { log ->
                "- NH3=${log.ammoniaPpm}ppm, NO2=${log.nitritePpm}ppm, NO3=${log.nitratePpm}ppm, " +
                    "pH=${log.ph}, KH=${log.khDkh}dKH, GH=${log.ghDgh}dGH, Temp=${log.tempC}C" +
                    (log.alkalinityDkh?.let { ", Alk=${it}dKH" } ?: "") +
                    (log.calciumPpm?.let { ", Ca=${it}ppm" } ?: "") +
                    (log.magnesiumPpm?.let { ", Mg=${it}ppm" } ?: "")
            }
        val speciesNames = stockedSpecies.joinToString(", ") { it.commonName }.ifBlank { "Unspecified" }
        return """
            You are ReefGauge's expert aquatic chemist. Analyze this aquarium and provide concise, safe advice.
            Tank: ${tank.name} (${tank.tankType.displayName}, ${tank.volumeLiters} L)
            Target pH: ${tank.targetPhMin}-${tank.targetPhMax}
            Target Temp: ${tank.targetTempMinC}-${tank.targetTempMaxC}C
            Stocking: $speciesNames
            Recent Water Tests (oldest to newest):
            $logLines
            Respond in 4 concise bullet points: (1) Immediate Safety / Water Change, (2) Trend Interpretation,
            (3) Dosing / Buffer Guidance, (4) Stocking or Algae Prevention Tip.
            """.trimIndent()
    }
}
