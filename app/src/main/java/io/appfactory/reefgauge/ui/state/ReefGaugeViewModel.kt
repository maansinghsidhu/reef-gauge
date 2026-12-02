package io.appfactory.reefgauge.ui.state

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.reefgauge.AppContainer
import io.appfactory.reefgauge.data.prefs.UserPreferences
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.NitrogenCycleEngine
import io.appfactory.reefgauge.domain.engine.SpeciesCatalog
import io.appfactory.reefgauge.domain.engine.SpeciesCompatibilityEngine
import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankStockItem
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AccountAuthRepository
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AiAdvisorRepository
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.CloudSyncRepository
import io.appfactory.reefgauge.platform.CloudSyncState
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.EntitlementRepository
import io.appfactory.reefgauge.platform.EntitlementSource
import io.appfactory.reefgauge.platform.MaintenanceNotificationHelper
import io.appfactory.reefgauge.platform.ReportExportManager
import io.appfactory.reefgauge.platform.TankHealthWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("TooManyFunctions", "LongParameterList")
class ReefGaugeViewModel(
    private val appContext: Context,
    private val repository: AquariumRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
    private val reportExportManager: ReportExportManager,
) : ViewModel() {
    private val selectedGaugeParam = MutableStateFlow(ParameterKind.AMMONIA)
    private val advisorReport = MutableStateFlow<AdvisorReport?>(null)
    private val isAdvisorLoading = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val exportedBackupJson = MutableStateFlow<String?>(null)
    private val authUiState = MutableStateFlow(AuthUiSnapshot())

    private val coreDataFlow =
        combine(
            repository.tanks,
            repository.waterTests,
            repository.maintenanceTasks,
            repository.stockItems,
            preferencesRepository.preferences,
        ) { tanks, tests, tasks, stock, prefs ->
            CoreSnapshot(tanks, tests, tasks, stock, prefs)
        }

    private val platformFlow =
        combine(
            entitlementRepository.tier,
            entitlementRepository.source,
            accountAuthRepository.accountState,
            cloudSyncRepository.syncState,
            selectedGaugeParam,
        ) { tier, source, account, sync, param ->
            PlatformSnapshot(tier, source, account, sync, param)
        }

    private val transientFlow =
        combine(
            advisorReport,
            isAdvisorLoading,
            snackbarMessage,
            exportedBackupJson,
            authUiState,
        ) { report, loading, snack, backup, auth ->
            TransientSnapshot(report, loading, snack, backup, auth)
        }

    val uiState: StateFlow<ReefGaugeUiState> =
        combine(coreDataFlow, platformFlow, transientFlow) { core, platform, transient ->
            val visibleTanks =
                if (platform.tier == AppTier.PRO) {
                    core.tanks
                } else {
                    core.tanks.take(1)
                }
            val activeTank =
                visibleTanks.firstOrNull { it.id == core.prefs.activeTankId }
                    ?: visibleTanks.firstOrNull()
            val tankLogs =
                if (activeTank != null) {
                    core.tests.filter { it.tankId == activeTank.id }
                } else {
                    emptyList()
                }
            val tankTasks =
                if (activeTank != null) {
                    core.tasks.filter { it.tankId == activeTank.id }
                } else {
                    emptyList()
                }
            val tankStock =
                if (activeTank != null) {
                    core.stock.filter { it.tankId == activeTank.id }
                } else {
                    emptyList()
                }
            val stockedSpecies = tankStock.mapNotNull { SpeciesCatalog.findById(it.speciesId) }
            val health = activeTank?.let { AquariumChemistryEngine.evaluateTankHealth(it, tankLogs.firstOrNull()) }
            val cycle = NitrogenCycleEngine.assessCycle(tankLogs)
            val compat = activeTank?.let { SpeciesCompatibilityEngine.evaluate(it, stockedSpecies) }

            ReefGaugeUiState(
                isLoading = false,
                tier = platform.tier,
                entitlementSource = platform.source,
                accountState = platform.account,
                authCapabilities = accountAuthRepository.capabilities,
                syncState = platform.sync,
                isAuthBusy = transient.auth.isBusy,
                authErrorMessage = transient.auth.errorMessage,
                authInfoMessage = transient.auth.infoMessage,
                isDeletingAccount = transient.auth.isDeleting,
                deleteReauthPrompt = transient.auth.reauthPrompt,
                deleteReauthError = transient.auth.reauthError,
                preferences = core.prefs,
                tanks = core.tanks,
                activeTank = activeTank,
                activeTankLogs = tankLogs,
                activeTankTasks = tankTasks,
                activeTankStock = tankStock,
                stockedSpecies = stockedSpecies,
                healthSummary = health,
                cycleAssessment = cycle,
                compatibilityReport = compat,
                selectedGaugeParameter = platform.selectedParam,
                advisorReport = transient.report,
                isAdvisorLoading = transient.isLoading,
                advisorProviderLabel = aiAdvisorRepository.providerLabel,
                snackbarMessage = transient.snack,
                exportedBackupJson = transient.backupJson,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue =
                ReefGaugeUiState(
                    advisorProviderLabel = aiAdvisorRepository.providerLabel,
                    authCapabilities = accountAuthRepository.capabilities,
                ),
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedStarterTankIfEmpty()
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun selectGaugeParameter(kind: ParameterKind) {
        selectedGaugeParam.value = kind
    }

    fun selectTank(tankId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            preferencesRepository.setActiveTankId(tankId)
            advisorReport.value = null
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun saveTank(tank: TankProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTank(tank)
            preferencesRepository.setActiveTankId(tank.id)
            snackbarMessage.value = "Saved tank: ${tank.name}"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun deleteTank(tankId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTank(tankId)
            snackbarMessage.value = "Tank removed"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun logWaterTest(log: WaterTestLog) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.logWaterTest(log)
            snackbarMessage.value = "Water test logged"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun deleteWaterTest(logId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteWaterTest(logId)
            snackbarMessage.value = "Water test deleted"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun markTaskDone(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markTaskDone(taskId)
            snackbarMessage.value = "Maintenance marked done"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun snoozeTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.snoozeTask(taskId, days = 1)
            snackbarMessage.value = "Snoozed for 1 day"
        }
    }

    fun toggleStockSpecies(speciesId: String) {
        val state = uiState.value
        val tank = state.activeTank ?: return
        val existing = state.activeTankStock.firstOrNull { it.speciesId == speciesId }
        viewModelScope.launch(Dispatchers.IO) {
            if (existing != null) {
                repository.removeStockItem(existing.id)
                snackbarMessage.value = "Removed from tank stocking"
            } else {
                repository.addStockItem(tank.id, speciesId, quantity = 1)
                snackbarMessage.value = "Added to tank stocking"
            }
        }
    }

    fun runAiAdvisor() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        if (!state.isPro) {
            snackbarMessage.value = "Upgrade to ReefGauge Pro or enable Pro Preview in Settings to unlock AI Advisor"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            isAdvisorLoading.value = true
            try {
                advisorReport.value =
                    aiAdvisorRepository.analyzeTank(
                        tank = tank,
                        recentLogs = state.activeTankLogs,
                        stockedSpecies = state.stockedSpecies,
                    )
            } finally {
                isAdvisorLoading.value = false
            }
        }
    }

    fun setPreviewTier(tier: AppTier) {
        viewModelScope.launch(Dispatchers.IO) {
            entitlementRepository.setPreviewTier(tier)
            if (tier == AppTier.FREE) {
                advisorReport.value = null
            }
            snackbarMessage.value =
                if (tier == AppTier.PRO) "ReefGauge Pro Preview unlocked" else "Switched to Free plan"
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun restorePurchasesPreview() {
        viewModelScope.launch(Dispatchers.IO) {
            entitlementRepository.refreshEntitlements()
            val active = entitlementRepository.tier.value
            snackbarMessage.value =
                if (active == AppTier.PRO) {
                    "ReefGauge Pro entitlement is active on this device."
                } else {
                    "No active Play Store purchase found. Use Pro Preview in Settings to test Pro tools."
                }
        }
    }

    fun setUseFahrenheit(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setUseFahrenheit(enabled) }
    }

    fun setUseGallons(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setUseGallons(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setDynamicColor(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun dismissOnboarding() {
        viewModelScope.launch(Dispatchers.IO) { preferencesRepository.setOnboardingDismissed(true) }
    }

    fun exportBackupJson() {
        viewModelScope.launch(Dispatchers.IO) {
            val raw = repository.exportBackupJson()
            exportedBackupJson.value = raw
            val file = reportExportManager.writeBackupJsonFile(raw)
            reportExportManager.shareFile(file, "application/json", "Share ReefGauge JSON Backup")
            snackbarMessage.value = "Backup saved to ${file.name}"
        }
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.restoreBackupJson(rawJson)
            snackbarMessage.value =
                result.fold(
                    onSuccess = { count -> "Restored $count tank(s) from JSON backup" },
                    onFailure = { err -> "Invalid backup JSON: ${err.message}" },
                )
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun clearExportCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val removed = reportExportManager.clearExportCache()
            snackbarMessage.value =
                if (removed > 0) {
                    "Cleared $removed cached export file(s)"
                } else {
                    "Export cache is already clean"
                }
        }
    }

    fun exportCsvReport() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val file = reportExportManager.writeWaterHistoryCsv(tank, state.activeTankLogs)
            reportExportManager.shareFile(file, "text/csv", "Share Water Chemistry CSV")
            snackbarMessage.value = "Exported ${file.name}"
        }
    }

    fun exportPdfReport() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val file = reportExportManager.writeTankCarePdf(tank, state.activeTankLogs)
            reportExportManager.shareFile(file, "application/pdf", "Share Tank Care PDF Report")
            snackbarMessage.value = "Exported ${file.name}"
        }
    }

    fun sendTestMaintenanceNotification() {
        val state = uiState.value
        val tank = state.activeTank
        val task = state.activeTankTasks.firstOrNull()
        if (tank == null || task == null) {
            snackbarMessage.value = "Create a tank with a maintenance task to preview reminders"
            return
        }
        val posted = MaintenanceNotificationHelper.showWaterChangeReminder(appContext, tank.name, task)
        snackbarMessage.value =
            if (posted) {
                "Sent water-change reminder notification"
            } else {
                "Enable Notifications permission to preview maintenance actions"
            }
    }

    fun signInWithGoogle(activityContext: Context, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.signInWithGoogle(activityContext) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = "Signed in as ${signedIn.displayName}"
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value = authUiState.value.copy(errorMessage = err.message ?: "Google Sign-In failed.")
                },
            )
        }
    }

    fun signInWithEmail(email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.signInWithEmail(email, password) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = "Welcome back, ${signedIn.displayName}"
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value = authUiState.value.copy(errorMessage = err.message ?: "Unable to sign in.")
                },
            )
        }
    }

    fun createAccountWithEmail(displayName: String, email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result =
                withContext(Dispatchers.IO) {
                    accountAuthRepository.createAccountWithEmail(displayName, email, password)
                }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = "Account created for ${signedIn.displayName}"
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(errorMessage = err.message ?: "Unable to create account.")
                },
            )
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.sendPasswordReset(email) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = {
                    authUiState.value =
                        authUiState.value.copy(
                            infoMessage = "If an account exists for $email, a password reset link has been sent.",
                        )
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(errorMessage = err.message ?: "Could not send reset email.")
                },
            )
        }
    }

    fun clearAuthMessages() {
        authUiState.value = authUiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun syncNow() {
        val current = accountAuthRepository.accountState.value as? AccountState.SignedIn
        if (current == null) {
            snackbarMessage.value = "Sign in to sync your aquarium logbook to the cloud."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val res = cloudSyncRepository.syncNow(current.uid)
            snackbarMessage.value =
                res.fold(
                    onSuccess = { it.message ?: "Cloud sync complete" },
                    onFailure = { it.message ?: "Cloud sync unavailable right now" },
                )
        }
    }

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            accountAuthRepository.signOut()
            cloudSyncRepository.resetLocalSyncMetadata()
            snackbarMessage.value = "Signed out. Your local tanks and water logs remain safe on this device."
        }
    }

    fun confirmDeleteAccount() {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isDeleting = true)
            val result =
                withContext(Dispatchers.IO) {
                    accountAuthRepository.deleteAccount { uid ->
                        cloudSyncRepository.deleteUserCloudData(uid)
                    }
                }
            when (result) {
                DeleteAccountResult.Success -> {
                    withContext(Dispatchers.IO) { cloudSyncRepository.resetLocalSyncMetadata() }
                    authUiState.value =
                        authUiState.value.copy(isDeleting = false, reauthPrompt = null, reauthError = null)
                    snackbarMessage.value =
                        "Cloud account and synced backups permanently deleted. Local tank data remains on-device."
                }
                is DeleteAccountResult.RequiresRecentLogin -> {
                    authUiState.value =
                        authUiState.value.copy(isDeleting = false, reauthPrompt = result, reauthError = null)
                }
                is DeleteAccountResult.Failure -> {
                    authUiState.value =
                        authUiState.value.copy(isDeleting = false, reauthPrompt = null, reauthError = null)
                    snackbarMessage.value = result.message
                }
            }
        }
    }

    fun reauthenticateAndDeleteWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isDeleting = true, reauthError = null)
            val reauth = withContext(Dispatchers.IO) { accountAuthRepository.reauthenticateWithGoogle(activityContext) }
            reauth.fold(
                onSuccess = { confirmDeleteAccount() },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            isDeleting = false,
                            reauthError = err.message ?: "Google verification failed.",
                        )
                },
            )
        }
    }

    fun reauthenticateAndDeleteWithEmail(password: String) {
        viewModelScope.launch {
            authUiState.value = authUiState.value.copy(isDeleting = true, reauthError = null)
            val reauth = withContext(Dispatchers.IO) { accountAuthRepository.reauthenticateWithEmail(password) }
            reauth.fold(
                onSuccess = { confirmDeleteAccount() },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            isDeleting = false,
                            reauthError = err.message ?: "Password verification failed.",
                        )
                },
            )
        }
    }

    fun dismissDeleteReauth() {
        authUiState.value = authUiState.value.copy(isDeleting = false, reauthPrompt = null, reauthError = null)
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun clearExportedBackupPreview() {
        exportedBackupJson.value = null
    }

    private data class CoreSnapshot(
        val tanks: List<TankProfile>,
        val tests: List<WaterTestLog>,
        val tasks: List<MaintenanceTask>,
        val stock: List<TankStockItem>,
        val prefs: UserPreferences,
    )

    private data class PlatformSnapshot(
        val tier: AppTier,
        val source: EntitlementSource,
        val account: AccountState,
        val sync: CloudSyncState,
        val selectedParam: ParameterKind,
    )

    private data class AuthUiSnapshot(
        val isBusy: Boolean = false,
        val errorMessage: String? = null,
        val infoMessage: String? = null,
        val isDeleting: Boolean = false,
        val reauthPrompt: DeleteAccountResult.RequiresRecentLogin? = null,
        val reauthError: String? = null,
    )

    private data class TransientSnapshot(
        val report: AdvisorReport?,
        val isLoading: Boolean,
        val snack: String?,
        val backupJson: String?,
        val auth: AuthUiSnapshot,
    )

    class Factory(private val appContext: Context, private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ReefGaugeViewModel(
            appContext = appContext,
            repository = container.aquariumRepository,
            preferencesRepository = container.preferencesRepository,
            entitlementRepository = container.entitlementRepository,
            accountAuthRepository = container.accountAuthRepository,
            cloudSyncRepository = container.cloudSyncRepository,
            aiAdvisorRepository = container.aiAdvisorRepository,
            reportExportManager = container.reportExportManager,
        ) as T
    }
}
