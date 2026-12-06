package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.Co2DropCheckerResult
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.ParameterReadingAssessment
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpikeAlert
import io.appfactory.reefgauge.domain.model.SpikeAlertKind
import io.appfactory.reefgauge.domain.model.TankHealthSummary
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankVolumeResult
import io.appfactory.reefgauge.domain.model.ToxicAmmoniaResult
import io.appfactory.reefgauge.domain.model.WaterTestLog
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.round

object AquariumChemistryEngine {
    private const val LITERS_PER_US_GALLON = 3.785411784
    private const val LITERS_PER_IMPERIAL_GALLON = 4.54609

    /**
     * Computes gross and net water volume for rectangular, bowfront, or cylindrical aquariums,
     * subtracting substrate depth and hardscape displacement.
     */
    @Suppress("LongParameterList")
    fun calculateTankVolume(
        shape: TankShape,
        lengthCm: Double,
        widthCm: Double,
        heightCm: Double,
        bowDepthCm: Double = 0.0,
        substrateDepthCm: Double = 0.0,
        hardscapeDisplacementPercent: Double = 0.0,
        waterChangePercent: Double = 25.0,
    ): TankVolumeResult {
        val safeLength = max(0.0, lengthCm)
        val safeWidth = max(0.0, widthCm)
        val safeHeight = max(0.0, heightCm)
        val safeBow = max(0.0, bowDepthCm)
        val safeSubstrate = substrateDepthCm.coerceIn(0.0, safeHeight * 0.6)
        val safeHardscape = hardscapeDisplacementPercent.coerceIn(0.0, 50.0)
        val safeWcPct = waterChangePercent.coerceIn(0.0, 100.0)

        val footprintAreaCm2 =
            when (shape) {
                TankShape.RECTANGULAR -> safeLength * safeWidth
                TankShape.BOWFRONT -> (safeLength * safeWidth) + (2.0 / 3.0) * safeLength * safeBow
                TankShape.CYLINDER -> {
                    val radius = safeLength / 2.0
                    PI * radius * radius
                }
            }

        val grossLiters = (footprintAreaCm2 * safeHeight) / 1000.0
        val substrateLiters = (footprintAreaCm2 * safeSubstrate) / 1000.0
        val afterSubstrate = max(0.0, grossLiters - substrateLiters)
        val netWaterLiters = afterSubstrate * (1.0 - safeHardscape / 100.0)
        val netUsGallons = netWaterLiters / LITERS_PER_US_GALLON
        val netImperialGallons = netWaterLiters / LITERS_PER_IMPERIAL_GALLON
        val wcLiters = netWaterLiters * (safeWcPct / 100.0)
        val wcGallons = wcLiters / LITERS_PER_US_GALLON

        return TankVolumeResult(
            grossLiters = round2(grossLiters),
            netWaterLiters = round2(netWaterLiters),
            netUsGallons = round2(netUsGallons),
            netImperialGallons = round2(netImperialGallons),
            substrateLiters = round2(substrateLiters),
            waterChangeLiters = round2(wcLiters),
            waterChangeUsGallons = round2(wcGallons),
        )
    }

    /**
     * Computes toxic un-ionized free ammonia (NH3) from Total Ammonia Nitrogen (TAN),
     * pH, and temperature (°C) using Emerson et al. (1975).
     */
    fun calculateToxicAmmonia(totalAmmoniaPpm: Double, ph: Double, tempC: Double): ToxicAmmoniaResult {
        val safeTan = max(0.0, totalAmmoniaPpm)
        val clampedPh = ph.coerceIn(4.0, 10.5)
        val clampedTemp = tempC.coerceIn(0.0, 40.0)
        val pKa = 0.09018 + (2729.92 / (clampedTemp + 273.15))
        val fraction = 1.0 / (1.0 + 10.0.pow(pKa - clampedPh))
        val freeNh3 = safeTan * fraction
        val fractionPct = fraction * 100.0

        val (status, summary) =
            when {
                freeNh3 >= 0.20 -> {
                    ParameterStatus.DANGER to "Lethal free NH3 — perform immediate 50% water change & bind ammonia."
                }
                freeNh3 >= 0.05 -> {
                    ParameterStatus.DANGER to "Toxic free NH3 — perform 30-50% water change immediately."
                }
                freeNh3 >= 0.02 -> {
                    ParameterStatus.CAUTION to "Stressful free NH3 — monitor closely and prepare a 25% water change."
                }
                else -> {
                    ParameterStatus.OPTIMAL to "Free un-ionized NH3 is within the safe threshold (< 0.02 ppm)."
                }
            }

        return ToxicAmmoniaResult(
            totalAmmoniaPpm = roundScaled(safeTan, 1000.0),
            unIonizedNh3Ppm = roundScaled(freeNh3, 10000.0),
            unIonizedFractionPercent = round2(fractionPct),
            status = status,
            summary = summary,
        )
    }

    /**
     * Estimates dissolved CO2 (ppm) from pH and KH (dKH) assuming carbonate-dominated buffering.
     */
    fun calculateCo2DropChecker(ph: Double, khDkh: Double): Co2DropCheckerResult {
        val safeKh = max(0.0, khDkh)
        val clampedPh = ph.coerceIn(5.0, 9.0)
        val co2Ppm = 3.0 * safeKh * 10.0.pow(7.0 - clampedPh)

        val (color, status, summary) =
            when {
                co2Ppm < 12.0 -> {
                    Triple(
                        "Blue (Low)",
                        ParameterStatus.CAUTION,
                        "CO2 is under 12 ppm — planted tanks may show slow growth or BBA algae.",
                    )
                }
                co2Ppm <= 35.0 -> {
                    Triple(
                        "Lime Green (Optimal)",
                        ParameterStatus.OPTIMAL,
                        "Optimal 15-35 ppm CO2 zone for lush aquatic plant photosynthesis and fish safety.",
                    )
                }
                else -> {
                    Triple(
                        "Yellow (High)",
                        ParameterStatus.DANGER,
                        "CO2 exceeds 35 ppm — increase surface agitation and reduce bubble rate immediately.",
                    )
                }
            }

        return Co2DropCheckerResult(
            co2Ppm = round1(co2Ppm),
            indicatorColor = color,
            status = status,
            summary = summary,
        )
    }

    /**
     * Evaluates a water test reading against a tank's target parameters, producing a 0..100 health score
     * and immediate ammonia/nitrite spike alerts.
     */
    fun evaluateTankHealth(tank: TankProfile, latestLog: WaterTestLog?): TankHealthSummary {
        if (latestLog == null) {
            return TankHealthSummary(
                score = 0,
                status = ParameterStatus.CAUTION,
                headline = "No water tests logged yet",
                spikeAlerts = emptyList(),
                assessments = emptyList(),
            )
        }

        val assessments = buildParameterAssessments(tank, latestLog)
        val spikeAlerts = buildSpikeAlerts(latestLog)
        val structuredAlerts = buildStructuredSpikeAlerts(latestLog)
        val score = computeHealthScore(assessments)
        val overallStatus =
            when {
                assessments.any { it.status == ParameterStatus.DANGER } || spikeAlerts.isNotEmpty() -> {
                    ParameterStatus.DANGER
                }
                assessments.any { it.status == ParameterStatus.CAUTION } -> ParameterStatus.CAUTION
                else -> ParameterStatus.OPTIMAL
            }

        val headline =
            when (overallStatus) {
                ParameterStatus.OPTIMAL -> "Water chemistry is balanced"
                ParameterStatus.CAUTION -> "Minor drift — review highlighted parameters"
                ParameterStatus.DANGER -> "Action required — toxic or critical level detected"
            }

        return TankHealthSummary(
            score = score,
            status = overallStatus,
            headline = headline,
            spikeAlerts = spikeAlerts,
            assessments = assessments,
            structuredAlerts = structuredAlerts,
        )
    }

    fun celsiusToFahrenheit(tempC: Double): Double = round1((tempC * 9.0 / 5.0) + 32.0)

    fun litersToUsGallons(liters: Double): Double = round1(liters / LITERS_PER_US_GALLON)

    fun round1(value: Double): Double = roundScaled(value, 10.0)

    fun round2(value: Double): Double = roundScaled(value, 100.0)
}

private fun roundScaled(value: Double, scale: Double): Double = round(value * scale) / scale

private fun buildSpikeAlerts(log: WaterTestLog): List<String> {
    val alerts = mutableListOf<String>()
    if (log.ammoniaPpm >= 0.25) {
        alerts += "AMMONIA SPIKE (${AquariumChemistryEngine.round2(log.ammoniaPpm)} ppm) — Water change needed now!"
    }
    if (log.nitritePpm >= 0.25) {
        alerts += "NITRITE SPIKE (${AquariumChemistryEngine.round2(log.nitritePpm)} ppm) — Toxic to fish gills!"
    }
    val toxicNh3 = AquariumChemistryEngine.calculateToxicAmmonia(log.ammoniaPpm, log.ph, log.tempC)
    if (toxicNh3.status == ParameterStatus.DANGER) {
        val phRounded = AquariumChemistryEngine.round1(log.ph)
        alerts += "Free NH3 at ${toxicNh3.unIonizedNh3Ppm} ppm (pH $phRounded amplifies toxicity)."
    }
    return alerts
}

private fun buildStructuredSpikeAlerts(log: WaterTestLog): List<SpikeAlert> {
    val alerts = mutableListOf<SpikeAlert>()
    if (log.ammoniaPpm >= 0.25) {
        alerts += SpikeAlert(SpikeAlertKind.AMMONIA_SPIKE, AquariumChemistryEngine.round2(log.ammoniaPpm))
    }
    if (log.nitritePpm >= 0.25) {
        alerts += SpikeAlert(SpikeAlertKind.NITRITE_SPIKE, AquariumChemistryEngine.round2(log.nitritePpm))
    }
    val toxicNh3 = AquariumChemistryEngine.calculateToxicAmmonia(log.ammoniaPpm, log.ph, log.tempC)
    if (toxicNh3.status == ParameterStatus.DANGER) {
        alerts += SpikeAlert(
            kind = SpikeAlertKind.FREE_NH3_TOXIC,
            value = toxicNh3.unIonizedNh3Ppm,
            ph = AquariumChemistryEngine.round1(log.ph),
        )
    }
    return alerts
}

private fun computeHealthScore(assessments: List<ParameterReadingAssessment>): Int {
    val penalty: Int =
        assessments.sumOf { item ->
            when (item.status) {
                ParameterStatus.OPTIMAL -> 0
                ParameterStatus.CAUTION -> 10
                ParameterStatus.DANGER -> {
                    if (item.kind == ParameterKind.AMMONIA || item.kind == ParameterKind.NITRITE) 35 else 20
                }
            }.toInt()
        }
    return (100 - penalty).coerceIn(0, 100)
}

private fun buildParameterAssessments(tank: TankProfile, log: WaterTestLog): List<ParameterReadingAssessment> {
    val list = mutableListOf<ParameterReadingAssessment>()
    list += assessThresholdMax(ParameterKind.AMMONIA, log.ammoniaPpm, 0.0, 0.25, 4.0)
    list += assessThresholdMax(ParameterKind.NITRITE, log.nitritePpm, 0.0, 0.25, 5.0)
    val maxNo3 = tank.tankType.maxSafeNitratePpm
    list += assessThresholdMax(ParameterKind.NITRATE, log.nitratePpm, maxNo3 * 0.6, maxNo3, 80.0)
    list += assessRange(ParameterKind.PH, log.ph, tank.targetPhMin, tank.targetPhMax, 0.4, 9.5)
    list += assessRange(ParameterKind.KH, log.khDkh, tank.targetKhMin, tank.targetKhMax, 2.0, 18.0)
    if (!tank.tankType.isMarine) {
        list += assessRange(ParameterKind.GH, log.ghDgh, tank.targetGhMin, tank.targetGhMax, 3.0, 20.0)
    }
    list += assessRange(ParameterKind.TEMP, log.tempC, tank.targetTempMinC, tank.targetTempMaxC, 2.0, 34.0)

    if (tank.tankType.isMarine) {
        log.salinitySg?.let { sg ->
            list +=
                assessRange(
                    ParameterKind.SALINITY,
                    sg,
                    tank.targetSalinitySg - 0.002,
                    tank.targetSalinitySg + 0.002,
                    0.004,
                    1.032,
                )
        }
        log.calciumPpm?.let { ca ->
            list +=
                assessRange(
                    ParameterKind.CALCIUM,
                    ca,
                    tank.targetCaPpm - 30.0,
                    tank.targetCaPpm + 30.0,
                    50.0,
                    550.0,
                )
        }
        log.alkalinityDkh?.let { alk ->
            list +=
                assessRange(
                    ParameterKind.ALKALINITY,
                    alk,
                    tank.targetAlkDkh - 0.8,
                    tank.targetAlkDkh + 0.8,
                    1.2,
                    14.0,
                )
        }
        log.magnesiumPpm?.let { mg ->
            list +=
                assessRange(
                    ParameterKind.MAGNESIUM,
                    mg,
                    tank.targetMgPpm - 70.0,
                    tank.targetMgPpm + 70.0,
                    120.0,
                    1600.0,
                )
        }
    }
    return list
}

private fun assessThresholdMax(
    kind: ParameterKind,
    value: Double,
    cautionAt: Double,
    dangerAt: Double,
    gaugeMax: Double,
): ParameterReadingAssessment {
    val status =
        when {
            value >= dangerAt -> ParameterStatus.DANGER
            value > cautionAt -> ParameterStatus.CAUTION
            else -> ParameterStatus.OPTIMAL
        }
    val label =
        when (status) {
            ParameterStatus.OPTIMAL -> "Safe"
            ParameterStatus.CAUTION -> "Elevated"
            ParameterStatus.DANGER -> "Spike!"
        }
    return ParameterReadingAssessment(
        kind = kind,
        value = value,
        safeMin = 0.0,
        safeMax = if (cautionAt == 0.0) 0.05 else cautionAt,
        gaugeMax = gaugeMax,
        status = status,
        label = label,
    )
}

@Suppress("LongParameterList")
private fun assessRange(
    kind: ParameterKind,
    value: Double,
    safeMin: Double,
    safeMax: Double,
    cautionMargin: Double,
    gaugeMax: Double,
): ParameterReadingAssessment {
    val status =
        when {
            value in safeMin..safeMax -> ParameterStatus.OPTIMAL
            value in (safeMin - cautionMargin)..(safeMax + cautionMargin) -> ParameterStatus.CAUTION
            else -> ParameterStatus.DANGER
        }
    val label =
        when {
            status == ParameterStatus.OPTIMAL -> "In Range"
            value < safeMin -> "Low"
            else -> "High"
        }
    return ParameterReadingAssessment(
        kind = kind,
        value = value,
        safeMin = safeMin,
        safeMax = safeMax,
        gaugeMax = gaugeMax,
        status = status,
        label = label,
    )
}
