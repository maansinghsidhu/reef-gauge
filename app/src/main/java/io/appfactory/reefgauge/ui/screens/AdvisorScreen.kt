package io.appfactory.reefgauge.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.model.AdvisorReport
import io.appfactory.reefgauge.ui.components.ProFeatureGateCard
import io.appfactory.reefgauge.ui.components.StatusPill
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

@Composable
fun AdvisorScreen(
    state: ReefGaugeUiState,
    onRunAdvisor: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("advisor_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "advisor_hero") {
            AdvisorHeroCard(providerLabel = state.advisorProviderLabel)
        }

        if (!state.isPro) {
            item(key = "advisor_gate") {
                ProFeatureGateCard(
                    title = stringResource(R.string.advisor_gate_title),
                    description = stringResource(R.string.advisor_gate_desc),
                    onEnableProPreview = onEnableProPreview,
                )
            }
            return@LazyColumn
        }

        item(key = "run_cta") {
            AdvisorRunButton(
                tankName = state.activeTank?.name,
                isLoading = state.isAdvisorLoading,
                onClick = onRunAdvisor,
            )
        }

        state.advisorReport?.let { report ->
            item(key = "advisor_report") {
                AdvisorReportCard(report = report)
            }
        }

        item(key = "reports_card") {
            ReportsExportCard(onExportPdf = onExportPdf, onExportCsv = onExportCsv)
        }
    }
}

@Composable
private fun AdvisorHeroCard(providerLabel: String) {
    val localizedProvider =
        when (providerLabel) {
            "Offline Smart Heuristic Engine (FOSS)" -> stringResource(R.string.advisor_engine_foss)
            "Gemini AI (Local Preview)" -> stringResource(R.string.advisor_engine_gemini_preview)
            "Gemini AI (Firebase AI Logic)" -> stringResource(R.string.advisor_engine_gemini_live)
            else -> providerLabel
        }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.advisor_hero_title),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = stringResource(R.string.advisor_engine_format, localizedProvider),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.advisor_hero_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdvisorRunButton(tankName: String?, isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading && tankName != null,
        modifier = Modifier.fillMaxWidth().testTag("run_advisor_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.advisor_analyzing))
        } else {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text =
                stringResource(
                    R.string.advisor_analyze_tank_format,
                    tankName ?: stringResource(R.string.advisor_default_tank_noun),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdvisorReportCard(report: AdvisorReport) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("advisor_report_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = report.headline,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusPill(label = stringResource(report.severity.labelRes), status = report.severity)
            }
            Text(text = report.summary, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.advisor_recommended_actions),
                style = MaterialTheme.typography.titleSmall,
            )
            report.actionSteps.forEach { step ->
                Text(text = "• $step", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = stringResource(R.string.advisor_dosing_notes), style = MaterialTheme.typography.titleSmall)
            Text(
                text = report.dosingGuidance,
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.advisor_source_format, report.sourceLabel),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReportsExportCard(onExportPdf: () -> Unit, onExportCsv: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.advisor_exports_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.advisor_exports_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).testTag("export_pdf_button"),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.advisor_btn_pdf), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f).testTag("export_csv_button"),
                ) {
                    Icon(Icons.Filled.TableChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.advisor_btn_csv), maxLines = 1)
                }
            }
        }
    }
}
