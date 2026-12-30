package com.example.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class OperationsRepository(
    private val database: AppDatabase,
    private val context: Context
) {
    private val stationDao = database.stationDao()
    private val journeyDao = database.journeyDao()
    private val faultDao = database.faultDao()

    val stations: Flow<List<StationEntity>> = stationDao.observeAllStations()
    val journeys: Flow<List<JourneyEntity>> = journeyDao.observeAllJourneys()
    val faults: Flow<List<FaultEntity>> = faultDao.observeAllFaults()

    /**
     * Ensures Room contains the 36 operating stations from assets/stations.json
     * and the deterministic fixed-seed week of simulated journeys and faults.
     */
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingStations = stationDao.countStations()
        val existingJourneys = journeyDao.countJourneys()
        val existingFaults = faultDao.countFaults()

        if (existingStations == 36 && existingJourneys > 0 && existingFaults > 0) {
            return@withContext
        }

        val parsedStations = StationJsonParser.loadFromAssets(context)
        val generated = MockOperationsGenerator.generate(
            stations = parsedStations,
            seed = MockOperationsGenerator.DEFAULT_SEED
        )

        database.withTransaction {
            stationDao.insertAll(parsedStations)
            journeyDao.deleteAll()
            faultDao.deleteAll()
            journeyDao.insertAll(generated.journeys)
            faultDao.insertAll(generated.faults)
        }
    }

    suspend fun regenerateDemoData() = withContext(Dispatchers.IO) {
        val parsedStations = StationJsonParser.loadFromAssets(context)
        val generated = MockOperationsGenerator.generate(
            stations = parsedStations,
            seed = MockOperationsGenerator.DEFAULT_SEED
        )
        database.withTransaction {
            stationDao.insertAll(parsedStations)
            journeyDao.deleteAll()
            faultDao.deleteAll()
            journeyDao.insertAll(generated.journeys)
            faultDao.insertAll(generated.faults)
        }
    }
}
