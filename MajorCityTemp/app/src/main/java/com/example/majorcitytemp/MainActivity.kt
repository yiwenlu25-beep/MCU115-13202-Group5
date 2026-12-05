package com.example.majorcitytemp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class MainActivity : AppCompatActivity() {

    // 1. Define Data Classes for Gson Parsing
    // JSON Structure: { "main": { "temp": 30.5, ... }, ... }
    data class WeatherResponse(val main: MainData, val name: String)
    data class MainData(val temp: Double, val humidity: Int)

    private val cities = arrayOf(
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

    private val cityApiMap = mapOf(
        "Kinmen" to "Jincheng",
        "Lianjiang" to "Nangan"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val spinnerCity = findViewById<Spinner>(R.id.spinnerCity)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCity.adapter = adapter

        val btnGetTemp = findViewById<Button>(R.id.btnGetTemp)

        btnGetTemp.setOnClickListener {
            val selectedCity = spinnerCity.selectedItem.toString()
            fetchWeather(selectedCity)
        }
    }

    private fun fetchWeather(selectedCity: String) {
        // *** IMPORTANT: REPLACE WITH YOUR OWN OPENWEATHERMAP API KEY ***
        val apiKey = "921595518f9ac496eb2d8dd8480e999f"
        val queryCity = cityApiMap[selectedCity] ?: selectedCity

        val url = HttpUrl.Builder()
            .scheme("https")
            .host("api.openweathermap.org")
            .addPathSegments("data/2.5/weather")
            .addQueryParameter("q", queryCity)
            .addQueryParameter("units", "metric")
            .addQueryParameter("appid", apiKey)
            .build()

        val client = OkHttpClient()

        // Network operations must run on a background thread (Dispatchers.IO)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Create the Request (Defaults to GET method)
                val request = Request.Builder()
                    .url(url)
                    .build()

                // Execute the request
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val responseData = response.body?.string()

                    if (responseData != null) {
                        // Parse JSON using Gson
                        val gson = Gson()
                        val weatherData = gson.fromJson(responseData, WeatherResponse::class.java)

                        // Switch back to Main Thread to update UI
                        withContext(Dispatchers.Main) {
                            showAlertDialog(
                                "Current Weather",
                                "City: $selectedCity\n" +
                                        "Temperature: ${weatherData.main.temp}°C\n" +
                                        "Humidity: ${weatherData.main.humidity}%"
                            )
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        showAlertDialog("Error", "Failed to get data. Code: ${response.code}")
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    showAlertDialog("Error", "Network error: ${e.message}")
                }
            }
        }
    }

    private fun showAlertDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}
