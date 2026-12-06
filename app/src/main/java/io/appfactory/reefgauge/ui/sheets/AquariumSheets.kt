package io.appfactory.reefgauge.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LogWaterTestSheet(tank: TankProfile, onDismiss: () -> Unit, onSave: (WaterTestLog) -> Unit) {
    val defaultPh = ((tank.targetPhMin + tank.targetPhMax) / 2.0).toString()
    var nh3 by rememberSaveable { mutableStateOf("0.0") }
    var no2 by rememberSaveable { mutableStateOf("0.0") }
    var no3 by rememberSaveable { mutableStateOf("10.0") }
    var ph by rememberSaveable { mutableStateOf(defaultPh) }
    var kh by rememberSaveable { mutableStateOf("4.0") }
    var gh by rememberSaveable { mutableStateOf("6.0") }
    var tempC by rememberSaveable { mutableStateOf("25.0") }
    var salinitySg by rememberSaveable { mutableStateOf("1.025") }
    var caPpm by rememberSaveable { mutableStateOf("420") }
    var alkDkh by rememberSaveable { mutableStateOf("8.5") }
    var mgPpm by rememberSaveable { mutableStateOf("1320") }
    var notes by rememberSaveable { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(R.string.sheet_log_test_title_format, tank.name),
                style = MaterialTheme.typography.titleLarge,
            )
            CoreParameterFields(
                nh3,
                no2,
                no3,
                ph,
                kh,
                gh,
                tempC,
                { nh3 = it },
                { no2 = it },
                { no3 = it },
                { ph = it },
                { kh = it },
                { gh = it },
                { tempC = it },
            )
            if (tank.tankType.isMarine) {
                MarineParameterFields(
                    salinitySg,
                    caPpm,
                    alkDkh,
                    mgPpm,
                    { salinitySg = it },
                    { caPpm = it },
                    { alkDkh = it },
                    { mgPpm = it },
                )
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.sheet_notes_optional)) },
                modifier = Modifier.fillMaxWidth().testTag("input_notes"),
                singleLine = true,
            )
            SheetActionButtons(
                confirmLabel = stringResource(R.string.sheet_save_reading),
                confirmTag = "save_water_test_button",
                onDismiss = onDismiss,
                onConfirm = {
                    val values =
                        LogTestValues(nh3, no2, no3, ph, kh, gh, tempC, salinitySg, caPpm, alkDkh, mgPpm, notes)
                    onSave(buildWaterTestLog(tank, values))
                    onDismiss()
                },
            )
        }
    }
}

@Suppress("LongParameterList")
private data class LogTestValues(
    val nh3: String,
    val no2: String,
    val no3: String,
    val ph: String,
    val kh: String,
    val gh: String,
    val tempC: String,
    val salinitySg: String,
    val caPpm: String,
    val alkDkh: String,
    val mgPpm: String,
    val notes: String,
)

private fun buildWaterTestLog(tank: TankProfile, v: LogTestValues): WaterTestLog = WaterTestLog(
    id = UUID.randomUUID().toString(),
    tankId = tank.id,
    timestampEpochMs = System.currentTimeMillis(),
    ammoniaPpm = v.nh3.toDoubleOrNull() ?: 0.0,
    nitritePpm = v.no2.toDoubleOrNull() ?: 0.0,
    nitratePpm = v.no3.toDoubleOrNull() ?: 0.0,
    ph = v.ph.toDoubleOrNull() ?: 7.0,
    khDkh = v.kh.toDoubleOrNull() ?: 4.0,
    ghDgh = v.gh.toDoubleOrNull() ?: 6.0,
    tempC = v.tempC.toDoubleOrNull() ?: 25.0,
    salinitySg = if (tank.tankType.isMarine) v.salinitySg.toDoubleOrNull() else null,
    calciumPpm = if (tank.tankType.isMarine) v.caPpm.toDoubleOrNull() else null,
    alkalinityDkh = if (tank.tankType.isMarine) v.alkDkh.toDoubleOrNull() else null,
    magnesiumPpm = if (tank.tankType.isMarine) v.mgPpm.toDoubleOrNull() else null,
    notes = v.notes.trim(),
)

@Composable
private fun CoreParameterFields(
    nh3: String,
    no2: String,
    no3: String,
    ph: String,
    kh: String,
    gh: String,
    tempC: String,
    onNh3Change: (String) -> Unit,
    onNo2Change: (String) -> Unit,
    onNo3Change: (String) -> Unit,
    onPhChange: (String) -> Unit,
    onKhChange: (String) -> Unit,
    onGhChange: (String) -> Unit,
    onTempChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetDecimalField(
            stringResource(R.string.field_nh3_ppm),
            nh3,
            onNh3Change,
            Modifier.weight(1f).testTag("input_nh3"),
        )
        SheetDecimalField(
            stringResource(R.string.field_no2_ppm),
            no2,
            onNo2Change,
            Modifier.weight(1f).testTag("input_no2"),
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetDecimalField(
            stringResource(R.string.field_no3_ppm),
            no3,
            onNo3Change,
            Modifier.weight(1f).testTag("input_no3"),
        )
        SheetDecimalField(stringResource(R.string.calc_ph), ph, onPhChange, Modifier.weight(1f).testTag("input_ph"))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetDecimalField(stringResource(R.string.calc_kh_dkh), kh, onKhChange, Modifier.weight(1f).testTag("input_kh"))
        SheetDecimalField(
            stringResource(R.string.field_gh_dgh),
            gh,
            onGhChange,
            Modifier.weight(1f).testTag("input_gh"),
        )
    }
    SheetDecimalField(
        stringResource(R.string.calc_temp_c),
        tempC,
        onTempChange,
        Modifier.fillMaxWidth().testTag("input_temp"),
    )
}

@Composable
private fun MarineParameterFields(
    salinitySg: String,
    caPpm: String,
    alkDkh: String,
    mgPpm: String,
    onSalinityChange: (String) -> Unit,
    onCaChange: (String) -> Unit,
    onAlkChange: (String) -> Unit,
    onMgChange: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetDecimalField(stringResource(R.string.field_sg), salinitySg, onSalinityChange, Modifier.weight(1f))
        SheetDecimalField(stringResource(R.string.field_ca_ppm), caPpm, onCaChange, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetDecimalField(stringResource(R.string.field_alk_dkh), alkDkh, onAlkChange, Modifier.weight(1f))
        SheetDecimalField(stringResource(R.string.field_mg_ppm), mgPpm, onMgChange, Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AddTankSheet(onDismiss: () -> Unit, onSave: (TankProfile) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var volumeLiters by rememberSaveable { mutableStateOf("120") }
    var tankTypeName by rememberSaveable { mutableStateOf(TankType.REEF_MIXED.name) }
    var wcPercent by rememberSaveable { mutableStateOf("25") }
    var wcInterval by rememberSaveable { mutableStateOf("7") }

    val selectedType = runCatching { TankType.valueOf(tankTypeName) }.getOrDefault(TankType.FRESHWATER_COMMUNITY)
    val typeLabel = stringResource(selectedType.displayNameRes)
    val defaultTankName = stringResource(R.string.sheet_default_tank_name_format, typeLabel)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.sheet_add_tank_title), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.sheet_tank_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_tank_name"),
            )
            TankTypeChipRow(selectedType = selectedType, onSelect = { tankTypeName = it.name })
            SheetDecimalField(
                stringResource(R.string.field_volume_l),
                volumeLiters,
                { volumeLiters = it },
                Modifier.fillMaxWidth().testTag("input_tank_volume"),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SheetDecimalField(
                    label = stringResource(R.string.field_wc_pct),
                    value = wcPercent,
                    onValueChange = { wcPercent = it },
                    modifier = Modifier.weight(1f).testTag("input_tank_wc_pct"),
                )
                SheetDecimalField(
                    label = stringResource(R.string.field_interval_d),
                    value = wcInterval,
                    onValueChange = { wcInterval = it },
                    modifier = Modifier.weight(1f).testTag("input_tank_interval_d"),
                )
            }
            SheetActionButtons(
                confirmLabel = stringResource(R.string.sheet_create_tank),
                confirmTag = "save_tank_button",
                onDismiss = onDismiss,
                onConfirm = {
                    val now = System.currentTimeMillis()
                    onSave(
                        TankProfile(
                            id = UUID.randomUUID().toString(),
                            name = name.trim().ifBlank { defaultTankName },
                            tankType = selectedType,
                            volumeLiters = (volumeLiters.toDoubleOrNull() ?: 75.0).coerceAtLeast(5.0),
                            waterChangePercent = (wcPercent.toIntOrNull() ?: 25).coerceIn(5, 80),
                            waterChangeIntervalDays = (wcInterval.toIntOrNull() ?: 7).coerceIn(1, 60),
                            lastWaterChangeEpochMs = now,
                            createdEpochMs = now,
                        ),
                    )
                    onDismiss()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TankTypeChipRow(selectedType: TankType, onSelect: (TankType) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TankType.entries.forEach { option ->
            FilterChip(
                selected = option == selectedType,
                onClick = { onSelect(option) },
                modifier = Modifier.testTag("tank_type_${option.name}"),
                label = { Text(stringResource(option.displayNameRes), maxLines = 1) },
            )
        }
    }
}

@Composable
private fun SheetActionButtons(
    confirmLabel: String,
    confirmTag: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).testTag("sheet_cancel_button")) {
            Text(stringResource(R.string.action_cancel))
        }
        Button(onClick = onConfirm, modifier = Modifier.weight(1f).testTag(confirmTag)) { Text(confirmLabel) }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RestoreBackupDialog(onDismiss: () -> Unit, onRestore: (String) -> Unit) {
    var jsonText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_restore_title)) },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text(stringResource(R.string.dialog_restore_label)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth().testTag("restore_json_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onRestore(jsonText)
                    onDismiss()
                },
                enabled = jsonText.isNotBlank(),
                modifier = Modifier.testTag("confirm_restore_button"),
            ) {
                Text(stringResource(R.string.action_restore))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_restore_button")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun SheetDecimalField(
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
