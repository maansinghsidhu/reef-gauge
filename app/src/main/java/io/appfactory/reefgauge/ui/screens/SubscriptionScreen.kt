package io.appfactory.reefgauge.ui.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.BuildConfig
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.platform.AppTier
import io.appfactory.reefgauge.platform.BillingCatalogState
import io.appfactory.reefgauge.platform.BillingPlan
import io.appfactory.reefgauge.platform.DistributionInfo
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

private enum class BillingPlanOption(
    val billingPlan: BillingPlan?,
    @StringRes val titleRes: Int,
    @StringRes val priceRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val badgeRes: Int?,
    val tag: String,
) {
    MONTHLY(
        BillingPlan.MONTHLY,
        R.string.sub_plan_monthly_title,
        R.string.sub_plan_monthly_price,
        R.string.sub_plan_monthly_subtitle,
        null,
        "plan_card_monthly",
    ),
    YEARLY(
        BillingPlan.YEARLY,
        R.string.sub_plan_yearly_title,
        R.string.sub_plan_yearly_price,
        R.string.sub_plan_yearly_subtitle,
        R.string.sub_plan_yearly_badge,
        "plan_card_yearly",
    ),
    LIFETIME(
        null,
        R.string.sub_plan_lifetime_title,
        R.string.sub_plan_lifetime_price,
        R.string.sub_plan_lifetime_subtitle,
        R.string.sub_plan_lifetime_badge,
        "plan_card_lifetime",
    ),
}

private data class FeatureComparisonRow(
    val feature: String,
    val freeLabel: String,
    val proLabel: String,
    val isProIncluded: Boolean = false,
)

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
    isBillingLive: Boolean = false,
    billingCatalog: BillingCatalogState = BillingCatalogState(),
    onLaunchPurchase: (Activity?, BillingPlan) -> Unit = { _, _ -> },
) {
    val activity = LocalActivity.current
    val availableOptions =
        if (isBillingLive) {
            listOf(BillingPlanOption.MONTHLY, BillingPlanOption.YEARLY)
        } else {
            BillingPlanOption.entries
        }
    var selectedPlan by rememberSaveable { mutableStateOf(BillingPlanOption.YEARLY) }
    val snackbarHostState = remember { SnackbarHostState() }
    val barInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("subscription_screen"),
        contentWindowInsets = barInsets,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SubscriptionTopBar(
                windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                onBack = onBack,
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
                PlanSelectorSection(
                    options = availableOptions,
                    selectedPlan = selectedPlan,
                    billingCatalog = billingCatalog,
                    onSelectPlan = { selectedPlan = it },
                )
            }
            item(key = "plan_cta") {
                val activeOffer = selectedPlan.billingPlan?.let { billingCatalog.offers[it] }
                PlanActionCard(
                    currentTier = currentTier,
                    isBillingLive = isBillingLive,
                    selectedPlan = selectedPlan,
                    hasFreeTrial = activeOffer?.hasFreeTrial == true,
                    introFormattedPrice = activeOffer?.introFormattedPrice,
                    onUnlockPro = {
                        val billingPlan = selectedPlan.billingPlan
                        if (isBillingLive && billingPlan != null) {
                            onLaunchPurchase(activity, billingPlan)
                        } else {
                            onSetTier(AppTier.PRO)
                        }
                    },
                    onSwitchFree = { onSetTier(AppTier.FREE) },
                    onRestorePurchases = onRestorePurchases,
                    onManagePlaySubscription = onManagePlaySubscription,
                )
            }
            item(key = "comparison_matrix") { FeatureComparisonCard(isCloudSupported = isCloudSupported) }
            item(key = "legal_links") {
                SubscriptionLegalLinksRow(
                    onOpenTermsOfService = onOpenTermsOfService,
                    onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionTopBar(windowInsets: WindowInsets, onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.sub_screen_title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        windowInsets = windowInsets,
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscription_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun SubscriptionLegalLinksRow(onOpenTermsOfService: () -> Unit, onOpenPrivacyPolicy: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onOpenTermsOfService, modifier = Modifier.testTag("sub_terms_button")) {
            Text(stringResource(R.string.legal_terms_title), maxLines = 1)
        }
        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onOpenPrivacyPolicy, modifier = Modifier.testTag("sub_privacy_button")) {
            Text(stringResource(R.string.legal_privacy_title), maxLines = 1)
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
                        text = stringResource(if (isPro) R.string.sub_hero_pro else R.string.sub_hero_free),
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
                        text = stringResource(if (isPro) R.string.settings_tier_pro else R.string.settings_tier_free),
                        style = MonoMetricSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = stringResource(if (isPro) R.string.sub_hero_pro_desc else R.string.sub_hero_free_desc),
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
private fun PlanSelectorSection(
    options: List<BillingPlanOption>,
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    onSelectPlan: (BillingPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.sub_options_title), style = MaterialTheme.typography.titleMedium)
        options.forEach { option ->
            val livePrice = option.billingPlan?.let { billingCatalog.offers[it]?.formattedPrice }
            PlanOptionCard(
                option = option,
                priceLabel = livePrice ?: stringResource(option.priceRes),
                isSelected = option == selectedPlan,
                onSelect = { onSelectPlan(option) },
            )
        }
    }
}

@Composable
private fun PlanOptionCard(option: BillingPlanOption, priceLabel: String, isSelected: Boolean, onSelect: () -> Unit) {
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
                    Text(stringResource(option.titleRes), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    option.badgeRes?.let { badgeRes ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(badgeRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(option.subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun PlanActionCard(
    currentTier: AppTier,
    isBillingLive: Boolean,
    selectedPlan: BillingPlanOption,
    hasFreeTrial: Boolean,
    introFormattedPrice: String?,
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
                if (isBillingLive || BuildConfig.DEBUG) {
                    PlanUnlockButtonBlock(
                        isBillingLive = isBillingLive,
                        selectedPlan = selectedPlan,
                        hasFreeTrial = hasFreeTrial,
                        introFormattedPrice = introFormattedPrice,
                        onUnlockPro = onUnlockPro,
                    )
                }
            } else if (!isBillingLive && BuildConfig.DEBUG) {
                OutlinedButton(
                    onClick = onSwitchFree,
                    modifier = Modifier.fillMaxWidth().testTag("sub_switch_free_button"),
                ) {
                    Text(stringResource(R.string.sub_switch_free), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.weight(1f).testTag("sub_restore_button"),
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_restore), maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                        Text(stringResource(R.string.sub_play_store), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanUnlockButtonBlock(
    isBillingLive: Boolean,
    selectedPlan: BillingPlanOption,
    hasFreeTrial: Boolean,
    introFormattedPrice: String?,
    onUnlockPro: () -> Unit,
) {
    Button(
        onClick = onUnlockPro,
        modifier = Modifier.fillMaxWidth().testTag("sub_unlock_pro_button"),
    ) {
        val ctaText =
            when {
                isBillingLive && hasFreeTrial ->
                    stringResource(R.string.sub_start_trial_format, stringResource(selectedPlan.titleRes))
                isBillingLive && !introFormattedPrice.isNullOrBlank() ->
                    stringResource(R.string.sub_start_intro_format, introFormattedPrice)
                isBillingLive ->
                    stringResource(R.string.sub_subscribe_format, stringResource(selectedPlan.titleRes))
                else ->
                    stringResource(R.string.sub_try_pro_format, stringResource(selectedPlan.titleRes))
            }
        Text(
            text = ctaText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    val noteRes = if (isBillingLive) R.string.sub_billing_disclosure else R.string.sub_preview_note
    Text(
        text = stringResource(noteRes),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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
                Text(
                    stringResource(R.string.sub_compare_header),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(0.52f),
                )
                Text(
                    text = stringResource(R.string.sub_col_free),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.22f),
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.sub_col_pro),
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
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.weight(0.26f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (item.isProIncluded) {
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun rememberComparisonRows(isCloudSupported: Boolean): List<FeatureComparisonRow> {
    val included = stringResource(R.string.sub_val_included)
    val unlimited = stringResource(R.string.sub_val_unlimited)
    return buildList {
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_logbook), unlimited, unlimited, isProIncluded = true))
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_gauge), included, included, isProIncluded = true))
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_cycle_vol), included, included, isProIncluded = true))
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_species), included, included, isProIncluded = true))
        add(
            FeatureComparisonRow(
                stringResource(R.string.sub_feat_multitank),
                stringResource(R.string.sub_val_one_tank),
                unlimited,
                isProIncluded = true,
            ),
        )
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_dosing), "—", included, isProIncluded = true))
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_nh3_co2), "—", included, isProIncluded = true))
        add(FeatureComparisonRow(stringResource(R.string.sub_feat_compat), "—", included, isProIncluded = true))
        add(
            FeatureComparisonRow(
                stringResource(R.string.sub_feat_advisor_export),
                "—",
                included,
                isProIncluded = true,
            ),
        )
        if (isCloudSupported) {
            add(FeatureComparisonRow(stringResource(R.string.sub_feat_cloud), included, included, isProIncluded = true))
        }
    }
}
