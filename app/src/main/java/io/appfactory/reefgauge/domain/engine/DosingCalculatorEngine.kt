package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.DosingMethod
import io.appfactory.reefgauge.domain.model.DosingPlanResult
import io.appfactory.reefgauge.domain.model.DosingScheduleEntry
import kotlin.math.ceil
import kotlin.math.max

object DosingCalculatorEngine {
    /**
     * Planted Tank Estimative Index (EI) weekly dry-salt or stock-solution schedule scaled by net volume (liters).
     * Baseline: 75L (20 gal) high-tech planted tank.
     */
    fun calculatePlantedEiSchedule(netVolumeLiters: Double): DosingPlanResult {
        val safeLiters = max(10.0, netVolumeLiters)
        val scale = safeLiters / 75.0
        val kno3Grams = AquariumChemistryEngine.round2(1.4 * scale)
        val kh2po4Grams = AquariumChemistryEngine.round2(0.35 * scale)
        val traceMl = AquariumChemistryEngine.round1(5.0 * scale)
        val wcLiters = AquariumChemistryEngine.round1(safeLiters * 0.5)

        return DosingPlanResult(
            method = DosingMethod.ESTIMATIVE_INDEX,
            headline = "Weekly EI Dosing for ${AquariumChemistryEngine.round1(safeLiters)} L",
            safetyNote = "EI relies on a mandatory 50% weekly water change to reset nutrient accumulation.",
            schedule =
                listOf(
                    DosingScheduleEntry(
                        dayLabel = "Mon / Wed / Fri",
                        supplement = "Macros (KNO3 + KH2PO4)",
                        doseAmount = "${kno3Grams}g KNO3 + ${kh2po4Grams}g KH2PO4",
                        notes = "Dose right after lights turn on for peak plant uptake.",
                    ),
                    DosingScheduleEntry(
                        dayLabel = "Tue / Thu / Sat",
                        supplement = "Micros (CSM+B Iron Traces)",
                        doseAmount = "$traceMl mL liquid stock",
                        notes = "Separate from phosphate days to avoid iron precipitation.",
                    ),
                    DosingScheduleEntry(
                        dayLabel = "Sunday",
                        supplement = "50% Reset Water Change",
                        doseAmount = "$wcLiters L fresh dechlorinated water",
                        notes = "Prevents excess mineral buildup; skip dosing on reset day.",
                    ),
                ),
        )
    }

    /**
     * Planted Tank PPS-Pro lean daily dosing schedule (1 mL per 40L stock solution).
     */
    fun calculatePlantedPpsProSchedule(netVolumeLiters: Double): DosingPlanResult {
        val safeLiters = max(10.0, netVolumeLiters)
        val dailyMl = AquariumChemistryEngine.round1(safeLiters / 40.0)
        val wcLiters = AquariumChemistryEngine.round1(safeLiters * 0.25)

        return DosingPlanResult(
            method = DosingMethod.PPS_PRO,
            headline = "Daily PPS-Pro Dosing for ${AquariumChemistryEngine.round1(safeLiters)} L",
            safetyNote = "Lean daily dosing minimizes water-change frequency while preventing nutrient spikes.",
            schedule =
                listOf(
                    DosingScheduleEntry(
                        dayLabel = "Daily (AM)",
                        supplement = "PPS-Pro Macro Solution",
                        doseAmount = "$dailyMl mL / day",
                        notes = "Supplies ~1 ppm NO3, 0.1 ppm PO4, 1.3 ppm K daily.",
                    ),
                    DosingScheduleEntry(
                        dayLabel = "Daily (AM)",
                        supplement = "PPS-Pro Micro Trace Solution",
                        doseAmount = "$dailyMl mL / day",
                        notes = "Dose in high-flow return area when lights power on.",
                    ),
                    DosingScheduleEntry(
                        dayLabel = "Weekly / Biweekly",
                        supplement = "25% Maintenance Water Change",
                        doseAmount = "$wcLiters L",
                        notes = "Optional light reset to keep TDS stable.",
                    ),
                ),
        )
    }

    /**
     * Reef Two-Part Calcium, Alkalinity (dKH), and Magnesium dosing calculator.
     * Uses standard Randy's Recipe #1 liquid concentrations:
     * - Calcium stock: ~37,000 ppm Ca (1 mL raises 1 L by 37 ppm)
     * - Alkalinity stock (soda ash): BRS-equivalent 2-part (~1.88 mL/L per 1.0 dKH)
     * - Magnesium stock: ~47,000 ppm Mg (1 mL raises 1 L by 47 ppm)
     * Enforces safe max daily rises: Alk <= 1.0 dKH/day, Ca <= 50 ppm/day, Mg <= 100 ppm/day.
     */
    @Suppress("LongParameterList")
    fun calculateReefTwoPart(
        netVolumeLiters: Double,
        currentCaPpm: Double,
        targetCaPpm: Double,
        currentAlkDkh: Double,
        targetAlkDkh: Double,
        currentMgPpm: Double,
        targetMgPpm: Double,
    ): DosingPlanResult {
        val safeLiters = max(10.0, netVolumeLiters)
        val deltaCa = max(0.0, targetCaPpm - currentCaPpm)
        val deltaAlk = max(0.0, targetAlkDkh - currentAlkDkh)
        val deltaMg = max(0.0, targetMgPpm - currentMgPpm)

        // BRS-equivalent standard two-part concentrations
        val totalCaMl = AquariumChemistryEngine.round1((deltaCa * safeLiters) / 37.0)
        val totalAlkMl = AquariumChemistryEngine.round1(deltaAlk * safeLiters * 0.71 / 3.78541 * 10.0)
        val totalMgMl = AquariumChemistryEngine.round1((deltaMg * safeLiters) / 47.0)

        val caDays = max(1, ceil(deltaCa / 50.0).toInt())
        val alkDays = max(1, ceil(deltaAlk / 1.0).toInt())
        val mgDays = max(1, ceil(deltaMg / 100.0).toInt())

        val schedule = mutableListOf<DosingScheduleEntry>()
        schedule +=
            DosingScheduleEntry(
                dayLabel = if (caDays == 1) "Single Dose" else "Split over $caDays days",
                supplement = "Part 1: Calcium Chloride",
                doseAmount =
                    if (deltaCa <= 0.0) {
                        "0 mL (At target)"
                    } else {
                        "$totalCaMl mL total (${AquariumChemistryEngine.round1(totalCaMl / caDays)} mL/day)"
                    },
                notes = "Max safe rise: 50 ppm Ca/day. Dose 15 min apart from Alkalinity.",
            )
        schedule +=
            DosingScheduleEntry(
                dayLabel = if (alkDays == 1) "Single Dose" else "Split over $alkDays days",
                supplement = "Part 2: Soda Ash (Alk)",
                doseAmount =
                    if (deltaAlk <= 0.0) {
                        "0 mL (At target)"
                    } else {
                        "$totalAlkMl mL total (${AquariumChemistryEngine.round1(totalAlkMl / alkDays)} mL/day)"
                    },
                notes = "Max safe rise: 1.0 dKH/day to prevent SPS tissue necrosis & pH shock.",
            )
        schedule +=
            DosingScheduleEntry(
                dayLabel = if (mgDays == 1) "Single Dose" else "Split over $mgDays days",
                supplement = "Part 3: Magnesium Mix",
                doseAmount =
                    if (deltaMg <= 0.0) {
                        "0 mL (At target)"
                    } else {
                        "$totalMgMl mL total (${AquariumChemistryEngine.round1(totalMgMl / mgDays)} mL/day)"
                    },
                notes = "Max safe rise: 100 ppm Mg/day. Stabilizes Ca/Alk balance.",
            )

        return DosingPlanResult(
            method = DosingMethod.REEF_TWO_PART,
            headline = "Reef Two-Part Plan for ${AquariumChemistryEngine.round1(safeLiters)} L",
            safetyNote = "Never dose Calcium and Alkalinity simultaneously in the same spot — wait 15 minutes.",
            schedule = schedule,
        )
    }
}
