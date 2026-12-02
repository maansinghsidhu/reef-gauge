package io.appfactory.reefgauge

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AuthProvider
import io.appfactory.reefgauge.platform.CloudSyncStatus
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.platform.PlatformAccountAuthRepository
import io.appfactory.reefgauge.platform.PlatformCloudSyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class PlayFirebaseIsolationTest {
    private lateinit var context: Context
    private lateinit var db: ReefGaugeDatabase
    private lateinit var repo: AquariumRepository
    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var tempDir: File
    private lateinit var testScope: CoroutineScope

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
        tempDir = Files.createTempDirectory("reefgauge-play-test").toFile()
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val ds =
            PreferenceDataStoreFactory.create(scope = testScope) {
                File(tempDir, "prefs.preferences_pb")
            }
        prefsRepo = UserPreferencesRepository(ds)
    }

    @After
    fun tearDown() {
        testScope.cancel()
        db.close()
        tempDir.deleteRecursively()
    }

    @Test
    fun playBuildConfig_enforcesTenantAndNamedDatabaseIsolation() {
        assertFalse(DistributionInfo.IS_FOSS)
        assertEquals("Google Play", DistributionInfo.CHANNEL)
        assertEquals("reef-gauge-itgrf", BuildConfig.FIREBASE_TENANT_ID)
        assertEquals("reef-gauge", BuildConfig.FIRESTORE_DATABASE_ID)
    }

    @Test
    fun platformAccountAuth_usesSafePreviewFallbackInRobolectric() = runBlocking {
        val auth = PlatformAccountAuthRepository(context, testScope)
        val caps = auth.capabilities
        assertTrue(caps.isSignInSupported)
        assertTrue(caps.isEmailAuthSupported)
        assertTrue(caps.isCloudSyncSupported)
        assertFalse(caps.isLiveFirebaseConfigured)

        val googleRes = auth.signInWithGoogle(context)
        assertTrue(googleRes.isSuccess)
        val googleUser = googleRes.getOrThrow()
        assertTrue(googleUser.isPreviewSession)
        assertEquals(AuthProvider.LOCAL_PREVIEW, googleUser.provider)
        assertEquals(googleUser, auth.accountState.value)

        auth.signOut()
        assertEquals(AccountState.SignedOut, auth.accountState.value)

        assertTrue(auth.signInWithEmail("invalid-email", "secret12").isFailure)
        val emailRes = auth.signInWithEmail("aquarist@reefgauge.app", "secret12")
        assertTrue(emailRes.isSuccess)
        val emailUser = emailRes.getOrThrow()
        assertEquals("aquarist@reefgauge.app", emailUser.email)
        assertTrue(emailUser.isPreviewSession)

        assertTrue(auth.reauthenticateWithEmail("secret12").isSuccess)
        assertTrue(auth.sendPasswordReset("aquarist@reefgauge.app").isSuccess)

        var deletedUid: String? = null
        val delRes =
            auth.deleteAccount { uid ->
                deletedUid = uid
                Result.success(Unit)
            }
        assertEquals(DeleteAccountResult.Success, delRes)
        assertEquals(emailUser.uid, deletedUid)
        assertEquals(AccountState.SignedOut, auth.accountState.value)
    }

    @Test
    fun platformCloudSync_performsPreviewSyncAndResetsMetadataOnDelete() = runBlocking {
        repo.seedStarterTankIfEmpty()
        val expectedCount = repo.snapshotItemCount()
        val cloudSync = PlatformCloudSyncRepository(context, repo, prefsRepo, testScope)

        assertTrue(cloudSync.syncNow("").isFailure)

        val syncRes = cloudSync.syncNow("play-preview-user")
        assertTrue(syncRes.isSuccess)
        val synced = syncRes.getOrThrow()
        assertEquals(CloudSyncStatus.SYNCED, synced.status)
        assertEquals(expectedCount, synced.syncedItemCount)
        assertNotNull(synced.lastSyncedAtMs)
        assertEquals(synced, cloudSync.syncState.value)

        val deleteRes = cloudSync.deleteUserCloudData("play-preview-user")
        assertTrue(deleteRes.isSuccess)
        assertEquals(CloudSyncStatus.IDLE, cloudSync.syncState.value.status)
        assertNull(cloudSync.syncState.value.lastSyncedAtMs)
    }
}
