package io.appfactory.reefgauge.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.platform.AppLocaleManager
import io.appfactory.reefgauge.platform.AuthProvider
import io.appfactory.reefgauge.platform.DeleteAccountResult
import io.appfactory.reefgauge.platform.DistributionInfo

@Composable
internal fun LanguageSectionCard(onOpenLanguagePicker: () -> Unit) {
    val context = LocalContext.current
    val currentLanguage =
        AppLocaleManager.displayNameForTag(
            AppLocaleManager.getSelectedLocaleTag(context),
            stringResource(R.string.language_system_default),
        )
    Card(
        onClick = onOpenLanguagePicker,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("settings_language_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.settings_language_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = currentLanguage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = stringResource(R.string.settings_language_change),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun LanguagePickerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val currentTag = AppLocaleManager.getSelectedLocaleTag(context)
    val options =
        listOf(AppLocaleManager.SYSTEM_DEFAULT_TAG to stringResource(R.string.language_system_default)) +
            AppLocaleManager.supportedLocales.map { it.languageTag to it.nativeName }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.settings_language_dialog_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                for ((tag, label) in options) {
                    val selected = currentTag.equals(tag, ignoreCase = true)
                    val optTag = if (tag.isEmpty()) "system" else tag
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("language_option_$optTag")
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = {
                                    onDismiss()
                                    context.findActivity()?.let { activity ->
                                        AppLocaleManager.setApplicationLocale(activity, tag)
                                    }
                                },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp).testTag("cancel_language_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LogoutConfirmDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_logout_title)) },
        text = {
            Text(
                text = stringResource(R.string.dialog_logout_body),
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
                Text(stringResource(R.string.settings_btn_log_out))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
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
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        icon = {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(
                stringResource(
                    if (step == 1) R.string.dialog_delete_account_title else R.string.dialog_delete_account_final_title,
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step == 1) {
                    Text(
                        text = stringResource(R.string.dialog_delete_account_step1_format, accountEmail),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(R.string.dialog_delete_account_step1_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.dialog_delete_account_step2_body),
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
                    Text(stringResource(R.string.action_continue))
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
                        Text(stringResource(R.string.dialog_deleting))
                    } else {
                        Text(stringResource(R.string.dialog_permanently_delete))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ReauthDeleteDialog(
    prompt: DeleteAccountResult.RequiresRecentLogin,
    errorMessage: String?,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onReauthGoogle: (Context) -> Unit,
    onReauthEmail: (String) -> Unit,
) {
    val context = LocalContext.current
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_reauth_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = prompt.message,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (prompt.provider == AuthProvider.GOOGLE_FIREBASE) {
                    Text(
                        text = stringResource(R.string.dialog_reauth_google_format, prompt.email),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.dialog_reauth_password_label)) },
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
                    Text(stringResource(R.string.dialog_reauth_verify_delete))
                }
            } else {
                Button(
                    onClick = { onReauthEmail(password) },
                    enabled = !isDeleting && password.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("reauth_email_confirm"),
                ) {
                    Text(stringResource(R.string.dialog_reauth_verify_delete))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClearCacheConfirmDialog(onDismiss: () -> Unit, onConfirmClear: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_clear_cache_title)) },
        text = {
            Text(
                text = stringResource(R.string.dialog_clear_cache_body),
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
                Text(stringResource(R.string.dialog_clear_cache_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_clear_cache_button")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LegalDocumentSheet(title: String, paragraphs: List<Pair<String, String>>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("legal_sheet")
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
                TextButton(onClick = onDismiss, modifier = Modifier.testTag("legal_sheet_close_button")) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}

@Composable
fun privacyPolicySections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.legal_privacy_h1) to stringResource(R.string.legal_privacy_b1),
    stringResource(R.string.legal_privacy_h2) to
        stringResource(R.string.legal_privacy_b2_format, DistributionInfo.CHANNEL),
    stringResource(R.string.legal_privacy_h3) to stringResource(R.string.legal_privacy_b3),
    stringResource(R.string.legal_privacy_h4) to stringResource(R.string.legal_privacy_b4),
)

@Composable
fun termsOfServiceSections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.legal_terms_h1) to stringResource(R.string.legal_terms_b1),
    stringResource(R.string.legal_terms_h2) to stringResource(R.string.legal_terms_b2),
    stringResource(R.string.legal_terms_h3) to stringResource(R.string.legal_terms_b3),
)

@Composable
fun openSourceLicenseSections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.legal_licenses_h1) to stringResource(R.string.legal_licenses_b1),
    stringResource(R.string.legal_licenses_h2) to stringResource(R.string.legal_licenses_b2),
    stringResource(R.string.legal_licenses_h3) to stringResource(R.string.legal_licenses_b3),
)
