package io.appfactory.reefgauge.ui.state

import android.app.Activity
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

@Suppress("TooManyFunctions", "LongParameterList")
class ReefGaugeViewModel(
    private val appContext: Context,
    private val repository: AquariumRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
    private val reportExportManager: ReportExportManager,
) : ViewModel() {
    private val selectedGaugeParam = MutableStateFlow(ParameterKind.AMMONIA)
    private val advisorReport = MutableStateFlow<AdvisorReport?>(null)
    private val isAdvisorLoading = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val exportedBackupJson = MutableStateFlow<String?>(null)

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
            selectedGaugeParam,
        ) { tier, source, account, param ->
            PlatformSnapshot(tier, source, account, param)
        }

    private val transientFlow =
        combine(
            advisorReport,
            isAdvisorLoading,
            snackbarMessage,
            exportedBackupJson,
        ) { report, loading, snack, backup ->
            TransientSnapshot(report, loading, snack, backup)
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
            initialValue = ReefGaugeUiState(advisorProviderLabel = aiAdvisorRepository.providerLabel),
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
            snackbarMessage.value = "Enable Pro Preview in Settings to unlock AI Advisor"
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
                if (tier == AppTier.PRO) "Pro Preview enabled" else "Switched to Free tier"
            TankHealthWidgetUpdater.refreshAsync(appContext)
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
        val tank = state.activeTank ?: return
        val task = state.activeTankTasks.firstOrNull() ?: return
        val posted = MaintenanceNotificationHelper.showWaterChangeReminder(appContext, tank.name, task)
        snackbarMessage.value =
            if (posted) {
                "Sent water-change reminder notification"
            } else {
                "Enable Notifications permission to preview maintenance actions"
            }
    }

    fun signIn(activity: Activity?) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = accountAuthRepository.signIn(activity)
            snackbarMessage.value =
                result.fold(
                    onSuccess = { "Signed in as ${it.displayName}" },
                    onFailure = { "Sign-in cancelled or unavailable offline" },
                )
        }
    }

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            accountAuthRepository.signOut()
            snackbarMessage.value = "Signed out"
        }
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
        val selectedParam: ParameterKind,
    )

    private data class TransientSnapshot(
        val report: AdvisorReport?,
        val isLoading: Boolean,
        val snack: String?,
        val backupJson: String?,
    )

    class Factory(private val appContext: Context, private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ReefGaugeViewModel(
            appContext = appContext,
            repository = container.aquariumRepository,
            preferencesRepository = container.preferencesRepository,
            entitlementRepository = container.entitlementRepository,
            accountAuthRepository = container.accountAuthRepository,
            aiAdvisorRepository = container.aiAdvisorRepository,
            reportExportManager = container.reportExportManager,
        ) as T
    }
}
