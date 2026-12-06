package io.appfactory.reefgauge.platform

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.engine.OfflineChemistryAdvisorEngine
import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog

/**
 * Play-flavor Firebase AI Logic (Gemini) advisor with deterministic local preview fallback
 * when `src/play/google-services.json` is not yet provisioned or the device is offline.
 */
class PlatformAiAdvisorRepository(private val context: Context) : AiAdvisorRepository {
    private val isFirebaseReady: Boolean
        get() = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    override val providerLabel: String
        get() = if (isFirebaseReady) "Gemini AI (Firebase AI Logic)" else "Gemini AI (Local Preview)"

    override suspend fun analyzeTank(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
    ): AdvisorReport {
        val localized = AppLocaleManager.localizedContext(context)
        val localizedLabel =
            localized.getString(
                if (isFirebaseReady) R.string.advisor_engine_gemini_live else R.string.advisor_engine_gemini_preview,
            )
        val baseline =
            OfflineChemistryAdvisorEngine.analyze(
                tank = tank,
                recentLogs = recentLogs,
                stockedSpecies = stockedSpecies,
                sourceLabel = localizedLabel,
                textResolver = LocalizedAdvisorTextResolver(localized),
            )
        if (!isFirebaseReady || recentLogs.isEmpty()) {
            return baseline
        }

        return runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel("gemini-2.5-flash")
            val prompt = OfflineChemistryAdvisorEngine.buildPrompt(tank, recentLogs, stockedSpecies)
            val responseText =
                model
                    .generateContent(prompt)
                    .text
                    .orEmpty()
                    .trim()
            if (responseText.isBlank()) {
                baseline
            } else {
                val parsedSteps =
                    responseText
                        .lines()
                        .map { it.trim().trimStart('-', '*', '•', ' ') }
                        .filter { it.length > 8 }
                        .take(5)
                baseline.copy(
                    summary = responseText.lines().firstOrNull { it.isNotBlank() } ?: baseline.summary,
                    actionSteps = if (parsedSteps.isNotEmpty()) parsedSteps else baseline.actionSteps,
                    sourceLabel = "Gemini 2.5 Flash (Firebase AI Logic)",
                )
            }
        }.getOrElse {
            baseline.copy(sourceLabel = "Gemini AI (Offline Fallback)")
        }
    }
}

object PlatformFactories {
    fun createAccountAuth(context: Context): AccountAuthRepository =
        PlatformAccountAuthRepository(context.applicationContext)

    fun createCloudSync(
        context: Context,
        aquariumRepository: AquariumRepository,
        preferencesRepository: UserPreferencesRepository,
    ): CloudSyncRepository = PlatformCloudSyncRepository(
        context = context.applicationContext,
        repository = aquariumRepository,
        preferencesRepository = preferencesRepository,
    )

    fun createAiAdvisor(context: Context): AiAdvisorRepository = PlatformAiAdvisorRepository(context.applicationContext)

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
