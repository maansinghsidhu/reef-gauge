package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.platform.AuthProvider
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.DistributionInfo

@Composable
fun LogoutConfirmDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Out of Cloud Account?") },
        text = {
            Text(
                text =
                "Your local aquariums, water parameter logs, maintenance reminders, and stocking lists " +
                    "stay safe on this device. Cloud sync will pause until you sign back in.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmLogout()
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_logout_button"),
            ) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun DeleteAccountConfirmDialog(
    accountEmail: String,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmPermanentDelete: () -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(if (step == 1) "Delete Cloud Account?" else "Final Confirmation")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step == 1) {
                    Text(
                        text =
                        "This will permanently delete your ReefGauge cloud account ($accountEmail) and " +
                            "all synced cloud backups stored for this app.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text =
                        "Your local on-device aquarium logs are preserved unless you uninstall the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text =
                        "Are you certain you want to permanently erase your cloud account and synced " +
                            "backups? This action cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = { step = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("delete_account_step1_next"),
                ) {
                    Text("Continue")
                }
            } else {
                Button(
                    onClick = onConfirmPermanentDelete,
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("delete_account_step2_confirm"),
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Deleting…")
                    } else {
                        Text("Permanently Delete")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text("Cancel") }
        },
    )
}

@Composable
fun ReauthDeleteDialog(
    prompt: DeleteAccountResult.RequiresRecentLogin,
    errorMessage: String?,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onReauthGoogle: (android.content.Context) -> Unit,
    onReauthEmail: (String) -> Unit,
) {
    val context = LocalContext.current
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = { Text("Verify Sign-In to Delete Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = prompt.message,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (prompt.provider == AuthProvider.GOOGLE_FIREBASE) {
                    Text(
                        text = "Tap Verify with Google to confirm ownership of ${prompt.email} before deletion.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("reauth_password_input"),
                    )
                }
                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("reauth_error_text"),
                    )
                }
            }
        },
        confirmButton = {
            if (prompt.provider == AuthProvider.GOOGLE_FIREBASE) {
                Button(
                    onClick = { onReauthGoogle(context) },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("reauth_google_confirm"),
                ) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Verify & Delete")
                }
            } else {
                Button(
                    onClick = { onReauthEmail(password) },
                    enabled = !isDeleting && password.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("reauth_email_confirm"),
                ) {
                    Text("Verify & Delete")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text("Cancel") }
        },
    )
}

@Composable
fun ClearCacheConfirmDialog(onDismiss: () -> Unit, onConfirmClear: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Export Cache?") },
        text = {
            Text(
                text =
                "Deletes temporary exported PDF, CSV, and JSON share files in app cache. " +
                    "Your aquarium database and water logs will not be affected.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmClear()
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_clear_cache_button"),
            ) {
                Text("Clear Cache")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentSheet(title: String, paragraphs: List<Pair<String, String>>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            paragraphs.forEach { (heading, body) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = heading, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    }
}

fun privacyPolicySections(): List<Pair<String, String>> = listOf(
    "1. Local-First by Design" to
        "ReefGauge stores your tank profiles, water parameter tests, maintenance schedules, and stocking lists " +
        "locally on your device using an on-device Room database.",
    "2. Zero Ads & Zero Trackers" to
        "ReefGauge contains zero third-party ad SDKs and zero behavioral analytics trackers. " +
        "The ${DistributionInfo.CHANNEL} build respects your privacy on every launch.",
    "3. Optional Cloud Sync (Google Play Build)" to
        "If you choose to sign in on the Google Play build, your account authentication and aquarium JSON " +
        "backups are stored strictly inside ReefGauge's isolated Firebase tenant and named Firestore database. " +
        "Signing in is completely optional.",
    "4. Account & Data Deletion" to
        "You can delete your cloud account and all synced cloud backups anytime from Settings -> Account -> " +
        "Delete Account. Local on-device exports can also be exported or cleared at any time.",
)

fun termsOfServiceSections(): List<Pair<String, String>> = listOf(
    "1. Aquarium Care Advisory Disclaimer" to
        "ReefGauge's chemistry calculators, nitrogen-cycle classifications, species compatibility scores, and " +
        "AI advisor guidance are informational tools only. Always double-check readings with calibrated " +
        "reagent kits or refractometers before dosing sensitive reef or freshwater livestock.",
    "2. Offline & Optional Cloud Usage" to
        "All core features operate offline without an account. If you opt into Cloud Sync on Google Play, " +
        "you are responsible for maintaining backups of your local JSON exports.",
    "3. Open-Source License" to
        "ReefGauge is distributed as open-source software. See the repository LICENSE and Open-Source Licenses " +
        "screen for details.",
)

fun openSourceLicenseSections(): List<Pair<String, String>> = listOf(
    "ReefGauge Core Stack" to
        "Built with Kotlin, Jetpack Compose, Material 3, AndroidX Room, DataStore, Navigation, and Glance.",
    "Typography" to
        "Outfit (SIL Open Font License 1.1) and JetBrains Mono (SIL Open Font License 1.1).",
    "Play Flavor Optional Integrations" to
        "Google Play builds additionally use AndroidX Credential Manager, Firebase Auth, Cloud Firestore, " +
        "and Firebase AI Logic (Gemini). The FOSS flavor excludes all proprietary binaries.",
)
