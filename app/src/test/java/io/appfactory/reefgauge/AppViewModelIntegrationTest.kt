package io.appfactory.reefgauge

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.platform.AccountAuthRepository
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AuthCapabilities
import io.appfactory.reefgauge.platform.CloudSyncRepository
import io.appfactory.reefgauge.platform.CloudSyncState
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.LocalPreviewEntitlementRepository
import io.appfactory.reefgauge.platform.PlatformAiAdvisorRepository
import io.appfactory.reefgauge.platform.ReportExportManager
import io.appfactory.reefgauge.ui.AppRoot
import io.appfactory.reefgauge.ui.state.ReefGaugeViewModel
import io.appfactory.reefgauge.ui.theme.AppFactoryTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class AppViewModelIntegrationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: ReefGaugeDatabase
    private lateinit var repo: AquariumRepository
    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var entitlementRepo: LocalPreviewEntitlementRepository
    private lateinit var tempDir: File
    private lateinit var scope: CoroutineScope
    private lateinit var viewModel: ReefGaugeViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db =
            Room
                .inMemoryDatabaseBuilder(context, ReefGaugeDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        repo = AquariumRepository(db)
        tempDir = Files.createTempDirectory("reefgauge-vm-int").toFile()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val prefsDs = PreferenceDataStoreFactory.create(scope = scope) { File(tempDir, "prefs.preferences_pb") }
        prefsRepo = UserPreferencesRepository(prefsDs)
        entitlementRepo = LocalPreviewEntitlementRepository(context, scope)
        val authRepo = TestOfflineAuthRepository()
        val syncRepo = TestOfflineSyncRepository()
        val advisorRepo = PlatformAiAdvisorRepository(context)
        val exportManager = ReportExportManager(context)

        viewModel =
            ReefGaugeViewModel(
                appContext = context,
                repository = repo,
                preferencesRepository = prefsRepo,
                entitlementRepository = entitlementRepo,
                accountAuthRepository = authRepo,
                cloudSyncRepository = syncRepo,
                aiAdvisorRepository = advisorRepo,
                reportExportManager = exportManager,
            )
    }

    @After
    fun tearDown() {
        scope.cancel()
        db.close()
        tempDir.deleteRecursively()
    }

    @Test
    fun realViewModel_logsSpikeTest_persistsPreferences_andUnlocksProAdvisor() {
        composeRule.setContent {
            AppFactoryTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("colorimetric_safe_zone_gauge").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Nature Aquascape 75L").assertIsDisplayed()

        composeRule.onNodeWithTag("log_test_fab").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("input_nh3").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("input_nh3").performScrollTo().performTextReplacement("1.0")
        composeRule
            .onNodeWithTag("save_water_test_button")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { repo.waterTests.first().size == 4 }
        }
        composeRule.onNodeWithTag("dashboard_screen").performScrollToNode(hasTestTag("spike_alert_banner"))
        composeRule.onNodeWithTag("spike_alert_banner").assertIsDisplayed()

        runBlocking {
            val logs = repo.waterTests.first()
            assertEquals(4, logs.size)
            assertTrue(logs.any { it.ammoniaPpm == 1.0 })
        }

        composeRule.mainClock.advanceTimeBy(5_000L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("export_backup_button"))
        composeRule
            .onNodeWithTag("theme_mode_DARK")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { prefsRepo.current().themeMode == ThemeMode.DARK }
        }

        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("unit_fahrenheit_switch"))
        composeRule
            .onNodeWithTag("unit_fahrenheit_switch")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { prefsRepo.current().useFahrenheit }
        }
        runBlocking {
            val prefs = prefsRepo.current()
            assertEquals(ThemeMode.DARK, prefs.themeMode)
            assertTrue(prefs.useFahrenheit)
        }

        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("open_subscription_button"))
        composeRule.onNodeWithTag("open_subscription_button").performClick()
        composeRule.onNodeWithTag("subscription_list").performScrollToNode(hasTestTag("sub_unlock_pro_button"))
        composeRule.onNodeWithTag("sub_unlock_pro_button").performClick()
        composeRule.onNodeWithTag("subscription_back_button").performClick()

        composeRule.onNodeWithTag("nav_advisor").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("run_advisor_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("run_advisor_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("advisor_report_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("advisor_report_card").assertIsDisplayed()
    }

    private class TestOfflineAuthRepository : AccountAuthRepository {
        override val accountState: StateFlow<AccountState> = MutableStateFlow(AccountState.SignedOut)
        override val capabilities: AuthCapabilities = AuthCapabilities()

        override suspend fun signInWithGoogle(activityContext: Context) =
            Result.failure<AccountState.SignedIn>(UnsupportedOperationException())

        override suspend fun signInWithEmail(email: String, password: String) =
            Result.failure<AccountState.SignedIn>(UnsupportedOperationException())

        override suspend fun createAccountWithEmail(displayName: String, email: String, password: String) =
            Result.failure<AccountState.SignedIn>(UnsupportedOperationException())

        override suspend fun sendPasswordReset(email: String) = Result.failure<Unit>(UnsupportedOperationException())

        override suspend fun reauthenticateWithGoogle(activityContext: Context) =
            Result.failure<Unit>(UnsupportedOperationException())

        override suspend fun reauthenticateWithEmail(password: String) =
            Result.failure<Unit>(UnsupportedOperationException())

        override suspend fun signOut() = Unit

        override suspend fun deleteAccount(beforeAuthDelete: suspend (String) -> Result<Unit>) =
            DeleteAccountResult.Failure("Offline")
    }

    private class TestOfflineSyncRepository : CloudSyncRepository {
        override val syncState: StateFlow<CloudSyncState> = MutableStateFlow(CloudSyncState())

        override suspend fun syncNow(uid: String) = Result.failure<CloudSyncState>(UnsupportedOperationException())

        override suspend fun deleteUserCloudData(uid: String) = Result.success(Unit)

        override suspend fun resetLocalSyncMetadata() = Unit
    }
}
