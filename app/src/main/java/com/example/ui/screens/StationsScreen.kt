package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoFareCalculator
import com.example.data.StationMetrics
import com.example.ui.OperationsUiState
import com.example.ui.StationSortField
import com.example.ui.components.EmptyFilterState
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StationCodePill
import com.example.ui.theme.LocalOpsColors

@Composable
fun StationsScreen(
    state: OperationsUiState.Ready,
    onSearchChange: (String) -> Unit,
    onSelectSortField: (StationSortField) -> Unit,
    onToggleSortDirection: () -> Unit,
    onStationSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${state.displayedStations.size} of ${state.snapshot.stations.size} Stations",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Exit-attributed revenue · demo fare, not official",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SimulatedBadge()
            }

            OutlinedTextField(
                value = state.stationSearchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stations_search_input"),
                placeholder = { Text("Search code (PY23) or station name") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.stationSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StationSortField.entries.forEach { field ->
                    val selected = state.sortField == field
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSortField(field) },
                        label = { Text(field.label) },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = if (state.sortAscending) {
                                        Icons.Rounded.ArrowUpward
                                    } else {
                                        Icons.Rounded.ArrowDownward
                                    },
                                    contentDescription = stringResource(R.string.cd_sort_direction),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("sort_${field.name.lowercase()}")
                    )
                }
                IconButton(
                    onClick = onToggleSortDirection,
                    modifier = Modifier.testTag("sort_direction_button")
                ) {
                    Icon(
                        imageVector = if (state.sortAscending) {
                            Icons.Rounded.ArrowUpward
                        } else {
                            Icons.Rounded.ArrowDownward
                        },
                        contentDescription = stringResource(R.string.cd_sort_direction),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (state.displayedStations.isEmpty()) {
            EmptyFilterState(
                title = "No matching stations",
                subtitle = "Try another code or name, or clear the active filter.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("stations_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.displayedStations, key = { it.station.code }) { metrics ->
                    StationMetricsCard(
                        metrics = metrics,
                        isFilteredStation = state.filter.selectedStationCode == metrics.station.code,
                        revenueColor = ops.revenue,
                        faultColor = ops.fault,
                        onClick = {
                            val next = if (state.filter.selectedStationCode == metrics.station.code) {
                                null
                            } else {
                                metrics.station.code
                            }
                            onStationSelected(next)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StationMetricsCard(
    metrics: StationMetrics,
    isFilteredStation: Boolean,
    revenueColor: androidx.compose.ui.graphics.Color,
    faultColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("station_card_${metrics.station.code}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isFilteredStation) 1.5.dp else 1.dp,
            color = if (isFilteredStation) {
                LocalOpsColors.current.amberAccent
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StationCodePill(
                    code = metrics.station.code,
                    highlighted = isFilteredStation
                )
                Text(
                    text = metrics.station.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "#${metrics.station.listOrder + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StationStatColumn("Entries", formatCount(metrics.entries))
                StationStatColumn("Exits", formatCount(metrics.exits))
                StationStatColumn(
                    label = "Revenue*",
                    value = DemoFareCalculator.formatRmLong(metrics.revenueSen),
                    valueColor = revenueColor
                )
                StationStatColumn(
                    label = "Faults",
                    value = formatCount(metrics.faults),
                    valueColor = if (metrics.faults > 0) faultColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    horizontalAlignment = Alignment.End
                )
            }
        }
    }
}

@Composable
private fun StationStatColumn(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    Column(horizontalAlignment = horizontalAlignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
