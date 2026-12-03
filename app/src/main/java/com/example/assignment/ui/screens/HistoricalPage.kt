package com.example.assignment.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalContext
import com.example.assignment.database.DatabaseProvider
import com.example.assignment.database.HistoricalWeatherData
import com.example.assignment.database.getTodaysData
import com.example.assignment.database.updateDatabase
import com.github.tehras.charts.bar.BarChart
import com.github.tehras.charts.bar.BarChartData
import com.github.tehras.charts.bar.renderer.bar.SimpleBarDrawer
import com.github.tehras.charts.bar.renderer.label.SimpleValueDrawer
import com.github.tehras.charts.line.renderer.xaxis.SimpleXAxisDrawer
import com.github.tehras.charts.line.renderer.yaxis.SimpleYAxisDrawer
import com.github.tehras.charts.piechart.animation.simpleChartAnimation
import kotlinx.coroutines.launch


@Composable
fun HistoricalWeatherScreen(modifier: Modifier = Modifier
) {
    HistoricalWeatherPage()
}


fun getUserLatitude() {

}

fun getUserLongitude() {}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricalWeatherPage() {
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
                        try {
                            updateDatabase(db)
                        } catch (e: Exception) {
                            error = e.message
                        }
                    }
                }) { Text("Update Data") }
            }

            Spacer(Modifier.height(16.dp))

            if (thisDaysHistoricalWeatherData.isEmpty()) {
                Text("(no data yet)")
            } else {

                val precipitationSumData = mutableListOf<BarChartData.Bar>()

                var counter = 0
                while (counter < thisDaysHistoricalWeatherData.size) {
                    val dayBarChartData : BarChartData.Bar = BarChartData.Bar(
                        label = "",
                        value = thisDaysHistoricalWeatherData.get(counter).precipitationSum.toFloat(),
                        color = Color.Blue
                    )
                    precipitationSumData.add(dayBarChartData)
                    counter++
                }

                BarChart(
                    barChartData = BarChartData(precipitationSumData.toList()),
                )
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