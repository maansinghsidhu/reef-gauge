package io.appfactory.reefgauge.platform

import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog

/**
 * PRO-tier AI Aquascape & Water-Chemistry Advisor interface.
 * - `src/play/`: Wired to Firebase AI Logic (Gemini) with deterministic local preview fallback
 *   when `google-services.json` is not yet provisioned or the device is offline.
 * - `src/foss/`: 100% offline rule-based Smart Heuristic Engine with zero Firebase/GMS imports.
 */
interface AiAdvisorRepository {
    val providerLabel: String

    suspend fun analyzeTank(
        tank: TankProfile,
        recentLogs: List<WaterTestLog>,
        stockedSpecies: List<SpeciesProfile>,
    ): AdvisorReport
}
