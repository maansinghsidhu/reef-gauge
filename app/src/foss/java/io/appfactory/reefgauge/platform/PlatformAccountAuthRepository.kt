package io.appfactory.reefgauge.platform

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-GMS, 100% FOSS local-only account repository for F-Droid and GitHub Releases.
 * Cloud accounts and Credential Manager are intentionally excluded from `foss`.
 */
class PlatformAccountAuthRepository : AccountAuthRepository {
    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()

    override val capabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = false,
            isEmailAuthSupported = false,
            isCloudSyncSupported = false,
            isLiveFirebaseConfigured = false,
            providerLabel = "Offline Only (FOSS)",
        )

    override suspend fun signInWithGoogle(activityContext: Context): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun reauthenticateWithGoogle(activityContext: Context): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are not included in the FOSS build."))

    override suspend fun signOut() {
        _accountState.value = AccountState.SignedOut
    }

    override suspend fun deleteAccount(
        beforeAuthDelete: suspend (uid: String) -> Result<Unit>,
    ): DeleteAccountResult = DeleteAccountResult.Failure("No cloud account exists in the offline FOSS build.")
}
