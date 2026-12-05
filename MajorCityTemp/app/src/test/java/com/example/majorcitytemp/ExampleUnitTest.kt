package com.example.majorcitytemp

import org.junit.Test
import java.net.URL
import java.net.URLEncoder

class ExampleUnitTest {

    private val cityApiMap = mapOf(
        "Kinmen" to "Jincheng",
        "Lianjiang" to "Nangan"
    )

    @Test
    fun testAll20Cities() {
        val apiKey = "921595518f9ac496eb2d8dd8480e999f"
        val displayCities = listOf(
            "Taipei",
            "New Taipei",
            "Taoyuan",
            "Hsinchu",
            "Miaoli",
            "Taichung",
            "Changhua",
            "Nantou",
            "Yunlin",
            "Chiayi",
            "Tainan",
            "Kaohsiung",
            "Pingtung",
            "Yilan",
            "Hualien",
            "Taitung",
            "Keelung",
            "Penghu",
            "Kinmen",
            "Lianjiang"
        )

        val failures = mutableListOf<String>()
        for (city in displayCities) {
            val queryName = cityApiMap[city] ?: city
            val encoded = URLEncoder.encode(queryName, "UTF-8")
            val urlStr = "https://api.openweathermap.org/data/2.5/weather?q=$encoded&units=metric&appid=$apiKey"
            try {
                val json = URL(urlStr).readText()
                assert(json.contains("main"))
            } catch (e: Exception) {
                failures.add("$city (query '$queryName'): ${e.message}")
            }
        }
        if (failures.isNotEmpty()) {
            throw AssertionError("Failed cities:\n" + failures.joinToString("\n"))
        }
    }
}
