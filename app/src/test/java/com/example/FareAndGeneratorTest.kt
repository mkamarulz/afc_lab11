package com.example

import com.example.data.DemoFareCalculator
import com.example.data.MockOperationsGenerator
import com.example.data.StationJsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FareAndGeneratorTest {

    private fun loadStations() = StationJsonParser.parseJson(
        (listOf(File("src/main/assets/stations.json"), File("app/src/main/assets/stations.json"))
            .first { it.exists() })
            .readText(Charsets.UTF_8)
    )

    @Test
    fun `demo fare uses integer sen and list position including code gaps`() {
        // Adjacent list positions across code gaps count as 1 station travelled!
        // PY01 (idx 0) -> PY03 (idx 1) = 1 stop = 120 + 15 = 135 sen (RM1.35)
        assertEquals(1, DemoFareCalculator.calculateStopsTravelled(0, 1))
        assertEquals(135, DemoFareCalculator.calculateFareSen(0, 1))
        assertEquals("RM1.35", DemoFareCalculator.formatRm(135))

        // PY24 (idx 22) -> PY27 (idx 23) = 1 stop despite PY25 & PY26 gap
        assertEquals(1, DemoFareCalculator.calculateStopsTravelled(22, 23))
        assertEquals(135, DemoFareCalculator.calculateFareSen(23, 22)) // symmetric

        // 0 stops -> base RM1.20
        assertEquals(120, DemoFareCalculator.calculateFareSen(5, 5))

        // 10 stops -> 120 + 150 = 270 sen (RM2.70)
        assertEquals(270, DemoFareCalculator.calculateFareSenByStops(10))

        // Cap check: 32 stops -> 120 + 480 = 600 sen (RM6.00)
        assertEquals(600, DemoFareCalculator.calculateFareSenByStops(32))
        // 35 stops (PY01 idx 0 -> PY41 idx 35) -> capped at 600 sen (RM6.00)
        assertEquals(600, DemoFareCalculator.calculateFareSen(0, 35))
        assertEquals("RM6.00", DemoFareCalculator.formatRm(600))
    }

    @Test
    fun `generator is strictly deterministic with fixed seed`() {
        val stations = loadStations()
        val firstRun = MockOperationsGenerator.generate(stations, seed = 20260616L)
        val secondRun = MockOperationsGenerator.generate(stations, seed = 20260616L)

        assertEquals(firstRun.journeys, secondRun.journeys)
        assertEquals(firstRun.faults, secondRun.faults)
    }

    @Test
    fun `generated dataset covers all 36 stations and exhibits weekday morning and evening peaks`() {
        val stations = loadStations()
        val stationIndex = stations.associate { it.code to it.listOrder }
        val dataset = MockOperationsGenerator.generate(stations)

        val originCodes = dataset.journeys.map { it.originCode }.toSet()
        val destCodes = dataset.journeys.map { it.destinationCode }.toSet()
        assertEquals("All 36 stations must appear as origins", 36, originCodes.size)
        assertEquals("All 36 stations must appear as destinations", 36, destCodes.size)

        // Verify every single journey respects exact fare formula & exit >= entry on same day
        dataset.journeys.forEach { j ->
            val oIdx = stationIndex.getValue(j.originCode)
            val dIdx = stationIndex.getValue(j.destinationCode)
            assertTrue("Origin and destination must differ", oIdx != dIdx)
            val expectedStops = DemoFareCalculator.calculateStopsTravelled(oIdx, dIdx)
            val expectedFare = DemoFareCalculator.calculateFareSen(oIdx, dIdx)
            assertEquals("Stops mismatch for journey ${j.id}", expectedStops, j.stopsTravelled)
            assertEquals("Fare mismatch for journey ${j.id}", expectedFare, j.fareSen)
            assertTrue("Exit must be same day and >= entry", j.exitTime >= j.entryTime)
        }

        // Weekday AM peak (07..09) and PM peak (17..19) must exceed midday window (11..13)
        val weekendDates = MockOperationsGenerator.SERVICE_DAYS.filter { it.isWeekend }.map { it.date }.toSet()
        val weekdayJourneys = dataset.journeys.filter { it.serviceDate !in weekendDates }
        val amPeak = weekdayJourneys.count { it.entryHour in 7..9 }
        val midday = weekdayJourneys.count { it.entryHour in 11..13 }
        val pmPeak = weekdayJourneys.count { it.entryHour in 17..19 }

        assertTrue("Expected weekday AM peak ($amPeak) > midday ($midday)", amPeak > midday)
        assertTrue("Expected weekday PM peak ($pmPeak) > midday ($midday)", pmPeak > midday)
    }
}
