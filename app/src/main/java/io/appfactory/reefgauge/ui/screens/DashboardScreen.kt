package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpikeAlert
import io.appfactory.reefgauge.domain.model.SpikeAlertKind
import io.appfactory.reefgauge.domain.model.TankHealthSummary
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.ui.components.ColorimetricSafeZoneGauge
import io.appfactory.reefgauge.ui.components.MetricChipBox
import io.appfactory.reefgauge.ui.components.StatusPill
import io.appfactory.reefgauge.ui.components.WaterTrendChart
import io.appfactory.reefgauge.ui.components.statusColor
import io.appfactory.reefgauge.ui.components.statusTextColor
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.CoralSalmon
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

@Suppress("LongParameterList")
@Composable
fun DashboardScreen(
    state: ReefGaugeUiState,
    onSelectTank: (String) -> Unit,
    onOpenAddTank: () -> Unit,
    onDeleteTank: (String) -> Unit,
    onOpenLogTest: () -> Unit,
    onSelectGaugeParam: (ParameterKind) -> Unit,
    onMarkTaskDone: (String) -> Unit,
    onSnoozeTask: (String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onDismissOnboarding: () -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteLogId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteTankId by rememberSaveable { mutableStateOf<String?>(null) }

    DashboardContentList(
        state = state,
        onSelectTank = onSelectTank,
        onOpenAddTank = onOpenAddTank,
        onRequestDeleteTank = { pendingDeleteTankId = it },
        onOpenLogTest = onOpenLogTest,
        onSelectGaugeParam = onSelectGaugeParam,
        onMarkTaskDone = onMarkTaskDone,
        onSnoozeTask = onSnoozeTask,
        onRequestDeleteLog = { pendingDeleteLogId = it },
        onDismissOnboarding = onDismissOnboarding,
        onEnableProPreview = onEnableProPreview,
        modifier = modifier,
    )

    DashboardConfirmDialogs(
        pendingDeleteLogId = pendingDeleteLogId,
        pendingDeleteTankId = pendingDeleteTankId,
        onDismissDeleteLog = { pendingDeleteLogId = null },
        onConfirmDeleteLog = {
            onDeleteLog(it)
            pendingDeleteLogId = null
        },
        onDismissDeleteTank = { pendingDeleteTankId = null },
        onConfirmDeleteTank = {
            onDeleteTank(it)
            pendingDeleteTankId = null
        },
    )
}

@Suppress("LongParameterList")
@Composable
private fun DashboardContentList(
    state: ReefGaugeUiState,
    onSelectTank: (String) -> Unit,
    onOpenAddTank: () -> Unit,
    onRequestDeleteTank: (String) -> Unit,
    onOpenLogTest: () -> Unit,
    onSelectGaugeParam: (ParameterKind) -> Unit,
    onMarkTaskDone: (String) -> Unit,
    onSnoozeTask: (String) -> Unit,
    onRequestDeleteLog: (String) -> Unit,
    onDismissOnboarding: () -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!state.preferences.onboardingDismissed) {
            item(key = "onboarding") {
                OnboardingWelcomeCard(onDismiss = onDismissOnboarding, onLogFirstTest = onOpenLogTest)
            }
        }
        item(key = "tank_switcher") {
            TankSwitcherBar(
                tanks = state.tanks,
                activeTank = state.activeTank,
                isPro = state.isPro,
                useGallons = state.preferences.useGallons,
                onSelectTank = onSelectTank,
                onOpenAddTank = onOpenAddTank,
                onEnableProPreview = onEnableProPreview,
            )
        }
        val activeTank = state.activeTank
        if (activeTank == null) {
            item(key = "empty_tank") { EmptyTankCard(onAddTank = onOpenAddTank) }
            return@LazyColumn
        }
        val health = state.healthSummary
        if (health != null && (health.structuredAlerts.isNotEmpty() || health.spikeAlerts.isNotEmpty())) {
            item(key = "spike_alerts") {
                SpikeAlertBanner(alerts = health.spikeAlerts, structuredAlerts = health.structuredAlerts)
            }
        }
        item(key = "gauge_card") {
            SafeZoneGaugeCard(
                tank = activeTank,
                health = health,
                selectedKind = state.selectedGaugeParameter,
                useFahrenheit = state.preferences.useFahrenheit,
                hapticsEnabled = state.preferences.hapticsEnabled,
                canDeleteTank = state.tanks.size > 1,
                onSelectKind = onSelectGaugeParam,
                onOpenLogTest = onOpenLogTest,
                onRequestDeleteTank = { onRequestDeleteTank(activeTank.id) },
            )
        }
        item(key = "trend_card") {
            TrendSparklineCard(
                logs = state.activeTankLogs,
                selectedKind = state.selectedGaugeParameter,
                useFahrenheit = state.preferences.useFahrenheit,
            )
        }
        if (state.activeTankTasks.isNotEmpty()) {
            item(key = "maintenance_header") {
                Text(
                    text = stringResource(R.string.dashboard_maintenance_header),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(state.activeTankTasks, key = { it.id }) { task ->
                MaintenanceTaskCard(task, { onMarkTaskDone(task.id) }, { onSnoozeTask(task.id) })
            }
        }
        item(key = "recent_logs_header") { RecentLogsHeader(count = state.activeTankLogs.size) }
        if (state.activeTankLogs.isEmpty()) {
            item(key = "empty_logs") { EmptyLogsCard() }
        } else {
            items(state.activeTankLogs.take(6), key = { it.id }) { log ->
                WaterTestLogRow(log, state.preferences.useFahrenheit) { onRequestDeleteLog(log.id) }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DashboardConfirmDialogs(
    pendingDeleteLogId: String?,
    pendingDeleteTankId: String?,
    onDismissDeleteLog: () -> Unit,
    onConfirmDeleteLog: (String) -> Unit,
    onDismissDeleteTank: () -> Unit,
    onConfirmDeleteTank: (String) -> Unit,
) {
    pendingDeleteLogId?.let { logId ->
        AlertDialog(
            onDismissRequest = onDismissDeleteLog,
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(stringResource(R.string.dialog_delete_test_title)) },
            text = { Text(stringResource(R.string.dialog_delete_test_body)) },
            confirmButton = {
                Button(
                    onClick = { onConfirmDeleteLog(logId) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_log_button"),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDeleteLog,
                    modifier = Modifier.testTag("cancel_delete_log_button"),
                ) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    pendingDeleteTankId?.let { tankId ->
        AlertDialog(
            onDismissRequest = onDismissDeleteTank,
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(stringResource(R.string.dialog_remove_tank_title)) },
            text = { Text(stringResource(R.string.dialog_remove_tank_body)) },
            confirmButton = {
                Button(
                    onClick = { onConfirmDeleteTank(tankId) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_tank_button"),
                ) {
                    Text(stringResource(R.string.action_remove))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDeleteTank,
                    modifier = Modifier.testTag("cancel_delete_tank_button"),
                ) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun RecentLogsHeader(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.dashboard_recent_tests_header),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.dashboard_tests_logged_format, count),
            style = MonoMetricSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyLogsCard() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.dashboard_empty_logs_title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.dashboard_empty_logs_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OnboardingWelcomeCard(onDismiss: () -> Unit, onLogFirstTest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("onboarding_banner"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.onboarding_welcome_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_onboarding_button"),
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_dismiss_welcome),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Text(
                text = stringResource(R.string.onboarding_welcome_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(onClick = onLogFirstTest, modifier = Modifier.testTag("onboarding_log_test_button")) {
                Text(stringResource(R.string.action_log_water_test))
            }
        }
    }
}

@Composable
private fun TankSwitcherBar(
    tanks: List<TankProfile>,
    activeTank: TankProfile?,
    isPro: Boolean,
    useGallons: Boolean,
    onSelectTank: (String) -> Unit,
    onOpenAddTank: () -> Unit,
    onEnableProPreview: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val visibleTanks = if (isPro) tanks else tanks.take(1)
        visibleTanks.forEach { tank ->
            val volLabel =
                if (useGallons) {
                    stringResource(
                        R.string.unit_gallons_format,
                        AquariumChemistryEngine.litersToUsGallons(tank.volumeLiters).toString(),
                    )
                } else {
                    stringResource(
                        R.string.unit_liters_format,
                        AquariumChemistryEngine.round1(tank.volumeLiters).toString(),
                    )
                }
            FilterChip(
                selected = tank.id == activeTank?.id,
                onClick = { onSelectTank(tank.id) },
                modifier = Modifier.testTag("tank_chip_${tank.id}"),
                label = {
                    Text(
                        text = "${tank.name} · $volLabel",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
        AssistChip(
            onClick = if (isPro || tanks.isEmpty()) onOpenAddTank else onEnableProPreview,
            modifier = Modifier.testTag("add_tank_button"),
            leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
            label = {
                Text(
                    text =
                    stringResource(
                        if (isPro || tanks.isEmpty()) R.string.action_add_tank else R.string.dashboard_multi_tank_pro,
                    ),
                    maxLines = 1,
                )
            },
        )
    }
}

@Composable
private fun EmptyTankCard(onAddTank: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.dashboard_empty_tank_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.dashboard_empty_tank_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onAddTank) {
                Text(stringResource(R.string.action_add_aquarium))
            }
        }
    }
}

@Composable
private fun SpikeAlertBanner(alerts: List<String>, structuredAlerts: List<SpikeAlert> = emptyList()) {
    val alertAccent = statusTextColor(ParameterStatus.DANGER)
    val displayAlerts =
        if (structuredAlerts.isNotEmpty()) {
            structuredAlerts.map { alert ->
                when (alert.kind) {
                    SpikeAlertKind.AMMONIA_SPIKE ->
                        stringResource(R.string.alert_ammonia_spike_format, alert.value.toString())
                    SpikeAlertKind.NITRITE_SPIKE ->
                        stringResource(R.string.alert_nitrite_spike_format, alert.value.toString())
                    SpikeAlertKind.FREE_NH3_TOXIC ->
                        stringResource(R.string.alert_free_nh3_format, alert.value.toString(), alert.ph.toString())
                }
            }
        } else {
            alerts
        }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("spike_alert_banner"),
        shape = MaterialTheme.shapes.medium,
        color = alertAccent.copy(alpha = 0.16f),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = stringResource(R.string.cd_toxic_spike_alert),
                    tint = alertAccent,
                )
                Text(
                    text = stringResource(R.string.dashboard_spike_alert_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = alertAccent,
                )
            }
            displayAlerts.forEach { msg ->
                Text(
                    text = "• $msg",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SafeZoneGaugeCard(
    tank: TankProfile,
    health: TankHealthSummary?,
    selectedKind: ParameterKind,
    useFahrenheit: Boolean,
    hapticsEnabled: Boolean,
    canDeleteTank: Boolean,
    onSelectKind: (ParameterKind) -> Unit,
    onOpenLogTest: () -> Unit,
    onRequestDeleteTank: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val assessments = health?.assessments.orEmpty()
    val activeAssessment = assessments.firstOrNull { it.kind == selectedKind } ?: assessments.firstOrNull()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SafeZoneGaugeHeader(
                tank = tank,
                health = health,
                canDeleteTank = canDeleteTank,
                onRequestDeleteTank = onRequestDeleteTank,
            )

            if (activeAssessment != null) {
                ColorimetricSafeZoneGauge(assessment = activeAssessment, useFahrenheit = useFahrenheit)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    assessments.forEach { item ->
                        FilterChip(
                            selected = item.kind == activeAssessment.kind,
                            onClick = {
                                if (hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectKind(item.kind)
                            },
                            modifier = Modifier.testTag("param_chip_${item.kind.name}"),
                            label = { Text(stringResource(item.kind.shortLabelRes), maxLines = 1) },
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.dashboard_log_to_activate_gauge),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onOpenLogTest, modifier = Modifier.testTag("empty_log_first_test_button")) {
                    Text(stringResource(R.string.action_log_first_test))
                }
            }
        }
    }
}

@Composable
private fun SafeZoneGaugeHeader(
    tank: TankProfile,
    health: TankHealthSummary?,
    canDeleteTank: Boolean,
    onRequestDeleteTank: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tank.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                stringResource(
                    R.string.dashboard_tank_health_format,
                    stringResource(tank.tankType.displayNameRes),
                    health?.score ?: 0,
                ),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            StatusPill(
                label = stringResource(health?.status?.labelRes ?: R.string.status_new),
                status = health?.status ?: ParameterStatus.CAUTION,
            )
            if (canDeleteTank) {
                IconButton(onClick = onRequestDeleteTank, modifier = Modifier.testTag("delete_tank_button")) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_remove_tank),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendSparklineCard(logs: List<WaterTestLog>, selectedKind: ParameterKind, useFahrenheit: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.dashboard_param_trend_format, stringResource(selectedKind.fullNameRes)),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            WaterTrendChart(logs = logs, kind = selectedKind, useFahrenheit = useFahrenheit)
        }
    }
}

@Composable
private fun MaintenanceTaskCard(task: MaintenanceTask, onMarkDone: () -> Unit, onSnooze: () -> Unit) {
    val now = System.currentTimeMillis()
    val effectiveBase = max(task.lastDoneEpochMs, task.snoozedUntilEpochMs - (task.intervalDays * 86_400_000L))
    val daysElapsed = ((now - effectiveBase) / 86_400_000L).toInt().coerceAtLeast(0)
    val daysLeft = task.intervalDays - daysElapsed
    val status =
        when {
            daysLeft <= 0 -> ParameterStatus.DANGER
            daysLeft <= 2 -> ParameterStatus.CAUTION
            else -> ParameterStatus.OPTIMAL
        }
    val dueText =
        when {
            daysLeft < 0 -> stringResource(R.string.maintenance_overdue_format, -daysLeft)
            daysLeft == 0 -> stringResource(R.string.maintenance_due_today)
            else -> stringResource(R.string.maintenance_due_in_format, daysLeft)
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = localizedTaskTitle(task),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.maintenance_interval_format, task.intervalDays, dueText),
                        style = MonoMetricSmall,
                        color = statusColor(status),
                        maxLines = 1,
                    )
                }
                StatusPill(label = dueText, status = status)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onMarkDone,
                    modifier = Modifier.weight(1f).testTag("mark_task_done_${task.id}"),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_mark_done), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier.weight(1f).testTag("snooze_task_${task.id}"),
                ) {
                    Icon(Icons.Filled.Snooze, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_snooze_1d), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun localizedTaskTitle(task: MaintenanceTask): String {
    val pctMatch = Regex("^(\\d+)% Water Change$").matchEntire(task.title)
    return when {
        task.title == "Weekly 30% Water Change" -> stringResource(R.string.seed_task_weekly_wc_format, 30)
        task.title == "Canister Filter Media Rinse" -> stringResource(R.string.seed_task_filter_rinse)
        pctMatch != null -> {
            val pct = pctMatch.groupValues[1].toIntOrNull() ?: 25
            stringResource(R.string.seed_task_wc_format, pct)
        }
        else -> task.title
    }
}

@Composable
private fun localizedSeedNote(notes: String): String = when (notes) {
    "Mid-cycle check" -> stringResource(R.string.seed_note_mid_cycle)
    "Nitrite clearing" -> stringResource(R.string.seed_note_nitrite_clearing)
    "Cycled & stable" -> stringResource(R.string.seed_note_cycled_stable)
    else -> notes
}

@Composable
private fun WaterTestLogRow(log: WaterTestLog, useFahrenheit: Boolean, onDelete: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val dateLabel =
        DateTimeFormatter
            .ofPattern("MMM d, HH:mm", locale)
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(log.timestampEpochMs))
    val tempLabel =
        if (useFahrenheit) {
            "${AquariumChemistryEngine.celsiusToFahrenheit(log.tempC)}°F"
        } else {
            "${AquariumChemistryEngine.round1(log.tempC)}°C"
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = dateLabel, style = MaterialTheme.typography.labelLarge)
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_log_button_${log.id}")) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_delete_water_test),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricChipBox(
                    label = stringResource(R.string.param_ammonia_short),
                    value = "${log.ammoniaPpm}",
                    accent = if (log.ammoniaPpm >= 0.25) CoralSalmon else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.param_nitrite_short),
                    value = "${log.nitritePpm}",
                    accent = if (log.nitritePpm >= 0.25) CoralSalmon else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.param_nitrate_short),
                    value = "${log.nitratePpm}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                MetricChipBox(
                    label = stringResource(R.string.param_ph_short),
                    value = "${log.ph}",
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            val summaryBase =
                stringResource(
                    R.string.dashboard_log_summary_format,
                    log.khDkh.toString(),
                    log.ghDgh.toString(),
                    tempLabel,
                )
            val displayNotes = localizedSeedNote(log.notes)
            Text(
                text = if (displayNotes.isNotBlank()) "$summaryBase · $displayNotes" else summaryBase,
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
