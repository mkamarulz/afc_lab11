package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyTrendPoint
import com.example.data.DemoFareCalculator
import com.example.data.HourlyTrendPoint
import com.example.data.StationMetrics
import com.example.ui.ChartMetric
import com.example.ui.OperationsUiState
import com.example.ui.components.SimulatedBadge
import com.example.ui.components.StationCodePill
import com.example.ui.theme.LocalOpsColors

@Composable
fun ChartsScreen(
    state: OperationsUiState.Ready,
    onSelectMetric: (ChartMetric) -> Unit,
    onSelectStationBar: (String?) -> Unit,
    onSelectDayBar: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val ops = LocalOpsColors.current
    val snapshot = state.snapshot

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("charts_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Operations Charts",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tap any station or day bar to inspect exact simulated values.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SimulatedBadge()
            }
        }

        // 1. Scrollable Bar Chart by Station in Line Order (PY01..PY41)
        item {
            StationLineBarChartCard(
                metrics = snapshot.allStationMetrics,
                selectedMetric = state.selectedChartMetric,
                highlightedCode = state.selectedChartStationCode,
                onSelectMetric = onSelectMetric,
                onSelectStation = onSelectStationBar
            )
        }

        // 2. Daily Trend Bar Chart (Mon–Sun)
        item {
            DailyTrendChartCard(
                points = snapshot.dailyTrend,
                selectedDate = state.filter.selectedDate,
                stationLabel = state.filter.selectedStationCode ?: "All 36 stations",
                barColor = ops.journeys,
                highlightColor = ops.amberAccent,
                onSelectDate = onSelectDayBar
            )
        }

        // 3. Hourly Trend Bar Chart (06:00–23:00)
        item {
            HourlyTrendChartCard(
                points = snapshot.hourlyTrend,
                stationLabel = state.filter.selectedStationCode ?: "All 36 stations",
                peakColor = ops.amberAccent,
                regularColor = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Text(
                text = "All chart values are simulated. Demo fare, not official (RM1.20 + RM0.15/station, cap RM6.00, revenue at exit station).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun StationLineBarChartCard(
    metrics: List<StationMetrics>,
    selectedMetric: ChartMetric,
    highlightedCode: String?,
    onSelectMetric: (ChartMetric) -> Unit,
    onSelectStation: (String?) -> Unit
) {
    val ops = LocalOpsColors.current
    val metricColor = when (selectedMetric) {
        ChartMetric.THROUGHPUT -> MaterialTheme.colorScheme.primary
        ChartMetric.ENTRIES -> ops.journeys
        ChartMetric.EXITS -> Color(0xFF285C8A)
        ChartMetric.REVENUE -> ops.revenue
        ChartMetric.FAULTS -> ops.fault
    }

    val valueOf: (StationMetrics) -> Long = { m ->
        when (selectedMetric) {
            ChartMetric.THROUGHPUT -> m.totalThroughput.toLong()
            ChartMetric.ENTRIES -> m.entries.toLong()
            ChartMetric.EXITS -> m.exits.toLong()
            ChartMetric.REVENUE -> m.revenueSen
            ChartMetric.FAULTS -> m.faults.toLong()
        }
    }

    val formatValue: (Long) -> String = { v ->
        if (selectedMetric == ChartMetric.REVENUE) DemoFareCalculator.formatRmLong(v)
        else formatCount(v.toInt())
    }

    val maxVal = (metrics.maxOfOrNull { valueOf(it) } ?: 1L).coerceAtLeast(1L)
    val highlighted = highlightedCode?.let { code -> metrics.firstOrNull { it.station.code == code } }
        ?: metrics.maxByOrNull { valueOf(it) }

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
            Text(
                text = "By Station in Line Order (PY01 → PY41)",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Scroll horizontally to view all 36 operating stations",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChartMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { onSelectMetric(metric) },
                        label = { Text(metric.label) },
                        modifier = Modifier.testTag("chart_metric_${metric.name.lowercase()}")
                    )
                }
            }

            // Selected station readout
            highlighted?.let { h ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StationCodePill(
                            code = h.station.code,
                            highlighted = highlightedCode == h.station.code
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = h.station.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${h.entries} in · ${h.exits} out · ${h.faults} faults",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatValue(valueOf(h)),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = metricColor
                        )
                    }
                }
            }

            // Scrollable vertical bar chart
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(top = 6.dp, bottom = 2.dp)
                    .testTag("station_bar_chart"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                metrics.forEach { m ->
                    val raw = valueOf(m)
                    val fraction = if (raw == 0L) 0.02f else (raw.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)
                    val isHighlighted = highlightedCode == m.station.code

                    Column(
                        modifier = Modifier
                            .width(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onSelectStation(if (isHighlighted) null else m.station.code)
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .height(132.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height((128f * fraction).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                    .background(
                                        when {
                                            isHighlighted -> ops.amberAccent
                                            highlightedCode != null -> metricColor.copy(alpha = 0.35f)
                                            else -> metricColor
                                        }
                                    )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = m.station.code.removePrefix("PY"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                            color = if (isHighlighted) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTrendChartCard(
    points: List<DailyTrendPoint>,
    selectedDate: String?,
    stationLabel: String,
    barColor: Color,
    highlightColor: Color,
    onSelectDate: (String?) -> Unit
) {
    val maxJourneys = (points.maxOfOrNull { it.journeys } ?: 1).coerceAtLeast(1)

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Trend (Mon – Sun)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$stationLabel · tap a day to filter dashboard",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_trend_chart"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { p ->
                    val isSelected = selectedDate == p.day.date
                    val fraction = if (p.journeys == 0) 0.03f else (p.journeys.toFloat() / maxJourneys.toFloat()).coerceIn(0.08f, 1f)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSelectDate(if (isSelected) null else p.day.date)
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = p.journeys.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .height(104.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height((100f * fraction).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                    .background(
                                        when {
                                            isSelected -> highlightColor
                                            selectedDate != null -> barColor.copy(alpha = 0.35f)
                                            p.day.isWeekend -> barColor.copy(alpha = 0.58f)
                                            else -> barColor
                                        }
                                    )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = p.day.shortDay,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyTrendChartCard(
    points: List<HourlyTrendPoint>,
    stationLabel: String,
    peakColor: Color,
    regularColor: Color
) {
    val maxCount = (points.maxOfOrNull { it.journeys } ?: 1).coerceAtLeast(1)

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
            Text(
                text = "Hourly Trend (06:00 – 23:00)",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "$stationLabel · amber bars mark weekday peak windows (07–09 & 17–19)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp)
                    .testTag("hourly_trend_chart"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { p ->
                    val isPeak = p.hour in 7..9 || p.hour in 17..19
                    val fraction = if (p.journeys == 0) 0.03f else (p.journeys.toFloat() / maxCount.toFloat()).coerceIn(0.06f, 1f)
                    Column(
                        modifier = Modifier.width(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = p.journeys.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .height(106.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height((102f * fraction).dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(if (isPeak) peakColor else regularColor)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = p.hour.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
