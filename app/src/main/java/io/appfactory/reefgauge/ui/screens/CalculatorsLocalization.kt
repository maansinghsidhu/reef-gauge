package io.appfactory.reefgauge.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.model.Co2DropCheckerResult
import io.appfactory.reefgauge.domain.model.DosingMethod
import io.appfactory.reefgauge.domain.model.DosingPlanResult
import io.appfactory.reefgauge.domain.model.DosingScheduleEntry
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.ToxicAmmoniaResult
import kotlin.math.ceil
import kotlin.math.max

@Composable
internal fun localizedCycleHeadline(stage: NitrogenCycleStage, hasLogs: Boolean): String {
    val resId =
        when {
            !hasLogs -> R.string.cycle_empty_headline
            stage == NitrogenCycleStage.NOT_STARTED -> R.string.cycle_not_started_headline
            stage == NitrogenCycleStage.AMMONIA_SPIKE -> R.string.cycle_ammonia_headline
            stage == NitrogenCycleStage.NITRITE_SPIKE -> R.string.cycle_nitrite_headline
            stage == NitrogenCycleStage.NITRATE_BUILDING -> R.string.cycle_nitrate_headline
            else -> R.string.cycle_cycled_headline
        }
    return stringResource(resId)
}

@Composable
internal fun localizedCycleGuidance(stage: NitrogenCycleStage, hasLogs: Boolean): String {
    val resId =
        when {
            !hasLogs -> R.string.cycle_empty_guidance
            stage == NitrogenCycleStage.NOT_STARTED -> R.string.cycle_not_started_guidance
            stage == NitrogenCycleStage.AMMONIA_SPIKE -> R.string.cycle_ammonia_guidance
            stage == NitrogenCycleStage.NITRITE_SPIKE -> R.string.cycle_nitrite_guidance
            stage == NitrogenCycleStage.NITRATE_BUILDING -> R.string.cycle_nitrate_guidance
            else -> R.string.cycle_cycled_guidance
        }
    return stringResource(resId)
}

@Composable
internal fun localizedNh3Summary(nh3: ToxicAmmoniaResult): String {
    val resId =
        when {
            nh3.unIonizedNh3Ppm >= 0.20 -> R.string.nh3_summary_lethal
            nh3.unIonizedNh3Ppm >= 0.05 -> R.string.nh3_summary_toxic
            nh3.unIonizedNh3Ppm >= 0.02 -> R.string.nh3_summary_caution
            else -> R.string.nh3_summary_safe
        }
    return stringResource(resId)
}

@Composable
internal fun localizedCo2Color(co2: Co2DropCheckerResult): String {
    val resId =
        when (co2.status) {
            ParameterStatus.CAUTION -> R.string.co2_color_blue
            ParameterStatus.OPTIMAL -> R.string.co2_color_green
            ParameterStatus.DANGER -> R.string.co2_color_yellow
        }
    return stringResource(resId)
}

@Composable
internal fun localizedCo2Summary(co2: Co2DropCheckerResult): String {
    val resId =
        when (co2.status) {
            ParameterStatus.CAUTION -> R.string.co2_summary_low
            ParameterStatus.OPTIMAL -> R.string.co2_summary_optimal
            ParameterStatus.DANGER -> R.string.co2_summary_high
        }
    return stringResource(resId)
}

@Suppress("LongParameterList")
@Composable
internal fun localizedDosingPlan(
    method: DosingMethod,
    volumeLiters: Double,
    currentCaPpm: Double,
    targetCaPpm: Double,
    currentAlkDkh: Double,
    targetAlkDkh: Double,
    currentMgPpm: Double,
    targetMgPpm: Double,
): DosingPlanResult {
    return when (method) {
        DosingMethod.ESTIMATIVE_INDEX -> localizedEiPlan(volumeLiters)
        DosingMethod.PPS_PRO -> localizedPpsProPlan(volumeLiters)
        DosingMethod.REEF_TWO_PART ->
            localizedReefTwoPartPlan(
                volumeLiters = volumeLiters,
                currentCaPpm = currentCaPpm,
                targetCaPpm = targetCaPpm,
                currentAlkDkh = currentAlkDkh,
                targetAlkDkh = targetAlkDkh,
                currentMgPpm = currentMgPpm,
                targetMgPpm = targetMgPpm,
            )
    }
}

@Composable
private fun localizedEiPlan(netVolumeLiters: Double): DosingPlanResult {
    val safeLiters = max(10.0, netVolumeLiters)
    val scale = safeLiters / 75.0
    val kno3Grams = AquariumChemistryEngine.round2(1.4 * scale).toString()
    val kh2po4Grams = AquariumChemistryEngine.round2(0.35 * scale).toString()
    val traceMl = AquariumChemistryEngine.round1(5.0 * scale).toString()
    val wcLiters = AquariumChemistryEngine.round1(safeLiters * 0.5).toString()
    val volStr = AquariumChemistryEngine.round1(safeLiters).toString()
    return DosingPlanResult(
        method = DosingMethod.ESTIMATIVE_INDEX,
        headline = stringResource(R.string.dosing_ei_headline_format, volStr),
        safetyNote = stringResource(R.string.dosing_ei_safety),
        schedule =
        listOf(
            DosingScheduleEntry(
                dayLabel = stringResource(R.string.dosing_ei_d1_day),
                supplement = stringResource(R.string.dosing_ei_d1_supp),
                doseAmount = stringResource(R.string.dosing_ei_d1_dose_format, kno3Grams, kh2po4Grams),
                notes = stringResource(R.string.dosing_ei_d1_note),
            ),
            DosingScheduleEntry(
                dayLabel = stringResource(R.string.dosing_ei_d2_day),
                supplement = stringResource(R.string.dosing_ei_d2_supp),
                doseAmount = stringResource(R.string.dosing_ei_d2_dose_format, traceMl),
                notes = stringResource(R.string.dosing_ei_d2_note),
            ),
            DosingScheduleEntry(
                dayLabel = stringResource(R.string.dosing_ei_d3_day),
                supplement = stringResource(R.string.dosing_ei_d3_supp),
                doseAmount = stringResource(R.string.dosing_ei_d3_dose_format, wcLiters),
                notes = stringResource(R.string.dosing_ei_d3_note),
            ),
        ),
    )
}

@Composable
private fun localizedPpsProPlan(netVolumeLiters: Double): DosingPlanResult {
    val safeLiters = max(10.0, netVolumeLiters)
    val dailyMl = AquariumChemistryEngine.round1(safeLiters / 40.0).toString()
    val wcLiters = AquariumChemistryEngine.round1(safeLiters * 0.25).toString()
    val dailyLabel = stringResource(R.string.dosing_pps_day_daily)
    val doseStr = stringResource(R.string.dosing_pps_dose_format, dailyMl)
    val volStr = AquariumChemistryEngine.round1(safeLiters).toString()
    return DosingPlanResult(
        method = DosingMethod.PPS_PRO,
        headline = stringResource(R.string.dosing_pps_headline_format, volStr),
        safetyNote = stringResource(R.string.dosing_pps_safety),
        schedule =
        listOf(
            DosingScheduleEntry(
                dayLabel = dailyLabel,
                supplement = stringResource(R.string.dosing_pps_macro_supp),
                doseAmount = doseStr,
                notes = stringResource(R.string.dosing_pps_macro_note),
            ),
            DosingScheduleEntry(
                dayLabel = dailyLabel,
                supplement = stringResource(R.string.dosing_pps_micro_supp),
                doseAmount = doseStr,
                notes = stringResource(R.string.dosing_pps_micro_note),
            ),
            DosingScheduleEntry(
                dayLabel = stringResource(R.string.dosing_pps_wc_day),
                supplement = stringResource(R.string.dosing_pps_wc_supp),
                doseAmount = stringResource(R.string.unit_liters_format, wcLiters),
                notes = stringResource(R.string.dosing_pps_wc_note),
            ),
        ),
    )
}

@Suppress("LongParameterList")
@Composable
private fun localizedReefTwoPartPlan(
    volumeLiters: Double,
    currentCaPpm: Double,
    targetCaPpm: Double,
    currentAlkDkh: Double,
    targetAlkDkh: Double,
    currentMgPpm: Double,
    targetMgPpm: Double,
): DosingPlanResult {
    val safeLiters = max(10.0, volumeLiters)
    val deltaCa = max(0.0, targetCaPpm - currentCaPpm)
    val deltaAlk = max(0.0, targetAlkDkh - currentAlkDkh)
    val deltaMg = max(0.0, targetMgPpm - currentMgPpm)
    val totalCaMl = AquariumChemistryEngine.round1((deltaCa * safeLiters) / 37.0)
    val totalAlkMl = AquariumChemistryEngine.round1(deltaAlk * safeLiters * 0.71 / 3.78541 * 10.0)
    val totalMgMl = AquariumChemistryEngine.round1((deltaMg * safeLiters) / 47.0)
    val caDays = max(1, ceil(deltaCa / 50.0).toInt())
    val alkDays = max(1, ceil(deltaAlk / 1.0).toInt())
    val mgDays = max(1, ceil(deltaMg / 100.0).toInt())
    val volStr = AquariumChemistryEngine.round1(safeLiters).toString()
    return DosingPlanResult(
        method = DosingMethod.REEF_TWO_PART,
        headline = stringResource(R.string.dosing_reef_headline_format, volStr),
        safetyNote = stringResource(R.string.dosing_reef_safety),
        schedule =
        listOf(
            reefEntry(deltaCa, totalCaMl, caDays, R.string.dosing_reef_ca_supp, R.string.dosing_reef_ca_note),
            reefEntry(deltaAlk, totalAlkMl, alkDays, R.string.dosing_reef_alk_supp, R.string.dosing_reef_alk_note),
            reefEntry(deltaMg, totalMgMl, mgDays, R.string.dosing_reef_mg_supp, R.string.dosing_reef_mg_note),
        ),
    )
}

@Composable
private fun reefEntry(
    delta: Double,
    totalMl: Double,
    days: Int,
    suppRes: Int,
    noteRes: Int,
): DosingScheduleEntry {
    val dayLabel =
        if (days == 1) {
            stringResource(R.string.dosing_reef_single_dose)
        } else {
            stringResource(R.string.dosing_reef_split_days_format, days)
        }
    val doseAmount =
        if (delta <= 0.0) {
            stringResource(R.string.dosing_reef_at_target)
        } else {
            stringResource(
                R.string.dosing_reef_total_format,
                totalMl.toString(),
                AquariumChemistryEngine.round1(totalMl / days).toString(),
            )
        }
    return DosingScheduleEntry(
        dayLabel = dayLabel,
        supplement = stringResource(suppRes),
        doseAmount = doseAmount,
        notes = stringResource(noteRes),
    )
}
