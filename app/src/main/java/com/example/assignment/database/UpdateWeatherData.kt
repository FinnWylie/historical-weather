package com.example.assignment.database

import com.example.assignment.network.fetchApiHistoricalWeatherData
import java.util.Calendar
import kotlin.math.roundToInt

fun get1YearAgoDate(): String {
    // Get current date
    val c = Calendar.getInstance()

    val day = c.get(Calendar.DAY_OF_MONTH)
    val month = c.get(Calendar.MONTH) + 1 // months are zero indexed
    val year = c.get(Calendar.YEAR) - 1

    // Add prefix 0s if required
    var outStr = "$year"

    if (month < 10) {
        outStr += "-0$month"
    } else {
        outStr += "-$month"
    }

    if (day < 10) {
        outStr += "-0$day"
    } else {
        outStr += "-$day"
    }

    return outStr
}

suspend fun updateDatabase(db: AppDB) {
    var mostRecentDate = db.historicalWeatherDataDao().getMostRecentHistoricalWeatherDataDate(49.0, -123.0)
    if (mostRecentDate == null) {
        mostRecentDate = "1950-01-01"
    }
    if (mostRecentDate < get1YearAgoDate()) {
        var newData = emptyList<Map<String, Any?>>();
        try {
//                newData = fetchApiHistoricalWeatherData(
//                    49.0,
//                    -123.0,
//                    "2025-11-29",
//                    get1YearAgoDate()
//                )

            newData = fetchApiHistoricalWeatherData(
                49.0,
                -123.0,
                mostRecentDate,
                get1YearAgoDate(),
            )

        } catch (e: Exception) {
            newData = emptyList()
            throw e
        }

        if (!newData.isEmpty()) {
            var latitude : Double = newData.first()["latitude"] as Double
            var longitude : Double = newData.first()["longitude"] as Double

            latitude = latitude.roundToInt().toDouble()
            longitude = longitude.roundToInt().toDouble()

            val dailyData : MutableMap<String, Any?> = newData.first()["daily"] as MutableMap<String, Any?>

            // iterate through data and update DB with each day of data
            val dateList : MutableList<Any?> = dailyData["time"] as MutableList<Any?>
            val temperature2mMeanList : MutableList<Any?> = dailyData["temperature_2m_mean"] as MutableList<Any?>
            val temperature2mMaxList : MutableList<Any?> = dailyData["temperature_2m_max"] as MutableList<Any?>
            val temperature2mMinList : MutableList<Any?> = dailyData["temperature_2m_min"] as MutableList<Any?>
            val precipitationSumList : MutableList<Any?> = dailyData["precipitation_sum"] as MutableList<Any?>
            val rainSumList : MutableList<Any?> = dailyData["rain_sum"] as MutableList<Any?>
            val snowfallSumList : MutableList<Any?> = dailyData["snowfall_sum"] as MutableList<Any?>
            val precipitationHoursList : MutableList<Any?> = dailyData["precipitation_hours"] as MutableList<Any?>
            val windDirection10mDominantList : MutableList<Any?> = dailyData["wind_direction_10m_dominant"] as MutableList<Any?>
            val shortwaveRadiationSumList : MutableList<Any?> = dailyData["shortwave_radiation_sum"] as MutableList<Any?>
            val windSpeed10mMeanList : MutableList<Any?> = dailyData["wind_speed_10m_mean"] as MutableList<Any?>
            val cloudCoverMeanList : MutableList<Any?> = dailyData["cloud_cover_mean"] as MutableList<Any?>

            var counter = 0
            while (counter < dateList.size) {

                val dayOfData = HistoricalWeatherData(
                    latitude = latitude,
                    longitude = longitude,
                    date = dateList[counter] as String,
                    temperature2mMean = temperature2mMeanList[counter] as Double,
                    temperature2mMax = temperature2mMaxList[counter] as Double,
                    temperature2mMin = temperature2mMinList[counter] as Double,
                    precipitationSum = precipitationSumList[counter] as Double,
                    rainSum = rainSumList[counter] as Double,
                    snowfallSum = snowfallSumList[counter] as Double,
                    precipitationHours = precipitationHoursList[counter] as Double,
                    windDirection10mDominant = windDirection10mDominantList[counter] as Int,
                    shortwaveRadiationSum = shortwaveRadiationSumList[counter] as Double,
                    windSpeed10mMean = windSpeed10mMeanList[counter] as Double,
                    cloudCoverMean = cloudCoverMeanList[counter] as Int,
                )

                try {
                    db.historicalWeatherDataDao().insert(dayOfData)

                } catch (e : Exception) {
                }

                counter ++
            }
        }


    }
}
