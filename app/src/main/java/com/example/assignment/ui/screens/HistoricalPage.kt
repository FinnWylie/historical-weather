package com.example.assignment.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.assignment.R
import com.example.assignment.network.fetchApiHistoricalWeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.assignment.database.DatabaseProvider
import com.example.assignment.database.HistoricalWeatherData
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun HistoricalWeatherScreen(modifier: Modifier = Modifier
) {
    HistoricalWeatherPage()
}


fun get1YearAgoDate(): String {
    // Get current date
    val c = Calendar.getInstance()

    val day = c.get(Calendar.DAY_OF_MONTH)
    var month = c.get(Calendar.MONTH) + 1 // months are zero indexed
    var year = c.get(Calendar.YEAR) - 1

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


fun getUserLatitude() {

}

fun getUserLongitude() {}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricalWeatherPage() {
    val context = LocalContext.current
    val db = remember { DatabaseProvider.provideDB(context) }

    var historicalWeatherData by remember { mutableStateOf<List<HistoricalWeatherData>>(emptyList()) }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }


    suspend fun updateDatabase() {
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
                error = e.message
                newData = emptyList()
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


    suspend fun reload() {
        updateDatabase()
        val data = db.historicalWeatherDataDao().getHistoricalWeatherData()
        withContext(Dispatchers.Main) { historicalWeatherData = data }
    }


    // Run reload() at startup. LaunchedEffect is for start up.
    LaunchedEffect(Unit) {
        reload()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My DB App") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    // Scope ties coroutine to composable. Launch starts coroutine.
                    scope.launch(Dispatchers.IO) {
                        updateDatabase()
//                        reload()
                    }
                }) { Text("Update Data") }
            }

            Spacer(Modifier.height(16.dp))

            if (historicalWeatherData.isEmpty()) {
                Text("(no data yet)")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historicalWeatherData) { histWeatherData ->

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(histWeatherData.date)
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.loading_img),
        contentDescription = stringResource(R.string.loading)
    )
}


@Composable
fun ErrorScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_connection_error), contentDescription = ""
        )
        Text(text = stringResource(R.string.loading_failed), modifier = Modifier.padding(16.dp))
    }
}


@Composable
fun ResultScreen(data: String, modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(data)
    }
}