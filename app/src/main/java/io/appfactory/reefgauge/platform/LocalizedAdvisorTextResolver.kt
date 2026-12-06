package io.appfactory.reefgauge.platform

import android.content.Context
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.AdvisorTextResolver
import io.appfactory.reefgauge.domain.model.CompatibilityIssue
import io.appfactory.reefgauge.domain.model.CompatibilityIssueCode
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.domain.model.WaterType

@Suppress("TooManyFunctions")
class LocalizedAdvisorTextResolver(private val context: Context) : AdvisorTextResolver {
    override fun tankTypeLabel(tankType: TankType): String = context.getString(tankType.displayNameRes)

    override fun cycleStageLabel(stage: NitrogenCycleStage): String = context.getString(stage.displayNameRes)

    override fun co2ColorLabel(indicatorColor: String): String {
        return when {
            indicatorColor.startsWith("Blue") -> context.getString(R.string.co2_color_blue)
            indicatorColor.startsWith("Lime") -> context.getString(R.string.co2_color_green)
            indicatorColor.startsWith("Yellow") -> context.getString(R.string.co2_color_yellow)
            else -> indicatorColor
        }
    }

    override fun headline(status: ParameterStatus): String {
        return context.getString(
            when (status) {
                ParameterStatus.DANGER -> R.string.advisor_headline_danger
                ParameterStatus.CAUTION -> R.string.advisor_headline_caution
                ParameterStatus.OPTIMAL -> R.string.advisor_headline_optimal
            },
        )
    }

    override fun summary(
        tankName: String,
        tankTypeLabel: String,
        score: Int,
        cycleLabel: String,
        latest: WaterTestLog,
    ): String {
        return context.getString(
            R.string.advisor_summary_format,
            tankName,
            tankTypeLabel,
            score,
            cycleLabel,
            latest.ammoniaPpm.toString(),
            latest.nitritePpm.toString(),
            latest.nitratePpm.toString(),
            latest.ph.toString(),
        )
    }

    override fun emptyHeadline(): String = context.getString(R.string.advisor_headline_empty)

    override fun emptySummary(tankName: String): String =
        context.getString(R.string.advisor_summary_empty_format, tankName)

    override fun emptySteps(): List<String> {
        return listOf(
            context.getString(R.string.advisor_step_empty_1),
            context.getString(R.string.advisor_step_empty_2),
        )
    }

    override fun emptyDosingGuidance(): String = context.getString(R.string.advisor_dosing_empty)

    override fun spikeWcStep(wcVolLiters: Double): String =
        context.getString(R.string.advisor_step_wc_spike_format, wcVolLiters.toString())

    override fun pauseFeedingStep(): String = context.getString(R.string.advisor_step_pause_feed)

    override fun filterFlowStep(): String = context.getString(R.string.advisor_step_filter_flow)

    override fun nitrateHighStep(nitrate: Double, maxSafe: Double, wcVolLiters: Double): String {
        return context.getString(
            R.string.advisor_step_nitrate_high_format,
            nitrate.toString(),
            maxSafe.toString(),
            wcVolLiters.toString(),
        )
    }

    override fun nitrateRiseStep(rise: Double): String =
        context.getString(R.string.advisor_step_nitrate_rise_format, rise.toString())

    override fun phOutsideStep(ph: Double, minPh: Double, maxPh: Double): String {
        return context.getString(
            R.string.advisor_step_ph_outside_format,
            ph.toString(),
            minPh.toString(),
            maxPh.toString(),
        )
    }

    override fun lowKhStep(kh: Double): String = context.getString(R.string.advisor_step_low_kh_format, kh.toString())

    override fun stockingStep(issue: CompatibilityIssue): String {
        val (title, detail) = localizeCompatibilityIssue(context, issue)
        return context.getString(R.string.advisor_step_stocking_format, title, detail)
    }

    override fun stableStep(score: Int, cycleLabel: String): String =
        context.getString(R.string.advisor_step_stable_format, score, cycleLabel)

    override fun regularWcStep(percent: Int, wcVolLiters: Double, intervalDays: Int): String =
        context.getString(R.string.advisor_step_regular_wc_format, percent, wcVolLiters.toString(), intervalDays)

    override fun reefDosingGuidance(alk: Double, targetAlk: Double, ca: Double, targetCa: Double): String {
        return context.getString(
            R.string.advisor_dosing_reef_format,
            alk.toString(),
            targetAlk.toString(),
            ca.toString(),
            targetCa.toString(),
        )
    }

    override fun freshwaterDosingGuidance(
        co2Ppm: Double,
        colorLabel: String,
        freeNh3: Double,
        fracPct: Double,
    ): String {
        return context.getString(
            R.string.advisor_dosing_fw_format,
            co2Ppm.toString(),
            colorLabel,
            freeNh3.toString(),
            fracPct.toString(),
        )
    }
}

fun localizeCompatibilityIssue(context: Context, issue: CompatibilityIssue): Pair<String, String> {
    return when (issue.code) {
        CompatibilityIssueCode.WATER_SALINITY_CONFLICT -> {
            val types =
                issue.args.joinToString(", ") { name ->
                    runCatching { context.getString(WaterType.valueOf(name).displayNameRes) }.getOrDefault(name)
                }
            context.getString(R.string.compat_issue_salinity_title) to
                context.getString(R.string.compat_issue_salinity_detail_format, types)
        }
        CompatibilityIssueCode.WATER_TYPE_MISMATCH -> {
            val species = issue.args.getOrElse(0) { "" }
            val waterType =
                issue.args.getOrNull(1)?.let { name ->
                    runCatching { context.getString(WaterType.valueOf(name).displayNameRes) }.getOrDefault(name)
                }.orEmpty()
            val tankName = issue.args.getOrElse(2) { "" }
            val tankType =
                issue.args.getOrNull(3)?.let { name ->
                    runCatching { context.getString(TankType.valueOf(name).displayNameRes) }.getOrDefault(name)
                }.orEmpty()
            context.getString(R.string.compat_issue_mismatch_title_format, species) to
                context.getString(R.string.compat_issue_mismatch_detail_format, species, waterType, tankName, tankType)
        }
        CompatibilityIssueCode.NOT_REEF_SAFE -> {
            val species = issue.args.getOrElse(0) { "" }
            val tankType =
                issue.args.getOrNull(1)?.let { name ->
                    runCatching { context.getString(TankType.valueOf(name).displayNameRes) }.getOrDefault(name)
                }.orEmpty()
            context.getString(R.string.compat_issue_reef_safe_title_format, species) to
                context.getString(R.string.compat_issue_reef_safe_detail_format, tankType)
        }
        CompatibilityIssueCode.TANK_TOO_SMALL -> {
            val species = issue.args.getOrElse(0) { "" }
            val minL = issue.args.getOrNull(1)?.toIntOrNull() ?: 0
            val curL = issue.args.getOrElse(2) { "" }
            context.getString(R.string.compat_issue_tank_small_title_format, species) to
                context.getString(R.string.compat_issue_tank_small_detail_format, minL, curL)
        }
        CompatibilityIssueCode.TEMP_MISMATCH ->
            context.getString(R.string.compat_issue_temp_title) to
                context.getString(
                    R.string.compat_issue_temp_detail_format,
                    issue.args.getOrElse(0) { "" },
                    issue.args.getOrElse(1) { "" },
                )
        CompatibilityIssueCode.PH_MISMATCH ->
            context.getString(R.string.compat_issue_ph_title) to
                context.getString(
                    R.string.compat_issue_ph_detail_format,
                    issue.args.getOrElse(0) { "" },
                    issue.args.getOrElse(1) { "" },
                )
        CompatibilityIssueCode.AGGRESSION_RISK ->
            context.getString(R.string.compat_issue_aggression_title) to
                context.getString(R.string.compat_issue_aggression_detail)
        CompatibilityIssueCode.GENERIC -> issue.title to issue.detail
    }
}
