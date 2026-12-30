package com.example

import com.example.data.DashboardFilter
import com.example.data.FaultEntity
import com.example.data.JourneyEntity
import com.example.data.MockOperationsGenerator
import com.example.data.OperationsAggregator
import com.example.data.StationEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class OperationsAggregationTest {

    private val testStations = listOf(
        StationEntity("PY01", "Kwasa Damansara", 0),
        StationEntity("PY03", "Kampung Selamat", 1),
        StationEntity("PY04", "Sungai Buloh", 2)
    )

    private val testJourneys = listOf(
        // Day 1: PY01 -> PY03 (1 stop, 135 sen; exit rev to PY03)
        JourneyEntity(1, "2026-12-21", "PY01", "PY03", "2026-12-21 08:00", "2026-12-21 08:06", 8, 8, 1, 135),
        // Day 1: PY03 -> PY04 (1 stop, 135 sen; exit rev to PY04)
        JourneyEntity(2, "2026-12-21", "PY03", "PY04", "2026-12-21 08:15", "2026-12-21 08:21", 8, 8, 1, 135),
        // Day 1: PY04 -> PY01 (2 stops, 150 sen; exit rev to PY01)
        JourneyEntity(3, "2026-12-21", "PY04", "PY01", "2026-12-21 18:10", "2026-12-21 18:18", 18, 18, 2, 150),
        // Day 2: PY01 -> PY04 (2 stops, 150 sen; exit rev to PY04)
        JourneyEntity(4, "2026-12-22", "PY01", "PY04", "2026-12-22 17:30", "2026-12-22 17:39", 17, 17, 2, 150)
    )

    private val testFaults = listOf(
        FaultEntity(1, "2026-12-21", "PY03", "AG-01", "Flap Jam", "High", "2026-12-21 08:05", 8),
        FaultEntity(2, "2026-12-21", "PY04", "AG-02", "Ticket Reject", "Low", "2026-12-21 12:00", 12),
        FaultEntity(3, "2026-12-22", "PY03", "AG-03", "Card Reader Timeout", "Medium", "2026-12-22 17:45", 17)
    )

    @Test
    fun `unfiltered totals match sum of stations and daily trends`() {
        val snap = OperationsAggregator.aggregate(
            stations = testStations,
            journeys = testJourneys,
            faults = testFaults,
            filter = DashboardFilter()
        )

        assertEquals(4, snap.overview.totalJourneys)
        assertEquals(570L, snap.overview.totalRevenueSen) // 135 + 135 + 150 + 150
        assertEquals(3, snap.overview.totalFaults)
        assertEquals(1, snap.overview.highSeverityFaults)

        // Exit-attributed revenue across stations sums to exact total revenue
        val sumStationRev = snap.allStationMetrics.sumOf { it.revenueSen }
        assertEquals(570L, sumStationRev)
        assertEquals(150L, snap.allStationMetrics.first { it.station.code == "PY01" }.revenueSen)
        assertEquals(135L, snap.allStationMetrics.first { it.station.code == "PY03" }.revenueSen)
        assertEquals(285L, snap.allStationMetrics.first { it.station.code == "PY04" }.revenueSen)

        // Daily trend sums match grand totals
        assertEquals(4, snap.dailyTrend.sumOf { it.journeys })
        assertEquals(570L, snap.dailyTrend.sumOf { it.revenueSen })
        assertEquals(3, snap.dailyTrend.sumOf { it.faults })
    }

    @Test
    fun `date filter updates KPIs and matches single day raw audit summary`() {
        val date = "2026-12-21"
        val snap = OperationsAggregator.aggregate(
            stations = testStations,
            journeys = testJourneys,
            faults = testFaults,
            filter = DashboardFilter(selectedDate = date)
        )
        val rawAudit = OperationsAggregator.buildRawDayAudit(
            journeys = testJourneys,
            date = date,
            stationCode = null
        )

        assertEquals(3, snap.overview.totalJourneys)
        assertEquals(420L, snap.overview.totalRevenueSen) // 135 + 135 + 150
        assertEquals(2, snap.overview.totalFaults)

        // Hand-check reconciliation: raw records sum == Overview KPIs
        assertEquals(snap.overview.totalJourneys, rawAudit.totalJourneys)
        assertEquals(snap.overview.totalRevenueSen, rawAudit.exitRevenueSen)
        assertEquals(snap.overview.totalRevenueSen, rawAudit.totalFareSen)
    }

    @Test
    fun `station filter counts revenue strictly at exit station`() {
        val snap = OperationsAggregator.aggregate(
            stations = testStations,
            journeys = testJourneys,
            faults = testFaults,
            filter = DashboardFilter(selectedStationCode = "PY03")
        )
        // PY03 appears in journey #1 (exit, 135 sen) and journey #2 (entry, 135 sen to PY04)
        assertEquals(2, snap.overview.totalJourneys)
        assertEquals(1, snap.overview.entriesCount)
        assertEquals(1, snap.overview.exitsCount)
        assertEquals(135L, snap.overview.totalRevenueSen) // Exit-only revenue!
        assertEquals(2, snap.overview.totalFaults)
        assertEquals(1, snap.filteredStationMetrics.size)

        val day1Audit = OperationsAggregator.buildRawDayAudit(testJourneys, "2026-12-21", "PY03")
        assertEquals(2, day1Audit.totalJourneys)
        assertEquals(270L, day1Audit.totalFareSen)   // Sum of shown rows
        assertEquals(135L, day1Audit.exitRevenueSen) // Exit-only revenue for PY03
    }

    @Test
    fun `full generated week station totals and hourly sums reconcile`() {
        val dataset = MockOperationsGenerator.generate(
            (0 until 36).map { i -> StationEntity("PY${(i + 1).toString().padStart(2, '0')}", "S$i", i) }
        )
        val stations = (0 until 36).map { i -> StationEntity("PY${(i + 1).toString().padStart(2, '0')}", "S$i", i) }
        val snap = OperationsAggregator.aggregate(stations, dataset.journeys, dataset.faults, DashboardFilter())

        assertEquals(snap.overview.totalJourneys, snap.allStationMetrics.sumOf { it.entries })
        assertEquals(snap.overview.totalJourneys, snap.allStationMetrics.sumOf { it.exits })
        assertEquals(snap.overview.totalRevenueSen, snap.allStationMetrics.sumOf { it.revenueSen })
        assertEquals(snap.overview.totalFaults, snap.allStationMetrics.sumOf { it.faults })
        assertEquals(snap.overview.totalJourneys, snap.hourlyTrend.sumOf { it.journeys })
    }
}
