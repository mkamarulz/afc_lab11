package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.InputStream

object StationJsonParser {
    private val moshi: Moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, StationAssetDto::class.java)
    private val adapter = moshi.adapter<List<StationAssetDto>>(listType)

    fun parseJson(jsonText: String): List<StationEntity> {
        val dtos = adapter.fromJson(jsonText)
            ?: throw IllegalStateException("stations.json could not be parsed")
        val seenCodes = HashSet<String>(dtos.size)
        return dtos.mapIndexed { index, dto ->
            val cleanCode = dto.code.trim()
            val cleanName = dto.name.trim()
            require(cleanCode.isNotEmpty()) { "Station code at index $index is empty" }
            require(cleanName.isNotEmpty()) { "Station name for $cleanCode is empty" }
            require(seenCodes.add(cleanCode)) { "Duplicate station code found: $cleanCode" }
            StationEntity(
                code = cleanCode,
                name = cleanName,
                listOrder = index
            )
        }
    }

    fun parseStream(inputStream: InputStream): List<StationEntity> {
        return inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
            parseJson(reader.readText())
        }
    }

    fun loadFromAssets(context: Context, assetFileName: String = "stations.json"): List<StationEntity> {
        return context.assets.open(assetFileName).use { stream ->
            parseStream(stream)
        }
    }
}
