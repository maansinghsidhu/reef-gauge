package io.appfactory.reefgauge

import androidx.test.core.app.ApplicationProvider
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.CloudSyncStatus
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.platform.PlatformAccountAuthRepository
import io.appfactory.reefgauge.platform.PlatformCloudSyncRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FossPurityAndAccountTest {
    @Test
    fun fossFlavor_operatesStrictlyOfflineWithZeroCloudAuth() = runBlocking {
        assertTrue(DistributionInfo.IS_FOSS)
        val auth = PlatformAccountAuthRepository()
        assertFalse(auth.capabilities.isSignInSupported)
        assertFalse(auth.capabilities.isEmailAuthSupported)
        assertFalse(auth.capabilities.isCloudSyncSupported)
        assertFalse(auth.capabilities.isLiveFirebaseConfigured)
        assertEquals(AccountState.SignedOut, auth.accountState.value)

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertTrue(auth.signInWithGoogle(context).isFailure)
        assertTrue(auth.signInWithEmail("user@example.com", "password123").isFailure)
        assertTrue(auth.deleteAccount { Result.success(Unit) } is DeleteAccountResult.Failure)

        val sync = PlatformCloudSyncRepository()
        assertEquals(CloudSyncStatus.IDLE, sync.syncState.value.status)
        assertTrue(sync.syncNow("any-uid").isFailure)
        assertTrue(sync.deleteUserCloudData("any-uid").isSuccess)
    }
}
