package com.example.data

import kotlin.random.Random

data class ServiceDay(
    val date: String,       // yyyy-MM-dd
    val shortDay: String,   // Mon .. Sun
    val shortLabel: String, // Mon 21 Dec
    val fullLabel: String,  // Monday, 21 Dec 2026
    val isWeekend: Boolean
)

data class GeneratedDataset(
    val journeys: List<JourneyEntity>,
    val faults: List<FaultEntity>
)

/**
 * Repeatable, fixed-seed mock data generator for the PY Operations teaching demo.
 * All volumes, journeys, revenues, and faults are invented and simulated.
 */
object MockOperationsGenerator {
    const val DEFAULT_SEED: Long = 20260616L
    const val OPERATING_START_HOUR: Int = 6
    const val OPERATING_END_HOUR: Int = 23

    val SERVICE_DAYS: List<ServiceDay> = listOf(
        ServiceDay("2026-12-21", "Mon", "Mon 21", "Monday, 21 Dec 2026", isWeekend = false),
        ServiceDay("2026-12-22", "Tue", "Tue 22", "Tuesday, 22 Dec 2026", isWeekend = false),
        ServiceDay("2026-12-23", "Wed", "Wed 23", "Wednesday, 23 Dec 2026", isWeekend = false),
        ServiceDay("2026-12-24", "Thu", "Thu 24", "Thursday, 24 Dec 2026", isWeekend = false),
        ServiceDay("2026-12-25", "Fri", "Fri 25", "Friday, 25 Dec 2026", isWeekend = false),
        ServiceDay("2026-12-26", "Sat", "Sat 26", "Saturday, 26 Dec 2026", isWeekend = true),
        ServiceDay("2026-12-27", "Sun", "Sun 27", "Sunday, 27 Dec 2026", isWeekend = true)
    )

    private val WEEKDAY_HOUR_WEIGHTS: Map<Int, Int> = mapOf(
        6 to 4,
        7 to 13,  // Morning peak
        8 to 19,  // Morning peak crest
        9 to 12,  // Morning peak shoulder
        10 to 5,
        11 to 4,
        12 to 6,
        13 to 6,
        14 to 5,
        15 to 5,
        16 to 7,
        17 to 15, // Evening peak
        18 to 20, // Evening peak crest
        19 to 13, // Evening peak shoulder
        20 to 6,
        21 to 4,
        22 to 3,
        23 to 2
    )

    private val WEEKEND_HOUR_WEIGHTS: Map<Int, Int> = mapOf(
        6 to 1,
        7 to 2,
        8 to 4,
        9 to 6,
        10 to 8,
        11 to 10,
        12 to 11,
        13 to 11,
        14 to 10,
        15 to 10,
        16 to 10,
        17 to 9,
        18 to 8,
        19 to 7,
        20 to 6,
        21 to 4,
        22 to 3,
        23 to 1
    )

    // Invented relative station popularity weights (teaching demo only, not real ridership).
    private val STATION_WEIGHT_BY_CODE: Map<String, Int> = mapOf(
        "PY01" to 22, "PY03" to 12, "PY04" to 28, "PY05" to 11,
        "PY06" to 12, "PY07" to 14, "PY08" to 16, "PY09" to 15,
        "PY10" to 13, "PY11" to 11, "PY12" to 10, "PY13" to 15,
        "PY14" to 9,  "PY15" to 11, "PY16" to 13, "PY17" to 32,
        "PY18" to 20, "PY19" to 14, "PY20" to 30, "PY21" to 27,
        "PY22" to 18, "PY23" to 38, "PY24" to 25, "PY27" to 12,
        "PY28" to 10, "PY29" to 26, "PY31" to 11, "PY32" to 10,
        "PY33" to 12, "PY34" to 19, "PY36" to 14, "PY37" to 11,
        "PY38" to 10, "PY39" to 17, "PY40" to 18, "PY41" to 34
    )

    private val FAULT_TYPES = listOf(
        "Card Reader Timeout",
        "Flap Jam",
        "Sensor Obstruction",
        "Network Sync Loss",
        "Ticket Reject",
        "Gate Power Fault"
    )

    private val FAULT_SEVERITIES = listOf(
        "High" to 2,
        "Medium" to 5,
        "Low" to 3
    )

    private val DAILY_JOURNEY_TARGETS = mapOf(
        "2026-12-21" to 420, // Mon
        "2026-12-22" to 440, // Tue
        "2026-12-23" to 450, // Wed
        "2026-12-24" to 430, // Thu
        "2026-12-25" to 390, // Fri
        "2026-12-26" to 240, // Sat
        "2026-12-27" to 220  // Sun
    )

    private val DAILY_FAULT_TARGETS = mapOf(
        "2026-12-21" to 13,
        "2026-12-22" to 15,
        "2026-12-23" to 12,
        "2026-12-24" to 14,
        "2026-12-25" to 11,
        "2026-12-26" to 8,
        "2026-12-27" to 7
    )

    fun generate(
        stations: List<StationEntity>,
        seed: Long = DEFAULT_SEED
    ): GeneratedDataset {
        require(stations.size >= 2) { "At least two stations are required to generate journeys" }
        val orderedStations = stations.sortedBy { it.listOrder }
        val random = Random(seed)

        val stationCumulative = buildCumulative(orderedStations.map {
            STATION_WEIGHT_BY_CODE[it.code] ?: 12
        })
        val weekdayHourEntries = WEEKDAY_HOUR_WEIGHTS.entries.toList()
        val weekdayHourCumulative = buildCumulative(weekdayHourEntries.map { it.value })
        val weekendHourEntries = WEEKEND_HOUR_WEIGHTS.entries.toList()
        val weekendHourCumulative = buildCumulative(weekendHourEntries.map { it.value })
        val severityCumulative = buildCumulative(FAULT_SEVERITIES.map { it.second })

        val journeys = ArrayList<JourneyEntity>(2700)
        val faults = ArrayList<FaultEntity>(90)
        var journeyId = 1
        var faultId = 1

        for (day in SERVICE_DAYS) {
            val targetJourneys = DAILY_JOURNEY_TARGETS[day.date] ?: 350
            val hourEntries = if (day.isWeekend) weekendHourEntries else weekdayHourEntries
            val hourCumulative = if (day.isWeekend) weekendHourCumulative else weekdayHourCumulative

            repeat(targetJourneys) {
                val entryHour = pickWeightedIndex(random, hourCumulative).let { hourEntries[it].key }
                val originIdx = pickWeightedIndex(random, stationCumulative)
                var destIdx = pickWeightedIndex(random, stationCumulative)
                if (destIdx == originIdx) {
                    destIdx = (originIdx + 1 + random.nextInt(orderedStations.size - 1)) % orderedStations.size
                }

                val origin = orderedStations[originIdx]
                val destination = orderedStations[destIdx]
                val stopsTravelled = DemoFareCalculator.calculateStopsTravelled(originIdx, destIdx)
                val fareSen = DemoFareCalculator.calculateFareSen(originIdx, destIdx)

                val entryMinute = random.nextInt(60)
                val rawDurationMin = 3 + stopsTravelled * 2 + random.nextInt(5)
                val entryTotalMin = entryHour * 60 + entryMinute
                val clampedExitTotalMin = minOf(23 * 60 + 59, entryTotalMin + rawDurationMin)
                val finalEntryTotalMin = if (clampedExitTotalMin <= entryTotalMin) {
                    maxOf(OPERATING_START_HOUR * 60, clampedExitTotalMin - 4)
                } else {
                    entryTotalMin
                }

                val finalEntryHour = finalEntryTotalMin / 60
                val finalEntryMin = finalEntryTotalMin % 60
                val finalExitHour = clampedExitTotalMin / 60
                val finalExitMin = clampedExitTotalMin % 60

                journeys += JourneyEntity(
                    id = journeyId++,
                    serviceDate = day.date,
                    originCode = origin.code,
                    destinationCode = destination.code,
                    entryTime = formatTimestamp(day.date, finalEntryHour, finalEntryMin),
                    exitTime = formatTimestamp(day.date, finalExitHour, finalExitMin),
                    entryHour = finalEntryHour,
                    exitHour = finalExitHour,
                    stopsTravelled = stopsTravelled,
                    fareSen = fareSen
                )
            }

            // Guarantee every station has at least one origin & destination coverage across the week
            if (day.date == SERVICE_DAYS.first().date) {
                for (i in orderedStations.indices) {
                    val hasOrigin = journeys.any { it.originCode == orderedStations[i].code }
                    if (!hasOrigin) {
                        val destIdx = (i + 3) % orderedStations.size
                        journeys += createDeterministicJourney(
                            id = journeyId++,
                            day = day,
                            origin = orderedStations[i],
                            dest = orderedStations[destIdx],
                            entryHour = 8,
                            entryMin = (i * 7) % 60
                        )
                    }
                    val hasDest = journeys.any { it.destinationCode == orderedStations[i].code }
                    if (!hasDest) {
                        val origIdx = (i + 5) % orderedStations.size
                        journeys += createDeterministicJourney(
                            id = journeyId++,
                            day = day,
                            origin = orderedStations[origIdx],
                            dest = orderedStations[i],
                            entryHour = 18,
                            entryMin = (i * 5) % 60
                        )
                    }
                }
            }

            val targetFaults = DAILY_FAULT_TARGETS[day.date] ?: 10
            repeat(targetFaults) {
                val stationIdx = pickWeightedIndex(random, stationCumulative)
                val station = orderedStations[stationIdx]
                val hour = pickWeightedIndex(random, hourCumulative).let { hourEntries[it].key }
                val minute = random.nextInt(60)
                val gateNumber = 1 + random.nextInt(8)
                val faultType = FAULT_TYPES[random.nextInt(FAULT_TYPES.size)]
                val severity = FAULT_SEVERITIES[pickWeightedIndex(random, severityCumulative)].first

                faults += FaultEntity(
                    id = faultId++,
                    serviceDate = day.date,
                    stationCode = station.code,
                    gateId = "AG-${gateNumber.toString().padStart(2, '0')}",
                    faultType = faultType,
                    severity = severity,
                    occurredAt = formatTimestamp(day.date, hour, minute),
                    hourOfDay = hour
                )
            }
        }

        // Keep chronological deterministic order for clean auditing
        val sortedJourneys = journeys.sortedWith(
            compareBy<JourneyEntity> { it.serviceDate }
                .thenBy { it.entryTime }
                .thenBy { it.id }
        )
        val sortedFaults = faults.sortedWith(
            compareByDescending<FaultEntity> { it.occurredAt }
                .thenByDescending { it.id }
        )

        return GeneratedDataset(
            journeys = sortedJourneys,
            faults = sortedFaults
        )
    }

    private fun createDeterministicJourney(
        id: Int,
        day: ServiceDay,
        origin: StationEntity,
        dest: StationEntity,
        entryHour: Int,
        entryMin: Int
    ): JourneyEntity {
        val stops = DemoFareCalculator.calculateStopsTravelled(origin.listOrder, dest.listOrder)
        val fare = DemoFareCalculator.calculateFareSen(origin.listOrder, dest.listOrder)
        val exitTotalMin = minOf(23 * 60 + 59, entryHour * 60 + entryMin + 4 + stops * 2)
        val exitHour = exitTotalMin / 60
        val exitMin = exitTotalMin % 60
        return JourneyEntity(
            id = id,
            serviceDate = day.date,
            originCode = origin.code,
            destinationCode = dest.code,
            entryTime = formatTimestamp(day.date, entryHour, entryMin),
            exitTime = formatTimestamp(day.date, exitHour, exitMin),
            entryHour = entryHour,
            exitHour = exitHour,
            stopsTravelled = stops,
            fareSen = fare
        )
    }

    private fun buildCumulative(weights: List<Int>): IntArray {
        val cumulative = IntArray(weights.size)
        var running = 0
        for (i in weights.indices) {
            running += weights[i]
            cumulative[i] = running
        }
        return cumulative
    }

    private fun pickWeightedIndex(random: Random, cumulative: IntArray): Int {
        val total = cumulative.last()
        val roll = random.nextInt(total)
        for (i in cumulative.indices) {
            if (roll < cumulative[i]) return i
        }
        return cumulative.lastIndex
    }

    private fun formatTimestamp(date: String, hour: Int, minute: Int): String {
        return "$date ${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }
}
