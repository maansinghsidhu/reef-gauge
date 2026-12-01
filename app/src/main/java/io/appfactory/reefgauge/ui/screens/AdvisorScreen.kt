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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
                            text = "AI Aquascape & Chemistry Advisor",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "Engine: ${state.advisorProviderLabel}",
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Interprets your NH3, NO2, NO3, pH, and KH trends to recommend safe water-change " +
                            "volumes and dosing actions tailored to your tank type.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (!state.isPro) {
            item(key = "advisor_gate") {
                ProFeatureGateCard(
                    title = "Unlock AI Water-Chemistry Advisor & PDF Reports",
                    description = "Toggle Pro Preview to test trend interpretation, dosing recommendations, " +
                        "and printable Tank Care PDF/CSV reports with zero billing.",
                    onEnableProPreview = onEnableProPreview,
                )
            }
            return@LazyColumn
        }

        item(key = "run_cta") {
            Button(
                onClick = onRunAdvisor,
                enabled = !state.isAdvisorLoading && state.activeTank != null,
                modifier = Modifier.fillMaxWidth().testTag("run_advisor_button"),
            ) {
                if (state.isAdvisorLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyzing Water Chemistry…")
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze ${state.activeTank?.name ?: "Tank"} Chemistry")
                }
            }
        }

        state.advisorReport?.let { report ->
            item(key = "advisor_report") {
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
                            StatusPill(label = report.severity.name, status = report.severity)
                        }
                        Text(text = report.summary, style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Recommended Actions", style = MaterialTheme.typography.titleSmall)
                        report.actionSteps.forEach { step ->
                            Text(text = "• $step", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(text = "Chemistry & Dosing Notes", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = report.dosingGuidance,
                            style = MonoMetricSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Source: ${report.sourceLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item(key = "reports_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Printable Tank Care & Water-History Exports", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Generate a clean PDF summary sheet or raw CSV logbook stored 100% locally.",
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
                            Text("PDF Report", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier.weight(1f).testTag("export_csv_button"),
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CSV Log", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
