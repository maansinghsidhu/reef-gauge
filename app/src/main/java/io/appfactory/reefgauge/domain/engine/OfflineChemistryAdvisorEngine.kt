package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.CompatibilityIssue
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog

@Suppress("TooManyFunctions")
interface AdvisorTextResolver {
    fun tankTypeLabel(tankType: TankType): String
    fun cycleStageLabel(stage: NitrogenCycleStage): String
    fun co2ColorLabel(indicatorColor: String): String
    fun headline(status: ParameterStatus): String
    fun summary(
        tankName: String,
        tankTypeLabel: String,
        score: Int,
        cycleLabel: String,
        latest: WaterTestLog,
    ): String
    fun emptyHeadline(): String
    fun emptySummary(tankName: String): String
    fun emptySteps(): List<String>
    fun emptyDosingGuidance(): String
    fun spikeWcStep(wcVolLiters: Double): String
    fun pauseFeedingStep(): String
    fun filterFlowStep(): String
    fun nitrateHighStep(nitrate: Double, maxSafe: Double, wcVolLiters: Double): String
    fun nitrateRiseStep(rise: Double): String
    fun phOutsideStep(ph: Double, minPh: Double, maxPh: Double): String
    fun lowKhStep(kh: Double): String
    fun stockingStep(issue: CompatibilityIssue): String
    fun stableStep(score: Int, cycleLabel: String): String
    fun regularWcStep(percent: Int, wcVolLiters: Double, intervalDays: Int): String
    fun reefDosingGuidance(alk: Double, targetAlk: Double, ca: Double, targetCa: Double): String
    fun freshwaterDosingGuidance(co2Ppm: Double, colorLabel: String, freeNh3: Double, fracPct: Double): String
}

@Suppress("TooManyFunctions")
object EnglishAdvisorTextResolver : AdvisorTextResolver {
    override fun tankTypeLabel(tankType: TankType): String = tankType.displayName

    override fun cycleStageLabel(stage: NitrogenCycleStage): String = stage.displayName

    override fun co2ColorLabel(indicatorColor: String): String = indicatorColor

    override fun headline(status: ParameterStatus): String = when (status) {
        ParameterStatus.DANGER -> "Urgent Chemistry Intervention Needed"
        ParameterStatus.CAUTION -> "Chemistry Tuning Recommended"
        ParameterStatus.OPTIMAL -> "Aquascape Parameters Thriving"
    }

    override fun summary(
        tankName: String,
        tankTypeLabel: String,
        score: Int,
        cycleLabel: String,
        latest: WaterTestLog,
    ): String = "$tankName ($tankTypeLabel) scores $score/100. Cycle status: $cycleLabel. " +
        "NH3 ${latest.ammoniaPpm} | NO2 ${latest.nitritePpm} | NO3 ${latest.nitratePpm} ppm, pH ${latest.ph}."

    override fun emptyHeadline(): String = "Log Your First Water Test"

    override fun emptySummary(tankName: String): String = "No water chemistry logs exist yet for $tankName. " +
        "Log NH3, NO2, NO3, pH, and KH to unlock tailored trend analysis."

    override fun emptySteps(): List<String> = listOf(
        "Measure Ammonia (NH3), Nitrite (NO2), Nitrate (NO3), pH, and Temperature.",
        "Record baseline readings before dosing fertilizers or adding new livestock.",
    )

    override fun emptyDosingGuidance(): String = "Hold all optional dosing until baseline KH and NO3 are recorded."

    override fun spikeWcStep(wcVolLiters: Double): String =
        "Perform an immediate 40% ($wcVolLiters L) temperature-matched water change."

    override fun pauseFeedingStep(): String = "Pause feeding for 48 hours and dose a detoxifying water conditioner."

    override fun filterFlowStep(): String = "Verify filter flow and avoid rinsing biological media in tap water."

    override fun nitrateHighStep(nitrate: Double, maxSafe: Double, wcVolLiters: Double): String =
        "Nitrate ($nitrate ppm) exceeds target ($maxSafe ppm) — " +
            "perform a 30% ($wcVolLiters L) water change and vacuum detritus."

    override fun nitrateRiseStep(rise: Double): String =
        "Nitrate rose +$rise ppm since last test — consider shortening your water-change interval."

    override fun phOutsideStep(ph: Double, minPh: Double, maxPh: Double): String =
        "pH ($ph) is outside target $minPh–$maxPh. " +
            "Adjust gradually (<= 0.2 pH/day) using KH buffer or RO water blending."

    override fun lowKhStep(kh: Double): String =
        "Low KH ($kh dKH) risks a sudden pH crash — buffer with potassium bicarbonate."

    override fun stockingStep(issue: CompatibilityIssue): String = "Stocking advisory: ${issue.title} — ${issue.detail}"

    override fun stableStep(score: Int, cycleLabel: String): String =
        "All core parameters are stable (Health Score $score/100, $cycleLabel)."

    override fun regularWcStep(percent: Int, wcVolLiters: Double, intervalDays: Int): String =
        "Maintain your regular $percent% ($wcVolLiters L) water change every $intervalDays days."

    override fun reefDosingGuidance(alk: Double, targetAlk: Double, ca: Double, targetCa: Double): String =
        "Reef balance: Alk $alk dKH (target $targetAlk), Ca $ca ppm (target $targetCa). " +
            "Never raise Alk more than 1.0 dKH in 24 hours."

    override fun freshwaterDosingGuidance(
        co2Ppm: Double,
        colorLabel: String,
        freeNh3: Double,
        fracPct: Double,
    ): String = "Estimated CO2: $co2Ppm ppm ($colorLabel). Free NH3: $freeNh3 ppm ($fracPct% of TAN)."
}

/**
 * 100% offline deterministic water-chemistry & aquascape advisor engine.
 * Used directly by the `foss` flavor (zero cloud/GMS dependencies) and as the automatic
 * local preview fallback in the `play` flavor when Firebase AI Logic is unprovisioned or offline.
 */
object OfflineChemistryAdvisorEngine {
    @Suppress("LongParameterList")
    fun analyze(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
        sourceLabel: String = "Offline Smart Heuristic Engine",
        nowEpochMs: Long = System.currentTimeMillis(),
        textResolver: AdvisorTextResolver = EnglishAdvisorTextResolver,
    ): AdvisorReport {
        val sorted = recentLogs.sortedBy { it.timestampEpochMs }
        val latest = sorted.lastOrNull() ?: return emptyLogsReport(tank, sourceLabel, nowEpochMs, textResolver)
        val previous = sorted.dropLast(1).lastOrNull()

        val health = AquariumChemistryEngine.evaluateTankHealth(tank, latest)
        val cycle = NitrogenCycleEngine.assessCycle(sorted)
        val cycleLabel = textResolver.cycleStageLabel(cycle.stage)
        val tankTypeLabel = textResolver.tankTypeLabel(tank.tankType)
        val steps = buildActionSteps(tank, latest, previous, stockedSpecies, health.score, cycleLabel, textResolver)
        val dosingGuidance = buildDosingGuidance(tank, latest, textResolver)

        return AdvisorReport(
            headline = textResolver.headline(health.status),
            severity = health.status,
            summary = textResolver.summary(tank.name, tankTypeLabel, health.score, cycleLabel, latest),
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
        textResolver: AdvisorTextResolver,
    ): AdvisorReport = AdvisorReport(
        headline = textResolver.emptyHeadline(),
        severity = ParameterStatus.CAUTION,
        summary = textResolver.emptySummary(tank.name),
        actionSteps = textResolver.emptySteps(),
        dosingGuidance = textResolver.emptyDosingGuidance(),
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
        textResolver: AdvisorTextResolver,
    ): List<String> {
        val steps = mutableListOf<String>()
        if (latest.ammoniaPpm >= 0.25 || latest.nitritePpm >= 0.25) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * 0.4)
            steps += textResolver.spikeWcStep(wcVol)
            steps += textResolver.pauseFeedingStep()
            steps += textResolver.filterFlowStep()
        }
        if (latest.nitratePpm > tank.tankType.maxSafeNitratePpm) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * 0.3)
            steps += textResolver.nitrateHighStep(latest.nitratePpm, tank.tankType.maxSafeNitratePpm, wcVol)
        } else if (previous != null && (latest.nitratePpm - previous.nitratePpm) >= 10.0) {
            val rise = AquariumChemistryEngine.round1(latest.nitratePpm - previous.nitratePpm)
            steps += textResolver.nitrateRiseStep(rise)
        }
        if (latest.ph < tank.targetPhMin || latest.ph > tank.targetPhMax) {
            steps += textResolver.phOutsideStep(latest.ph, tank.targetPhMin, tank.targetPhMax)
        }
        if (latest.khDkh < 2.0 && !tank.tankType.isMarine && tank.targetKhMin >= 2.0) {
            steps += textResolver.lowKhStep(latest.khDkh)
        }
        if (stockedSpecies.isNotEmpty()) {
            val compat = SpeciesCompatibilityEngine.evaluate(tank, stockedSpecies)
            compat.issues.firstOrNull()?.let { first ->
                steps += textResolver.stockingStep(first)
            }
        }
        if (steps.isEmpty()) {
            val wcVol = AquariumChemistryEngine.round1(tank.volumeLiters * tank.waterChangePercent / 100.0)
            steps += textResolver.stableStep(healthScore, cycleStageName)
            steps += textResolver.regularWcStep(tank.waterChangePercent, wcVol, tank.waterChangeIntervalDays)
        }
        return steps
    }

    private fun buildDosingGuidance(
        tank: TankProfile,
        latest: WaterTestLog,
        textResolver: AdvisorTextResolver,
    ): String {
        if (tank.tankType.isMarine) {
            val alk = latest.alkalinityDkh ?: latest.khDkh
            val ca = latest.calciumPpm ?: tank.targetCaPpm
            return textResolver.reefDosingGuidance(alk, tank.targetAlkDkh, ca, tank.targetCaPpm)
        }
        val co2 = AquariumChemistryEngine.calculateCo2DropChecker(latest.ph, latest.khDkh)
        val toxicNh3 = AquariumChemistryEngine.calculateToxicAmmonia(latest.ammoniaPpm, latest.ph, latest.tempC)
        val colorLabel = textResolver.co2ColorLabel(co2.indicatorColor)
        return textResolver.freshwaterDosingGuidance(
            co2.co2Ppm,
            colorLabel,
            toxicNh3.unIonizedNh3Ppm,
            toxicNh3.unIonizedFractionPercent,
        )
    }

    fun buildPrompt(tank: TankProfile, recentLogs: List<WaterTestLog>, stockedSpecies: List<SpeciesProfile>): String {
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
