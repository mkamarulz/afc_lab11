package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DashboardFilter
import com.example.data.MockOperationsGenerator
import com.example.data.StationEntity
import com.example.ui.theme.LocalOpsColors

@Composable
fun SimulatedBadge(
    text: String = stringResource(R.string.label_simulated),
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = ops.amberContainer,
        border = BorderStroke(1.dp, ops.amberAccent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(ops.amberAccent)
            )
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ops.onAmberContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StationCodePill(
    code: String,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = if (highlighted) ops.amberAccent else MaterialTheme.colorScheme.primary
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlighted) Color(0xFF1F1600) else MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DemoDisclosureBanner(
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = ops.amberContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, ops.amberAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = ops.onAmberContainer,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Simulated teaching dataset · Demo fare, not official",
                    style = MaterialTheme.typography.titleSmall,
                    color = ops.onAmberContainer
                )
                Text(
                    text = "RM1.20 + RM0.15 per station travelled (by list position), capped at RM6.00. Revenue counted at exit station. Seed ${MockOperationsGenerator.DEFAULT_SEED}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ops.onAmberContainer.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalFilterStrip(
    filter: DashboardFilter,
    stations: List<StationEntity>,
    onSelectDate: (String?) -> Unit,
    onSelectStation: (String?) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDateSheet by remember { mutableStateOf(false) }
    var showStationSheet by remember { mutableStateOf(false) }

    val selectedDayLabel = remember(filter.selectedDate) {
        filter.selectedDate?.let { date ->
            MockOperationsGenerator.SERVICE_DAYS.firstOrNull { it.date == date }?.shortLabel ?: date
        } ?: "All 7 days"
    }
    val selectedStation = remember(filter.selectedStationCode, stations) {
        filter.selectedStationCode?.let { code -> stations.firstOrNull { it.code == code } }
    }
    val selectedStationLabel = selectedStation?.let { "${it.code} · ${it.name}" } ?: "All 36 stations"
    val hasActiveFilter = filter.selectedDate != null || filter.selectedStationCode != null

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filter.selectedDate != null,
                    onClick = { showDateSheet = true },
                    label = {
                        Text(
                            text = selectedDayLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("filter_date_chip")
                )

                FilterChip(
                    selected = filter.selectedStationCode != null,
                    onClick = { showStationSheet = true },
                    label = {
                        Text(
                            text = selectedStationLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Train,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LocalOpsColors.current.amberContainer,
                        selectedLabelColor = LocalOpsColors.current.onAmberContainer,
                        selectedLeadingIconColor = LocalOpsColors.current.onAmberContainer
                    ),
                    modifier = Modifier.testTag("filter_station_chip")
                )

                if (hasActiveFilter) {
                    IconButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("clear_filters_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAltOff,
                            contentDescription = stringResource(R.string.cd_clear_filters),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }

    if (showDateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDateSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Filter by Service Date",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Simulated week · Mon 21 Dec – Sun 27 Dec 2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                PickerOptionRow(
                    title = "All 7 days (Full week)",
                    subtitle = "21 – 27 Dec 2026 · Mon to Sun",
                    selected = filter.selectedDate == null,
                    onClick = {
                        onSelectDate(null)
                        showDateSheet = false
                    },
                    modifier = Modifier.testTag("date_option_all")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                MockOperationsGenerator.SERVICE_DAYS.forEach { day ->
                    PickerOptionRow(
                        title = day.fullLabel,
                        subtitle = if (day.isWeekend) "Weekend schedule" else "Weekday (AM & PM peaks)",
                        selected = filter.selectedDate == day.date,
                        onClick = {
                            onSelectDate(day.date)
                            showDateSheet = false
                        },
                        modifier = Modifier.testTag("date_option_${day.date}")
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (showStationSheet) {
        var search by remember { mutableStateOf("") }
        val filteredStations = remember(search, stations) {
            val q = search.trim().lowercase()
            if (q.isEmpty()) stations else stations.filter {
                it.code.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showStationSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Filter by Station",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "36 operating stations · revenue counted at exit station",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("station_picker_search"),
                    placeholder = { Text("Search code or station name") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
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
                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    item {
                        PickerOptionRow(
                            title = "All 36 stations",
                            subtitle = "PY01 Kwasa Damansara – PY41 Putrajaya Sentral",
                            selected = filter.selectedStationCode == null,
                            onClick = {
                                onSelectStation(null)
                                showStationSheet = false
                            },
                            modifier = Modifier.testTag("station_option_all")
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    items(filteredStations, key = { it.code }) { station ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    onSelectStation(station.code)
                                    showStationSheet = false
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("station_option_${station.code}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StationCodePill(
                                code = station.code,
                                highlighted = filter.selectedStationCode == station.code
                            )
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (filter.selectedStationCode == station.code) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "#${station.listOrder + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(LocalOpsColors.current.amberAccent)
            )
            Spacer(Modifier.width(4.dp))
        }
    }
}

@Composable
fun EmptyFilterState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
