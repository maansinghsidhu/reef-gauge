package io.appfactory.reefgauge.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.BuildConfig
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.platform.AccountState
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

@Composable
fun SettingsScreen(
    state: ReefGaugeUiState,
    onSetTier: (AppTier) -> Unit,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "tier_card") {
            TierPreviewCard(
                tier = state.tier,
                sourceLabel = state.entitlementSource.name,
                onSetTier = onSetTier,
            )
        }

        item(key = "units_and_theme") {
            UnitsAndAppearanceCard(
                useFahrenheit = state.preferences.useFahrenheit,
                useGallons = state.preferences.useGallons,
                themeMode = state.preferences.themeMode,
                dynamicColor = state.preferences.dynamicColor,
                onSetUseFahrenheit = onSetUseFahrenheit,
                onSetUseGallons = onSetUseGallons,
                onSetThemeMode = onSetThemeMode,
                onSetDynamicColor = onSetDynamicColor,
            )
        }

        item(key = "backup_and_notifications") {
            BackupAndAlertsCard(
                onExportBackup = onExportBackup,
                onOpenRestoreBackup = onOpenRestoreBackup,
                onSendTestNotification = onSendTestNotification,
            )
        }

        item(key = "account_card") {
            AccountAndDistributionCard(
                accountState = state.accountState,
                onSignIn = { onSignIn(activity) },
                onSignOut = onSignOut,
            )
        }
    }
}

@Composable
private fun TierPreviewCard(
    tier: AppTier,
    sourceLabel: String,
    onSetTier: (AppTier) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Tier Preview (Zero Billing)", style = MaterialTheme.typography.titleMedium)
            Text(
                text =
                    "Test both Free and Pro features locally before Google Play Billing is enabled " +
                        "(BILLING_ENABLED=${BuildConfig.BILLING_ENABLED}, Source=$sourceLabel).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tier == AppTier.FREE,
                    onClick = { onSetTier(AppTier.FREE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tier_toggle_free"),
                ) {
                    Text("Free Tier", maxLines = 1)
                }
                SegmentedButton(
                    selected = tier == AppTier.PRO,
                    onClick = { onSetTier(AppTier.PRO) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tier_toggle_pro"),
                ) {
                    Text("Pro Preview", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun UnitsAndAppearanceCard(
    useFahrenheit: Boolean,
    useGallons: Boolean,
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    onSetUseFahrenheit: (Boolean) -> Unit,
    onSetUseGallons: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Units & Appearance", style = MaterialTheme.typography.titleMedium)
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
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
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
private fun BackupAndAlertsCard(
    onExportBackup: () -> Unit,
    onOpenRestoreBackup: () -> Unit,
    onSendTestNotification: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Local JSON Backup & Reminders", style = MaterialTheme.typography.titleMedium)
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
                    Text("Export JSON", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenRestoreBackup,
                    modifier = Modifier.weight(1f).testTag("restore_backup_button"),
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore JSON", maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = onSendTestNotification,
                modifier = Modifier.fillMaxWidth().testTag("test_notification_button"),
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Water-Change Notification Preview", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun AccountAndDistributionCard(
    accountState: AccountState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Optional Account & Build Info", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Distribution: ${DistributionInfo.CHANNEL} · v${BuildConfig.VERSION_NAME}",
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            when (accountState) {
                AccountState.SignedOut -> {
                    Text(
                        text = "No sign-in required. Everything runs offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onSignIn) {
                        Text("Optional Profile Sign-In")
                    }
                }
                is AccountState.SignedIn -> {
                    Text(
                        text = "${accountState.displayName} (${accountState.provider})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = onSignOut) {
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}
