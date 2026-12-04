package com.example.assignment.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.scrollableArea
import androidx.compose.foundation.verticalScroll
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import com.example.assignment.database.DatabaseProvider
import com.example.assignment.database.HistoricalWeatherData
import com.example.assignment.database.getTodaysData
import com.example.assignment.database.updateDatabase
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.BarProperties
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.IndicatorCount
import ir.ehsannarmani.compose_charts.models.IndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.PopupProperties
import kotlinx.coroutines.launch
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


fun getUserLatitude() {

}

fun getUserLongitude() {}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricalWeatherPage() {
    val scrollState = rememberScrollState()


    val historicalWeatherDataUnits = mapOf<String, String>(
        Pair("time", "iso8601"),
        Pair("time", "iso8601"),
        Pair("temperature_2m_mean", "°C"),
        Pair("temperature_2m_max", "°C"),
        Pair("temperature_2m_min", "°C"),
        Pair("precipitation_sum", "mm"),
        Pair("rain_sum", "mm"),
        Pair("snowfall_sum", "cm"),
        Pair("precipitation_hours", "h"),
        Pair("wind_direction_10m_dominant", "°"),
        Pair("shortwave_radiation_sum", "MJ/m²"),
        Pair("wind_speed_10m_mean", "km/h"),
        Pair("cloud_cover_mean", "%")
    )

    val context = LocalContext.current
    val db = remember { DatabaseProvider.provideDB(context) }

    var thisDaysHistoricalWeatherData by remember { mutableStateOf<List<HistoricalWeatherData>>(emptyList()) }

    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }


    suspend fun reload() {
        try {
            updateDatabase(db)
        } catch (e: Exception) {
            error = e.message
        }
        val data = getTodaysData(db)
        withContext(Dispatchers.Main) { thisDaysHistoricalWeatherData = data }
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
                Text("Still predicting the weather...")
            } else {
                Text(text = "Based on all ${getDayMonthAsWords()}s from ${thisDaysHistoricalWeatherData.first().date.take(4)} to ${thisDaysHistoricalWeatherData.last().date.take(4)} this is the predicted weather:")

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "")
                }



                PrecipitationSumGraph(thisDaysHistoricalWeatherData = thisDaysHistoricalWeatherData)
                Spacer(Modifier.height(16.dp))
                TemperatureMeanGraph(thisDaysHistoricalWeatherData = thisDaysHistoricalWeatherData)
                Spacer(Modifier.height(16.dp))
                CloudCoverMeanGraph(thisDaysHistoricalWeatherData = thisDaysHistoricalWeatherData)
                Spacer(Modifier.height(16.dp))
                ShortWaveRadGraph(thisDaysHistoricalWeatherData = thisDaysHistoricalWeatherData)
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}


@Composable
fun PrecipitationSumGraph(modifier: Modifier = Modifier, thisDaysHistoricalWeatherData : List<HistoricalWeatherData>) {
    val dataBars = mutableListOf<Bars>()
    val dataRangeLabels = listOf(
        thisDaysHistoricalWeatherData.first().date.take(4),
        thisDaysHistoricalWeatherData.last().date.take(4)
    )

    var totalPrecipitationSum = 0.0

    var counter = 0
    while (counter < thisDaysHistoricalWeatherData.size) {
        val dayBarChartData = Bars (
            label = thisDaysHistoricalWeatherData[counter].date,
            values = listOf(
                Bars.Data(
                    value = thisDaysHistoricalWeatherData[counter].precipitationSum,
                    color = SolidColor(Color.Blue)
                )
            )
        )
        dataBars.add(dayBarChartData)
        totalPrecipitationSum += thisDaysHistoricalWeatherData[counter].precipitationSum
        counter++
    }

    val averagePrecipitation = (totalPrecipitationSum.div(dataRangeLabels.last().toInt() - dataRangeLabels.first().toInt()))

    Text(text = "Total precipitation on ${getDayMonthAsWords()} in mm")
    ColumnChart(
        modifier = Modifier.heightIn(0.dp, 150.dp),
        data = dataBars,
        barProperties = BarProperties(
            spacing = 0.dp,
            thickness = 3.dp
        ),
        indicatorProperties = HorizontalIndicatorProperties(
            count = IndicatorCount.CountBased(5),
            contentBuilder = {x: Double -> x.toInt().toString() + " mm"}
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
        animationMode = AnimationMode.None
    )

//    Text(text = "The average precipitation on all ${getDayMonthAsWords()}s from ${dataRangeLabels.first()} to ${dataRangeLabels.last()} is ${averagePrecipitation} mm.")
}


@Composable
fun TemperatureMeanGraph(modifier: Modifier = Modifier, thisDaysHistoricalWeatherData : List<HistoricalWeatherData>) {
    val dataBars = mutableListOf<Bars>()
    val dataRangeLabels = listOf(
        thisDaysHistoricalWeatherData.first().date.take(4),
        thisDaysHistoricalWeatherData.last().date.take(4)
    )

    var temperatureMeanSum = 0.0
    var minValue = 0.0

    var counter = 0
    while (counter < thisDaysHistoricalWeatherData.size) {
        val dayBarChartData = Bars (
            label = thisDaysHistoricalWeatherData[counter].date,
            values = listOf(
                Bars.Data(
                    value = thisDaysHistoricalWeatherData[counter].temperature2mMean,
                    color = SolidColor(Color.Blue)
                )
            )
        )
        dataBars.add(dayBarChartData)
        temperatureMeanSum += thisDaysHistoricalWeatherData[counter].temperature2mMean

        if (thisDaysHistoricalWeatherData[counter].temperature2mMean < minValue) {
            minValue = thisDaysHistoricalWeatherData[counter].temperature2mMean
        }

        counter++
    }

    val averageTemperatureMean = (temperatureMeanSum.div(dataRangeLabels.last().toInt() - dataRangeLabels.first().toInt()))

    Text(text = "Mean temperature on ${getDayMonthAsWords()} in °C")
    ColumnChart(
        modifier = Modifier.heightIn(0.dp, 150.dp),
        data = dataBars,
        barProperties = BarProperties(
            spacing = 0.dp,
            thickness = 3.dp
        ),
        indicatorProperties = HorizontalIndicatorProperties(
            count = IndicatorCount.CountBased(5),
            contentBuilder = {x: Double -> x.toInt().toString() + " °C"}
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
        minValue = minValue
    )

//    Text(text = "The average precipitation on all ${getDayMonthAsWords()}s from ${dataRangeLabels.first()} to ${dataRangeLabels.last()} is ${averagePrecipitation} mm.")
}


@Composable
fun CloudCoverMeanGraph(modifier: Modifier = Modifier, thisDaysHistoricalWeatherData : List<HistoricalWeatherData>) {
    val dataBars = mutableListOf<Bars>()
    val dataRangeLabels = listOf(
        thisDaysHistoricalWeatherData.first().date.take(4),
        thisDaysHistoricalWeatherData.last().date.take(4)
    )

    var cloudCoverMeanSum = 0.0

    var counter = 0
    while (counter < thisDaysHistoricalWeatherData.size) {
        val dayBarChartData = Bars (
            label = thisDaysHistoricalWeatherData[counter].date,
            values = listOf(
                Bars.Data(
                    value = thisDaysHistoricalWeatherData[counter].cloudCoverMean.toDouble(),
                    color = SolidColor(Color.Blue)
                )
            )
        )
        dataBars.add(dayBarChartData)
        cloudCoverMeanSum += thisDaysHistoricalWeatherData[counter].cloudCoverMean

        counter++
    }

    val averageCloudCoverMean = (cloudCoverMeanSum.div(dataRangeLabels.last().toInt() - dataRangeLabels.first().toInt()))

    Text(text = "Average cloud cover on ${getDayMonthAsWords()} in %")
    ColumnChart(
        modifier = Modifier.heightIn(0.dp, 150.dp),
        data = dataBars,
        barProperties = BarProperties(
            spacing = 0.dp,
            thickness = 3.dp
        ),
        indicatorProperties = HorizontalIndicatorProperties(
            count = IndicatorCount.CountBased(5),
            contentBuilder = {x: Double -> x.toInt().toString() + " %"}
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
    )

//    Text(text = "The average precipitation on all ${getDayMonthAsWords()}s from ${dataRangeLabels.first()} to ${dataRangeLabels.last()} is ${averagePrecipitation} mm.")
}


@Composable
fun ShortWaveRadGraph(modifier: Modifier = Modifier, thisDaysHistoricalWeatherData : List<HistoricalWeatherData>) {
    val dataBars = mutableListOf<Bars>()
    val dataRangeLabels = listOf(
        thisDaysHistoricalWeatherData.first().date.take(4),
        thisDaysHistoricalWeatherData.last().date.take(4)
    )

    var counter = 0
    while (counter < thisDaysHistoricalWeatherData.size) {
        val dayBarChartData = Bars (
            label = thisDaysHistoricalWeatherData[counter].date,
            values = listOf(
                Bars.Data(
                    value = thisDaysHistoricalWeatherData[counter].shortwaveRadiationSum,
                    color = SolidColor(Color.Blue)
                )
            )
        )
        dataBars.add(dayBarChartData)
        counter++
    }

    Text(text = "Total solar radiation on ${getDayMonthAsWords()} in MJ/m²")
    ColumnChart(
        modifier = Modifier.heightIn(0.dp, 150.dp),
        data = dataBars,
        barProperties = BarProperties(
            spacing = 0.dp,
            thickness = 3.dp
        ),
        indicatorProperties = HorizontalIndicatorProperties(
            count = IndicatorCount.CountBased(5),
            contentBuilder = {x: Double -> x.toInt().toString() + " MJ/m²"}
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
        animationMode = AnimationMode.None
    )

//    Text(text = "The average precipitation on all ${getDayMonthAsWords()}s from ${dataRangeLabels.first()} to ${dataRangeLabels.last()} is ${averagePrecipitation} mm.")
}