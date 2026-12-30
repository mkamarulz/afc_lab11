package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DemoFareCalculator
import com.example.data.MockOperationsGenerator
import com.example.ui.OperationsUiState
import com.example.ui.components.DemoDisclosureBanner
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StationCodePill
import com.example.ui.theme.LocalOpsColors

@Composable
fun NotesScreen(
    state: OperationsUiState.Ready,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val ops = LocalOpsColors.current
    val snapshot = state.snapshot
    val topFaultStation = snapshot.allStationMetrics.maxByOrNull { it.faults }
    val busiestStation = snapshot.allStationMetrics.maxByOrNull { it.totalThroughput }
    val peakHour = snapshot.overview.peakHour ?: 18

    val rec1FaultStationLabel = topFaultStation?.let {
        "${it.station.code} ${it.station.name} (${it.faults} faults)"
    } ?: "high-fault stations"
    val rec2BusyStationLabel = busiestStation?.let {
        "${it.station.code} ${it.station.name} (${formatCount(it.totalThroughput)} touches)"
    } ?: "peak interchange stations"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("notes_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Operating Recommendations",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Two demo operational notes derived from the active simulated dataset.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SimulatedBadge()
            }
        }

        // Recommendation 1
        item {
            RecommendationCard(
                number = "01",
                title = "Prioritize Preventive Fare-Gate Maintenance",
                tag = "RELIABILITY",
                icon = Icons.Rounded.Build,
                accent = ops.fault,
                container = ops.faultContainer,
                stationCode = topFaultStation?.station?.code,
                rationale = "In the currently selected simulated window, $rec1FaultStationLabel recorded the highest count of gate faults. Repeated card-reader timeouts and flap jams during busy periods slow passenger egress and risk untracked exit taps.",
                actionPlan = "Schedule off-peak inspection (21:00–23:30) of readers, optical sensors, and flap actuators at the top three fault stations, and track repeat gate IDs across consecutive service days before escalating to board replacement."
            )
        }

        // Recommendation 2
        item {
            RecommendationCard(
                number = "02",
                title = "Rebalance Peak-Hour Gate Lanes & Staff",
                tag = "THROUGHPUT",
                icon = Icons.Rounded.Schedule,
                accent = ops.amberAccent,
                container = ops.amberContainer,
                stationCode = busiestStation?.station?.code,
                rationale = "Simulated weekday traffic peaks sharply during 07:00–09:59 and 17:00–19:59, cresting around ${peakHour.toString().padStart(2, '0')}:00. $rec2BusyStationLabel carries the heaviest combined entry and exit volume.",
                actionPlan = "Switch reversible fare gates to inbound-dominant during the morning peak and outbound-dominant during the evening peak, with one roving attendant positioned at the concourse gate line to clear ticket rejects swiftly."
            )
        }

        // Methodology Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Teaching Demo Methodology",
                        style = MaterialTheme.typography.titleMedium
                    )
                    MethodLine("Stations", "36 operating stations in exact line order (PY01–PY41); PY02, PY25, PY26, PY30, and PY35 are intentionally omitted.")
                    MethodLine("Fare Rule", "RM1.20 base + RM0.15 per station travelled by list position, capped at RM6.00 (integer sen). Demo fare, not official.")
                    MethodLine("Revenue", "Attributed 100% to the exit station so station revenue sums equal line revenue.")
                    MethodLine("Determinism", "Fixed PRNG seed ${MockOperationsGenerator.DEFAULT_SEED} stored locally in Room (SQLite).")
                    MethodLine("Audit Check", "Open Records to inspect one day of journeys and verify exact sums against Overview KPIs (${DemoFareCalculator.formatRmLong(state.snapshot.overview.totalRevenueSen)} currently shown).")
                }
            }
        }

        item {
            DemoDisclosureBanner()
        }
    }
}

@Composable
private fun RecommendationCard(
    number: String,
    title: String,
    tag: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    stationCode: String?,
    rationale: String,
    actionPlan: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "REC $number · $tag",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        if (stationCode != null) {
                            StationCodePill(code = stationCode)
                        }
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Observation (Simulated)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = rationale,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Recommended Action",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = actionPlan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodLine(label: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}
