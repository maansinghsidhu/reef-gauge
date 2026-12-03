package io.appfactory.reefgauge

import android.content.Context
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.platform.AccountAuthRepository
import io.appfactory.reefgauge.platform.AiAdvisorRepository
import io.appfactory.reefgauge.platform.CloudSyncRepository
import io.appfactory.reefgauge.platform.EntitlementRepository
import io.appfactory.reefgauge.platform.InAppReviewHelper
import io.appfactory.reefgauge.platform.LocalPreviewEntitlementRepository
import io.appfactory.reefgauge.platform.PlatformFactories
import io.appfactory.reefgauge.platform.ReportExportManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: ReefGaugeDatabase = ReefGaugeDatabase.getInstance(appContext)
    val aquariumRepository: AquariumRepository = AquariumRepository(database)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(appContext)
    val entitlementRepository: EntitlementRepository = LocalPreviewEntitlementRepository(appContext)
    val accountAuthRepository: AccountAuthRepository = PlatformFactories.createAccountAuth(appContext)
    val cloudSyncRepository: CloudSyncRepository =
        PlatformFactories.createCloudSync(appContext, aquariumRepository, preferencesRepository)
    val aiAdvisorRepository: AiAdvisorRepository = PlatformFactories.createAiAdvisor(appContext)
    val inAppReviewHelper: InAppReviewHelper = PlatformFactories.createInAppReviewHelper()
    val reportExportManager: ReportExportManager = ReportExportManager(appContext)
}
