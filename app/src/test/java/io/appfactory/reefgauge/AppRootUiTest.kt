package io.appfactory.reefgauge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.appfactory.reefgauge.data.prefs.UserPreferences
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.NitrogenCycleEngine
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.ui.AppRootContent
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.AppFactoryTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRootContent_freeMode_navigatesAndShowsExpectedElements() {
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

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("tier_toggle_pro").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_advisor").performClick()
        composeRule.onNodeWithTag("pro_gate_card").assertIsDisplayed()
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

    private fun buildTestUiState(tier: AppTier): ReefGaugeUiState {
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
