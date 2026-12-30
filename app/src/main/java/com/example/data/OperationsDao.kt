package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {
    @Query("SELECT * FROM stations ORDER BY listOrder ASC")
    fun observeAllStations(): Flow<List<StationEntity>>

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun countStations(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<StationEntity>)
}

@Dao
interface JourneyDao {
    @Query("SELECT * FROM journeys ORDER BY serviceDate ASC, entryTime ASC, id ASC")
    fun observeAllJourneys(): Flow<List<JourneyEntity>>

    @Query("SELECT COUNT(*) FROM journeys")
    suspend fun countJourneys(): Int

    @Query("SELECT DISTINCT serviceDate FROM journeys ORDER BY serviceDate ASC")
    fun observeServiceDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(journeys: List<JourneyEntity>)

    @Query("DELETE FROM journeys")
    suspend fun deleteAll()
}

@Dao
interface FaultDao {
    @Query("SELECT * FROM faults ORDER BY occurredAt DESC, id DESC")
    fun observeAllFaults(): Flow<List<FaultEntity>>

    @Query("SELECT COUNT(*) FROM faults")
    suspend fun countFaults(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(faults: List<FaultEntity>)

    @Query("DELETE FROM faults")
    suspend fun deleteAll()
}
