package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

private enum class BillingPlanOption(
    val title: String,
    val price: String,
    val subtitle: String,
    val badge: String?,
    val tag: String,
) {
    MONTHLY("Monthly", "$2.99 / mo", "Flexible month-to-month access", null, "plan_card_monthly"),
    YEARLY("Yearly", "$19.99 / yr", "Best value for multi-tank keepers", "Save 44%", "plan_card_yearly"),
    LIFETIME("Lifetime", "$39.99 once", "One-time purchase, zero recurring fees", "Forever", "plan_card_lifetime"),
}

private data class FeatureComparisonRow(val feature: String, val freeLabel: String, val proLabel: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    currentTier: AppTier,
    isCloudSupported: Boolean,
    snackbarMessage: String?,
    onClearSnackbar: () -> Unit,
    onSetTier: (AppTier) -> Unit,
    onRestorePurchases: () -> Unit,
    onManagePlaySubscription: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPlan by rememberSaveable { mutableStateOf(BillingPlanOption.YEARLY) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("subscription_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("ReefGauge Plans", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("subscription_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("subscription_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "plan_hero") { CurrentPlanHeroCard(currentTier = currentTier) }
            item(key = "pricing_cards") {
                PlanSelectorSection(selectedPlan = selectedPlan, onSelectPlan = { selectedPlan = it })
            }
            item(key = "plan_cta") {
                PlanActionCard(
                    currentTier = currentTier,
                    selectedPlan = selectedPlan,
                    onUnlockPro = { onSetTier(AppTier.PRO) },
                    onSwitchFree = { onSetTier(AppTier.FREE) },
                    onRestorePurchases = onRestorePurchases,
                    onManagePlaySubscription = onManagePlaySubscription,
                )
            }
            item(key = "comparison_matrix") { FeatureComparisonCard(isCloudSupported = isCloudSupported) }
            item(key = "legal_links") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onOpenTermsOfService) { Text("Terms of Service", maxLines = 1) }
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = onOpenPrivacyPolicy) { Text("Privacy Policy", maxLines = 1) }
                }
            }
        }
    }
}

@Composable
private fun CurrentPlanHeroCard(currentTier: AppTier) {
    val isPro = currentTier == AppTier.PRO
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
        CardDefaults.cardColors(
            containerColor =
            if (isPro) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isPro) Icons.Filled.WorkspacePremium else Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint =
                        if (isPro) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (isPro) "ReefGauge Pro Active" else "ReefGauge Free",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                ) {
                    Text(
                        text = if (isPro) "PRO" else "FREE",
                        style = MonoMetricSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text =
                if (isPro) {
                    "All multi-tank management, dosing schedules, NH3/CO2 calculators, compatibility matrix, " +
                        "and AI Chemistry Advisor features are unlocked."
                } else {
                    "Your core water logbook, colorimetric safe-zone gauge, nitrogen-cycle tracker, and 84+ " +
                        "species care cards are free forever with zero ads."
                },
                style = MaterialTheme.typography.bodyMedium,
                color =
                if (isPro) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun PlanSelectorSection(selectedPlan: BillingPlanOption, onSelectPlan: (BillingPlanOption) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Pro Plan Options", style = MaterialTheme.typography.titleMedium)
        BillingPlanOption.entries.forEach { option ->
            PlanOptionCard(option = option, isSelected = option == selectedPlan, onSelect = { onSelectPlan(option) })
        }
    }
}

@Composable
private fun PlanOptionCard(option: BillingPlanOption, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth().testTag(option.tag),
        shape = MaterialTheme.shapes.large,
        border =
        if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        colors =
        CardDefaults.cardColors(
            containerColor =
            if (isSelected) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(option.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    option.badge?.let { badge ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = option.price,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PlanActionCard(
    currentTier: AppTier,
    selectedPlan: BillingPlanOption,
    onUnlockPro: () -> Unit,
    onSwitchFree: () -> Unit,
    onRestorePurchases: () -> Unit,
    onManagePlaySubscription: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (currentTier == AppTier.FREE) {
                Button(
                    onClick = onUnlockPro,
                    modifier = Modifier.fillMaxWidth().testTag("sub_unlock_pro_button"),
                ) {
                    Text(
                        text = "Try ReefGauge Pro Free (${selectedPlan.title})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text =
                    "Pro Preview unlocks every Pro tool immediately on this device with no charge until " +
                        "Google Play Billing launches.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                OutlinedButton(
                    onClick = onSwitchFree,
                    modifier = Modifier.fillMaxWidth().testTag("sub_switch_free_button"),
                ) {
                    Text("Switch to Free Plan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.weight(1f).testTag("sub_restore_button"),
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (!DistributionInfo.IS_FOSS) {
                    OutlinedButton(
                        onClick = onManagePlaySubscription,
                        modifier = Modifier.weight(1f).testTag("sub_manage_play_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Store", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureComparisonCard(isCloudSupported: Boolean) {
    val rows = rememberComparisonRows(isCloudSupported)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Free vs. Pro", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(0.52f))
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.22f),
                    maxLines = 1,
                )
                Text(
                    text = "Pro",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(0.26f),
                    maxLines = 1,
                )
            }
            HorizontalDivider()
            rows.forEach { item -> ComparisonRowItem(item = item) }
        }
    }
}

@Composable
private fun ComparisonRowItem(item: FeatureComparisonRow) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.feature,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.52f).padding(end = 6.dp),
        )
        Text(
            text = item.freeLabel,
            style = MonoMetricSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.22f).padding(end = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.weight(0.26f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (item.proLabel == "Included" || item.proLabel == "Unlimited") {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = item.proLabel,
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun rememberComparisonRows(isCloudSupported: Boolean): List<FeatureComparisonRow> = buildList {
    add(FeatureComparisonRow("11-Parameter Water Logbook", "Unlimited", "Unlimited"))
    add(FeatureComparisonRow("Safe-Zone Gauge & Trend Charts", "Included", "Included"))
    add(FeatureComparisonRow("Nitrogen Cycle & Volume Calc", "Included", "Included"))
    add(FeatureComparisonRow("84+ Freshwater & Marine Species", "Included", "Included"))
    add(FeatureComparisonRow("Multi-Tank Profiles", "1 Tank", "Unlimited"))
    add(FeatureComparisonRow("EI / PPS-Pro & Reef 2-Part Dosing", "—", "Included"))
    add(FeatureComparisonRow("Free-NH3 & CO2 Drop-Checker", "—", "Included"))
    add(FeatureComparisonRow("Livestock Compatibility Matrix", "—", "Included"))
    add(FeatureComparisonRow("AI Advisor & PDF/CSV Export", "—", "Included"))
    if (isCloudSupported) {
        add(FeatureComparisonRow("Optional Cloud Backup Sync", "Included", "Included"))
    }
}
