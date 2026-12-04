package com.example.assignment.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import com.example.assignment.database.DatabaseProvider
import com.example.assignment.database.HistoricalWeatherData
import com.example.assignment.database.convertDataToDictionary
import com.example.assignment.database.getTodaysData
import com.example.assignment.database.getTodaysDataDateList
import com.example.assignment.database.updateDatabase
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.BarProperties
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.IndicatorCount
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.PopupProperties
import java.util.Calendar


@Composable
fun HistoricalWeatherScreen(modifier: Modifier = Modifier
) {
    HistoricalWeatherPage()
}


fun getDayMonthAsWords() : String {
    // Get current date
    val c = Calendar.getInstance()

    val day = c.get(Calendar.DAY_OF_MONTH)
    val month = c.get(Calendar.MONTH) + 1 // months are zero indexed

    var outStr = ""
    outStr += when (month) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "May"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Aug"
        9 -> "Sep"
        10 -> "Oct"
        11 -> "Nov"
        12 -> "Dec"
        else -> {""}
    }
    outStr += " "
    outStr += when (day) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> "${day}th"
    }
    return outStr
}


fun getHistoricalWeatherDataUnitOfData(dataType : String) : String {
    return when (dataType) {
        "temperature2mMean" -> "°C"
        "temperature2mMax" -> "°C"
        "temperature2mMin" -> "°C"
        "precipitationSum" -> "mm"
        "rainSum" -> "mm"
        "snowfallSum" -> "cm"
        "precipitationHours" -> "h"
        "windDirection10mDominant" -> "°"
        "shortwaveRadiationSum" -> "MJ/m²"
        "windSpeed10mMean" -> "km/h"
        "cloudCoverMean" -> "%"
        else -> "unknown unit"
    }
}

fun getHistoricalWeatherDataDescriptionsOfData(dataType: String): String {
    return when (dataType) {
        "temperature2mMean" -> "Mean temperature"
        "temperature2mMax" -> "Max temperature"
        "temperature2mMin" -> "Min temperature"
        "precipitationSum" -> "Total precipitation"
        "rainSum" -> "Total rain"
        "snowfallSum" -> "Total snow"
        "precipitationHours" -> "Hours of precipitation"
        "windDirection10mDominant" -> "Dominant wind direction"
        "shortwaveRadiationSum" -> "Total solar radiation"
        "windSpeed10mMean" -> "Average wind speed"
        "cloudCoverMean" -> "Average cloud cover"
        else -> "unknown datatype"
    }
}

fun getUserLatitude() {

}

fun getUserLongitude() {}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricalWeatherPage() {
    val scrollState = rememberScrollState()

    val context = LocalContext.current
    val db = remember { DatabaseProvider.provideDB(context) }

//    var thisDaysHistoricalWeatherData by remember { mutableStateOf<List<HistoricalWeatherData>>(emptyList()) }
    var thisDaysHistoricalWeatherData by remember { mutableStateOf<Map<String, List<Double>>>(emptyMap()) }
    var thisDaysHistoricalWeatherDataDates by remember { mutableStateOf<List<String>>(emptyList()) }

    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }


    suspend fun reload() {
        try {
            updateDatabase(db)
        } catch (e: Exception) {
            error = e.message
        }
        val data = getTodaysData(db)
        withContext(Dispatchers.Main) { thisDaysHistoricalWeatherDataDates = getTodaysDataDateList(data) }
        withContext(Dispatchers.Main) { thisDaysHistoricalWeatherData = convertDataToDictionary(data) }
    }

    // Run reload() at startup. LaunchedEffect is for start up.
    LaunchedEffect(Unit) {
        reload()
    }

    Scaffold() { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(state = scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (thisDaysHistoricalWeatherData.isEmpty()) {
                Text("Time travelling to collect data...")
            } else {
                Text(text = "Based on all ${getDayMonthAsWords()}s from ${
                    thisDaysHistoricalWeatherData["date"]?.first().toString().take(4)
                } to ${
                    thisDaysHistoricalWeatherData["date"]?.last().toString().take(4)
                } this is the predicted weather:")

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "")
                }



                for (dataName in thisDaysHistoricalWeatherData.keys) {
                    DataGraph(
                        nameOfDataToUse = dataName,
                        thisDaysHistoricalWeatherData = thisDaysHistoricalWeatherData,
                        thisDaysHistoricalWeatherDataDates = thisDaysHistoricalWeatherDataDates
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}


@Composable
fun DataGraph(modifier: Modifier = Modifier,
              nameOfDataToUse : String,
              thisDaysHistoricalWeatherData : Map<String, List<Double>>,
              thisDaysHistoricalWeatherDataDates : List<String>) {

    val dataBars = mutableListOf<Bars>()
    val dataRangeLabels = listOf(
        thisDaysHistoricalWeatherDataDates.first().take(4),
        thisDaysHistoricalWeatherDataDates.last().take(4)
    )

    var minDataValue = 0.0

    var counter = 0
    while (counter < thisDaysHistoricalWeatherDataDates.size) {
        val dayBarChartData = Bars (
            label = thisDaysHistoricalWeatherDataDates[counter],
            values = listOf(
                Bars.Data(
                    value = thisDaysHistoricalWeatherData[nameOfDataToUse]!![counter],
                    color = SolidColor(Color.Black)
                )
            )
        )
        dataBars.add(dayBarChartData)

        if ((thisDaysHistoricalWeatherData[nameOfDataToUse]!![counter]) < minDataValue) {
            minDataValue = thisDaysHistoricalWeatherData[nameOfDataToUse]!![counter]
        }

        counter++
    }

    Text(
        text = "${
            getHistoricalWeatherDataDescriptionsOfData(nameOfDataToUse)
        } on ${
            getDayMonthAsWords()
        } in ${
            getHistoricalWeatherDataUnitOfData(nameOfDataToUse)
        }"
    )
    ColumnChart(
        modifier = Modifier.heightIn(0.dp, 150.dp),
        data = dataBars,
        barProperties = BarProperties(
            spacing = 0.dp,
            thickness = 3.dp
        ),
        indicatorProperties = HorizontalIndicatorProperties(
            count = IndicatorCount.CountBased(5),
            contentBuilder = {x: Double -> x.toInt().toString() + " ${getHistoricalWeatherDataUnitOfData(nameOfDataToUse)}"}
        ),
        labelProperties = LabelProperties(
            enabled = true,
            labels = dataRangeLabels),
        gridProperties = GridProperties(
            yAxisProperties = GridProperties.AxisProperties(
                color = SolidColor(Color.Gray),
                lineCount = 2
            ),
            xAxisProperties = GridProperties.AxisProperties(
                color = SolidColor(Color.Gray),
                lineCount = 5
            )
        ),
        labelHelperProperties = LabelHelperProperties(enabled = false),
        popupProperties = PopupProperties(enabled = false),
        animationMode = AnimationMode.None,
        minValue = minDataValue
    )
}