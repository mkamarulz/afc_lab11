package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DemoFareCalculator
import com.example.data.JourneyEntity
import com.example.data.MockOperationsGenerator
import com.example.ui.OperationsUiState
import com.example.ui.components.EmptyFilterState
import com.example.ui.components.SimulatedBadge
import com.example.ui.theme.LocalOpsColors

@Composable
fun RawRecordsScreen(
    state: OperationsUiState.Ready,
    onSelectAuditDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val audit = state.rawDayAudit
    val ops = LocalOpsColors.current
    val stationFilter = state.filter.selectedStationCode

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Raw Records (1-Day Audit)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Hand-check exact integer sen totals · demo fare, not official",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SimulatedBadge()
            }

            // Day selector synced with global date filter when active
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MockOperationsGenerator.SERVICE_DAYS.forEach { day ->
                    FilterChip(
                        selected = state.rawAuditDate == day.date,
                        onClick = { onSelectAuditDate(day.date) },
                        label = { Text(day.shortLabel) },
                        modifier = Modifier.testTag("raw_day_${day.date}")
                    )
                }
            }

            // Hand-Check Totals Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("raw_audit_summary_card"),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AuditStat(
                            label = "Rows",
                            value = formatCount(audit.totalJourneys)
                        )
                        AuditStat(
                            label = if (stationFilter != null) "Entries / Exits" else "Fare Sum",
                            value = if (stationFilter != null) {
                                "${audit.entriesCount} / ${audit.exitsCount}"
                            } else {
                                DemoFareCalculator.formatRmLong(audit.totalFareSen)
                            }
                        )
                        AuditStat(
                            label = if (stationFilter != null) "Exit Rev ($stationFilter)" else "Total Sen",
                            value = if (stationFilter != null) {
                                DemoFareCalculator.formatRmLong(audit.exitRevenueSen)
                            } else {
                                "${audit.totalFareSen} sen"
                            },
                            valueColor = ops.revenue,
                            horizontalAlignment = Alignment.End
                        )
                    }
                    Text(
                        text = if (stationFilter != null) {
                            "Sum of all shown rows = ${DemoFareCalculator.formatRmLong(audit.totalFareSen)} (${audit.totalFareSen} sen). Exit-only revenue for $stationFilter = ${audit.exitRevenueSen} sen."
                        } else {
                            "Formula: min(600, 120 + 15 × stops) sen. Stops = |destIdx − originIdx| by list position."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Column headers
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID / O→D",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.3f)
                )
                Text(
                    text = "ENTRY → EXIT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.1f)
                )
                Text(
                    text = "STOPS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.55f)
                )
                Text(
                    text = "FARE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (audit.rows.isEmpty()) {
            EmptyFilterState(
                title = "No journeys for selection",
                subtitle = "Try another day or clear the active station filter.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("raw_records_list"),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(audit.rows, key = { it.id }) { journey ->
                    RawJourneyRow(
                        journey = journey,
                        stationFilter = stationFilter
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun AuditStat(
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

@Composable
private fun RawJourneyRow(
    journey: JourneyEntity,
    stationFilter: String?
) {
    val ops = LocalOpsColors.current
    val entryClock = journey.entryTime.substringAfter(" ")
    val exitClock = journey.exitTime.substringAfter(" ")
    val countsAsExitRevenue = stationFilter == null || journey.destinationCode == stationFilter

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.3f)) {
            Text(
                text = "${journey.originCode} → ${journey.destinationCode}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "#${journey.id}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(modifier = Modifier.weight(1.1f)) {
            Text(
                text = "$entryClock → $exitClock",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (stationFilter != null) {
                Text(
                    text = if (journey.destinationCode == stationFilter) "EXIT (rev)" else "ENTRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (journey.destinationCode == stationFilter) ops.revenue else ops.journeys,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Text(
            text = "${journey.stopsTravelled}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.55f)
        )
        Column(modifier = Modifier.weight(0.8f)) {
            Text(
                text = DemoFareCalculator.formatRm(journey.fareSen),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (countsAsExitRevenue) ops.revenue else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${journey.fareSen} sen",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
