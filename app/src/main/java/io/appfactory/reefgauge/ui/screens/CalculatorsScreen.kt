package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.DosingCalculatorEngine
import io.appfactory.reefgauge.domain.model.DosingMethod
import io.appfactory.reefgauge.domain.model.NitrogenCycleAssessment
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.ui.components.MetricChipBox
import io.appfactory.reefgauge.ui.components.NitrogenCycleGraph
import io.appfactory.reefgauge.ui.components.ProFeatureGateCard
import io.appfactory.reefgauge.ui.components.StatusPill
import io.appfactory.reefgauge.ui.components.statusColor
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.MonoMetricMedium
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

@Composable
fun CalculatorsScreen(
    state: ReefGaugeUiState,
    initialTab: Int = 0,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf("Cycle", "Volume", "Dosing")

    Column(modifier = modifier.fillMaxSize().testTag("calculators_screen")) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, label ->
                val tag =
                    when (index) {
                        0 -> "calc_tab_cycle"
                        1 -> "calc_tab_volume"
                        else -> "calc_tab_dosing"
                    }
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag(tag),
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (selectedTab) {
                0 -> {
                    item(key = "cycle_panel") {
                        NitrogenCyclePanel(assessment = state.cycleAssessment)
                    }
                }
                1 -> {
                    item(key = "volume_panel") {
                        TankVolumeCalculatorPanel()
                    }
                }
                else -> {
                    if (state.isPro) {
                        item(key = "dosing_panel") {
                            DosingAndAdvancedChemistryPanel(
                                defaultVolumeLiters = state.activeTank?.volumeLiters ?: 75.0,
                            )
                        }
                    } else {
                        item(key = "dosing_pro_gate") {
                            ProFeatureGateCard(
                                title = "Pro Dosing & Advanced Chemistry",
                                description =
                                "Unlock Planted EI / PPS-Pro fertilizer schedules, Reef Two-Part " +
                                    "Ca/Alk/Mg dosing, Toxic Free-Ammonia (NH3), and CO2 Drop-Checker calculators.",
                                onEnableProPreview = onEnableProPreview,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NitrogenCyclePanel(assessment: NitrogenCycleAssessment?) {
    if (assessment == null) return
    val status =
        when (assessment.progressPercent) {
            100 -> ParameterStatus.OPTIMAL
            in 50..99 -> ParameterStatus.CAUTION
            else -> ParameterStatus.DANGER
        }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Nitrogen Cycle Tracker",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusPill(label = assessment.stage.displayName, status = status)
            }
            NitrogenCycleGraph(stage = assessment.stage)
            LinearProgressIndicator(
                progress = { assessment.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(text = assessment.headline, style = MaterialTheme.typography.titleMedium)
            Text(
                text = assessment.guidance,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChipBox(
                    label = "NH3",
                    value = "${assessment.latestAmmonia} ppm",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = "NO2",
                    value = "${assessment.latestNitrite} ppm",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = "NO3",
                    value = "${assessment.latestNitrate} ppm",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text =
                if (assessment.estimatedDaysRemaining == 0) {
                    "Cycle complete — ready for steady stocking."
                } else {
                    "Estimated ~${assessment.estimatedDaysRemaining} days remaining."
                },
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TankVolumeCalculatorPanel() {
    var shapeName by rememberSaveable { mutableStateOf(TankShape.RECTANGULAR.name) }
    var lengthCm by rememberSaveable { mutableStateOf("60") }
    var widthCm by rememberSaveable { mutableStateOf("35") }
    var heightCm by rememberSaveable { mutableStateOf("40") }
    var bowDepthCm by rememberSaveable { mutableStateOf("8") }
    var substrateCm by rememberSaveable { mutableStateOf("5") }
    var hardscapePct by rememberSaveable { mutableStateOf("10") }
    var wcPct by rememberSaveable { mutableStateOf("30") }

    val shape = runCatching { TankShape.valueOf(shapeName) }.getOrDefault(TankShape.RECTANGULAR)
    val result =
        AquariumChemistryEngine.calculateTankVolume(
            shape = shape,
            lengthCm = lengthCm.toDoubleOrNull() ?: 0.0,
            widthCm = widthCm.toDoubleOrNull() ?: 0.0,
            heightCm = heightCm.toDoubleOrNull() ?: 0.0,
            bowDepthCm = bowDepthCm.toDoubleOrNull() ?: 0.0,
            substrateDepthCm = substrateCm.toDoubleOrNull() ?: 0.0,
            hardscapeDisplacementPercent = hardscapePct.toDoubleOrNull() ?: 0.0,
            waterChangePercent = wcPct.toDoubleOrNull() ?: 25.0,
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tank Volume & Water-Change Calculator", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TankShape.entries.forEach { option ->
                    FilterChip(
                        selected = option == shape,
                        onClick = { shapeName = option.name },
                        label = { Text(option.displayName, maxLines = 1) },
                    )
                }
            }
            VolumeDimensionFields(
                shape = shape,
                lengthCm = lengthCm,
                widthCm = widthCm,
                heightCm = heightCm,
                bowDepthCm = bowDepthCm,
                substrateCm = substrateCm,
                hardscapePct = hardscapePct,
                wcPct = wcPct,
                onLengthChange = { lengthCm = it },
                onWidthChange = { widthCm = it },
                onHeightChange = { heightCm = it },
                onBowChange = { bowDepthCm = it },
                onSubstrateChange = { substrateCm = it },
                onHardscapeChange = { hardscapePct = it },
                onWcChange = { wcPct = it },
            )

            VolumeResultSummary(result = result, wcPct = wcPct)
        }
    }
}

@Composable
private fun VolumeResultSummary(result: io.appfactory.reefgauge.domain.model.TankVolumeResult, wcPct: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricChipBox(
            label = "Net Water (L)",
            value = "${result.netWaterLiters} L",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).testTag("volume_result_liters"),
        )
        MetricChipBox(
            label = "US Gallons",
            value = "${result.netUsGallons} gal",
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
        )
    }
    Text(
        text =
        "Gross: ${result.grossLiters} L · Substrate displaced: ${result.substrateLiters} L · " +
            "Water change (${wcPct.ifBlank { "0" }}%): ${result.waterChangeLiters} L " +
            "(${result.waterChangeUsGallons} gal)",
        style = MonoMetricSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun VolumeDimensionFields(
    shape: TankShape,
    lengthCm: String,
    widthCm: String,
    heightCm: String,
    bowDepthCm: String,
    substrateCm: String,
    hardscapePct: String,
    wcPct: String,
    onLengthChange: (String) -> Unit,
    onWidthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onBowChange: (String) -> Unit,
    onSubstrateChange: (String) -> Unit,
    onHardscapeChange: (String) -> Unit,
    onWcChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            label = if (shape == TankShape.CYLINDER) "Diameter (cm)" else "Length (cm)",
            value = lengthCm,
            onValueChange = onLengthChange,
            modifier = Modifier.weight(1f).testTag("input_length_cm"),
        )
        if (shape != TankShape.CYLINDER) {
            NumericField(
                label = "Width (cm)",
                value = widthCm,
                onValueChange = onWidthChange,
                modifier = Modifier.weight(1f).testTag("input_width_cm"),
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            label = "Height (cm)",
            value = heightCm,
            onValueChange = onHeightChange,
            modifier = Modifier.weight(1f).testTag("input_height_cm"),
        )
        if (shape == TankShape.BOWFRONT) {
            NumericField("Bow (cm)", bowDepthCm, onBowChange, Modifier.weight(1f))
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            label = "Substrate (cm)",
            value = substrateCm,
            onValueChange = onSubstrateChange,
            modifier = Modifier.weight(1f).testTag("input_substrate_cm"),
        )
        NumericField("Hardscape %", hardscapePct, onHardscapeChange, Modifier.weight(1f))
    }
    NumericField("Water Change %", wcPct, onWcChange, Modifier.fillMaxWidth())
}

@Composable
private fun DosingAndAdvancedChemistryPanel(defaultVolumeLiters: Double) {
    var methodName by rememberSaveable { mutableStateOf(DosingMethod.ESTIMATIVE_INDEX.name) }
    val defaultVolStr = AquariumChemistryEngine.round1(defaultVolumeLiters).toString()
    var volumeText by rememberSaveable(defaultVolStr) { mutableStateOf(defaultVolStr) }
    var currentCa by rememberSaveable { mutableStateOf("380") }
    var targetCa by rememberSaveable { mutableStateOf("420") }
    var currentAlk by rememberSaveable { mutableStateOf("7.2") }
    var targetAlk by rememberSaveable { mutableStateOf("8.5") }
    var currentMg by rememberSaveable { mutableStateOf("1240") }
    var targetMg by rememberSaveable { mutableStateOf("1320") }

    val method = runCatching { DosingMethod.valueOf(methodName) }.getOrDefault(DosingMethod.ESTIMATIVE_INDEX)
    val volume = volumeText.toDoubleOrNull() ?: defaultVolumeLiters
    val dosingPlan =
        when (method) {
            DosingMethod.ESTIMATIVE_INDEX -> DosingCalculatorEngine.calculatePlantedEiSchedule(volume)
            DosingMethod.PPS_PRO -> DosingCalculatorEngine.calculatePlantedPpsProSchedule(volume)
            DosingMethod.REEF_TWO_PART ->
                DosingCalculatorEngine.calculateReefTwoPart(
                    netVolumeLiters = volume,
                    currentCaPpm = currentCa.toDoubleOrNull() ?: 380.0,
                    targetCaPpm = targetCa.toDoubleOrNull() ?: 420.0,
                    currentAlkDkh = currentAlk.toDoubleOrNull() ?: 7.5,
                    targetAlkDkh = targetAlk.toDoubleOrNull() ?: 8.5,
                    currentMgPpm = currentMg.toDoubleOrNull() ?: 1250.0,
                    targetMgPpm = targetMg.toDoubleOrNull() ?: 1320.0,
                )
        }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().testTag("dosing_schedule_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Fertilizer & Reef Dosing Calculator", style = MaterialTheme.typography.titleLarge)
                DosingMethodChipRow(selected = method, onSelect = { methodName = it.name })
                NumericField(
                    label = "Net Water Volume (L)",
                    value = volumeText,
                    onValueChange = { volumeText = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (method == DosingMethod.REEF_TWO_PART) {
                    ReefTwoPartFields(
                        currentCa,
                        targetCa,
                        currentAlk,
                        targetAlk,
                        currentMg,
                        targetMg,
                        { currentCa = it },
                        { targetCa = it },
                        { currentAlk = it },
                        { targetAlk = it },
                        { currentMg = it },
                        { targetMg = it },
                    )
                }
                Text(text = dosingPlan.headline, style = MaterialTheme.typography.titleSmall)
                DosingScheduleEntries(schedule = dosingPlan.schedule)
                Text(
                    text = dosingPlan.safetyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ToxicAmmoniaAndCo2Card()
    }
}

@Composable
private fun DosingMethodChipRow(selected: DosingMethod, onSelect: (DosingMethod) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DosingMethod.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = Modifier.testTag("dosing_method_${option.name}"),
                label = { Text(option.displayName, maxLines = 1) },
            )
        }
    }
}

@Composable
private fun ReefTwoPartFields(
    currentCa: String,
    targetCa: String,
    currentAlk: String,
    targetAlk: String,
    currentMg: String,
    targetMg: String,
    onCurrentCaChange: (String) -> Unit,
    onTargetCaChange: (String) -> Unit,
    onCurrentAlkChange: (String) -> Unit,
    onTargetAlkChange: (String) -> Unit,
    onCurrentMgChange: (String) -> Unit,
    onTargetMgChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField("Cur Ca (ppm)", currentCa, onCurrentCaChange, Modifier.weight(1f))
        NumericField("Tgt Ca (ppm)", targetCa, onTargetCaChange, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField("Cur Alk (dKH)", currentAlk, onCurrentAlkChange, Modifier.weight(1f))
        NumericField("Tgt Alk (dKH)", targetAlk, onTargetAlkChange, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField("Cur Mg (ppm)", currentMg, onCurrentMgChange, Modifier.weight(1f))
        NumericField("Tgt Mg (ppm)", targetMg, onTargetMgChange, Modifier.weight(1f))
    }
}

@Composable
private fun DosingScheduleEntries(schedule: List<io.appfactory.reefgauge.domain.model.DosingScheduleEntry>) {
    schedule.forEach { entry ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(entry.supplement, style = MaterialTheme.typography.titleSmall)
                    Text(entry.dayLabel, style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                }
                Text(entry.doseAmount, style = MonoMetricMedium)
                Text(
                    entry.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ToxicAmmoniaAndCo2Card() {
    var tanPpm by rememberSaveable { mutableStateOf("0.5") }
    var phText by rememberSaveable { mutableStateOf("7.2") }
    var tempText by rememberSaveable { mutableStateOf("25.0") }
    var khText by rememberSaveable { mutableStateOf("4.0") }

    val nh3 =
        AquariumChemistryEngine.calculateToxicAmmonia(
            totalAmmoniaPpm = tanPpm.toDoubleOrNull() ?: 0.0,
            ph = phText.toDoubleOrNull() ?: 7.0,
            tempC = tempText.toDoubleOrNull() ?: 25.0,
        )
    val co2 =
        AquariumChemistryEngine.calculateCo2DropChecker(
            ph = phText.toDoubleOrNull() ?: 7.0,
            khDkh = khText.toDoubleOrNull() ?: 4.0,
        )

    Card(
        modifier = Modifier.fillMaxWidth().testTag("toxic_nh3_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Toxic Free-Ammonia (NH3) & CO2 Drop-Checker", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumericField("TAN (ppm)", tanPpm, { tanPpm = it }, Modifier.weight(1f))
                NumericField("pH", phText, { phText = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumericField("Temp (°C)", tempText, { tempText = it }, Modifier.weight(1f))
                NumericField("KH (dKH)", khText, { khText = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChipBox(
                    label = "Free NH3 (${nh3.unIonizedFractionPercent}%)",
                    value = "${nh3.unIonizedNh3Ppm} ppm",
                    accent = statusColor(nh3.status),
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = "CO2 (${co2.indicatorColor})",
                    value = "${co2.co2Ppm} ppm",
                    accent = statusColor(co2.status),
                    modifier = Modifier.weight(1f).testTag("co2_drop_checker_card"),
                )
            }
            Text(nh3.summary, style = MaterialTheme.typography.bodySmall, color = statusColor(nh3.status))
            Text(
                text = co2.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NumericField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(input)
            }
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}
