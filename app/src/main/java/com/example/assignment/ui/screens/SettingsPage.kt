package com.example.assignment.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.assignment.R
import com.example.assignment.nunitoFontFamily
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    coordinatesUpdatedCallback: (Pair<Double, Double>) -> Unit,
    userCoordinates : Pair<Double, Double>
    ) {

    var errorMessage by remember { mutableStateOf("") }

    var userLatitude by remember { mutableStateOf(userCoordinates.first.toString()) }
    var userLongitude by remember { mutableStateOf(userCoordinates.second.toString()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = userLatitude,
            onValueChange = {
                userLatitude = it
            },
            label = { Text("Enter a latitude", fontFamily = nunitoFontFamily) },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = userLongitude,
            onValueChange = {
                userLongitude = it
            },
            label = { Text("Enter a longitude", fontFamily = nunitoFontFamily) },
            modifier = Modifier.fillMaxWidth(),
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = {
                    if (validLatitude(userLatitude) && validLongitude(userLongitude)) {
                        coordinatesUpdatedCallback(
                            Pair(
                                parseCoordinate(userLatitude),
                                parseCoordinate(userLongitude)
                            )
                        )
                    } else {
                        errorMessage =
                            "Please ensure the latitude is between -90.0 and 90.0, and the longitude is between -180.0 and 180.0."
                    }
                },
                colors = ButtonColors(
                    Color(3, 75, 70),
                    contentColor = Color.White,
                    disabledContainerColor = Color(3, 99, 93),
                    disabledContentColor = Color.White
                )
            ) { 
                Text("Update Location", fontFamily = nunitoFontFamily)
            }
        }
        Text(text = errorMessage, color = Color.Red, fontFamily = nunitoFontFamily)
        Text("The weather data has a precision of 0.1°", fontFamily = nunitoFontFamily)
        Text("Note: It is not recommended to change to more than a couple new locations in a day due to API query limits.", fontFamily = nunitoFontFamily)
    }
}


fun parseCoordinate(number : String) : Double {
    return number.toDouble().toBigDecimal().setScale(1, RoundingMode.HALF_UP).toDouble()
}


fun validLatitude(inputText : String) : Boolean {
    var convertedInput : Double;
    try {
        convertedInput = inputText.toDouble()
    } catch (e: Exception) {
        return false
    }

    if (convertedInput > 90.0 || convertedInput < -90.0) {
        return false
    }

    return true
}

fun validLongitude(inputText : String) : Boolean {
    var convertedInput : Double;
    try {
        convertedInput = inputText.toDouble()
    } catch (e: Exception) {
        return false
    }

    if (convertedInput > 180.0 || convertedInput < -180.0) {
        return false
    }

    return true
}