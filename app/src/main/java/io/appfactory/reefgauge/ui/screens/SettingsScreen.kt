package io.appfactory.reefgauge.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.BuildConfig
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.CloudSyncState
import io.appfactory.reefgauge.platform.CloudSyncStatus
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Suppress("LongParameterList")
@Composable
fun SettingsScreen(
    state: ReefGaugeUiState,
    onSetTier: (AppTier) -> Unit,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onClearExportCache: () -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onOpenSubscriptionScreen: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onReauthGoogleAndDelete: (Context) -> Unit,
    onReauthEmailAndDelete: (String) -> Unit,
    onDismissDeleteReauth: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }
    var showDeleteAccountConfirm by rememberSaveable { mutableStateOf(false) }
    var showClearCacheConfirm by rememberSaveable { mutableStateOf(false) }
    var showLicensesSheet by rememberSaveable { mutableStateOf(false) }
    var developerExpanded by rememberSaveable { mutableStateOf(false) }

    SettingsContentList(
        state = state,
        developerExpanded = developerExpanded,
        onToggleDeveloper = { developerExpanded = !developerExpanded },
        onSetTier = onSetTier,
        onSetUseFahrenheit = onSetUseFahrenheit,
        onSetUseGallons = onSetUseGallons,
        onSetThemeMode = onSetThemeMode,
        onSetDynamicColor = onSetDynamicColor,
        onSetHapticsEnabled = onSetHapticsEnabled,
        onExportBackup = onExportBackup,
        onOpenRestoreBackup = onOpenRestoreBackup,
        onRequestClearCache = { showClearCacheConfirm = true },
        onSendTestNotification = onSendTestNotification,
        onOpenAuthScreen = onOpenAuthScreen,
        onOpenSubscriptionScreen = onOpenSubscriptionScreen,
        onSyncNow = onSyncNow,
        onRequestLogout = { showLogoutConfirm = true },
        onRequestDeleteAccount = { showDeleteAccountConfirm = true },
        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
        onOpenTermsOfService = onOpenTermsOfService,
        onOpenLicenses = { showLicensesSheet = true },
        modifier = modifier,
    )

    SettingsOverlays(
        state = state,
        showLogoutConfirm = showLogoutConfirm,
        showDeleteAccountConfirm = showDeleteAccountConfirm,
        showClearCacheConfirm = showClearCacheConfirm,
        showLicensesSheet = showLicensesSheet,
        onDismissLogout = { showLogoutConfirm = false },
        onSignOut = onSignOut,
        onDismissDeleteConfirm = { showDeleteAccountConfirm = false },
        onConfirmDeleteAccount = onConfirmDeleteAccount,
        onReauthGoogleAndDelete = onReauthGoogleAndDelete,
        onReauthEmailAndDelete = onReauthEmailAndDelete,
        onDismissDeleteReauth = onDismissDeleteReauth,
        onDismissClearCache = { showClearCacheConfirm = false },
        onClearExportCache = onClearExportCache,
        onDismissLicenses = { showLicensesSheet = false },
    )
}

@Suppress("LongParameterList")
@Composable
private fun SettingsContentList(
    state: ReefGaugeUiState,
    developerExpanded: Boolean,
    onToggleDeveloper: () -> Unit,
    onSetTier: (AppTier) -> Unit,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onOpenSubscriptionScreen: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onOpenLicenses: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "account_cloud_card") {
            AccountAndSyncSection(
                accountState = state.accountState,
                isSignInSupported = state.authCapabilities.isSignInSupported,
                syncState = state.syncState,
                onOpenAuthScreen = onOpenAuthScreen,
                onSyncNow = onSyncNow,
                onRequestLogout = onRequestLogout,
                onRequestDeleteAccount = onRequestDeleteAccount,
            )
        }
        item(key = "subscription_card") {
            SubscriptionSummaryCard(tier = state.tier, onOpenSubscription = onOpenSubscriptionScreen)
        }
        item(key = "app_preferences") {
            UnitsAndAppearanceCard(
                useFahrenheit = state.preferences.useFahrenheit,
                useGallons = state.preferences.useGallons,
                hapticsEnabled = state.preferences.hapticsEnabled,
                themeMode = state.preferences.themeMode,
                dynamicColor = state.preferences.dynamicColor,
                onSetUseFahrenheit = onSetUseFahrenheit,
                onSetUseGallons = onSetUseGallons,
                onSetHapticsEnabled = onSetHapticsEnabled,
                onSetThemeMode = onSetThemeMode,
                onSetDynamicColor = onSetDynamicColor,
            )
        }
        item(key = "data_and_privacy") {
            DataAndPrivacyCard(
                onExportBackup = onExportBackup,
                onOpenRestoreBackup = onOpenRestoreBackup,
                onRequestClearCache = onRequestClearCache,
                onSendTestNotification = onSendTestNotification,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                onOpenTermsOfService = onOpenTermsOfService,
            )
        }
        item(key = "about_and_growth") {
            AboutAndGrowthCard(
                onRateApp = { openPlayListing(context) },
                onShareApp = { shareReefGauge(context) },
                onSendFeedback = { sendFeedbackEmail(context) },
                onOpenLicenses = onOpenLicenses,
            )
        }
        item(key = "developer_preview") {
            DeveloperPreviewSection(
                expanded = developerExpanded,
                tier = state.tier,
                onToggleExpanded = onToggleDeveloper,
                onSetTier = onSetTier,
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun SettingsOverlays(
    state: ReefGaugeUiState,
    showLogoutConfirm: Boolean,
    showDeleteAccountConfirm: Boolean,
    showClearCacheConfirm: Boolean,
    showLicensesSheet: Boolean,
    onDismissLogout: () -> Unit,
    onSignOut: () -> Unit,
    onDismissDeleteConfirm: () -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onReauthGoogleAndDelete: (Context) -> Unit,
    onReauthEmailAndDelete: (String) -> Unit,
    onDismissDeleteReauth: () -> Unit,
    onDismissClearCache: () -> Unit,
    onClearExportCache: () -> Unit,
    onDismissLicenses: () -> Unit,
) {
    if (showLogoutConfirm) {
        LogoutConfirmDialog(onDismiss = onDismissLogout, onConfirmLogout = onSignOut)
    }

    val signedInAccount = state.accountState as? AccountState.SignedIn
    if (showDeleteAccountConfirm && signedInAccount != null) {
        DeleteAccountConfirmDialog(
            accountEmail = signedInAccount.email.ifBlank { signedInAccount.displayName },
            isDeleting = state.isDeletingAccount,
            onDismiss = onDismissDeleteConfirm,
            onConfirmPermanentDelete = {
                onDismissDeleteConfirm()
                onConfirmDeleteAccount()
            },
        )
    }

    state.deleteReauthPrompt?.let { prompt ->
        ReauthDeleteDialog(
            prompt = prompt,
            errorMessage = state.deleteReauthError,
            isDeleting = state.isDeletingAccount,
            onDismiss = onDismissDeleteReauth,
            onReauthGoogle = onReauthGoogleAndDelete,
            onReauthEmail = onReauthEmailAndDelete,
        )
    }

    if (showClearCacheConfirm) {
        ClearCacheConfirmDialog(onDismiss = onDismissClearCache, onConfirmClear = onClearExportCache)
    }

    if (showLicensesSheet) {
        LegalDocumentSheet(
            title = "Open-Source Licenses",
            paragraphs = openSourceLicenseSections(),
            onDismiss = onDismissLicenses,
        )
    }
}

@Composable
private fun AccountAndSyncSection(
    accountState: AccountState,
    isSignInSupported: Boolean,
    syncState: CloudSyncState,
    onOpenAuthScreen: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("account_sync_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isSignInSupported) {
                FossOfflineAccountContent()
            } else {
                when (accountState) {
                    AccountState.SignedOut -> PlaySignedOutContent(onOpenAuthScreen = onOpenAuthScreen)
                    is AccountState.SignedIn ->
                        PlaySignedInContent(
                            account = accountState,
                            syncState = syncState,
                            onSyncNow = onSyncNow,
                            onRequestLogout = onRequestLogout,
                            onRequestDeleteAccount = onRequestDeleteAccount,
                        )
                }
            }
        }
    }
}

@Composable
private fun FossOfflineAccountContent() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
            imageVector = Icons.Filled.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text("100% Offline Local Mode", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "FOSS release · Zero trackers or cloud accounts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        text =
        "Your aquariums, water logs, and dosing schedules stay on-device. Use Local JSON Backup below " +
            "to export or restore snapshots anytime.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun PlaySignedOutContent(onOpenAuthScreen: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text("Account & Cloud Backup", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Optional encrypted cloud backup across devices",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        text =
        "ReefGauge works completely offline with no sign-in required. Sign in optionally to back up " +
            "tanks, water tests, and preferences.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Button(
        onClick = onOpenAuthScreen,
        modifier = Modifier.fillMaxWidth().testTag("settings_sign_in_button"),
    ) {
        Icon(Icons.Filled.PersonAdd, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Sign In / Create Account", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PlaySignedInContent(
    account: AccountState.SignedIn,
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
) {
    AccountIdentityHeader(account = account)
    SyncStatusLine(syncState = syncState)
    AccountActionButtonsRow(
        isSyncing = syncState.status == CloudSyncStatus.SYNCING,
        onSyncNow = onSyncNow,
        onRequestLogout = onRequestLogout,
    )
    TextButton(
        onClick = onRequestDeleteAccount,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().testTag("settings_delete_account_button"),
    ) {
        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Delete Account", maxLines = 1)
    }
}

@Composable
private fun AccountIdentityHeader(account: AccountState.SignedIn) {
    val initials =
        account.displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "RG" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (account.email.isNotBlank()) {
                Text(
                    text = account.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                text = account.provider.displayLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SyncStatusLine(syncState: CloudSyncState) {
    val syncStatusText =
        when (syncState.status) {
            CloudSyncStatus.SYNCING -> "Syncing aquarium logbook…"
            CloudSyncStatus.SYNCED -> {
                val timeLabel =
                    syncState.lastSyncedAtMs?.let { ms ->
                        DateTimeFormatter
                            .ofPattern("MMM d, HH:mm")
                            .withZone(ZoneId.systemDefault())
                            .format(Instant.ofEpochMilli(ms))
                    } ?: "Just now"
                "Last synced: $timeLabel (${syncState.syncedItemCount} items)"
            }
            CloudSyncStatus.ERROR -> syncState.message ?: "Sync paused — tap Sync Now to retry"
            CloudSyncStatus.IDLE -> "Ready to sync your local tanks & water logs"
        }
    Text(
        text = syncStatusText,
        style = MonoMetricSmall,
        color =
        if (syncState.status == CloudSyncStatus.ERROR) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
    )
}

@Composable
private fun AccountActionButtonsRow(
    isSyncing: Boolean,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onSyncNow,
            enabled = !isSyncing,
            modifier = Modifier.weight(1f).testTag("settings_sync_now_button"),
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text("Sync Now", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onRequestLogout,
            modifier = Modifier.weight(1f).testTag("settings_logout_button"),
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Log Out", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SubscriptionSummaryCard(tier: AppTier, onOpenSubscription: () -> Unit) {
    val isPro = tier == AppTier.PRO
    Card(
        modifier = Modifier.fillMaxWidth().testTag("settings_subscription_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text("Subscription & Plan", style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color =
                    if (isPro) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                ) {
                    Text(
                        text = if (isPro) "PRO" else "FREE",
                        style = MonoMetricSmall,
                        fontWeight = FontWeight.Bold,
                        color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text =
                if (isPro) {
                    "ReefGauge Pro features are unlocked: multi-tank profiles, dosing calculators, " +
                        "compatibility matrix, and AI Advisor."
                } else {
                    "Free plan active. Compare Pro features or manage your plan options anytime."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onOpenSubscription,
                modifier = Modifier.fillMaxWidth().testTag("open_subscription_button"),
            ) {
                Text("Manage Plan & Pro Features", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun UnitsAndAppearanceCard(
    useFahrenheit: Boolean,
    useGallons: Boolean,
    hapticsEnabled: Boolean,
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("App Preferences", style = MaterialTheme.typography.titleMedium)
            ToggleRow(
                title = "Temperature in Fahrenheit (°F)",
                checked = useFahrenheit,
                onCheckedChange = onSetUseFahrenheit,
                tag = "unit_fahrenheit_switch",
            )
            ToggleRow(
                title = "Volume in US Gallons (gal)",
                checked = useGallons,
                onCheckedChange = onSetUseGallons,
                tag = "unit_gallons_switch",
            )
            ToggleRow(
                title = "Tactile Gauge Haptics",
                checked = hapticsEnabled,
                onCheckedChange = onSetHapticsEnabled,
                tag = "haptics_switch",
            )
            ToggleRow(
                title = "Material You Dynamic Color",
                checked = dynamicColor,
                onCheckedChange = onSetDynamicColor,
                tag = "dynamic_color_switch",
            )
            Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size),
                    ) {
                        Text(
                            text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, tag: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@Composable
private fun DataAndPrivacyCard(
    onExportBackup: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Data, Reminders & Privacy", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Your tanks, water logs, maintenance tasks, and stocking lists stay 100% on-device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier.weight(1f).testTag("export_backup_button"),
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenRestoreBackup,
                    modifier = Modifier.weight(1f).testTag("restore_backup_button"),
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OutlinedButton(
                onClick = onSendTestNotification,
                modifier = Modifier.fillMaxWidth().testTag("test_notification_button"),
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Preview Water-Change Reminder", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onRequestClearCache,
                modifier = Modifier.fillMaxWidth().testTag("clear_cache_button"),
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Export Cache", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.weight(1f).testTag("privacy_policy_button"),
                ) {
                    Icon(Icons.Filled.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Privacy Policy", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(
                    onClick = onOpenTermsOfService,
                    modifier = Modifier.weight(1f).testTag("terms_of_service_button"),
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Terms of Service", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutAndGrowthCard(
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("About & Community", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "ReefGauge v${BuildConfig.VERSION_NAME} · ${DistributionInfo.CHANNEL}",
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onRateApp, modifier = Modifier.testTag("rate_app_button")) {
                    Icon(Icons.Filled.StarRate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rate", maxLines = 1)
                }
                OutlinedButton(onClick = onShareApp, modifier = Modifier.testTag("share_app_button")) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }
                OutlinedButton(onClick = onSendFeedback, modifier = Modifier.testTag("feedback_button")) {
                    Icon(Icons.Filled.Feedback, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Feedback", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            TextButton(
                onClick = onOpenLicenses,
                modifier = Modifier.testTag("licenses_button"),
            ) {
                Text("Open-Source Licenses & Credits", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun DeveloperPreviewSection(
    expanded: Boolean,
    tier: AppTier,
    onToggleExpanded: () -> Unit,
    onSetTier: (AppTier) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Developer / Preview Options", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Switch between Free and Pro Preview modes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onToggleExpanded,
                    modifier = Modifier.testTag("developer_preview_toggle"),
                ) {
                    Text(if (expanded) "Hide" else "Show")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tier == AppTier.FREE,
                        onClick = { onSetTier(AppTier.FREE) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tier_toggle_free"),
                    ) {
                        Text("Free Tier", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = tier == AppTier.PRO,
                        onClick = { onSetTier(AppTier.PRO) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tier_toggle_pro"),
                    ) {
                        Text("Pro Preview", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private fun openPlayListing(context: Context) {
    val pkg = context.packageName
    val marketIntent =
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    val webIntent =
        Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching { context.startActivity(marketIntent) }
        .onFailure { runCatching { context.startActivity(webIntent) } }
}

private fun shareReefGauge(context: Context) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out ReefGauge — an offline-first aquarium water parameter logbook, nitrogen cycle " +
                    "tracker, and dosing calculator: https://github.com/maansinghsidhu/reef-gauge",
            )
        }
    val chooser =
        Intent.createChooser(intent, "Share ReefGauge").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching { context.startActivity(chooser) }
}

private fun sendFeedbackEmail(context: Context) {
    val intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@appfactory.io")).apply {
            putExtra(Intent.EXTRA_SUBJECT, "ReefGauge Feedback (v${BuildConfig.VERSION_NAME})")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching { context.startActivity(intent) }
}
