package io.appfactory.reefgauge.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.ParameterReadingAssessment
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.ui.theme.CoralSalmon
import io.appfactory.reefgauge.ui.theme.KelpEmerald
import io.appfactory.reefgauge.ui.theme.MonoMetricLarge
import io.appfactory.reefgauge.ui.theme.MonoMetricMedium
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall
import io.appfactory.reefgauge.ui.theme.ReefAmber
import io.appfactory.reefgauge.ui.theme.ReefCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun statusColor(status: ParameterStatus): Color = when (status) {
    ParameterStatus.OPTIMAL -> Color(0xFF047857)
    ParameterStatus.CAUTION -> Color(0xFFB45309)
    ParameterStatus.DANGER -> Color(0xFFBE123C)
}

@Composable
fun statusTextColor(status: ParameterStatus): Color {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return if (isDark) {
        when (status) {
            ParameterStatus.OPTIMAL -> Color(0xFF34D399)
            ParameterStatus.CAUTION -> Color(0xFFFBBF24)
            ParameterStatus.DANGER -> Color(0xFFFDA4AF)
        }
    } else {
        statusColor(status)
    }
}

@Composable
fun StatusPill(label: String, status: ParameterStatus, modifier: Modifier = Modifier) {
    val accent = statusTextColor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier =
                Modifier
                    .size(7.dp)
                    .background(accent, CircleShape),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Signature Interactive Canvas: 240° Safe-Zone Arc Gauge + Colorimetric Reagent Test-Strip Spectrum.
 */
@Composable
fun ColorimetricSafeZoneGauge(
    assessment: ParameterReadingAssessment,
    useFahrenheit: Boolean,
    modifier: Modifier = Modifier,
) {
    val gaugeMax = assessment.gaugeMax.coerceAtLeast(0.1)
    val gaugeMin = if (assessment.kind == ParameterKind.SALINITY) 1.015 else 0.0
    val normalized = ((assessment.value - gaugeMin) / (gaugeMax - gaugeMin)).toFloat().coerceIn(0f, 1f)
    val animatedNeedle by animateFloatAsState(
        targetValue = normalized,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "gaugeNeedle",
    )

    val displayValue =
        if (assessment.kind == ParameterKind.TEMP && useFahrenheit) {
            "${AquariumChemistryEngine.celsiusToFahrenheit(assessment.value)}"
        } else if (assessment.kind == ParameterKind.SALINITY) {
            "%.3f".format(assessment.value)
        } else {
            "${AquariumChemistryEngine.round2(assessment.value)}"
        }
    val displayUnit =
        if (assessment.kind == ParameterKind.TEMP && useFahrenheit) "°F" else assessment.kind.unit

    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeAccent = statusTextColor(assessment.status)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val stripColors = colorimetricGradientFor(assessment.kind)

    Column(
        modifier = modifier.fillMaxWidth().testTag("colorimetric_safe_zone_gauge"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SafeZoneArcBox(
            assessment = assessment,
            gaugeMin = gaugeMin,
            gaugeMax = gaugeMax,
            animatedNeedle = animatedNeedle,
            displayValue = displayValue,
            displayUnit = displayUnit,
            trackColor = trackColor,
            activeAccent = activeAccent,
            surfaceColor = surfaceColor,
        )

        ColorimetricStripBar(
            assessment = assessment,
            useFahrenheit = useFahrenheit,
            animatedNeedle = animatedNeedle,
            activeAccent = activeAccent,
            stripColors = stripColors,
        )
    }
}

@Composable
private fun SafeZoneArcBox(
    assessment: ParameterReadingAssessment,
    gaugeMin: Double,
    gaugeMax: Double,
    animatedNeedle: Float,
    displayValue: String,
    displayUnit: String,
    trackColor: Color,
    activeAccent: Color,
    surfaceColor: Color,
) {
    Box(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 190.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(175.dp)) {
            val strokeWidth = 16.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val startAngle = 150f
            val sweepTotal = 240f

            drawArc(
                color = trackColor.copy(alpha = 0.45f),
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            val safeStartFrac = ((assessment.safeMin - gaugeMin) / (gaugeMax - gaugeMin)).toFloat().coerceIn(0f, 1f)
            val safeEndFrac = ((assessment.safeMax - gaugeMin) / (gaugeMax - gaugeMin)).toFloat().coerceIn(0f, 1f)
            val safeSweep = ((safeEndFrac - safeStartFrac).coerceAtLeast(0.08f)) * sweepTotal
            drawArc(
                color = KelpEmerald.copy(alpha = 0.85f),
                startAngle = startAngle + (safeStartFrac * sweepTotal),
                sweepAngle = safeSweep.coerceAtMost(sweepTotal),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            val needleAngleRad = ((startAngle + animatedNeedle * sweepTotal) * PI / 180.0).toFloat()
            val radius = arcSize.width / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val dotOffset = Offset(center.x + radius * cos(needleAngleRad), center.y + radius * sin(needleAngleRad))
            drawCircle(color = activeAccent, radius = 10.dp.toPx(), center = dotOffset)
            drawCircle(color = surfaceColor, radius = 4.5.dp.toPx(), center = dotOffset)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(assessment.kind.fullNameRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$displayValue $displayUnit",
                style = MonoMetricLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusPill(label = stringResource(assessmentLabelRes(assessment.label)), status = assessment.status)
        }
    }
}

@StringRes
private fun assessmentLabelRes(rawLabel: String): Int = when (rawLabel) {
    "Safe" -> R.string.assessment_safe
    "Elevated" -> R.string.assessment_elevated
    "Spike!" -> R.string.assessment_spike
    "In Range" -> R.string.assessment_in_range
    "Low" -> R.string.assessment_low
    else -> R.string.assessment_high
}

@Composable
private fun ColorimetricStripBar(
    assessment: ParameterReadingAssessment,
    useFahrenheit: Boolean,
    animatedNeedle: Float,
    activeAccent: Color,
    stripColors: List<Color>,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.gauge_colorimetric_strip),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val safeRangeText =
                if (assessment.kind == ParameterKind.TEMP && useFahrenheit) {
                    stringResource(
                        R.string.gauge_safe_range_f_format,
                        AquariumChemistryEngine.celsiusToFahrenheit(assessment.safeMin).toString(),
                        AquariumChemistryEngine.celsiusToFahrenheit(assessment.safeMax).toString(),
                    )
                } else {
                    stringResource(
                        R.string.gauge_safe_range_format,
                        AquariumChemistryEngine.round2(assessment.safeMin).toString(),
                        AquariumChemistryEngine.round2(assessment.safeMax).toString(),
                        assessment.kind.unit,
                    )
                }
            Text(
                text = safeRangeText,
                style = MonoMetricSmall,
                color = statusTextColor(ParameterStatus.OPTIMAL),
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(18.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(9.dp)),
        ) {
            drawRoundRect(
                brush = Brush.horizontalGradient(colors = stripColors),
                cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
            )
            val markerX = (animatedNeedle * size.width).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
            drawCircle(
                color = Color.White,
                radius = 7.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
            )
            drawCircle(
                color = activeAccent,
                radius = 4.5.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
            )
        }
    }
}

private fun colorimetricGradientFor(kind: ParameterKind): List<Color> = when (kind) {
    ParameterKind.AMMONIA -> listOf(Color(0xFFFDE047), Color(0xFF84CC16), Color(0xFF16A34A), Color(0xFF065F46))
    ParameterKind.NITRITE -> listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC026D3), Color(0xFF881337))
    ParameterKind.NITRATE -> listOf(Color(0xFFFDE047), Color(0xFFFB923C), Color(0xFFEF4444), Color(0xFF991B1B))
    ParameterKind.PH -> listOf(Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF06B6D4), Color(0xFF6366F1))
    else -> listOf(KelpEmerald, ReefCyan, ReefAmber, CoralSalmon)
}

/**
 * Multi-parameter trend sparkline Canvas plotting recent water test history.
 */
@Composable
fun WaterTrendChart(
    logs: List<WaterTestLog>,
    kind: ParameterKind,
    useFahrenheit: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val chronological = logs.sortedBy { it.timestampEpochMs }.takeLast(10)
    val values =
        chronological.mapNotNull { log ->
            val raw = extractParameterValue(log, kind) ?: return@mapNotNull null
            if (kind == ParameterKind.TEMP && useFahrenheit) {
                AquariumChemistryEngine.celsiusToFahrenheit(raw)
            } else {
                raw
            }
        }
    val displayUnit = if (kind == ParameterKind.TEMP && useFahrenheit) "°F" else kind.unit

    if (values.size < 2) {
        Text(
            text = stringResource(R.string.trend_min_logs_format, stringResource(kind.shortLabelRes)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 12.dp),
        )
        return
    }

    val minVal = values.min()
    val maxVal = values.max()
    Column(modifier = modifier.fillMaxWidth()) {
        WaterTrendCanvas(values = values, kind = kind, minVal = minVal, maxVal = maxVal)
        TrendChartFooter(minVal = minVal, latestVal = values.last(), maxVal = maxVal, unit = displayUnit)
    }
}

@Composable
private fun WaterTrendCanvas(values: List<Double>, kind: ParameterKind, minVal: Double, maxVal: Double) {
    val span = (maxVal - minVal).coerceAtLeast(0.5)
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(100.dp),
    ) {
        val padH = 12.dp.toPx()
        val padV = 12.dp.toPx()
        val w = size.width - padH * 2
        val h = size.height - padV * 2

        listOf(0f, 0.5f, 1f).forEach { frac ->
            val y = padV + h * frac
            drawLine(
                color = gridColor.copy(alpha = 0.45f),
                start = Offset(padH, y),
                end = Offset(size.width - padH, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val stepX = w / (values.size - 1).coerceAtLeast(1)
        val path = Path()
        val points =
            values.mapIndexed { index, v ->
                val x = padH + index * stepX
                val yNorm = ((v - minVal) / span).toFloat().coerceIn(0f, 1f)
                Offset(x, padV + h * (1f - yNorm))
            }

        points.forEachIndexed { idx, pt ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path = path, color = primaryColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        points.forEachIndexed { idx, pt ->
            val isSpike = (kind == ParameterKind.AMMONIA || kind == ParameterKind.NITRITE) && values[idx] >= 0.25
            drawCircle(
                color = if (isSpike) CoralSalmon else primaryColor,
                radius = if (isSpike) 5.dp.toPx() else 3.5.dp.toPx(),
                center = pt,
            )
        }
    }
}

@Composable
private fun TrendChartFooter(minVal: Double, latestVal: Double, maxVal: Double, unit: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.trend_min_format, AquariumChemistryEngine.round2(minVal).toString(), unit),
            style = MonoMetricSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text =
            stringResource(
                R.string.trend_latest_format,
                AquariumChemistryEngine.round2(latestVal).toString(),
                unit,
            ),
            style = MonoMetricSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(R.string.trend_max_format, AquariumChemistryEngine.round2(maxVal).toString(), unit),
            style = MonoMetricSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun extractParameterValue(log: WaterTestLog, kind: ParameterKind): Double? = when (kind) {
    ParameterKind.AMMONIA -> log.ammoniaPpm
    ParameterKind.NITRITE -> log.nitritePpm
    ParameterKind.NITRATE -> log.nitratePpm
    ParameterKind.PH -> log.ph
    ParameterKind.KH -> log.khDkh
    ParameterKind.GH -> log.ghDgh
    ParameterKind.TEMP -> log.tempC
    ParameterKind.SALINITY -> log.salinitySg
    ParameterKind.CALCIUM -> log.calciumPpm
    ParameterKind.ALKALINITY -> log.alkalinityDkh
    ParameterKind.MAGNESIUM -> log.magnesiumPpm
}

/**
 * Custom Canvas Nitrogen Cycle 3-Curve Graph (NH3 -> NO2 -> NO3) with live stage indicator.
 */
@Composable
fun NitrogenCycleGraph(stage: NitrogenCycleStage, modifier: Modifier = Modifier) {
    val markerFraction =
        when (stage) {
            NitrogenCycleStage.NOT_STARTED -> 0.06f
            NitrogenCycleStage.AMMONIA_SPIKE -> 0.28f
            NitrogenCycleStage.NITRITE_SPIKE -> 0.56f
            NitrogenCycleStage.NITRATE_BUILDING -> 0.78f
            NitrogenCycleStage.CYCLED -> 0.94f
        }
    val guideColor = MaterialTheme.colorScheme.primary
    val baselineColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth().testTag("nitrogen_cycle_graph")) {
        Canvas(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(130.dp),
        ) {
            val pad = 12.dp.toPx()
            val w = size.width - pad * 2
            val h = size.height - pad * 2
            val baseY = pad + h

            drawLine(
                color = baselineColor,
                start = Offset(pad, baseY),
                end = Offset(size.width - pad, baseY),
                strokeWidth = 1.5.dp.toPx(),
            )

            // NH3 bell curve (peaks around x = 0.25)
            val nh3Path = Path()
            val no2Path = Path()
            val no3Path = Path()
            val steps = 40
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val x = pad + w * t
                val nh3Y = baseY - h * 0.85f * bell(t, 0.25f, 0.14f)
                val no2Y = baseY - h * 0.80f * bell(t, 0.55f, 0.15f)
                val no3Y = baseY - h * 0.78f * sigmoid(t, 0.65f, 9f)
                if (i == 0) {
                    nh3Path.moveTo(x, nh3Y)
                    no2Path.moveTo(x, no2Y)
                    no3Path.moveTo(x, no3Y)
                } else {
                    nh3Path.lineTo(x, nh3Y)
                    no2Path.lineTo(x, no2Y)
                    no3Path.lineTo(x, no3Y)
                }
            }

            drawPath(nh3Path, color = CoralSalmon, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(no2Path, color = ReefAmber, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(no3Path, color = KelpEmerald, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            // Vertical current-stage indicator
            val markerX = pad + w * markerFraction
            drawLine(
                color = guideColor,
                start = Offset(markerX, pad),
                end = Offset(markerX, baseY),
                strokeWidth = 2.dp.toPx(),
            )
            drawCircle(color = guideColor, radius = 6.dp.toPx(), center = Offset(markerX, pad + 6.dp.toPx()))
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LegendDot("NH3", CoralSalmon)
            LegendDot("NO2", ReefAmber)
            LegendDot("NO3", KelpEmerald)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Text(text = label, style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun bell(x: Float, center: Float, width: Float): Float {
    val d = (x - center) / width
    return kotlin.math.exp(-0.5 * d * d).toFloat()
}

private fun sigmoid(x: Float, midpoint: Float, steepness: Float): Float =
    (1.0 / (1.0 + kotlin.math.exp(-steepness * (x - midpoint).toDouble()))).toFloat()

@Composable
fun ProFeatureGateCard(
    title: String,
    description: String,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().testTag("pro_gate_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.cd_pro_feature_locked),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onEnableProPreview,
                modifier = Modifier.testTag("enable_pro_preview_inline_button"),
            ) {
                Text(stringResource(R.string.action_explore_pro_plan), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun MetricChipBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MonoMetricMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
