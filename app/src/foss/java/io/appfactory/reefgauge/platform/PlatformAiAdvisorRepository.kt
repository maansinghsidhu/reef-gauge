package io.appfactory.reefgauge.platform

import android.content.Context
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.engine.OfflineChemistryAdvisorEngine
import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog

/**
 * 100% offline FOSS Smart Heuristic Engine — zero Firebase, GMS, or network calls.
 */
class PlatformAiAdvisorRepository : AiAdvisorRepository {
    override val providerLabel: String = "Offline Smart Heuristic Engine (FOSS)"

    override suspend fun analyzeTank(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
    ): AdvisorReport = OfflineChemistryAdvisorEngine.analyze(
        tank = tank,
        recentLogs = recentLogs,
        stockedSpecies = stockedSpecies,
        sourceLabel = providerLabel,
    )
}

object PlatformFactories {
    fun createAccountAuth(context: Context): AccountAuthRepository {
        context.applicationContext
        return PlatformAccountAuthRepository()
    }

    fun createCloudSync(
        context: Context,
        aquariumRepository: AquariumRepository,
        preferencesRepository: UserPreferencesRepository,
    ): CloudSyncRepository {
        context.applicationContext
        aquariumRepository.hashCode()
        preferencesRepository.hashCode()
        return PlatformCloudSyncRepository()
    }

    fun createAiAdvisor(context: Context): AiAdvisorRepository {
        context.applicationContext
        return PlatformAiAdvisorRepository()
    }

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
