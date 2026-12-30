package com.example

import com.example.data.StationJsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StationDataTest {

    private val expectedOrderedStations = listOf(
        "PY01" to "Kwasa Damansara",
        "PY03" to "Kampung Selamat",
        "PY04" to "Sungai Buloh",
        "PY05" to "Damansara Damai",
        "PY06" to "Sri Damansara Barat",
        "PY07" to "Sri Damansara Sentral",
        "PY08" to "Sri Damansara Timur",
        "PY09" to "Metro Prima",
        "PY10" to "Kepong Baru",
        "PY11" to "Jinjang",
        "PY12" to "Sri Delima",
        "PY13" to "Kampung Batu",
        "PY14" to "Kentonmen",
        "PY15" to "Jalan Ipoh",
        "PY16" to "Sentul Barat",
        "PY17" to "Titiwangsa",
        "PY18" to "Hospital Kuala Lumpur",
        "PY19" to "Raja Uda",
        "PY20" to "Ampang Park",
        "PY21" to "Persiaran KLCC",
        "PY22" to "Conlay",
        "PY23" to "Tun Razak Exchange",
        "PY24" to "Chan Sow Lin",
        "PY27" to "Kuchai",
        "PY28" to "Taman Naga Emas",
        "PY29" to "Sungai Besi",
        "PY31" to "Serdang Raya Utara",
        "PY32" to "Serdang Raya Selatan",
        "PY33" to "Serdang Jaya",
        "PY34" to "UPM",
        "PY36" to "Taman Equine",
        "PY37" to "Putra Permai",
        "PY38" to "16 Sierra",
        "PY39" to "Cyberjaya Utara",
        "PY40" to "Cyberjaya City Centre",
        "PY41" to "Putrajaya Sentral"
    )

    private fun readStationsJson(): String {
        val candidates = listOf(
            File("src/main/assets/stations.json"),
            File("app/src/main/assets/stations.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate stations.json from working dir ${File(".").absolutePath}")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun `stations json contains exactly 36 stations with unique codes in exact order`() {
        val stations = StationJsonParser.parseJson(readStationsJson())

        assertEquals("Expected exactly 36 operating stations", 36, stations.size)
        val uniqueCodes = stations.map { it.code }.toSet()
        assertEquals("All station codes must be unique", 36, uniqueCodes.size)

        expectedOrderedStations.forEachIndexed { index, (expectedCode, expectedName) ->
            val actual = stations[index]
            assertEquals("Code mismatch at index $index", expectedCode, actual.code)
            assertEquals("Name mismatch at index $index", expectedName, actual.name)
            assertEquals("listOrder mismatch at index $index", index, actual.listOrder)
        }
    }

    @Test
    fun `intentional gap station codes are absent`() {
        val stations = StationJsonParser.parseJson(readStationsJson())
        val codes = stations.map { it.code }.toSet()
        val forbiddenGaps = listOf("PY02", "PY25", "PY26", "PY30", "PY35")

        forbiddenGaps.forEach { gapCode ->
            assertFalse("Gap code $gapCode must NOT be present", gapCode in codes)
        }
        assertTrue("PY01 must be first", stations.first().code == "PY01")
        assertTrue("PY41 must be last", stations.last().code == "PY41")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parser rejects duplicate station codes`() {
        val invalidJson = """
            [
              { "code": "PY01", "name": "Alpha" },
              { "code": "PY01", "name": "Duplicate" }
            ]
        """.trimIndent()
        StationJsonParser.parseJson(invalidJson)
    }
}
