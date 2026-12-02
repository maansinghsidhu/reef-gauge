package io.appfactory.reefgauge.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.domain.engine.SpeciesCatalog
import io.appfactory.reefgauge.domain.model.CompatibilityReport
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.WaterType
import io.appfactory.reefgauge.ui.components.ProFeatureGateCard
import io.appfactory.reefgauge.ui.components.StatusPill
import io.appfactory.reefgauge.ui.components.statusColor
import io.appfactory.reefgauge.ui.state.ReefGaugeUiState
import io.appfactory.reefgauge.ui.theme.MonoMetricSmall

@Composable
fun SpeciesScreen(
    state: ReefGaugeUiState,
    onToggleStockSpecies: (String) -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf("ALL") }
    val filterWaterType = runCatching { WaterType.valueOf(filterName) }.getOrNull()
    val filteredSpecies =
        remember(query, filterWaterType) {
            SpeciesCatalog.search(query = query, waterType = filterWaterType)
        }
    val stockedIds = remember(state.activeTankStock) { state.activeTankStock.map { it.speciesId }.toSet() }

    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding().testTag("species_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "compat_section") {
            if (state.isPro) {
                CompatibilityMatrixCard(
                    report = state.compatibilityReport,
                    stockedSpecies = state.stockedSpecies,
                )
            } else {
                ProFeatureGateCard(
                    title = "Livestock Compatibility Matrix (Pro)",
                    description =
                    "Check temperature, pH, tank-size, reef-safe, and temperament conflicts " +
                        "across all species stocked in your tank.",
                    onEnableProPreview = onEnableProPreview,
                )
            }
        }

        item(key = "search_bar") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().testTag("species_search_input"),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search species") },
                label = { Text("Search ${SpeciesCatalog.allSpecies.size} freshwater & marine species") },
                singleLine = true,
            )
        }

        item(key = "water_filters") {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filterName == "ALL",
                    onClick = { filterName = "ALL" },
                    modifier = Modifier.testTag("species_filter_ALL"),
                    label = { Text("All (${SpeciesCatalog.allSpecies.size})", maxLines = 1) },
                )
                WaterType.entries.forEach { wt ->
                    FilterChip(
                        selected = filterName == wt.name,
                        onClick = { filterName = wt.name },
                        modifier = Modifier.testTag("species_filter_${wt.name}"),
                        label = { Text(wt.displayName, maxLines = 1) },
                    )
                }
            }
        }

        items(filteredSpecies, key = { it.id }) { species ->
            SpeciesCareCard(
                species = species,
                isStocked = species.id in stockedIds,
                onToggleStock = { onToggleStockSpecies(species.id) },
            )
        }
    }
}

@Composable
private fun CompatibilityMatrixCard(report: CompatibilityReport?, stockedSpecies: List<SpeciesProfile>) {
    if (report == null) return
    Card(
        modifier = Modifier.fillMaxWidth().testTag("compatibility_matrix_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Compatibility Matrix (${stockedSpecies.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusPill(label = "${report.score}/100", status = report.overallStatus)
            }
            Text(text = report.summary, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Shared Temp: ${report.sharedTempRangeC} · Shared pH: ${report.sharedPhRange}",
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            report.issues.forEach { issue ->
                Text(
                    text = "• ${issue.title}: ${issue.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(issue.severity),
                )
            }
        }
    }
}

@Composable
private fun SpeciesCareCard(species: SpeciesProfile, isStocked: Boolean, onToggleStock: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = species.commonName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${species.scientificName} · ${species.waterType.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(onClick = onToggleStock) {
                    Icon(
                        imageVector = if (isStocked) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = if (isStocked) "Remove from tank" else "Add to tank",
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isStocked) "Stocked" else "Stock",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text =
                "Temp ${species.tempMinC}–${species.tempMaxC}°C · " +
                    "pH ${species.phMin}–${species.phMax} · " +
                    "Min ${species.minTankLiters} L · ${species.temperament.displayName}",
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            val reefTag =
                if (species.waterType == WaterType.MARINE) {
                    if (species.reefSafe) "Reef-Safe · " else "Caution w/ Corals · "
                } else {
                    ""
                }
            Text(
                text = "$reefTag${species.careLevel.displayName} · ${species.diet} — ${species.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (!species.reefSafe && species.waterType == WaterType.MARINE) {
                StatusPill(label = "Not Reef-Safe", status = ParameterStatus.CAUTION)
            }
        }
    }
}
