package io.appfactory.reefgauge.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.domain.model.WaterTestLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class RepositoryAndPrefsTest {
    @Test
    fun userPreferencesRepository_persistsAllPreferenceUpdates() = runTest {
        val tempDir = Files.createTempDirectory("reefgauge-ds").toFile()
        try {
            val dataStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(tempDir, "prefs.preferences_pb")
                }
            val repo = UserPreferencesRepository(dataStore)

            val defaults = repo.current()
            assertEquals("", defaults.activeTankId)
            assertFalse(defaults.useFahrenheit)
            assertFalse(defaults.useGallons)
            assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
            assertFalse(defaults.dynamicColor)
            assertFalse(defaults.onboardingDismissed)
            assertTrue(defaults.hapticsEnabled)

            repo.setActiveTankId("tank-42")
            repo.setUseFahrenheit(true)
            repo.setUseGallons(true)
            repo.setThemeMode(ThemeMode.DARK)
            repo.setDynamicColor(true)
            repo.setOnboardingDismissed(true)
            repo.setHapticsEnabled(false)

            val updated = repo.preferences.first()
            assertEquals("tank-42", updated.activeTankId)
            assertTrue(updated.useFahrenheit)
            assertTrue(updated.useGallons)
            assertEquals(ThemeMode.DARK, updated.themeMode)
            assertTrue(updated.dynamicColor)
            assertTrue(updated.onboardingDismissed)
            assertFalse(updated.hapticsEnabled)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun aquariumRepository_seedLogTasksAndBackupRoundTrip() = runTest {
        val db =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    ReefGaugeDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
        try {
            val repo = AquariumRepository(db)
            val seedNow = 1_700_000_000_000L
            repo.seedStarterTankIfEmpty(nowEpochMs = seedNow)
            repo.seedStarterTankIfEmpty(nowEpochMs = seedNow + 10_000L)

            val seededTanks = repo.tanks.first()
            assertEquals(1, seededTanks.size)
            val starterTank = seededTanks.first()
            assertEquals(3, repo.waterTests.first().size)
            assertEquals(2, repo.maintenanceTasks.first().size)
            assertEquals(2, repo.stockItems.first().size)

            val newLog =
                WaterTestLog(
                    id = "log-new",
                    tankId = starterTank.id,
                    timestampEpochMs = seedNow + 1_000L,
                    ammoniaPpm = 0.0,
                    nitritePpm = 0.0,
                    nitratePpm = 18.0,
                    ph = 6.7,
                    khDkh = 4.5,
                    ghDgh = 6.5,
                    tempC = 24.8,
                    notes = "Post-trim check",
                )
            repo.logWaterTest(newLog)
            val allLogs = repo.waterTests.first()
            assertEquals(4, allLogs.size)
            assertTrue(allLogs.any { it.id == "log-new" && it.notes == "Post-trim check" })

            val snoozeNow = seedNow + 20_000L
            repo.snoozeTask("task-wc-main", days = 2, nowEpochMs = snoozeNow)
            val snoozedTask = repo.maintenanceTasks.first().first { it.id == "task-wc-main" }
            assertEquals(snoozeNow + 2L * 86_400_000L, snoozedTask.snoozedUntilEpochMs)

            val doneNow = seedNow + 50_000L
            repo.markTaskDone("task-wc-main", nowEpochMs = doneNow)
            val doneTask = repo.maintenanceTasks.first().first { it.id == "task-wc-main" }
            assertEquals(doneNow, doneTask.lastDoneEpochMs)
            assertEquals(0L, doneTask.snoozedUntilEpochMs)
            val updatedTank = repo.tanks.first().first { it.id == starterTank.id }
            assertEquals(doneNow, updatedTank.lastWaterChangeEpochMs)

            val backupJson = repo.exportBackupJson(nowEpochMs = doneNow)
            repo.deleteWaterTest("log-new")
            assertEquals(3, repo.waterTests.first().size)

            val restoreResult = repo.restoreBackupJson(backupJson)
            assertTrue(restoreResult.isSuccess)
            assertEquals(1, restoreResult.getOrNull())
            assertEquals(4, repo.waterTests.first().size)

            val badRestore = repo.restoreBackupJson("not-valid-json")
            assertTrue(badRestore.isFailure)
            assertEquals(4, repo.waterTests.first().size)

            val (boundedJson, itemCount) = repo.exportBoundedBackupSnapshot(maxBytes = 480_000, nowEpochMs = doneNow)
            assertTrue(boundedJson.toByteArray(Charsets.UTF_8).size <= 480_000)
            assertTrue(itemCount >= 5)

            val mergeResult = repo.mergeBackupJson(backupJson)
            assertTrue(mergeResult.isSuccess)
            assertEquals(1, mergeResult.getOrNull())
        } finally {
            db.close()
        }
    }
}
