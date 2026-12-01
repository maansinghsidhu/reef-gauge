package io.appfactory.reefgauge.domain

import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.BackupAndReportEngine
import io.appfactory.reefgauge.domain.engine.DosingCalculatorEngine
import io.appfactory.reefgauge.domain.engine.NitrogenCycleEngine
import io.appfactory.reefgauge.domain.engine.OfflineChemistryAdvisorEngine
import io.appfactory.reefgauge.domain.engine.SpeciesCatalog
import io.appfactory.reefgauge.domain.engine.SpeciesCompatibilityEngine
import io.appfactory.reefgauge.domain.model.DosingMethod
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import io.appfactory.reefgauge.domain.model.MaintenanceTaskType
import io.appfactory.reefgauge.domain.model.NitrogenCycleStage
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.ReefGaugeBackupPayload
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.TankShape
import io.appfactory.reefgauge.domain.model.TankStockItem
import io.appfactory.reefgauge.domain.model.TankType
import io.appfactory.reefgauge.domain.model.WaterTestLog
import io.appfactory.reefgauge.domain.model.WaterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AquariumEnginesTest {
    @Test
    fun tankVolume_rectangularBowfrontCylinder_calculatesDisplacementAndWaterChange() {
        val rect =
            AquariumChemistryEngine.calculateTankVolume(
                shape = TankShape.RECTANGULAR,
                lengthCm = 60.0,
                widthCm = 35.0,
                heightCm = 40.0,
                substrateDepthCm = 5.0,
                hardscapeDisplacementPercent = 10.0,
                waterChangePercent = 25.0,
            )
        assertEquals(84.0, rect.grossLiters, 0.01)
        assertEquals(10.5, rect.substrateLiters, 0.01)
        assertEquals(66.15, rect.netWaterLiters, 0.01)
        assertEquals(17.47, rect.netUsGallons, 0.02)
        assertEquals(14.55, rect.netImperialGallons, 0.02)
        assertEquals(16.54, rect.waterChangeLiters, 0.01)
        assertEquals(4.37, rect.waterChangeUsGallons, 0.02)

        val bowfront =
            AquariumChemistryEngine.calculateTankVolume(
                shape = TankShape.BOWFRONT,
                lengthCm = 100.0,
                widthCm = 40.0,
                heightCm = 50.0,
                bowDepthCm = 12.0,
                substrateDepthCm = 4.0,
                hardscapeDisplacementPercent = 10.0,
                waterChangePercent = 20.0,
            )
        assertEquals(240.0, bowfront.grossLiters, 0.01)
        assertEquals(19.2, bowfront.substrateLiters, 0.01)
        assertEquals(198.72, bowfront.netWaterLiters, 0.01)
        assertEquals(39.74, bowfront.waterChangeLiters, 0.01)

        val cylinder =
            AquariumChemistryEngine.calculateTankVolume(
                shape = TankShape.CYLINDER,
                lengthCm = 40.0,
                widthCm = 40.0,
                heightCm = 50.0,
                substrateDepthCm = 5.0,
                hardscapeDisplacementPercent = 0.0,
                waterChangePercent = 30.0,
            )
        assertEquals(62.83, cylinder.grossLiters, 0.02)
        assertEquals(6.28, cylinder.substrateLiters, 0.02)
        assertEquals(56.55, cylinder.netWaterLiters, 0.02)
        assertEquals(16.96, cylinder.waterChangeLiters, 0.02)
    }

    @Test
    fun toxicAmmonia_emersonFormula_scalesWithPhAndTemperature() {
        val coolAcidic = AquariumChemistryEngine.calculateToxicAmmonia(1.0, ph = 6.5, tempC = 20.0)
        val warmAlkaline = AquariumChemistryEngine.calculateToxicAmmonia(1.0, ph = 8.2, tempC = 28.0)

        assertTrue(warmAlkaline.unIonizedFractionPercent > coolAcidic.unIonizedFractionPercent)
        assertTrue(warmAlkaline.unIonizedNh3Ppm > coolAcidic.unIonizedNh3Ppm)
        assertEquals(ParameterStatus.OPTIMAL, coolAcidic.status)
        assertEquals(ParameterStatus.DANGER, warmAlkaline.status)

        val cautionLevel = AquariumChemistryEngine.calculateToxicAmmonia(1.0, ph = 7.6, tempC = 25.0)
        assertEquals(ParameterStatus.CAUTION, cautionLevel.status)

        val severeDanger = AquariumChemistryEngine.calculateToxicAmmonia(2.0, ph = 8.4, tempC = 27.0)
        assertEquals(ParameterStatus.DANGER, severeDanger.status)
        assertTrue(severeDanger.unIonizedNh3Ppm >= 0.20)
    }

    @Test
    fun co2DropChecker_classifiesLowBlueOptimalGreenAndHighYellow() {
        val lowBlue = AquariumChemistryEngine.calculateCo2DropChecker(ph = 7.4, khDkh = 4.0)
        assertEquals("Blue (Low)", lowBlue.indicatorColor)
        assertEquals(ParameterStatus.CAUTION, lowBlue.status)
        assertTrue(lowBlue.co2Ppm < 12.0)

        val optimalGreen = AquariumChemistryEngine.calculateCo2DropChecker(ph = 6.6, khDkh = 4.0)
        assertEquals("Lime Green (Optimal)", optimalGreen.indicatorColor)
        assertEquals(ParameterStatus.OPTIMAL, optimalGreen.status)
        assertTrue(optimalGreen.co2Ppm in 12.0..35.0)

        val highYellow = AquariumChemistryEngine.calculateCo2DropChecker(ph = 6.2, khDkh = 4.0)
        assertEquals("Yellow (High)", highYellow.indicatorColor)
        assertEquals(ParameterStatus.DANGER, highYellow.status)
        assertTrue(highYellow.co2Ppm > 35.0)
    }

    @Test
    fun evaluateTankHealth_handlesEmptyBalancedAndSpikeLogs() {
        val freshwaterTank =
            TankProfile(
                id = "fw-1",
                name = "Planted 75L",
                tankType = TankType.PLANTED_HIGH_TECH,
                volumeLiters = 75.0,
            )

        val noLogSummary = AquariumChemistryEngine.evaluateTankHealth(freshwaterTank, null)
        assertEquals(0, noLogSummary.score)
        assertEquals(ParameterStatus.CAUTION, noLogSummary.status)
        assertTrue(noLogSummary.spikeAlerts.isEmpty())

        val optimalLog =
            WaterTestLog(
                id = "log-ok",
                tankId = freshwaterTank.id,
                timestampEpochMs = 1_000L,
                ammoniaPpm = 0.0,
                nitritePpm = 0.0,
                nitratePpm = 12.0,
                ph = 6.6,
                khDkh = 4.0,
                ghDgh = 6.0,
                tempC = 24.0,
            )
        val optimalSummary = AquariumChemistryEngine.evaluateTankHealth(freshwaterTank, optimalLog)
        assertEquals(100, optimalSummary.score)
        assertEquals(ParameterStatus.OPTIMAL, optimalSummary.status)
        assertTrue(optimalSummary.spikeAlerts.isEmpty())

        val spikeLog =
            optimalLog.copy(
                id = "log-spike",
                ammoniaPpm = 1.0,
                nitritePpm = 0.5,
                ph = 8.2,
                tempC = 27.0,
            )
        val spikeSummary = AquariumChemistryEngine.evaluateTankHealth(freshwaterTank, spikeLog)
        assertEquals(ParameterStatus.DANGER, spikeSummary.status)
        assertTrue(spikeSummary.score < 30)
        assertTrue(spikeSummary.spikeAlerts.any { it.contains("AMMONIA SPIKE") })
        assertTrue(spikeSummary.spikeAlerts.any { it.contains("NITRITE SPIKE") })
        assertTrue(spikeSummary.spikeAlerts.any { it.contains("Free NH3") })
    }

    @Test
    fun nitrogenCycle_classifiesAllFiveStages() {
        val base = WaterTestLog(id = "l", tankId = "t1", timestampEpochMs = 1_000L)

        val emptyCycle = NitrogenCycleEngine.assessCycle(emptyList())
        assertEquals(NitrogenCycleStage.NOT_STARTED, emptyCycle.stage)
        assertEquals(5, emptyCycle.progressPercent)

        val zeroReadings = NitrogenCycleEngine.assessCycle(listOf(base.copy(nitratePpm = 0.0)))
        assertEquals(NitrogenCycleStage.NOT_STARTED, zeroReadings.stage)

        val ammoniaSpike =
            NitrogenCycleEngine.assessCycle(
                listOf(base.copy(ammoniaPpm = 2.0, nitritePpm = 0.0, nitratePpm = 0.0)),
            )
        assertEquals(NitrogenCycleStage.AMMONIA_SPIKE, ammoniaSpike.stage)
        assertEquals(25, ammoniaSpike.progressPercent)

        val nitriteSpike =
            NitrogenCycleEngine.assessCycle(
                listOf(base.copy(ammoniaPpm = 0.2, nitritePpm = 1.5, nitratePpm = 5.0)),
            )
        assertEquals(NitrogenCycleStage.NITRITE_SPIKE, nitriteSpike.stage)
        assertEquals(55, nitriteSpike.progressPercent)

        val nitrateBuilding =
            NitrogenCycleEngine.assessCycle(
                listOf(base.copy(ammoniaPpm = 0.0, nitritePpm = 0.2, nitratePpm = 15.0)),
            )
        assertEquals(NitrogenCycleStage.NITRATE_BUILDING, nitrateBuilding.stage)
        assertEquals(80, nitrateBuilding.progressPercent)

        val cycled =
            NitrogenCycleEngine.assessCycle(
                listOf(
                    base.copy(timestampEpochMs = 1_000L, ammoniaPpm = 1.5, nitritePpm = 0.0, nitratePpm = 0.0),
                    base.copy(
                        id = "l2",
                        timestampEpochMs = 2_000L,
                        ammoniaPpm = 0.0,
                        nitritePpm = 0.0,
                        nitratePpm = 20.0,
                    ),
                ),
            )
        assertEquals(NitrogenCycleStage.CYCLED, cycled.stage)
        assertEquals(100, cycled.progressPercent)
        assertEquals(0, cycled.estimatedDaysRemaining)
    }

    @Test
    fun dosingCalculator_eiPpsProAndReefTwoPartWithSafeMultiDaySplit() {
        val ei = DosingCalculatorEngine.calculatePlantedEiSchedule(75.0)
        assertEquals(DosingMethod.ESTIMATIVE_INDEX, ei.method)
        assertEquals(3, ei.schedule.size)
        assertTrue(ei.schedule[0].doseAmount.contains("1.4g KNO3"))
        assertTrue(ei.schedule[2].doseAmount.contains("37.5 L"))

        val pps = DosingCalculatorEngine.calculatePlantedPpsProSchedule(80.0)
        assertEquals(DosingMethod.PPS_PRO, pps.method)
        assertEquals(3, pps.schedule.size)
        assertTrue(pps.schedule[0].doseAmount.contains("2.0 mL / day"))
        assertTrue(pps.schedule[2].doseAmount.contains("20.0 L"))

        val singleDoseReef =
            DosingCalculatorEngine.calculateReefTwoPart(
                netVolumeLiters = 100.0,
                currentCaPpm = 400.0,
                targetCaPpm = 420.0,
                currentAlkDkh = 8.0,
                targetAlkDkh = 8.5,
                currentMgPpm = 1280.0,
                targetMgPpm = 1320.0,
            )
        assertEquals(DosingMethod.REEF_TWO_PART, singleDoseReef.method)
        assertTrue(singleDoseReef.schedule.all { it.dayLabel == "Single Dose" })

        val multiDayReef =
            DosingCalculatorEngine.calculateReefTwoPart(
                netVolumeLiters = 200.0,
                currentCaPpm = 300.0,
                targetCaPpm = 420.0,
                currentAlkDkh = 6.0,
                targetAlkDkh = 8.5,
                currentMgPpm = 1050.0,
                targetMgPpm = 1300.0,
            )
        assertEquals("Split over 3 days", multiDayReef.schedule[0].dayLabel)
        assertEquals("Split over 3 days", multiDayReef.schedule[1].dayLabel)
        assertEquals("Split over 3 days", multiDayReef.schedule[2].dayLabel)

        val atTarget =
            DosingCalculatorEngine.calculateReefTwoPart(
                netVolumeLiters = 100.0,
                currentCaPpm = 430.0,
                targetCaPpm = 420.0,
                currentAlkDkh = 8.5,
                targetAlkDkh = 8.5,
                currentMgPpm = 1320.0,
                targetMgPpm = 1320.0,
            )
        assertTrue(atTarget.schedule.all { it.doseAmount.contains("0 mL (At target)") })
    }

    @Test
    fun speciesCatalog_hasAtLeast80SpeciesAndSupportsSearchAndFilter() {
        assertTrue(SpeciesCatalog.allSpecies.size >= 80)
        assertNotNull(SpeciesCatalog.findById("neon_tetra"))
        assertNull(SpeciesCatalog.findById("non_existent_species"))

        val clownResults = SpeciesCatalog.search("ocellaris", WaterType.MARINE)
        assertEquals(1, clownResults.size)
        assertEquals("Ocellaris Clownfish", clownResults.first().commonName)

        val tetraInMarine = SpeciesCatalog.search("tetra", WaterType.MARINE)
        assertTrue(tetraInMarine.isEmpty())

        val allBrackish = SpeciesCatalog.search("", WaterType.BRACKISH)
        assertTrue(allBrackish.isNotEmpty())
        assertTrue(allBrackish.all { it.waterType == WaterType.BRACKISH })
    }

    @Test
    fun speciesCompatibility_detectsWaterSizeAggressionAndReefSafeConflicts() {
        val smallFreshTank =
            TankProfile(
                id = "small-fw",
                name = "Nano 40L",
                tankType = TankType.FRESHWATER_COMMUNITY,
                volumeLiters = 40.0,
            )
        val neon = SpeciesCatalog.findById("neon_tetra")!!
        val ember = SpeciesCatalog.findById("ember_tetra")!!
        val okReport = SpeciesCompatibilityEngine.evaluate(smallFreshTank, listOf(neon, ember))
        assertEquals(ParameterStatus.OPTIMAL, okReport.overallStatus)
        assertTrue(okReport.issues.isEmpty())

        val clown = SpeciesCatalog.findById("ocellaris_clownfish")!!
        val oscar = SpeciesCatalog.findById("oscar")!!
        val conflictReport = SpeciesCompatibilityEngine.evaluate(smallFreshTank, listOf(neon, clown, oscar))
        assertEquals(ParameterStatus.DANGER, conflictReport.overallStatus)
        assertTrue(conflictReport.issues.any { it.title == "Water Salinity Conflict" })
        assertTrue(conflictReport.issues.any { it.title.contains("mismatches tank water") })
        assertTrue(conflictReport.issues.any { it.title.contains("Tank too small") })
        assertTrue(conflictReport.issues.any { it.title == "Aggression Risk" })

        val mixedReef =
            TankProfile(
                id = "reef-1",
                name = "SPS/Mixed Reef 200L",
                tankType = TankType.REEF_MIXED,
                volumeLiters = 200.0,
            )
        val flameAngel = SpeciesCatalog.findById("flame_angelfish")!!
        val royalGramma = SpeciesCatalog.findById("royal_gramma")!!
        val reefReport = SpeciesCompatibilityEngine.evaluate(mixedReef, listOf(flameAngel, royalGramma))
        assertEquals(ParameterStatus.CAUTION, reefReport.overallStatus)
        assertTrue(reefReport.issues.any { it.title.contains("not strictly reef-safe") })
    }

    @Test
    fun offlineAdvisorAndBackupEngine_generateReportsRoundTripJsonAndExportCsv() {
        val tank =
            TankProfile(
                id = "tank-adv",
                name = "Reef, Main \"Display\"",
                tankType = TankType.REEF_MIXED,
                volumeLiters = 180.0,
            )
        val emptyReport =
            OfflineChemistryAdvisorEngine.analyze(
                tank = tank,
                recentLogs = emptyList(),
                stockedSpecies = emptyList(),
                nowEpochMs = 5_000L,
            )
        assertEquals(ParameterStatus.CAUTION, emptyReport.severity)
        assertEquals(5_000L, emptyReport.generatedAtEpochMs)

        val logOld =
            WaterTestLog(
                id = "log-1",
                tankId = tank.id,
                timestampEpochMs = 1_700_000_000_000L,
                ammoniaPpm = 0.0,
                nitritePpm = 0.0,
                nitratePpm = 5.0,
                ph = 8.2,
                khDkh = 8.5,
                ghDgh = 0.0,
                tempC = 25.0,
                salinitySg = 1.025,
                calciumPpm = 420.0,
                alkalinityDkh = 8.5,
                magnesiumPpm = 1320.0,
                notes = "Baseline, stable",
            )
        val logSpike =
            logOld.copy(
                id = "log-2",
                timestampEpochMs = 1_700_086_400_000L,
                ammoniaPpm = 0.5,
                nitritePpm = 0.3,
            )
        val clown = SpeciesCatalog.findById("ocellaris_clownfish")!!
        val spikeReport =
            OfflineChemistryAdvisorEngine.analyze(
                tank = tank,
                recentLogs = listOf(logOld, logSpike),
                stockedSpecies = listOf(clown),
                nowEpochMs = 9_999L,
            )
        assertEquals(ParameterStatus.DANGER, spikeReport.severity)
        assertTrue(spikeReport.actionSteps.any { it.contains("40%") })
        assertTrue(spikeReport.dosingGuidance.contains("Reef balance"))
    }

    @Test
    fun backupAndReportEngine_roundTripsJsonAndExportsCsv() {
        val tank =
            TankProfile(
                id = "tank-adv",
                name = "Reef, Main \"Display\"",
                tankType = TankType.REEF_MIXED,
                volumeLiters = 180.0,
            )
        val logOld =
            WaterTestLog(
                id = "log-1",
                tankId = tank.id,
                timestampEpochMs = 1_700_000_000_000L,
                ammoniaPpm = 0.0,
                nitritePpm = 0.0,
                nitratePpm = 5.0,
                ph = 8.2,
                khDkh = 8.5,
                ghDgh = 0.0,
                tempC = 25.0,
                salinitySg = 1.025,
                calciumPpm = 420.0,
                alkalinityDkh = 8.5,
                magnesiumPpm = 1320.0,
                notes = "Baseline, stable",
            )
        val logSpike =
            logOld.copy(
                id = "log-2",
                timestampEpochMs = 1_700_086_400_000L,
                ammoniaPpm = 0.5,
                nitritePpm = 0.3,
                notes = "",
            )
        val clown = SpeciesCatalog.findById("ocellaris_clownfish")!!
        val tasks =
            listOf(
                MaintenanceTask(
                    id = "task-1",
                    tankId = tank.id,
                    title = "Water Change",
                    taskType = MaintenanceTaskType.WATER_CHANGE,
                    intervalDays = 7,
                    lastDoneEpochMs = 100_000L,
                ),
            )
        val payload =
            ReefGaugeBackupPayload(
                exportedAtEpochMs = 123_456L,
                tanks = listOf(tank),
                waterTests = listOf(logOld, logSpike),
                maintenanceTasks = tasks,
                stockItems = listOf(TankStockItem(id = "s-1", tankId = tank.id, speciesId = clown.id, quantity = 2)),
            )
        val encoded = BackupAndReportEngine.encodeBackup(payload)
        val decoded = BackupAndReportEngine.decodeBackup(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(payload, decoded.getOrThrow())

        assertTrue(BackupAndReportEngine.decodeBackup("{bad json").isFailure)
        assertTrue(BackupAndReportEngine.decodeBackup("""{"schemaVersion":0,"exportedAtEpochMs":1}""").isFailure)

        val csv = BackupAndReportEngine.exportWaterHistoryCsv(tank, listOf(logOld, logSpike))
        val lines = csv.lines()
        assertEquals(3, lines.size)
        assertTrue(lines[0].startsWith("timestamp_utc,tank_name,nh3_ppm"))
        assertTrue(lines[1].contains("\"Reef, Main \"\"Display\"\"\""))
        assertFalse(lines[1].contains("Baseline"))
        assertTrue(lines[2].contains("\"Baseline, stable\""))
    }
}
