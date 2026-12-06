package io.appfactory.reefgauge.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.BillingPlan
import io.appfactory.reefgauge.platform.MaintenanceNotificationHelper
import io.appfactory.reefgauge.ui.screens.AdvisorScreen
import io.appfactory.reefgauge.ui.screens.AuthScreen
import io.appfactory.reefgauge.ui.screens.CalculatorsScreen
import io.appfactory.reefgauge.ui.screens.DashboardScreen
import io.appfactory.reefgauge.ui.screens.LegalDocumentSheet
import io.appfactory.reefgauge.ui.screens.SettingsScreen
import io.appfactory.reefgauge.ui.screens.SpeciesScreen
import io.appfactory.reefgauge.ui.screens.SubscriptionScreen
import io.appfactory.reefgauge.ui.screens.privacyPolicySections
import io.appfactory.reefgauge.ui.screens.termsOfServiceSections
import io.appfactory.reefgauge.ui.sheets.AddTankSheet
import io.appfactory.reefgauge.ui.sheets.LogWaterTestSheet
import io.appfactory.reefgauge.ui.sheets.RestoreBackupDialog
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.state.ReefGaugeViewModel

private enum class ReefTab(@StringRes val labelRes: Int, val icon: ImageVector, val tag: String) {
    DASHBOARD(R.string.nav_tank, Icons.Filled.WaterDrop, "nav_dashboard"),
    CALCULATORS(R.string.nav_cycle, Icons.Filled.Calculate, "nav_calculators"),
    SPECIES(R.string.nav_species, Icons.Filled.Pets, "nav_species"),
    ADVISOR(R.string.nav_advisor, Icons.Filled.AutoAwesome, "nav_advisor"),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings, "nav_settings"),
}

@Suppress("LongParameterList")
data class AppRootActions(
    val onSelectTank: (String) -> Unit = {},
    val onSaveTank: (TankProfile) -> Unit = {},
    val onDeleteTank: (String) -> Unit = {},
    val onLogWaterTest: (WaterTestLog) -> Unit = {},
    val onDeleteLog: (String) -> Unit = {},
    val onSelectGaugeParam: (ParameterKind) -> Unit = {},
    val onMarkTaskDone: (String) -> Unit = {},
    val onSnoozeTask: (String) -> Unit = {},
    val onToggleStockSpecies: (String) -> Unit = {},
    val onRunAdvisor: () -> Unit = {},
    val onExportPdf: () -> Unit = {},
    val onExportCsv: () -> Unit = {},
    val onSetTier: (AppTier) -> Unit = {},
    val onLaunchPurchase: (Activity?, BillingPlan) -> Unit = { _, _ -> },
    val onRestorePurchases: () -> Unit = {},
    val onSetUseFahrenheit: (Boolean) -> Unit = {},
    val onSetUseGallons: (Boolean) -> Unit = {},
    val onSetThemeMode: (ThemeMode) -> Unit = {},
    val onSetDynamicColor: (Boolean) -> Unit = {},
    val onSetHapticsEnabled: (Boolean) -> Unit = {},
    val onDismissOnboarding: () -> Unit = {},
    val onExportBackup: () -> Unit = {},
    val onRestoreBackup: (String) -> Unit = {},
    val onClearExportCache: () -> Unit = {},
    val onSendTestNotification: () -> Unit = {},
    val onGoogleSignIn: (Context, () -> Unit) -> Unit = { _, _ -> },
    val onEmailSignIn: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    val onCreateAccount: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    val onSendPasswordReset: (String) -> Unit = {},
    val onClearAuthMessages: () -> Unit = {},
    val onSyncNow: () -> Unit = {},
    val onSignOut: () -> Unit = {},
    val onConfirmDeleteAccount: () -> Unit = {},
    val onReauthGoogleAndDelete: (Context) -> Unit = {},
    val onReauthEmailAndDelete: (String) -> Unit = {},
    val onDismissDeleteReauth: () -> Unit = {},
    val onShowMessage: (String) -> Unit = {},
    val onClearSnackbar: () -> Unit = {},
)

@Composable
fun AppRoot(viewModel: ReefGaugeViewModel, initialShortcutAction: String? = null, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val actions =
        remember(viewModel) {
            AppRootActions(
                onSelectTank = viewModel::selectTank,
                onSaveTank = viewModel::saveTank,
                onDeleteTank = viewModel::deleteTank,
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
                onLaunchPurchase = viewModel::launchSubscriptionPurchase,
                onRestorePurchases = viewModel::restorePurchasesPreview,
                onSetUseFahrenheit = viewModel::setUseFahrenheit,
                onSetUseGallons = viewModel::setUseGallons,
                onSetThemeMode = viewModel::setThemeMode,
                onSetDynamicColor = viewModel::setDynamicColor,
                onSetHapticsEnabled = viewModel::setHapticsEnabled,
                onDismissOnboarding = viewModel::dismissOnboarding,
                onExportBackup = viewModel::exportBackupJson,
                onRestoreBackup = viewModel::restoreBackupJson,
                onClearExportCache = viewModel::clearExportCache,
                onSendTestNotification = viewModel::sendTestMaintenanceNotification,
                onGoogleSignIn = viewModel::signInWithGoogle,
                onEmailSignIn = viewModel::signInWithEmail,
                onCreateAccount = viewModel::createAccountWithEmail,
                onSendPasswordReset = viewModel::sendPasswordReset,
                onClearAuthMessages = viewModel::clearAuthMessages,
                onSyncNow = viewModel::syncNow,
                onSignOut = viewModel::signOut,
                onConfirmDeleteAccount = viewModel::confirmDeleteAccount,
                onReauthGoogleAndDelete = viewModel::reauthenticateAndDeleteWithGoogle,
                onReauthEmailAndDelete = viewModel::reauthenticateAndDeleteWithEmail,
                onDismissDeleteReauth = viewModel::dismissDeleteReauth,
                onShowMessage = viewModel::showMessage,
                onClearSnackbar = viewModel::clearSnackbar,
            )
        }
    AppRootContent(
        state = state,
        initialShortcutAction = initialShortcutAction,
        actions = actions,
        modifier = modifier,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRootContent(
    state: ReefGaugeUiState,
    initialShortcutAction: String? = null,
    actions: AppRootActions = AppRootActions(),
    modifier: Modifier = Modifier,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var calcInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showAddTankSheet by rememberSaveable { mutableStateOf(false) }
    var showRestoreDialog by rememberSaveable { mutableStateOf(false) }
    var showAuthScreen by rememberSaveable { mutableStateOf(false) }
    var showSubscriptionScreen by rememberSaveable { mutableStateOf(false) }
    var legalSheetType by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    ShortcutHandlerEffect(
        action = initialShortcutAction,
        onOpenLogTest = {
            selectedTabIndex = ReefTab.DASHBOARD.ordinal
            showLogSheet = true
        },
        onOpenDosingCalc = {
            calcInitialTab = 2
            selectedTabIndex = ReefTab.CALCULATORS.ordinal
        },
    )

    LaunchedEffect(state.snackbarMessage, showAuthScreen, showSubscriptionScreen) {
        if (showAuthScreen || showSubscriptionScreen) return@LaunchedEffect
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(msg)
        actions.onClearSnackbar()
    }

    Box(modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
        AppRootScreenHost(
            state = state,
            actions = actions,
            selectedTabIndex = selectedTabIndex,
            calcInitialTab = calcInitialTab,
            showAuthScreen = showAuthScreen,
            showSubscriptionScreen = showSubscriptionScreen,
            snackbarHostState = snackbarHostState,
            onSelectTab = { selectedTabIndex = it },
            onOpenLogSheet = { showLogSheet = true },
            onOpenAddTankSheet = { showAddTankSheet = true },
            onOpenRestoreDialog = { showRestoreDialog = true },
            onSetShowAuthScreen = { showAuthScreen = it },
            onSetShowSubscriptionScreen = { showSubscriptionScreen = it },
            onOpenLegalSheet = { legalSheetType = it },
        )

        AppModalSheets(
            activeTank = state.activeTank,
            showLogSheet = showLogSheet,
            showAddTankSheet = showAddTankSheet,
            showRestoreDialog = showRestoreDialog,
            onDismissLogSheet = { showLogSheet = false },
            onDismissAddTankSheet = { showAddTankSheet = false },
            onDismissRestoreDialog = { showRestoreDialog = false },
            onLogWaterTest = actions.onLogWaterTest,
            onSaveTank = actions.onSaveTank,
            onRestoreBackup = actions.onRestoreBackup,
        )

        LegalSheetHost(legalSheetType = legalSheetType, onDismiss = { legalSheetType = null })
    }
}

@Suppress("LongParameterList")
@Composable
private fun AppRootScreenHost(
    state: ReefGaugeUiState,
    actions: AppRootActions,
    selectedTabIndex: Int,
    calcInitialTab: Int,
    showAuthScreen: Boolean,
    showSubscriptionScreen: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (Int) -> Unit,
    onOpenLogSheet: () -> Unit,
    onOpenAddTankSheet: () -> Unit,
    onOpenRestoreDialog: () -> Unit,
    onSetShowAuthScreen: (Boolean) -> Unit,
    onSetShowSubscriptionScreen: (Boolean) -> Unit,
    onOpenLegalSheet: (String) -> Unit,
) {
    val context = LocalContext.current
    val currentTab = ReefTab.entries.getOrElse(selectedTabIndex) { ReefTab.DASHBOARD }
    val saveableStateHolder = rememberSaveableStateHolder()

    when {
        showAuthScreen && state.authCapabilities.isSignInSupported -> {
            BackHandler { onSetShowAuthScreen(false) }
            AuthScreen(
                isBusy = state.isAuthBusy,
                errorMessage = state.authErrorMessage,
                infoMessage = state.authInfoMessage,
                onGoogleSignIn = { actCtx -> actions.onGoogleSignIn(actCtx) { onSetShowAuthScreen(false) } },
                onEmailSignIn = { email, password ->
                    actions.onEmailSignIn(email, password) { onSetShowAuthScreen(false) }
                },
                onCreateAccount = { name, email, password ->
                    actions.onCreateAccount(name, email, password) { onSetShowAuthScreen(false) }
                },
                onSendPasswordReset = actions.onSendPasswordReset,
                onClearMessages = actions.onClearAuthMessages,
                onContinueOffline = { onSetShowAuthScreen(false) },
            )
        }
        showSubscriptionScreen -> {
            BackHandler { onSetShowSubscriptionScreen(false) }
            SubscriptionScreen(
                currentTier = state.tier,
                isBillingLive = state.isBillingLive,
                billingCatalog = state.billingCatalog,
                isCloudSupported = state.authCapabilities.isCloudSyncSupported,
                snackbarMessage = state.snackbarMessage,
                onClearSnackbar = actions.onClearSnackbar,
                onSetTier = actions.onSetTier,
                onLaunchPurchase = actions.onLaunchPurchase,
                onRestorePurchases = actions.onRestorePurchases,
                onManagePlaySubscription = { openPlaySubscriptions(context) },
                onOpenPrivacyPolicy = { onOpenLegalSheet("PRIVACY") },
                onOpenTermsOfService = { onOpenLegalSheet("TERMS") },
                onBack = { onSetShowSubscriptionScreen(false) },
            )
        }
        else -> {
            saveableStateHolder.SaveableStateProvider("main_scaffold") {
                MainAppScaffold(
                    currentTab = currentTab,
                    selectedTabIndex = selectedTabIndex,
                    calcInitialTab = calcInitialTab,
                    state = state,
                    actions = actions,
                    snackbarHostState = snackbarHostState,
                    onSelectTab = onSelectTab,
                    onOpenLogSheet = onOpenLogSheet,
                    onOpenAddTankSheet = onOpenAddTankSheet,
                    onOpenRestoreDialog = onOpenRestoreDialog,
                    onOpenAuthScreen = {
                        actions.onClearAuthMessages()
                        onSetShowAuthScreen(true)
                    },
                    onOpenSubscriptionScreen = { onSetShowSubscriptionScreen(true) },
                    onOpenLegalSheet = onOpenLegalSheet,
                )
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun MainAppScaffold(
    currentTab: ReefTab,
    selectedTabIndex: Int,
    calcInitialTab: Int,
    state: ReefGaugeUiState,
    actions: AppRootActions,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (Int) -> Unit,
    onOpenLogSheet: () -> Unit,
    onOpenAddTankSheet: () -> Unit,
    onOpenRestoreDialog: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onOpenSubscriptionScreen: () -> Unit,
    onOpenLegalSheet: (String) -> Unit,
) {
    val barInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = barInsets,
        topBar = {
            ReefGaugeTopBar(
                isPro = state.isPro,
                windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ReefGaugeLogFab(
                visible = currentTab == ReefTab.DASHBOARD && state.activeTank != null,
                onClick = onOpenLogSheet,
            )
        },
        bottomBar = {
            ReefGaugeBottomBar(
                selectedTabIndex = selectedTabIndex,
                onSelectTab = onSelectTab,
                windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
        },
    ) { innerPadding ->
        AppTabHost(
            currentTab = currentTab,
            calcInitialTab = calcInitialTab,
            state = state,
            actions = actions,
            onOpenAddTank = onOpenAddTankSheet,
            onOpenLogTest = onOpenLogSheet,
            onOpenRestoreBackup = onOpenRestoreDialog,
            onOpenAuthScreen = onOpenAuthScreen,
            onOpenSubscriptionScreen = onOpenSubscriptionScreen,
            onOpenPrivacyPolicy = { onOpenLegalSheet("PRIVACY") },
            onOpenTermsOfService = { onOpenLegalSheet("TERMS") },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun LegalSheetHost(legalSheetType: String?, onDismiss: () -> Unit) {
    when (legalSheetType) {
        "PRIVACY" ->
            LegalDocumentSheet(
                title = stringResource(R.string.legal_privacy_title),
                paragraphs = privacyPolicySections(),
                onDismiss = onDismiss,
            )
        "TERMS" ->
            LegalDocumentSheet(
                title = stringResource(R.string.legal_terms_title),
                paragraphs = termsOfServiceSections(),
                onDismiss = onDismiss,
            )
    }
}

@Composable
private fun ReefGaugeLogFab(visible: Boolean, onClick: () -> Unit) {
    if (!visible) return
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = Modifier.testTag("log_test_fab"),
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = { Text(stringResource(R.string.action_log_test), maxLines = 1) },
    )
}

@Composable
private fun ShortcutHandlerEffect(action: String?, onOpenLogTest: () -> Unit, onOpenDosingCalc: () -> Unit) {
    LaunchedEffect(action) {
        when (action) {
            MaintenanceNotificationHelper.ACTION_LOG_TEST -> onOpenLogTest()
            MaintenanceNotificationHelper.ACTION_DOSING_CALC -> onOpenDosingCalc()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReefGaugeTopBar(isPro: Boolean, windowInsets: WindowInsets) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(if (isPro) R.string.app_name_pro else R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        windowInsets = windowInsets,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun ReefGaugeBottomBar(selectedTabIndex: Int, onSelectTab: (Int) -> Unit, windowInsets: WindowInsets) {
    NavigationBar(windowInsets = windowInsets) {
        ReefTab.entries.forEachIndexed { idx, tab ->
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selectedTabIndex == idx,
                onClick = { onSelectTab(idx) },
                icon = { Icon(tab.icon, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.tag),
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun AppTabHost(
    currentTab: ReefTab,
    calcInitialTab: Int,
    state: ReefGaugeUiState,
    actions: AppRootActions,
    onOpenAddTank: () -> Unit,
    onOpenLogTest: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onOpenSubscriptionScreen: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (currentTab) {
        ReefTab.DASHBOARD ->
            DashboardScreen(
                state = state,
                onSelectTank = actions.onSelectTank,
                onOpenAddTank = onOpenAddTank,
                onDeleteTank = actions.onDeleteTank,
                onOpenLogTest = onOpenLogTest,
                onSelectGaugeParam = actions.onSelectGaugeParam,
                onMarkTaskDone = actions.onMarkTaskDone,
                onSnoozeTask = actions.onSnoozeTask,
                onDeleteLog = actions.onDeleteLog,
                onDismissOnboarding = actions.onDismissOnboarding,
                onEnableProPreview = onOpenSubscriptionScreen,
                modifier = modifier,
            )
        ReefTab.CALCULATORS ->
            CalculatorsScreen(
                state = state,
                initialTab = calcInitialTab,
                onEnableProPreview = onOpenSubscriptionScreen,
                modifier = modifier,
            )
        ReefTab.SPECIES ->
            SpeciesScreen(
                state = state,
                onToggleStockSpecies = actions.onToggleStockSpecies,
                onEnableProPreview = onOpenSubscriptionScreen,
                modifier = modifier,
            )
        ReefTab.ADVISOR ->
            AdvisorScreen(
                state = state,
                onRunAdvisor = actions.onRunAdvisor,
                onExportPdf = actions.onExportPdf,
                onExportCsv = actions.onExportCsv,
                onEnableProPreview = onOpenSubscriptionScreen,
                modifier = modifier,
            )
        ReefTab.SETTINGS ->
            SettingsScreen(
                state = state,
                onSetTier = actions.onSetTier,
                onSetUseFahrenheit = actions.onSetUseFahrenheit,
                onSetUseGallons = actions.onSetUseGallons,
                onSetThemeMode = actions.onSetThemeMode,
                onSetDynamicColor = actions.onSetDynamicColor,
                onSetHapticsEnabled = actions.onSetHapticsEnabled,
                onExportBackup = actions.onExportBackup,
                onOpenRestoreBackup = onOpenRestoreBackup,
                onClearExportCache = actions.onClearExportCache,
                onSendTestNotification = actions.onSendTestNotification,
                onOpenAuthScreen = onOpenAuthScreen,
                onOpenSubscriptionScreen = onOpenSubscriptionScreen,
                onSyncNow = actions.onSyncNow,
                onSignOut = actions.onSignOut,
                onConfirmDeleteAccount = actions.onConfirmDeleteAccount,
                onReauthGoogleAndDelete = actions.onReauthGoogleAndDelete,
                onReauthEmailAndDelete = actions.onReauthEmailAndDelete,
                onDismissDeleteReauth = actions.onDismissDeleteReauth,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                onOpenTermsOfService = onOpenTermsOfService,
                onShowMessage = actions.onShowMessage,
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

private fun openPlaySubscriptions(context: Context) {
    val intent =
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/account/subscriptions"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching { context.startActivity(intent) }
}
