package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoFareCalculator
import com.example.data.MockOperationsGenerator
import com.example.data.OperationsSnapshot
import com.example.ui.OperationsUiState
import com.example.ui.PrimaryTab
import com.example.ui.components.DemoDisclosureBanner
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StationCodePill
import com.example.ui.theme.LocalOpsColors
import java.util.Locale

@Composable
fun OverviewScreen(
    state: OperationsUiState.Ready,
    onNavigateTab: (PrimaryTab) -> Unit,
    onOpenNotes: () -> Unit,
    onSelectStation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    val snapshot = state.snapshot
    val overview = snapshot.overview
    val selectedDateLabel = state.filter.selectedDate?.let { date ->
        MockOperationsGenerator.SERVICE_DAYS.firstOrNull { it.date == date }?.fullLabel ?: date
    } ?: "Full week · Mon 21 – Sun 27 Dec 2026"
    val selectedStationName = state.filter.selectedStationCode?.let { code ->
        snapshot.stationByCode[code]?.let { "$code ${it.name}" } ?: code
    } ?: "All 36 operating stations"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("overview_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial dark transit hero strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color(0xFF0F2D47)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F2D47), Color(0xFF1A4366))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SimulatedBadge(text = "Simulated · Demo")
                            Text(
                                text = "PY01 – PY41",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF5BD2E)
                            )
                        }
                        Text(
                            text = selectedStationName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedDateLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(Modifier.height(2.dp))
                        // Amber line strip indicator
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.38f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFF5BD2E))
                            )
                        }
                    }
                }
            }
        }

        // Primary 2x2 KPI Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = "Total Journeys",
                    value = formatCount(overview.totalJourneys),
                    subtitle = if (state.filter.selectedStationCode != null) {
                        "${overview.entriesCount} in · ${overview.exitsCount} out"
                    } else {
                        "Avg ${DemoFareCalculator.formatRmLong(overview.averageFareSen)} demo fare"
                    },
                    icon = Icons.Rounded.ConfirmationNumber,
                    accent = ops.journeys,
                    container = ops.journeysContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_journeys")
                )
                KpiCard(
                    title = "Exit Revenue",
                    value = DemoFareCalculator.formatRmLong(overview.totalRevenueSen),
                    subtitle = "Demo fare, not official",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accent = ops.revenue,
                    container = ops.revenueContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_revenue")
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = "Gate Faults",
                    value = formatCount(overview.totalFaults),
                    subtitle = "${overview.highSeverityFaults} high severity",
                    icon = Icons.Rounded.ReportProblem,
                    accent = ops.fault,
                    container = ops.faultContainer,
                    onClick = { onNavigateTab(PrimaryTab.FAULTS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_faults")
                )
                val busiest = overview.busiestStation
                KpiCard(
                    title = "Busiest Station",
                    value = busiest?.station?.code ?: "—",
                    subtitle = busiest?.let {
                        "${it.station.name} (${formatCount(it.totalThroughput)} touches)"
                    } ?: "No journeys",
                    icon = Icons.Rounded.Star,
                    accent = ops.amberAccent,
                    container = ops.amberContainer,
                    onClick = busiest?.let { { onSelectStation(it.station.code) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_busiest")
                )
            }
        }

        // Peak Windows Summary Card
        item {
            PeakSummaryCard(snapshot = snapshot, onOpenCharts = { onNavigateTab(PrimaryTab.CHARTS) })
        }

        // Quick Audit & Recommendations cards
        item {
            Text(
                text = "Operations Tools",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        item {
            QuickLinkCard(
                title = "Raw Records (Hand-Check Audit)",
                subtitle = "Inspect one day of journeys with exact sen sums matching KPIs.",
                icon = Icons.Rounded.ReceiptLong,
                accent = ops.journeys,
                onClick = { onNavigateTab(PrimaryTab.RECORDS) },
                modifier = Modifier.testTag("quick_link_records")
            )
        }
        item {
            QuickLinkCard(
                title = "Operating Notes (2 Recommendations)",
                subtitle = "Actionable demo guidance based on simulated faults and peak load.",
                icon = Icons.Rounded.Lightbulb,
                accent = ops.amberAccent,
                onClick = onOpenNotes,
                modifier = Modifier.testTag("quick_link_notes")
            )
        }

        // Mini line-order distribution strip
        item {
            LineHeatstripCard(
                snapshot = snapshot,
                highlightedCode = state.filter.selectedStationCode,
                onStationClick = onSelectStation,
                onViewCharts = { onNavigateTab(PrimaryTab.CHARTS) }
            )
        }

        item {
            DemoDisclosureBanner()
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PeakSummaryCard(
    snapshot: OperationsSnapshot,
    onOpenCharts: () -> Unit
) {
    val ops = LocalOpsColors.current
    val o = snapshot.overview
    val peakHourText = o.peakHour?.let { "${it.toString().padStart(2, '0')}:00" } ?: "—"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCharts),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = ops.amberAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Peak Window Load (Simulated)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PeakMetricPill(
                    label = "AM Peak 07–09",
                    value = formatCount(o.morningPeakJourneys),
                    modifier = Modifier.weight(1f)
                )
                PeakMetricPill(
                    label = "PM Peak 17–19",
                    value = formatCount(o.eveningPeakJourneys),
                    modifier = Modifier.weight(1f)
                )
                PeakMetricPill(
                    label = "Top Hour",
                    value = peakHourText,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PeakMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LineHeatstripCard(
    snapshot: OperationsSnapshot,
    highlightedCode: String?,
    onStationClick: (String) -> Unit,
    onViewCharts: () -> Unit
) {
    val ops = LocalOpsColors.current
    val maxThroughput = (snapshot.allStationMetrics.maxOfOrNull { it.totalThroughput } ?: 1).coerceAtLeast(1)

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Analytics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Line Profile (PY01 → PY41)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "Open Charts",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onViewCharts)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                snapshot.allStationMetrics.forEach { m ->
                    val fraction = (m.totalThroughput.toFloat() / maxThroughput.toFloat()).coerceIn(0.08f, 1f)
                    val isSelected = highlightedCode == null || highlightedCode == m.station.code
                    val barColor = when {
                        highlightedCode == m.station.code -> ops.amberAccent
                        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((50f * fraction).dp)
                            .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                            .background(barColor)
                            .clickable { onStationClick(m.station.code) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StationCodePill(code = "PY01", highlighted = highlightedCode == "PY01")
                Text(
                    text = "36 operating stations · simulated",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                StationCodePill(code = "PY41", highlighted = highlightedCode == "PY41")
            }
        }
    }
}

@Composable
private fun QuickLinkCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

internal fun formatCount(value: Int): String = String.format(Locale.US, "%,d", value)
