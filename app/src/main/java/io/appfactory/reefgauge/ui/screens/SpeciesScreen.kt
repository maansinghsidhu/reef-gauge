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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.domain.engine.SpeciesCatalog
import io.appfactory.reefgauge.domain.model.CompatibilityReport
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.SpeciesProfile
import io.appfactory.reefgauge.domain.model.WaterType
import io.appfactory.reefgauge.platform.localizeCompatibilityIssue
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
                    title = stringResource(R.string.species_compat_gate_title),
                    description = stringResource(R.string.species_compat_gate_desc),
                    onEnableProPreview = onEnableProPreview,
                )
            }
        }

        item(key = "search_bar") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().testTag("species_search_input"),
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search_species))
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("species_search_clear_button"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_search))
                        }
                    }
                },
                label = {
                    Text(stringResource(R.string.species_search_label_format, SpeciesCatalog.allSpecies.size))
                },
                singleLine = true,
            )
        }

        item(key = "water_filters") {
            SpeciesWaterFilterRow(filterName = filterName, onSelectFilter = { filterName = it })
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
private fun SpeciesWaterFilterRow(filterName: String, onSelectFilter: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = filterName == "ALL",
            onClick = { onSelectFilter("ALL") },
            modifier = Modifier.testTag("species_filter_ALL"),
            label = {
                Text(
                    stringResource(R.string.species_filter_all_format, SpeciesCatalog.allSpecies.size),
                    maxLines = 1,
                )
            },
        )
        WaterType.entries.forEach { wt ->
            FilterChip(
                selected = filterName == wt.name,
                onClick = { onSelectFilter(wt.name) },
                modifier = Modifier.testTag("species_filter_${wt.name}"),
                label = { Text(stringResource(wt.displayNameRes), maxLines = 1) },
            )
        }
    }
}

@Composable
private fun CompatibilityMatrixCard(report: CompatibilityReport?, stockedSpecies: List<SpeciesProfile>) {
    if (report == null) return
    val context = LocalContext.current
    val summaryText =
        if (stockedSpecies.isEmpty()) {
            stringResource(R.string.compat_empty_summary)
        } else {
            when (report.overallStatus) {
                ParameterStatus.OPTIMAL -> stringResource(R.string.compat_optimal_summary_format, stockedSpecies.size)
                ParameterStatus.CAUTION -> stringResource(R.string.compat_caution_summary)
                ParameterStatus.DANGER -> stringResource(R.string.compat_danger_summary)
            }
        }
    val sharedTemp =
        if (report.sharedTempRangeC == "No overlap") {
            stringResource(R.string.compat_no_overlap)
        } else {
            report.sharedTempRangeC
        }
    val sharedPh =
        if (report.sharedPhRange == "No overlap") {
            stringResource(R.string.compat_no_overlap)
        } else {
            report.sharedPhRange
        }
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
                    text = stringResource(R.string.species_compat_title_format, stockedSpecies.size),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusPill(
                    label = stringResource(R.string.species_score_format, report.score),
                    status = report.overallStatus,
                )
            }
            Text(text = summaryText, style = MaterialTheme.typography.bodySmall)
            Text(
                text = stringResource(R.string.species_shared_ranges_format, sharedTemp, sharedPh),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            report.issues.forEach { issue ->
                val (issueTitle, issueDetail) = localizeCompatibilityIssue(context, issue)
                Text(
                    text = "• $issueTitle: $issueDetail",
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
            SpeciesCardHeader(species = species, isStocked = isStocked, onToggleStock = onToggleStock)
            val temperamentLabel = stringResource(species.temperament.displayNameRes)
            Text(
                text = stringResource(
                    R.string.species_stats_format,
                    species.tempMinC.toString(),
                    species.tempMaxC.toString(),
                    species.phMin.toString(),
                    species.phMax.toString(),
                    species.minTankLiters,
                    temperamentLabel,
                ),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            val reefTag = speciesReefTag(species)
            val careLabel = stringResource(species.careLevel.displayNameRes)
            Text(
                text = "$reefTag$careLabel · ${species.diet} — ${species.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (!species.reefSafe && species.waterType == WaterType.MARINE) {
                StatusPill(label = stringResource(R.string.species_not_reef_safe), status = ParameterStatus.CAUTION)
            }
        }
    }
}

@Composable
private fun SpeciesCardHeader(species: SpeciesProfile, isStocked: Boolean, onToggleStock: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = species.commonName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${species.scientificName} · ${stringResource(species.waterType.displayNameRes)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val cdRes = if (isStocked) R.string.cd_remove_from_tank else R.string.cd_add_to_tank
        val stockRes = if (isStocked) R.string.species_stocked else R.string.species_stock
        OutlinedButton(
            onClick = onToggleStock,
            modifier = Modifier.testTag("species_stock_button_${species.id}"),
        ) {
            Icon(
                imageVector = if (isStocked) Icons.Filled.Check else Icons.Filled.Add,
                contentDescription = stringResource(cdRes),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(stockRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun speciesReefTag(species: SpeciesProfile): String {
    if (species.waterType != WaterType.MARINE) return ""
    val resId = if (species.reefSafe) R.string.species_reef_safe_prefix else R.string.species_caution_corals_prefix
    return stringResource(resId)
}
