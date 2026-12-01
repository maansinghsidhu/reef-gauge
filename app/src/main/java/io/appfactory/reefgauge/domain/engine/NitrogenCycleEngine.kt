package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.NitrogenCycleAssessment
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.WaterTestLog

object NitrogenCycleEngine {
    /**
     * Classifies the nitrogen cycle phase of an aquarium from chronological water test logs.
     */
    fun assessCycle(logs: List<WaterTestLog>): NitrogenCycleAssessment {
        val sorted = logs.sortedBy { it.timestampEpochMs }
        val latest = sorted.lastOrNull()
        if (latest == null) {
            return NitrogenCycleAssessment(
                stage = NitrogenCycleStage.NOT_STARTED,
                progressPercent = NitrogenCycleStage.NOT_STARTED.progressPercent,
                estimatedDaysRemaining = 28,
                headline = "Ready to begin fishless cycling",
                guidance = "Dose 2 ppm pure ammonia or fish food, keep temp at 25-27°C, and log your first test.",
                latestAmmonia = 0.0,
                latestNitrite = 0.0,
                latestNitrate = 0.0,
            )
        }

        val hadHistoricalAmmoniaOrNitrite = sorted.any { it.ammoniaPpm > 0.25 || it.nitritePpm > 0.25 }
        val nh3 = latest.ammoniaPpm
        val no2 = latest.nitritePpm
        val no3 = latest.nitratePpm

        val stage =
            when {
                nh3 <= 0.05 && no2 <= 0.05 && (no3 >= 5.0 || hadHistoricalAmmoniaOrNitrite) -> {
                    NitrogenCycleStage.CYCLED
                }
                nh3 <= 0.25 && no2 in 0.06..0.5 && no3 >= 5.0 -> {
                    NitrogenCycleStage.NITRATE_BUILDING
                }
                no2 > 0.25 -> {
                    NitrogenCycleStage.NITRITE_SPIKE
                }
                nh3 > 0.25 -> {
                    NitrogenCycleStage.AMMONIA_SPIKE
                }
                else -> {
                    NitrogenCycleStage.NOT_STARTED
                }
            }

        val (daysRemaining, headline, guidance) =
            when (stage) {
                NitrogenCycleStage.NOT_STARTED -> {
                    Triple(
                        28,
                        "Cycle not yet active",
                        "Ammonia, nitrite, and nitrate all read near zero. Add an ammonia source to seed Nitrosomonas.",
                    )
                }
                NitrogenCycleStage.AMMONIA_SPIKE -> {
                    Triple(
                        21,
                        "Stage 1: Ammonia processing",
                        "Beneficial Nitrosomonas bacteria are colonizing filter media. Wait for nitrite to appear.",
                    )
                }
                NitrogenCycleStage.NITRITE_SPIKE -> {
                    Triple(
                        12,
                        "Stage 2: Nitrite peak active",
                        "Nitrobacter colonies are establishing. Keep aeration high and avoid replacing filter media.",
                    )
                }
                NitrogenCycleStage.NITRATE_BUILDING -> {
                    Triple(
                        5,
                        "Stage 3: Nitrate climbing, nitrite falling",
                        "Almost cycled! Once 2 ppm ammonia clears to 0 NH3 / 0 NO2 in 24 hours, do a 50% water change.",
                    )
                }
                NitrogenCycleStage.CYCLED -> {
                    Triple(
                        0,
                        "Nitrogen cycle established",
                        "Biofilter converts ammonia and nitrite cleanly to nitrate. " +
                            "Safe for gradual livestock stocking.",
                    )
                }
            }

        return NitrogenCycleAssessment(
            stage = stage,
            progressPercent = stage.progressPercent,
            estimatedDaysRemaining = daysRemaining,
            headline = headline,
            guidance = guidance,
            latestAmmonia = nh3,
            latestNitrite = no2,
            latestNitrate = no3,
        )
    }
}
