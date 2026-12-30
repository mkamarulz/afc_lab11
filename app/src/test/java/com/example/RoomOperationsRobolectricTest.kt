package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DashboardFilter
import com.example.data.MockOperationsGenerator
import com.example.data.OperationsAggregator
import com.example.data.StationJsonParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomOperationsRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `assets stations json loads 36 stations into Room and persists generated dataset`() = runTest {
        val stations = StationJsonParser.loadFromAssets(context)
        assertEquals(36, stations.size)
        assertEquals("PY01", stations.first().code)
        assertEquals("PY41", stations.last().code)

        val generated = MockOperationsGenerator.generate(stations)
        database.stationDao().insertAll(stations)
        database.journeyDao().insertAll(generated.journeys)
        database.faultDao().insertAll(generated.faults)

        val storedStations = database.stationDao().observeAllStations().first()
        val storedJourneys = database.journeyDao().observeAllJourneys().first()
        val storedFaults = database.faultDao().observeAllFaults().first()

        assertEquals(36, storedStations.size)
        assertEquals(generated.journeys.size, storedJourneys.size)
        assertEquals(generated.faults.size, storedFaults.size)

        val snapshot = OperationsAggregator.aggregate(
            stations = storedStations,
            journeys = storedJourneys,
            faults = storedFaults,
            filter = DashboardFilter(selectedDate = "2026-12-21")
        )
        val rawAudit = OperationsAggregator.buildRawDayAudit(
            journeys = storedJourneys,
            date = "2026-12-21",
            stationCode = null
        )

        assertTrue(snapshot.overview.totalJourneys > 0)
        assertEquals(snapshot.overview.totalJourneys, rawAudit.totalJourneys)
        assertEquals(snapshot.overview.totalRevenueSen, rawAudit.exitRevenueSen)
    }
}
