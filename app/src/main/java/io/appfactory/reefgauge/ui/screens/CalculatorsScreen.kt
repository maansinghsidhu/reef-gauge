package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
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
    val tabs =
        listOf(
            stringResource(R.string.calc_tab_cycle),
            stringResource(R.string.calc_tab_volume),
            stringResource(R.string.calc_tab_dosing),
        )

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
                        NitrogenCyclePanel(
                            assessment = state.cycleAssessment,
                            hasLogs = state.activeTankLogs.isNotEmpty(),
                        )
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
                                title = stringResource(R.string.calc_dosing_gate_title),
                                description = stringResource(R.string.calc_dosing_gate_desc),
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
private fun NitrogenCyclePanel(assessment: NitrogenCycleAssessment?, hasLogs: Boolean) {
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
                    text = stringResource(R.string.calc_cycle_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusPill(label = stringResource(assessment.stage.displayNameRes), status = status)
            }
            NitrogenCycleGraph(stage = assessment.stage)
            LinearProgressIndicator(
                progress = { assessment.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = localizedCycleHeadline(assessment.stage, hasLogs),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = localizedCycleGuidance(assessment.stage, hasLogs),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChipBox(
                    label = stringResource(R.string.param_ammonia_short),
                    value = stringResource(R.string.calc_ppm_format, assessment.latestAmmonia.toString()),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.param_nitrite_short),
                    value = stringResource(R.string.calc_ppm_format, assessment.latestNitrite.toString()),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.param_nitrate_short),
                    value = stringResource(R.string.calc_ppm_format, assessment.latestNitrate.toString()),
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text =
                if (assessment.estimatedDaysRemaining == 0) {
                    stringResource(R.string.calc_cycle_complete)
                } else {
                    stringResource(R.string.calc_cycle_days_remaining_format, assessment.estimatedDaysRemaining)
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
            Text(stringResource(R.string.calc_volume_title), style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TankShape.entries.forEach { option ->
                    FilterChip(
                        selected = option == shape,
                        onClick = { shapeName = option.name },
                        modifier = Modifier.testTag("tank_shape_${option.name}"),
                        label = { Text(stringResource(option.displayNameRes), maxLines = 1) },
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
            label = stringResource(R.string.calc_net_water_l),
            value = stringResource(R.string.unit_liters_format, result.netWaterLiters.toString()),
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).testTag("volume_result_liters"),
        )
        MetricChipBox(
            label = stringResource(R.string.calc_us_gallons),
            value = stringResource(R.string.unit_gallons_format, result.netUsGallons.toString()),
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
        )
    }
    Text(
        text =
        stringResource(
            R.string.calc_volume_summary_format,
            result.grossLiters.toString(),
            result.substrateLiters.toString(),
            wcPct.ifBlank { "0" },
            result.waterChangeLiters.toString(),
            result.waterChangeUsGallons.toString(),
        ),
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
            label = stringResource(
                if (shape == TankShape.CYLINDER) R.string.calc_diameter_cm else R.string.calc_length_cm,
            ),
            value = lengthCm,
            onValueChange = onLengthChange,
            modifier = Modifier.weight(1f).testTag("input_length_cm"),
        )
        if (shape != TankShape.CYLINDER) {
            NumericField(
                label = stringResource(R.string.calc_width_cm),
                value = widthCm,
                onValueChange = onWidthChange,
                modifier = Modifier.weight(1f).testTag("input_width_cm"),
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            label = stringResource(R.string.calc_height_cm),
            value = heightCm,
            onValueChange = onHeightChange,
            modifier = Modifier.weight(1f).testTag("input_height_cm"),
        )
        if (shape == TankShape.BOWFRONT) {
            NumericField(
                stringResource(R.string.calc_bow_cm),
                bowDepthCm,
                onBowChange,
                Modifier.weight(1f).testTag("input_bow_cm"),
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            label = stringResource(R.string.calc_substrate_cm),
            value = substrateCm,
            onValueChange = onSubstrateChange,
            modifier = Modifier.weight(1f).testTag("input_substrate_cm"),
        )
        NumericField(
            stringResource(R.string.calc_hardscape_pct),
            hardscapePct,
            onHardscapeChange,
            Modifier.weight(1f).testTag("input_hardscape_pct"),
        )
    }
    NumericField(
        stringResource(R.string.calc_water_change_pct),
        wcPct,
        onWcChange,
        Modifier.fillMaxWidth().testTag("input_wc_pct"),
    )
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
        localizedDosingPlan(
            method = method,
            volumeLiters = volume,
            currentCaPpm = currentCa.toDoubleOrNull() ?: 380.0,
            targetCaPpm = targetCa.toDoubleOrNull() ?: 420.0,
            currentAlkDkh = currentAlk.toDoubleOrNull() ?: 7.5,
            targetAlkDkh = targetAlk.toDoubleOrNull() ?: 8.5,
            currentMgPpm = currentMg.toDoubleOrNull() ?: 1250.0,
            targetMgPpm = targetMg.toDoubleOrNull() ?: 1320.0,
        )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().testTag("dosing_schedule_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.calc_dosing_title), style = MaterialTheme.typography.titleLarge)
                DosingMethodChipRow(selected = method, onSelect = { methodName = it.name })
                NumericField(
                    label = stringResource(R.string.calc_net_water_volume_l),
                    value = volumeText,
                    onValueChange = { volumeText = it },
                    modifier = Modifier.fillMaxWidth().testTag("dosing_volume_input"),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DosingMethodChipRow(selected: DosingMethod, onSelect: (DosingMethod) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DosingMethod.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = Modifier.testTag("dosing_method_${option.name}"),
                label = { Text(stringResource(option.displayNameRes), maxLines = 1) },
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
        NumericField(
            stringResource(R.string.calc_cur_ca_ppm),
            currentCa,
            onCurrentCaChange,
            Modifier.weight(1f).testTag("dosing_cur_ca"),
        )
        NumericField(
            stringResource(R.string.calc_tgt_ca_ppm),
            targetCa,
            onTargetCaChange,
            Modifier.weight(1f).testTag("dosing_tgt_ca"),
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            stringResource(R.string.calc_cur_alk_dkh),
            currentAlk,
            onCurrentAlkChange,
            Modifier.weight(1f).testTag("dosing_cur_alk"),
        )
        NumericField(
            stringResource(R.string.calc_tgt_alk_dkh),
            targetAlk,
            onTargetAlkChange,
            Modifier.weight(1f).testTag("dosing_tgt_alk"),
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(
            stringResource(R.string.calc_cur_mg_ppm),
            currentMg,
            onCurrentMgChange,
            Modifier.weight(1f).testTag("dosing_cur_mg"),
        )
        NumericField(
            stringResource(R.string.calc_tgt_mg_ppm),
            targetMg,
            onTargetMgChange,
            Modifier.weight(1f).testTag("dosing_tgt_mg"),
        )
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
            Text(stringResource(R.string.calc_nh3_co2_title), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumericField(
                    stringResource(R.string.calc_tan_ppm),
                    tanPpm,
                    { tanPpm = it },
                    Modifier.weight(1f).testTag("nh3_tan_input"),
                )
                NumericField(
                    stringResource(R.string.calc_ph),
                    phText,
                    { phText = it },
                    Modifier.weight(1f).testTag("nh3_ph_input"),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumericField(
                    stringResource(R.string.calc_temp_c),
                    tempText,
                    { tempText = it },
                    Modifier.weight(1f).testTag("nh3_temp_input"),
                )
                NumericField(
                    stringResource(R.string.calc_kh_dkh),
                    khText,
                    { khText = it },
                    Modifier.weight(1f).testTag("nh3_kh_input"),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChipBox(
                    label = stringResource(R.string.calc_free_nh3_format, nh3.unIonizedFractionPercent.toString()),
                    value = stringResource(R.string.calc_ppm_format, nh3.unIonizedNh3Ppm.toString()),
                    accent = statusColor(nh3.status),
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.calc_co2_format, localizedCo2Color(co2)),
                    value = stringResource(R.string.calc_ppm_format, co2.co2Ppm.toString()),
                    accent = statusColor(co2.status),
                    modifier = Modifier.weight(1f).testTag("co2_drop_checker_card"),
                )
            }
            Text(localizedNh3Summary(nh3), style = MaterialTheme.typography.bodySmall, color = statusColor(nh3.status))
            Text(
                text = localizedCo2Summary(co2),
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
