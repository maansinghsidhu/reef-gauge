package io.appfactory.reefgauge.ui.state

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.reefgauge.AppContainer
import io.appfactory.reefgauge.R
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
import io.appfactory.reefgauge.platform.AppLocaleManager
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.BillingCatalogState
import io.appfactory.reefgauge.platform.BillingPlan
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

    private val entitlementFlow =
        combine(
            entitlementRepository.tier,
            entitlementRepository.source,
            entitlementRepository.billingCatalog,
        ) { tier, source, catalog ->
            Triple(tier, source, catalog)
        }

    private val platformFlow =
        combine(
            entitlementFlow,
            accountAuthRepository.accountState,
            cloudSyncRepository.syncState,
            selectedGaugeParam,
        ) { (tier, source, catalog), account, sync, param ->
            PlatformSnapshot(tier, source, catalog, account, sync, param)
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
                isBillingLive = entitlementRepository.isBillingLive,
                billingCatalog = platform.billingCatalog,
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
                isBillingLive = entitlementRepository.isBillingLive,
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

    private fun localizedContext(): Context = AppLocaleManager.localizedContext(appContext)

    fun saveTank(tank: TankProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTank(tank)
            preferencesRepository.setActiveTankId(tank.id)
            snackbarMessage.value = localizedContext().getString(R.string.snack_saved_tank_format, tank.name)
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun deleteTank(tankId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTank(tankId)
            snackbarMessage.value = localizedContext().getString(R.string.snack_tank_removed)
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun logWaterTest(log: WaterTestLog) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.logWaterTest(log)
            snackbarMessage.value = localizedContext().getString(R.string.snack_water_test_logged)
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun deleteWaterTest(logId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteWaterTest(logId)
            snackbarMessage.value = localizedContext().getString(R.string.snack_water_test_deleted)
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun markTaskDone(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markTaskDone(taskId)
            snackbarMessage.value = localizedContext().getString(R.string.snack_task_marked_done)
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun snoozeTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.snoozeTask(taskId, days = 1)
            snackbarMessage.value = localizedContext().getString(R.string.snack_task_snoozed)
        }
    }

    fun toggleStockSpecies(speciesId: String) {
        val state = uiState.value
        val tank = state.activeTank ?: return
        val existing = state.activeTankStock.firstOrNull { it.speciesId == speciesId }
        viewModelScope.launch(Dispatchers.IO) {
            if (existing != null) {
                repository.removeStockItem(existing.id)
                snackbarMessage.value = localizedContext().getString(R.string.snack_removed_stock)
            } else {
                repository.addStockItem(tank.id, speciesId, quantity = 1)
                snackbarMessage.value = localizedContext().getString(R.string.snack_added_stock)
            }
        }
    }

    fun runAiAdvisor() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        if (!state.isPro) {
            snackbarMessage.value = localizedContext().getString(R.string.snack_unlock_advisor_pro)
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
                localizedContext().getString(
                    if (tier == AppTier.PRO) R.string.snack_pro_unlocked else R.string.snack_switched_free,
                )
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun refreshEntitlements() {
        viewModelScope.launch(Dispatchers.IO) {
            entitlementRepository.refreshEntitlements()
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun launchSubscriptionPurchase(activity: Activity?, plan: BillingPlan) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = entitlementRepository.launchSubscriptionPurchase(activity, plan)
            result.fold(
                onSuccess = { msg ->
                    snackbarMessage.value = msg
                    TankHealthWidgetUpdater.refreshAsync(appContext)
                },
                onFailure = { err ->
                    val fallback = localizedContext().getString(R.string.snack_no_purchase_found)
                    snackbarMessage.value = err.message ?: fallback
                },
            )
        }
    }

    fun restorePurchasesPreview() {
        viewModelScope.launch(Dispatchers.IO) {
            entitlementRepository.refreshEntitlements()
            val active = entitlementRepository.tier.value
            snackbarMessage.value =
                localizedContext().getString(
                    if (active == AppTier.PRO) {
                        R.string.snack_entitlement_active
                    } else {
                        R.string.snack_no_purchase_found
                    },
                )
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
            val ctx = localizedContext()
            val raw = repository.exportBackupJson()
            exportedBackupJson.value = raw
            val file = reportExportManager.writeBackupJsonFile(raw)
            reportExportManager.shareFile(file, "application/json", ctx.getString(R.string.share_backup_chooser))
            snackbarMessage.value = ctx.getString(R.string.snack_backup_saved_format, file.name)
        }
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = localizedContext()
            val result = repository.restoreBackupJson(rawJson)
            snackbarMessage.value =
                result.fold(
                    onSuccess = { count -> ctx.getString(R.string.snack_restored_format, count) },
                    onFailure = { err -> ctx.getString(R.string.snack_invalid_backup_format, err.message.orEmpty()) },
                )
            TankHealthWidgetUpdater.refreshAsync(appContext)
        }
    }

    fun clearExportCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = localizedContext()
            val removed = reportExportManager.clearExportCache()
            snackbarMessage.value =
                if (removed > 0) {
                    ctx.getString(R.string.snack_cache_cleared_format, removed)
                } else {
                    ctx.getString(R.string.snack_cache_already_clean)
                }
        }
    }

    fun exportCsvReport() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = localizedContext()
            val file = reportExportManager.writeWaterHistoryCsv(tank, state.activeTankLogs)
            reportExportManager.shareFile(file, "text/csv", ctx.getString(R.string.share_csv_chooser))
            snackbarMessage.value = ctx.getString(R.string.snack_exported_format, file.name)
        }
    }

    fun exportPdfReport() {
        val state = uiState.value
        val tank = state.activeTank ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = localizedContext()
            val file = reportExportManager.writeTankCarePdf(tank, state.activeTankLogs)
            reportExportManager.shareFile(file, "application/pdf", ctx.getString(R.string.share_pdf_chooser))
            snackbarMessage.value = ctx.getString(R.string.snack_exported_format, file.name)
        }
    }

    fun sendTestMaintenanceNotification() {
        val ctx = localizedContext()
        val state = uiState.value
        val tank = state.activeTank
        val task = state.activeTankTasks.firstOrNull()
        if (tank == null || task == null) {
            snackbarMessage.value = ctx.getString(R.string.snack_need_task_for_reminder)
            return
        }
        val posted = MaintenanceNotificationHelper.showWaterChangeReminder(ctx, tank.name, task)
        snackbarMessage.value =
            ctx.getString(
                if (posted) R.string.snack_sent_reminder else R.string.snack_enable_notifications,
            )
    }

    fun signInWithGoogle(activityContext: Context, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.signInWithGoogle(activityContext) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = ctx.getString(R.string.snack_signed_in_as_format, signedIn.displayName)
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            errorMessage = err.message ?: ctx.getString(R.string.auth_error_google_failed),
                        )
                },
            )
        }
    }

    fun signInWithEmail(email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.signInWithEmail(email, password) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = ctx.getString(R.string.snack_welcome_back_format, signedIn.displayName)
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            errorMessage = err.message ?: ctx.getString(R.string.auth_error_unable_sign_in),
                        )
                },
            )
        }
    }

    fun createAccountWithEmail(displayName: String, email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result =
                withContext(Dispatchers.IO) {
                    accountAuthRepository.createAccountWithEmail(displayName, email, password)
                }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = { signedIn ->
                    snackbarMessage.value = ctx.getString(R.string.snack_account_created_format, signedIn.displayName)
                    if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                        viewModelScope.launch(Dispatchers.IO) { cloudSyncRepository.syncNow(signedIn.uid) }
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            errorMessage = err.message ?: ctx.getString(R.string.auth_error_unable_create),
                        )
                },
            )
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            val result = withContext(Dispatchers.IO) { accountAuthRepository.sendPasswordReset(email) }
            authUiState.value = authUiState.value.copy(isBusy = false)
            result.fold(
                onSuccess = {
                    authUiState.value =
                        authUiState.value.copy(
                            infoMessage = ctx.getString(R.string.auth_info_reset_sent_format, email),
                        )
                },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            errorMessage = err.message ?: ctx.getString(R.string.auth_error_reset_failed),
                        )
                },
            )
        }
    }

    fun clearAuthMessages() {
        authUiState.value = authUiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun syncNow() {
        val ctx = localizedContext()
        val current = accountAuthRepository.accountState.value as? AccountState.SignedIn
        if (current == null) {
            snackbarMessage.value = ctx.getString(R.string.snack_sign_in_to_sync)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val res = cloudSyncRepository.syncNow(current.uid)
            snackbarMessage.value =
                res.fold(
                    onSuccess = { it.message ?: ctx.getString(R.string.snack_cloud_sync_complete) },
                    onFailure = { it.message ?: ctx.getString(R.string.snack_cloud_sync_unavailable) },
                )
        }
    }

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            accountAuthRepository.signOut()
            cloudSyncRepository.resetLocalSyncMetadata()
            snackbarMessage.value = localizedContext().getString(R.string.snack_signed_out)
        }
    }

    fun confirmDeleteAccount() {
        viewModelScope.launch {
            val ctx = localizedContext()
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
                    snackbarMessage.value = ctx.getString(R.string.snack_account_deleted)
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
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isDeleting = true, reauthError = null)
            val reauth = withContext(Dispatchers.IO) { accountAuthRepository.reauthenticateWithGoogle(activityContext) }
            reauth.fold(
                onSuccess = { confirmDeleteAccount() },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            isDeleting = false,
                            reauthError = err.message ?: ctx.getString(R.string.auth_error_google_verify_failed),
                        )
                },
            )
        }
    }

    fun reauthenticateAndDeleteWithEmail(password: String) {
        viewModelScope.launch {
            val ctx = localizedContext()
            authUiState.value = authUiState.value.copy(isDeleting = true, reauthError = null)
            val reauth = withContext(Dispatchers.IO) { accountAuthRepository.reauthenticateWithEmail(password) }
            reauth.fold(
                onSuccess = { confirmDeleteAccount() },
                onFailure = { err ->
                    authUiState.value =
                        authUiState.value.copy(
                            isDeleting = false,
                            reauthError = err.message ?: ctx.getString(R.string.auth_error_password_verify_failed),
                        )
                },
            )
        }
    }

    fun dismissDeleteReauth() {
        authUiState.value = authUiState.value.copy(isDeleting = false, reauthPrompt = null, reauthError = null)
    }

    fun showMessage(message: String) {
        snackbarMessage.value = message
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
        val billingCatalog: BillingCatalogState,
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
