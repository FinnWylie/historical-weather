package com.example.assignment.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL


suspend fun fetchProducts(): List<Map<String, Any?>> = withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
        connection = (URL("https://archive-api.open-meteo.com/v1/archive?latitude=49&longitude=-123&start_date=2026-11-14&end_date=2026-11-16&daily=precipitation_sum,temperature_2m_mean&timezone=auto").openConnection() as
                HttpURLConnection).apply {
            requestMethod = "GET"
        }

        if (connection.responseCode == HttpURLConnection.HTTP_OK) {
            val response
                    = connection.inputStream.bufferedReader().use { it.readText() }
            val historicalWeatherData = JSONObject(response)

            // Convert each JSONObject in the array into a Map<String, Any?>
            val resultList = mutableListOf<Map<String, Any?>>()
            val histWeatherMap = mutableMapOf<String, Any?>()

            val keys = historicalWeatherData.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val raw = historicalWeatherData.opt(key) // get value for that key
                val mapped: Any? = when (raw) {
                    JSONObject.NULL -> null

                    is JSONObject, is JSONArray -> raw.toString()
                    else -> raw
                }
                histWeatherMap[key] = mapped
            }

                resultList.add(histWeatherMap)

            resultList
        } else {
            emptyList()
        }
    } catch (e: Exception) {
        Log.e("GetProducts", "Error fetching products", e)
        emptyList()
    } finally {
        connection?.disconnect()
    }
}