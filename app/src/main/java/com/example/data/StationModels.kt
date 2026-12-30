package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import kotlin.math.abs

@JsonClass(generateAdapter = true)
data class StationAssetDto(
    val code: String,
    val name: String
)

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val code: String,
    val name: String,
    val listOrder: Int
)

@Entity(
    tableName = "journeys",
    indices = [
        Index(value = ["serviceDate"]),
        Index(value = ["originCode"]),
        Index(value = ["destinationCode"]),
        Index(value = ["serviceDate", "originCode"]),
        Index(value = ["serviceDate", "destinationCode"])
    ]
)
data class JourneyEntity(
    @PrimaryKey val id: Int,
    val serviceDate: String,      // yyyy-MM-dd
    val originCode: String,
    val destinationCode: String,
    val entryTime: String,        // yyyy-MM-dd HH:mm
    val exitTime: String,         // yyyy-MM-dd HH:mm
    val entryHour: Int,           // 6..23
    val exitHour: Int,            // 6..23
    val stopsTravelled: Int,      // |destIndex - originIndex|
    val fareSen: Int              // Integer sen: min(600, 120 + 15 * stopsTravelled)
)

@Entity(
    tableName = "faults",
    indices = [
        Index(value = ["serviceDate"]),
        Index(value = ["stationCode"])
    ]
)
data class FaultEntity(
    @PrimaryKey val id: Int,
    val serviceDate: String,      // yyyy-MM-dd
    val stationCode: String,
    val gateId: String,           // e.g. AG-01 .. AG-08
    val faultType: String,
    val severity: String,         // High, Medium, Low
    val occurredAt: String,       // yyyy-MM-dd HH:mm
    val hourOfDay: Int
)

/**
 * Pure integer-sen fare calculator for the teaching demo.
 * Formula: RM1.20 base + RM0.15 per station travelled (by list position), capped at RM6.00.
 * Demo fare, not official.
 */
object DemoFareCalculator {
    const val BASE_FARE_SEN: Int = 120
    const val PER_STATION_SEN: Int = 15
    const val CAP_FARE_SEN: Int = 600

    fun calculateStopsTravelled(originIndex: Int, destinationIndex: Int): Int {
        require(originIndex >= 0 && destinationIndex >= 0) {
            "Station list indices must be non-negative"
        }
        return abs(destinationIndex - originIndex)
    }

    fun calculateFareSen(originIndex: Int, destinationIndex: Int): Int {
        val stops = calculateStopsTravelled(originIndex, destinationIndex)
        return minOf(CAP_FARE_SEN, BASE_FARE_SEN + PER_STATION_SEN * stops)
    }

    fun calculateFareSenByStops(stopsTravelled: Int): Int {
        require(stopsTravelled >= 0) { "Stops travelled must be non-negative" }
        return minOf(CAP_FARE_SEN, BASE_FARE_SEN + PER_STATION_SEN * stopsTravelled)
    }

    fun formatRm(sen: Int): String = formatRmLong(sen.toLong())

    fun formatRmLong(sen: Long): String {
        val isNegative = sen < 0
        val absolute = abs(sen)
        val ringgit = absolute / 100L
        val remainder = absolute % 100L
        val formattedRinggit = ringgit.toString()
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
        val prefix = if (isNegative) "-RM" else "RM"
        return "$prefix$formattedRinggit.${remainder.toString().padStart(2, '0')}"
    }
}
