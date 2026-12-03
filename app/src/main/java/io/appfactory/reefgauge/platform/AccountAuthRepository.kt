package io.appfactory.reefgauge.platform

import android.content.Context
import androidx.annotation.StringRes
import io.appfactory.reefgauge.R
import kotlinx.coroutines.flow.StateFlow

enum class AuthProvider(val displayLabel: String) {
    GOOGLE_FIREBASE("Google"),
    EMAIL_FIREBASE("Email & Password"),
    LOCAL_PREVIEW("Cloud Preview"),
    NONE("Offline"),
    ;

    @get:StringRes
    val displayLabelRes: Int
        get() =
            when (this) {
                GOOGLE_FIREBASE -> R.string.auth_provider_google
                EMAIL_FIREBASE -> R.string.auth_provider_email
                LOCAL_PREVIEW -> R.string.auth_provider_preview
                NONE -> R.string.auth_provider_none
            }
}

data class AuthCapabilities(
    val isSignInSupported: Boolean = false,
    val isEmailAuthSupported: Boolean = false,
    val isCloudSyncSupported: Boolean = false,
    val isLiveFirebaseConfigured: Boolean = false,
    val providerLabel: String = "Offline Only",
)

sealed interface AccountState {
    data object SignedOut : AccountState

    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val provider: AuthProvider,
        val isPreviewSession: Boolean = false,
    ) : AccountState
}

sealed interface DeleteAccountResult {
    data object Success : DeleteAccountResult

    data class RequiresRecentLogin(val provider: AuthProvider, val email: String, val message: String) :
        DeleteAccountResult

    data class Failure(val message: String) : DeleteAccountResult
}

/**
 * Optional Google OAuth + Email/Password Firebase Auth abstraction.
 * Never blocks offline-first launch; `foss` operates 100% offline with zero GMS/Firebase,
 * while `play` uses Credential Manager + Identity Platform Tenant Auth (with preview fallback).
 */
interface AccountAuthRepository {
    val accountState: StateFlow<AccountState>
    val capabilities: AuthCapabilities

    suspend fun signInWithGoogle(activityContext: Context): Result<AccountState.SignedIn>

    suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn>

    suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun reauthenticateWithGoogle(activityContext: Context): Result<Unit>

    suspend fun reauthenticateWithEmail(password: String): Result<Unit>

    suspend fun signOut()

    suspend fun deleteAccount(beforeAuthDelete: suspend (uid: String) -> Result<Unit>): DeleteAccountResult
}
