package io.appfactory.reefgauge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import io.appfactory.reefgauge.data.prefs.UserPreferences
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.NitrogenCycleEngine
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.AuthCapabilities
import io.appfactory.reefgauge.platform.AuthProvider
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.ui.AppRootActions
import io.appfactory.reefgauge.ui.AppRootContent
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.AppFactoryTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRootContent_freeMode_navigatesAndOpensSubscriptionWithoutDevStrings() {
        val state = buildTestUiState(tier = AppTier.FREE)
        composeRule.setContent {
            AppFactoryTheme {
                AppRootContent(state = state)
            }
        }

        composeRule.onNodeWithText("ReefGauge").assertIsDisplayed()
        composeRule.onNodeWithTag("colorimetric_safe_zone_gauge").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_calculators").performClick()
        composeRule.onNodeWithTag("nitrogen_cycle_graph").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_advisor").performClick()
        composeRule.onNodeWithTag("pro_gate_card").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_subscription_card").assertIsDisplayed()
        composeRule.onNodeWithText("100% Offline Local Mode").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sign_in_button").assertDoesNotExist()
        composeRule.onNodeWithText("BILLING_ENABLED", substring = true).assertDoesNotExist()

        composeRule.onNodeWithTag("open_subscription_button").performClick()
        composeRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_card_yearly").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_list").performScrollToNode(hasTestTag("sub_unlock_pro_button"))
        composeRule.onNodeWithTag("sub_unlock_pro_button").assertIsDisplayed()
    }

    @Test
    fun appRootContent_proMode_unlocksDosingAndAdvisorControls() {
        val state = buildTestUiState(tier = AppTier.PRO)
        composeRule.setContent {
            AppFactoryTheme {
                AppRootContent(state = state)
            }
        }

        composeRule.onNodeWithText("ReefGauge PRO").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_calculators").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("calc_tab_dosing").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dosing_schedule_card").assertExists()
        composeRule.onNodeWithText("Fertilizer & Reef Dosing Calculator").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_advisor").performClick()
        composeRule.onNodeWithTag("run_advisor_button").assertIsDisplayed()
    }

    @Test
    fun appRootContent_playSignedOut_opensBrandedAuthScreenWithOfflineEscape() {
        val state =
            buildTestUiState(
                tier = AppTier.FREE,
                capabilities =
                AuthCapabilities(
                    isSignInSupported = true,
                    isEmailAuthSupported = true,
                    isCloudSyncSupported = true,
                ),
            )
        composeRule.setContent {
            AppFactoryTheme {
                AppRootContent(state = state)
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_sign_in_button").performClick()
        composeRule.onNodeWithTag("auth_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_google_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_email_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mode_signup").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_name_input").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("auth_continue_offline").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }

    @Test
    fun appRootContent_playSignedIn_supportsLogoutAndTwoStepDeleteConfirmation() {
        var deleteConfirmed = false
        var logoutConfirmed = false
        val state =
            buildTestUiState(
                tier = AppTier.FREE,
                accountState =
                AccountState.SignedIn(
                    uid = "uid-1",
                    displayName = "Reef Keeper",
                    email = "keeper@reefgauge.app",
                    provider = AuthProvider.EMAIL_FIREBASE,
                ),
                capabilities =
                AuthCapabilities(
                    isSignInSupported = true,
                    isEmailAuthSupported = true,
                    isCloudSyncSupported = true,
                ),
            )
        composeRule.setContent {
            AppFactoryTheme {
                AppRootContent(
                    state = state,
                    actions =
                    AppRootActions(
                        onSignOut = { logoutConfirmed = true },
                        onConfirmDeleteAccount = { deleteConfirmed = true },
                    ),
                )
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_sync_now_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_logout_button").performClick()
        composeRule.onNodeWithTag("confirm_logout_button").performClick()
        assertTrue(logoutConfirmed)

        composeRule.onNodeWithTag("settings_delete_account_button").performClick()
        composeRule.onNodeWithTag("delete_account_step1_next").performClick()
        composeRule.onNodeWithTag("delete_account_step2_confirm").performClick()
        assertTrue(deleteConfirmed)
    }

    @Test
    fun appRootContent_deleteReauthPrompt_displaysPasswordVerificationDialog() {
        val state =
            buildTestUiState(
                tier = AppTier.FREE,
                accountState =
                AccountState.SignedIn(
                    uid = "uid-1",
                    displayName = "Reef Keeper",
                    email = "keeper@reefgauge.app",
                    provider = AuthProvider.EMAIL_FIREBASE,
                ),
                capabilities =
                AuthCapabilities(
                    isSignInSupported = true,
                    isEmailAuthSupported = true,
                    isCloudSyncSupported = true,
                ),
                reauthPrompt =
                DeleteAccountResult.RequiresRecentLogin(
                    provider = AuthProvider.EMAIL_FIREBASE,
                    email = "keeper@reefgauge.app",
                    message = "Please verify your sign-in before deleting.",
                ),
                deleteReauthError = "That password didn't match.",
            )
        composeRule.setContent {
            AppFactoryTheme {
                AppRootContent(state = state)
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("reauth_password_input").assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_email_confirm").assertIsDisplayed()
        composeRule.onNodeWithTag("reauth_error_text").assertIsDisplayed()
    }

    private fun buildTestUiState(
        tier: AppTier,
        accountState: AccountState = AccountState.SignedOut,
        capabilities: AuthCapabilities = AuthCapabilities(),
        reauthPrompt: DeleteAccountResult.RequiresRecentLogin? = null,
        deleteReauthError: String? = null,
    ): ReefGaugeUiState {
        val tank =
            TankProfile(
                id = "tank-1",
                name = "Nature Aquascape 75L",
                tankType = TankType.PLANTED_HIGH_TECH,
                shape = TankShape.RECTANGULAR,
                volumeLiters = 75.0,
            )
        val latestLog =
            WaterTestLog(
                id = "log-1",
                tankId = tank.id,
                timestampEpochMs = 1_700_000_000_000L,
                ammoniaPpm = 0.0,
                nitritePpm = 0.0,
                nitratePpm = 12.0,
                ph = 6.6,
                khDkh = 4.0,
                ghDgh = 6.0,
                tempC = 24.5,
            )
        val logs = listOf(latestLog)
        return ReefGaugeUiState(
            isLoading = false,
            tier = tier,
            accountState = accountState,
            authCapabilities = capabilities,
            deleteReauthPrompt = reauthPrompt,
            deleteReauthError = deleteReauthError,
            preferences = UserPreferences(activeTankId = tank.id, onboardingDismissed = true),
            tanks = listOf(tank),
            activeTank = tank,
            activeTankLogs = logs,
            healthSummary = AquariumChemistryEngine.evaluateTankHealth(tank, latestLog),
            cycleAssessment = NitrogenCycleEngine.assessCycle(logs),
            advisorProviderLabel = "Offline Smart Heuristic Engine",
        )
    }
}
