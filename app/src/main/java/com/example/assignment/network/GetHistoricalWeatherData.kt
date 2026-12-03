package com.example.assignment.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL


//  testing URL: https://archive-api.open-meteo.com/v1/archive?latitude=49&longitude=-123&start_date=2020-01-01&end_date=2026-11-15&daily=temperature_2m_mean,temperature_2m_max,temperature_2m_min,precipitation_sum,rain_sum,snowfall_sum,precipitation_hours,wind_direction_10m_dominant,shortwave_radiation_sum,wind_speed_10m_mean,cloud_cover_mean&timezone=auto
const val BASE_URL_PREFIX = "https://archive-api.open-meteo.com/v1/archive?"
const val BASE_URL_SUFFIX = "&daily=temperature_2m_mean,temperature_2m_max,temperature_2m_min,precipitation_sum,rain_sum,snowfall_sum,precipitation_hours,wind_direction_10m_dominant,shortwave_radiation_sum,wind_speed_10m_mean,cloud_cover_mean&timezone=auto"


suspend fun fetchApiHistoricalWeatherData(
    userLatitude : Double,
    userLongitude : Double,
    userStartDate : String,
    userEndDate : String
): List<Map<String, Any?>> = withContext(Dispatchers.IO) {

    var connection: HttpURLConnection? = null
    try {
        connection = (
                URL( BASE_URL_PREFIX +
                        "latitude=$userLatitude" +
                        "&longitude=$userLongitude" +
                        "&start_date=$userStartDate" +
                        "&end_date=$userEndDate" +
                        BASE_URL_SUFFIX
                ).openConnection() as HttpURLConnection).apply {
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

//                if (key == "daily") {
//
//                }

                val raw = historicalWeatherData.opt(key) // get value for that key
                val mapped: Any? = when (raw) {
                    JSONObject.NULL -> null

                    is JSONObject -> unpackJSONObject(raw)
                    is JSONArray -> unpackJSONArray(raw)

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

suspend fun unpackJSONObject(obj: JSONObject): MutableMap<String, Any?> {
    // Convert each JSONObject in the array into a Map<String, Any?>
    val objContentsMap = mutableMapOf<String, Any?>()

    val keys = obj.keys()
    while (keys.hasNext()) {
        val key = keys.next()

        val raw = obj.opt(key) // get value for that key
        val mapped: Any? = when (raw) {
            JSONObject.NULL -> null

            is JSONObject -> unpackJSONObject(raw)
            is JSONArray -> unpackJSONArray(raw)
            else -> raw
        }
        objContentsMap[key] = mapped
    }
    return objContentsMap
}


suspend fun unpackJSONArray(arr: JSONArray): MutableList<Any?> {
    val arrContentsList = mutableListOf<Any?>()

    val arrLen = arr.length()
    var counter = 0
    while (counter < arrLen) {
        val raw = arr.opt(counter) // get value for that key
        val mapped: Any? = when (raw) {
            JSONObject.NULL -> null

            is JSONObject -> unpackJSONObject(raw)
            is JSONArray -> unpackJSONArray(raw)
            else -> raw
        }
        arrContentsList.add(mapped)
        counter ++
    }
    return arrContentsList
}