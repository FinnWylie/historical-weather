package com.example.assignment.database

import java.util.Calendar


// Returns the current month and day in the format MM-DD
fun getMonthDay(): String {
    // Get current date
    val c = Calendar.getInstance()

    val day = c.get(Calendar.DAY_OF_MONTH)
    val month = c.get(Calendar.MONTH) + 1 // months are zero indexed

    var outStr = ""

    // Add prefix 0s if required
    if (month < 10) {
        outStr += "0$month"
    } else {
        outStr += "$month"
    }

    if (day < 10) {
        outStr += "-0$day"
    } else {
        outStr += "-$day"
    }

    return outStr
}


suspend fun getTodaysData(db: AppDB, userCoordinates : Pair<Double, Double>): List<HistoricalWeatherData> {
    val datePattern = "____-${getMonthDay()}"
    val data = db.historicalWeatherDataDao()
        .getHistoricalWeatherDataByCoordinatesAndDate(
            datePattern,
            userCoordinates.first,
            userCoordinates.second
        )

    return data
}