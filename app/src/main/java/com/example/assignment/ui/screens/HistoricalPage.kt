package com.example.assignment.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assignment.R
import com.example.assignment.network.fetchProducts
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

@Composable
fun HistoricalWeatherScreen(modifier: Modifier = Modifier
) {
    NotesApp()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesApp() {
    val context = LocalContext.current
    val db = remember { DatabaseProvider.provideDB(context) }

    var notes by remember { mutableStateOf<List<HistoricalWeatherData>>(emptyList()) }
    val scope = rememberCoroutineScope()

    suspend fun reload() {
        val data = db.historicalWeatherDataDao().getHistoricalWeatherData()
        withContext(Dispatchers.Main) { notes = data }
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
                        db.historicalWeatherDataDao().insert(HistoricalWeatherData(
                            date = "0",
                            latitude = 0.0,
                            longitude = 0.0,
                            elevation = 0.0,
                            utcOffsetSeconds = 0,
                            timezone = "0",
                            timezoneAbbreviation = "0",
                            temperature2mMean = 0.0,
                            temperature2mMax = 0.0,
                            temperature2mMin = 0.0,
                            precipitationSum = 0.0,
                            rainSum = 0.0,
                            snowfallSum = 0.0,
                            precipitationHours = 0.0,
                            windDirection10mDominant = 0,
                            shortwaveRadiationSum = 0.0,
                            windSpeed10mMean = 0.0,
                            cloudCoverMean = 0
                        ))
                        reload()
                    }
                }) { Text("Add Note") }
            }

            Spacer(Modifier.height(16.dp))

            if (notes.isEmpty()) {
                Text("(no notes yet)")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notes) { n ->

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(n.date)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductInfoDisplay() {
    // Nullable means "still loading"
    var historicalWeatherData by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            historicalWeatherData = fetchProducts() // Fetch list of product maps
        } catch (e: Exception) {
            error = e.message
            historicalWeatherData = emptyList()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
        ) {
            when {
                error != null -> {
                    Text(
                        text = "Error: $error",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                historicalWeatherData == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                historicalWeatherData!!.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No products found")
                    }
                }

                else -> {
                    Text(
                        text = "Product List",
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )

                    // Display each product in a LazyColumn
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(historicalWeatherData!!.size) { index ->
                            val item = historicalWeatherData!![index]

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3F3F3))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${item["latitude"]?.toString() ?: "?"} ${item["longitude"]?.toString() ?: "?"}",
                                        fontSize = 18.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = item["daily"]?.toString() ?:
                                        "(no description)",
                                        fontSize = 14.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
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