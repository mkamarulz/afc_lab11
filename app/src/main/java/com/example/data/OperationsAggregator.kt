package com.example.data

data class DashboardFilter(
    val selectedDate: String? = null,        // null = All 7 days
    val selectedStationCode: String? = null  // null = All 36 stations
)

data class StationMetrics(
    val station: StationEntity,
    val entries: Int,
    val exits: Int,
    val revenueSen: Long,      // Revenue strictly counted at exit station
    val faults: Int
) {
    val totalThroughput: Int get() = entries + exits
}

data class DailyTrendPoint(
    val day: ServiceDay,
    val journeys: Int,
    val revenueSen: Long,
    val faults: Int
)

data class HourlyTrendPoint(
    val hour: Int,
    val entries: Int,
    val exits: Int,
    val journeys: Int
)

data class RawDayAuditSummary(
    val date: String,
    val totalJourneys: Int,
    val entriesCount: Int,
    val exitsCount: Int,
    val totalFareSen: Long,      // Sum of fareSen across shown rows
    val exitRevenueSen: Long,    // Sum of fareSen where destination matches filter (or all rows if no station filter)
    val rows: List<JourneyEntity>
)

data class OverviewSummary(
    val totalJourneys: Int,
    val entriesCount: Int,
    val exitsCount: Int,
    val totalRevenueSen: Long,
    val totalFaults: Int,
    val busiestStation: StationMetrics?,
    val averageFareSen: Long,
    val peakHour: Int?,
    val highSeverityFaults: Int,
    val morningPeakJourneys: Int,
    val eveningPeakJourneys: Int
)

data class OperationsSnapshot(
    val stations: List<StationEntity>,
    val stationByCode: Map<String, StationEntity>,
    val overview: OverviewSummary,
    val allStationMetrics: List<StationMetrics>,     // All 36 stations in line order for date filter (charts comparison)
    val filteredStationMetrics: List<StationMetrics>, // Respects both date and station filter
    val dailyTrend: List<DailyTrendPoint>,           // All 7 days, respects station filter
    val hourlyTrend: List<HourlyTrendPoint>,         // Hours 6..23, respects both date and station filter
    val filteredFaults: List<FaultEntity>,           // Respects both date and station filter
    val filteredJourneys: List<JourneyEntity>        // Respects both date and station filter
)

object OperationsAggregator {
    fun aggregate(
        stations: List<StationEntity>,
        journeys: List<JourneyEntity>,
        faults: List<FaultEntity>,
        filter: DashboardFilter
    ): OperationsSnapshot {
        val orderedStations = stations.sortedBy { it.listOrder }
        val stationByCode = orderedStations.associateBy { it.code }

        // Journeys matching selected date (all stations)
        val dateJourneys = if (filter.selectedDate == null) {
            journeys
        } else {
            journeys.filter { it.serviceDate == filter.selectedDate }
        }

        // Faults matching selected date (all stations)
        val dateFaults = if (filter.selectedDate == null) {
            faults
        } else {
            faults.filter { it.serviceDate == filter.selectedDate }
        }

        // Per-station metrics for the selected date (used by line-order chart & Stations screen)
        val entriesByCode = HashMap<String, Int>(orderedStations.size)
        val exitsByCode = HashMap<String, Int>(orderedStations.size)
        val revenueByCode = HashMap<String, Long>(orderedStations.size)
        val faultsByCode = HashMap<String, Int>(orderedStations.size)

        for (j in dateJourneys) {
            entriesByCode[j.originCode] = (entriesByCode[j.originCode] ?: 0) + 1
            exitsByCode[j.destinationCode] = (exitsByCode[j.destinationCode] ?: 0) + 1
            // Revenue is strictly attributed to the exit station.
            revenueByCode[j.destinationCode] = (revenueByCode[j.destinationCode] ?: 0L) + j.fareSen.toLong()
        }
        for (f in dateFaults) {
            faultsByCode[f.stationCode] = (faultsByCode[f.stationCode] ?: 0) + 1
        }

        val allStationMetrics = orderedStations.map { station ->
            StationMetrics(
                station = station,
                entries = entriesByCode[station.code] ?: 0,
                exits = exitsByCode[station.code] ?: 0,
                revenueSen = revenueByCode[station.code] ?: 0L,
                faults = faultsByCode[station.code] ?: 0
            )
        }

        val stationCode = filter.selectedStationCode
        val filteredJourneys = if (stationCode == null) {
            dateJourneys
        } else {
            dateJourneys.filter { it.originCode == stationCode || it.destinationCode == stationCode }
        }

        val filteredFaults = if (stationCode == null) {
            dateFaults
        } else {
            dateFaults.filter { it.stationCode == stationCode }
        }

        val filteredStationMetrics = if (stationCode == null) {
            allStationMetrics
        } else {
            allStationMetrics.filter { it.station.code == stationCode }
        }

        val totalEntries: Int
        val totalExits: Int
        val totalRevenueSen: Long
        if (stationCode == null) {
            totalEntries = filteredJourneys.size
            totalExits = filteredJourneys.size
            totalRevenueSen = filteredJourneys.sumOf { it.fareSen.toLong() }
        } else {
            totalEntries = filteredJourneys.count { it.originCode == stationCode }
            totalExits = filteredJourneys.count { it.destinationCode == stationCode }
            totalRevenueSen = filteredJourneys
                .filter { it.destinationCode == stationCode }
                .sumOf { it.fareSen.toLong() }
        }

        val busiestStation = filteredStationMetrics.maxWithOrNull(
            compareBy<StationMetrics> { it.totalThroughput }
                .thenBy { it.exits }
                .thenByDescending { -it.station.listOrder }
        )

        // Daily trend (all 7 days, respecting station filter)
        val stationWeekJourneys = if (stationCode == null) {
            journeys
        } else {
            journeys.filter { it.originCode == stationCode || it.destinationCode == stationCode }
        }
        val stationWeekFaults = if (stationCode == null) {
            faults
        } else {
            faults.filter { it.stationCode == stationCode }
        }

        val dailyTrend = MockOperationsGenerator.SERVICE_DAYS.map { day ->
            val dayJ = stationWeekJourneys.filter { it.serviceDate == day.date }
            val dayF = stationWeekFaults.count { it.serviceDate == day.date }
            val dayRev = if (stationCode == null) {
                dayJ.sumOf { it.fareSen.toLong() }
            } else {
                dayJ.filter { it.destinationCode == stationCode }.sumOf { it.fareSen.toLong() }
            }
            DailyTrendPoint(
                day = day,
                journeys = dayJ.size,
                revenueSen = dayRev,
                faults = dayF
            )
        }

        // Hourly trend (06..23, respecting date + station filter)
        val hourlyEntries = IntArray(24)
        val hourlyExits = IntArray(24)
        val hourlyJourneys = IntArray(24)
        for (j in filteredJourneys) {
            if (stationCode == null) {
                if (j.entryHour in 0..23) {
                    hourlyEntries[j.entryHour]++
                    hourlyJourneys[j.entryHour]++
                }
                if (j.exitHour in 0..23) {
                    hourlyExits[j.exitHour]++
                }
            } else {
                if (j.originCode == stationCode && j.entryHour in 0..23) {
                    hourlyEntries[j.entryHour]++
                    hourlyJourneys[j.entryHour]++
                } else if (j.destinationCode == stationCode && j.exitHour in 0..23) {
                    hourlyExits[j.exitHour]++
                    hourlyJourneys[j.exitHour]++
                }
            }
        }

        val hourlyTrend = (MockOperationsGenerator.OPERATING_START_HOUR..MockOperationsGenerator.OPERATING_END_HOUR).map { hour ->
            HourlyTrendPoint(
                hour = hour,
                entries = hourlyEntries[hour],
                exits = hourlyExits[hour],
                journeys = hourlyJourneys[hour]
            )
        }

        val peakHour = hourlyTrend.maxByOrNull { it.journeys }?.takeIf { it.journeys > 0 }?.hour
        val morningPeakJourneys = hourlyTrend.filter { it.hour in 7..9 }.sumOf { it.journeys }
        val eveningPeakJourneys = hourlyTrend.filter { it.hour in 17..19 }.sumOf { it.journeys }
        val avgDenominator = if (stationCode == null) filteredJourneys.size else totalExits
        val averageFareSen = if (avgDenominator > 0) totalRevenueSen / avgDenominator else 0L

        val overview = OverviewSummary(
            totalJourneys = filteredJourneys.size,
            entriesCount = totalEntries,
            exitsCount = totalExits,
            totalRevenueSen = totalRevenueSen,
            totalFaults = filteredFaults.size,
            busiestStation = busiestStation,
            averageFareSen = averageFareSen,
            peakHour = peakHour,
            highSeverityFaults = filteredFaults.count { it.severity == "High" },
            morningPeakJourneys = morningPeakJourneys,
            eveningPeakJourneys = eveningPeakJourneys
        )

        return OperationsSnapshot(
            stations = orderedStations,
            stationByCode = stationByCode,
            overview = overview,
            allStationMetrics = allStationMetrics,
            filteredStationMetrics = filteredStationMetrics,
            dailyTrend = dailyTrend,
            hourlyTrend = hourlyTrend,
            filteredFaults = filteredFaults,
            filteredJourneys = filteredJourneys
        )
    }

    fun buildRawDayAudit(
        journeys: List<JourneyEntity>,
        date: String,
        stationCode: String?
    ): RawDayAuditSummary {
        val rows = journeys
            .filter { j ->
                j.serviceDate == date &&
                    (stationCode == null || j.originCode == stationCode || j.destinationCode == stationCode)
            }
            .sortedWith(compareBy<JourneyEntity> { it.entryTime }.thenBy { it.id })

        val entriesCount = if (stationCode == null) rows.size else rows.count { it.originCode == stationCode }
        val exitsCount = if (stationCode == null) rows.size else rows.count { it.destinationCode == stationCode }
        val totalFareSen = rows.sumOf { it.fareSen.toLong() }
        val exitRevenueSen = if (stationCode == null) {
            totalFareSen
        } else {
            rows.filter { it.destinationCode == stationCode }.sumOf { it.fareSen.toLong() }
        }

        return RawDayAuditSummary(
            date = date,
            totalJourneys = rows.size,
            entriesCount = entriesCount,
            exitsCount = exitsCount,
            totalFareSen = totalFareSen,
            exitRevenueSen = exitRevenueSen,
            rows = rows
        )
    }
}
