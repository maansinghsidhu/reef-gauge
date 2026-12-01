package io.appfactory.reefgauge.ui.state

import io.appfactory.reefgauge.data.prefs.UserPreferences
import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.CompatibilityReport
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.NitrogenCycleAssessment
import io.appfactory.reefgauge.domain.model.ParameterKind
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankHealthSummary
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankStockItem
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.EntitlementSource

data class ReefGaugeUiState(
    val isLoading: Boolean = true,
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val accountState: AccountState = AccountState.SignedOut,
    val preferences: UserPreferences = UserPreferences(),
    val tanks: List<TankProfile> = emptyList(),
    val activeTank: TankProfile? = null,
    val activeTankLogs: List<WaterTestLog> = emptyList(),
    val activeTankTasks: List<MaintenanceTask> = emptyList(),
    val activeTankStock: List<TankStockItem> = emptyList(),
    val stockedSpecies: List<SpeciesProfile> = emptyList(),
    val healthSummary: TankHealthSummary? = null,
    val cycleAssessment: NitrogenCycleAssessment? = null,
    val compatibilityReport: CompatibilityReport? = null,
    val selectedGaugeParameter: ParameterKind = ParameterKind.AMMONIA,
    val advisorReport: AdvisorReport? = null,
    val isAdvisorLoading: Boolean = false,
    val advisorProviderLabel: String = "",
    val snackbarMessage: String? = null,
    val exportedBackupJson: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO
}
