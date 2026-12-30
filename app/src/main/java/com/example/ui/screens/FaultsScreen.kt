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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FaultEntity
import com.example.ui.OperationsUiState
import com.example.ui.components.EmptyFilterState
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StationCodePill
import com.example.ui.theme.LocalOpsColors

@Composable
fun FaultsScreen(
    state: OperationsUiState.Ready,
    onSelectSeverity: (String?) -> Unit,
    onSelectStation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allInScope = state.snapshot.filteredFaults
    val severityOptions = listOf(null to "All (${allInScope.size})", "High" to "High (${allInScope.count { it.severity == "High" }})", "Medium" to "Medium (${allInScope.count { it.severity == "Medium" }})", "Low" to "Low (${allInScope.count { it.severity == "Low" }})")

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
                        text = "${state.displayedFaults.size} Gate Faults",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Station, fare gate ID, fault type and timestamp",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SimulatedBadge()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                severityOptions.forEach { (severity, label) ->
                    FilterChip(
                        selected = state.faultSeverityFilter == severity,
                        onClick = { onSelectSeverity(severity) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("fault_severity_${severity?.lowercase() ?: "all"}")
                    )
                }
            }
        }

        if (state.displayedFaults.isEmpty()) {
            EmptyFilterState(
                title = "No gate faults match",
                subtitle = "Adjust the severity, date, or station filter to see simulated fault events.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("faults_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.displayedFaults, key = { it.id }) { fault ->
                    val stationName = state.snapshot.stationByCode[fault.stationCode]?.name ?: fault.stationCode
                    FaultItemCard(
                        fault = fault,
                        stationName = stationName,
                        onClick = { onSelectStation(fault.stationCode) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FaultItemCard(
    fault: FaultEntity,
    stationName: String,
    onClick: () -> Unit
) {
    val ops = LocalOpsColors.current
    val (severityBg, severityFg) = when (fault.severity) {
        "High" -> ops.faultContainer to ops.fault
        "Medium" -> ops.warningContainer to ops.warning
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("fault_card_${fault.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StationCodePill(code = fault.stationCode)
                Text(
                    text = stationName,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = severityBg
                ) {
                    Text(
                        text = fault.severity.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = severityFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReportProblem,
                    contentDescription = null,
                    tint = severityFg,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = fault.faultType,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MeetingRoom,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = fault.gateId,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = fault.occurredAt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
