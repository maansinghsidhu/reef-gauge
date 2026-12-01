package io.appfactory.reefgauge.ui

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.MaintenanceNotificationHelper
import io.appfactory.reefgauge.ui.screens.AdvisorScreen
import io.appfactory.reefgauge.ui.screens.CalculatorsScreen
import io.appfactory.reefgauge.ui.screens.DashboardScreen
import io.appfactory.reefgauge.ui.screens.SettingsScreen
import io.appfactory.reefgauge.ui.screens.SpeciesScreen
import io.appfactory.reefgauge.ui.sheets.AddTankSheet
import io.appfactory.reefgauge.ui.sheets.LogWaterTestSheet
import io.appfactory.reefgauge.ui.sheets.RestoreBackupDialog
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.state.ReefGaugeViewModel

private enum class ReefTab(
    val label: String,
    val icon: ImageVector,
    val tag: String,
) {
    DASHBOARD("Tank", Icons.Filled.WaterDrop, "nav_dashboard"),
    CALCULATORS("Cycle", Icons.Filled.Calculate, "nav_calculators"),
    SPECIES("Species", Icons.Filled.Pets, "nav_species"),
    ADVISOR("Advisor", Icons.Filled.AutoAwesome, "nav_advisor"),
    SETTINGS("Settings", Icons.Filled.Settings, "nav_settings"),
}

@Composable
fun AppRoot(
    viewModel: ReefGaugeViewModel,
    initialShortcutAction: String? = null,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppRootContent(
        state = state,
        initialShortcutAction = initialShortcutAction,
        onSelectTank = viewModel::selectTank,
        onSaveTank = viewModel::saveTank,
        onLogWaterTest = viewModel::logWaterTest,
        onDeleteLog = viewModel::deleteWaterTest,
        onSelectGaugeParam = viewModel::selectGaugeParameter,
        onMarkTaskDone = viewModel::markTaskDone,
        onSnoozeTask = viewModel::snoozeTask,
        onToggleStockSpecies = viewModel::toggleStockSpecies,
        onRunAdvisor = viewModel::runAiAdvisor,
        onExportPdf = viewModel::exportPdfReport,
        onExportCsv = viewModel::exportCsvReport,
        onSetTier = viewModel::setPreviewTier,
        onSetUseFahrenheit = viewModel::setUseFahrenheit,
        onSetUseGallons = viewModel::setUseGallons,
        onSetThemeMode = viewModel::setThemeMode,
        onSetDynamicColor = viewModel::setDynamicColor,
        onDismissOnboarding = viewModel::dismissOnboarding,
        onExportBackup = viewModel::exportBackupJson,
        onRestoreBackup = viewModel::restoreBackupJson,
        onSendTestNotification = viewModel::sendTestMaintenanceNotification,
        onSignIn = viewModel::signIn,
        onSignOut = viewModel::signOut,
        onClearSnackbar = viewModel::clearSnackbar,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRootContent(
    state: ReefGaugeUiState,
    initialShortcutAction: String? = null,
    onSelectTank: (String) -> Unit = {},
    onSaveTank: (TankProfile) -> Unit = {},
    onLogWaterTest: (WaterTestLog) -> Unit = {},
    onDeleteLog: (String) -> Unit = {},
    onSelectGaugeParam: (ParameterKind) -> Unit = {},
    onMarkTaskDone: (String) -> Unit = {},
    onSnoozeTask: (String) -> Unit = {},
    onToggleStockSpecies: (String) -> Unit = {},
    onRunAdvisor: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onSetTier: (AppTier) -> Unit = {},
    onSetUseFahrenheit: (Boolean) -> Unit = {},
    onSetUseGallons: (Boolean) -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit = {},
    onSetDynamicColor: (Boolean) -> Unit = {},
    onDismissOnboarding: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onRestoreBackup: (String) -> Unit = {},
    onSendTestNotification: () -> Unit = {},
    onSignIn: (Activity?) -> Unit = {},
    onSignOut: () -> Unit = {},
    onClearSnackbar: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var calcInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showAddTankSheet by rememberSaveable { mutableStateOf(false) }
    var showRestoreDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialShortcutAction) {
        when (initialShortcutAction) {
            MaintenanceNotificationHelper.ACTION_LOG_TEST -> {
                selectedTabIndex = ReefTab.DASHBOARD.ordinal
                showLogSheet = true
            }
            MaintenanceNotificationHelper.ACTION_DOSING_CALC -> {
                calcInitialTab = 2
                selectedTabIndex = ReefTab.CALCULATORS.ordinal
            }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearSnackbar()
    }

    val currentTab = ReefTab.entries.getOrElse(selectedTabIndex) { ReefTab.DASHBOARD }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { ReefGaugeTopBar(isPro = state.isPro) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (currentTab == ReefTab.DASHBOARD && state.activeTank != null) {
                ExtendedFloatingActionButton(
                    onClick = { showLogSheet = true },
                    modifier = Modifier.testTag("log_test_fab"),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Log Test", maxLines = 1) },
                )
            }
        },
        bottomBar = {
            ReefGaugeBottomBar(
                selectedTabIndex = selectedTabIndex,
                onSelectTab = { selectedTabIndex = it },
            )
        },
    ) { innerPadding ->
        AppTabHost(
            currentTab = currentTab,
            calcInitialTab = calcInitialTab,
            state = state,
            onSelectTank = onSelectTank,
            onOpenAddTank = { showAddTankSheet = true },
            onOpenLogTest = { showLogSheet = true },
            onOpenRestoreBackup = { showRestoreDialog = true },
            onSelectGaugeParam = onSelectGaugeParam,
            onMarkTaskDone = onMarkTaskDone,
            onSnoozeTask = onSnoozeTask,
            onDeleteLog = onDeleteLog,
            onToggleStockSpecies = onToggleStockSpecies,
            onRunAdvisor = onRunAdvisor,
            onExportPdf = onExportPdf,
            onExportCsv = onExportCsv,
            onSetTier = onSetTier,
            onSetUseFahrenheit = onSetUseFahrenheit,
            onSetUseGallons = onSetUseGallons,
            onSetThemeMode = onSetThemeMode,
            onSetDynamicColor = onSetDynamicColor,
            onDismissOnboarding = onDismissOnboarding,
            onExportBackup = onExportBackup,
            onSendTestNotification = onSendTestNotification,
            onSignIn = onSignIn,
            onSignOut = onSignOut,
            modifier = Modifier.padding(innerPadding),
        )
    }

    AppModalSheets(
        activeTank = state.activeTank,
        showLogSheet = showLogSheet,
        showAddTankSheet = showAddTankSheet,
        showRestoreDialog = showRestoreDialog,
        onDismissLogSheet = { showLogSheet = false },
        onDismissAddTankSheet = { showAddTankSheet = false },
        onDismissRestoreDialog = { showRestoreDialog = false },
        onLogWaterTest = onLogWaterTest,
        onSaveTank = onSaveTank,
        onRestoreBackup = onRestoreBackup,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReefGaugeTopBar(isPro: Boolean) {
    TopAppBar(
        title = {
            Text(
                text = if (isPro) "ReefGauge PRO" else "ReefGauge",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun ReefGaugeBottomBar(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
) {
    NavigationBar {
        ReefTab.entries.forEachIndexed { idx, tab ->
            NavigationBarItem(
                selected = selectedTabIndex == idx,
                onClick = { onSelectTab(idx) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.tag),
            )
        }
    }
}

@Composable
private fun AppTabHost(
    currentTab: ReefTab,
    calcInitialTab: Int,
    state: ReefGaugeUiState,
    onSelectTank: (String) -> Unit,
    onOpenAddTank: () -> Unit,
    onOpenLogTest: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onSelectGaugeParam: (ParameterKind) -> Unit,
    onMarkTaskDone: (String) -> Unit,
    onSnoozeTask: (String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onToggleStockSpecies: (String) -> Unit,
    onRunAdvisor: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onSetTier: (AppTier) -> Unit,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onDismissOnboarding: () -> Unit,
    onExportBackup: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (currentTab) {
        ReefTab.DASHBOARD ->
            DashboardScreen(
                state = state,
                onSelectTank = onSelectTank,
                onOpenAddTank = onOpenAddTank,
                onOpenLogTest = onOpenLogTest,
                onSelectGaugeParam = onSelectGaugeParam,
                onMarkTaskDone = onMarkTaskDone,
                onSnoozeTask = onSnoozeTask,
                onDeleteLog = onDeleteLog,
                onDismissOnboarding = onDismissOnboarding,
                onEnableProPreview = { onSetTier(AppTier.PRO) },
                modifier = modifier,
            )
        ReefTab.CALCULATORS ->
            CalculatorsScreen(
                state = state,
                initialTab = calcInitialTab,
                onEnableProPreview = { onSetTier(AppTier.PRO) },
                modifier = modifier,
            )
        ReefTab.SPECIES ->
            SpeciesScreen(
                state = state,
                onToggleStockSpecies = onToggleStockSpecies,
                onEnableProPreview = { onSetTier(AppTier.PRO) },
                modifier = modifier,
            )
        ReefTab.ADVISOR ->
            AdvisorScreen(
                state = state,
                onRunAdvisor = onRunAdvisor,
                onExportPdf = onExportPdf,
                onExportCsv = onExportCsv,
                onEnableProPreview = { onSetTier(AppTier.PRO) },
                modifier = modifier,
            )
        ReefTab.SETTINGS ->
            SettingsScreen(
                state = state,
                onSetTier = onSetTier,
                onSetUseFahrenheit = onSetUseFahrenheit,
                onSetUseGallons = onSetUseGallons,
                onSetThemeMode = onSetThemeMode,
                onSetDynamicColor = onSetDynamicColor,
                onExportBackup = onExportBackup,
                onOpenRestoreBackup = onOpenRestoreBackup,
                onSendTestNotification = onSendTestNotification,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
                modifier = modifier,
            )
    }
}

@Composable
private fun AppModalSheets(
    activeTank: TankProfile?,
    showLogSheet: Boolean,
    showAddTankSheet: Boolean,
    showRestoreDialog: Boolean,
    onDismissLogSheet: () -> Unit,
    onDismissAddTankSheet: () -> Unit,
    onDismissRestoreDialog: () -> Unit,
    onLogWaterTest: (WaterTestLog) -> Unit,
    onSaveTank: (TankProfile) -> Unit,
    onRestoreBackup: (String) -> Unit,
) {
    if (showLogSheet && activeTank != null) {
        LogWaterTestSheet(tank = activeTank, onDismiss = onDismissLogSheet, onSave = onLogWaterTest)
    }
    if (showAddTankSheet) {
        AddTankSheet(onDismiss = onDismissAddTankSheet, onSave = onSaveTank)
    }
    if (showRestoreDialog) {
        RestoreBackupDialog(onDismiss = onDismissRestoreDialog, onRestore = onRestoreBackup)
    }
}
