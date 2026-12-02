package com.example.assignment.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class HistoricalWeatherData(
    @PrimaryKey()
    @ColumnInfo(name = "date") val date: String,

    @ColumnInfo(name = "latitude") val latitude: Double,
    @ColumnInfo(name = "longitude") val longitude: Double,
    @ColumnInfo(name = "elevation") val elevation: Double,
    @ColumnInfo(name = "utc_offset_seconds") val utcOffsetSeconds: Int,
    @ColumnInfo(name = "timezone") val timezone: String,
    @ColumnInfo(name = "timezone_abbreviation") val timezoneAbbreviation: String,

    @ColumnInfo(name = "temperature_2m_mean") val temperature2mMean: Double,
    @ColumnInfo(name = "temperature_2m_max") val temperature2mMax: Double,
    @ColumnInfo(name = "temperature_2m_min") val temperature2mMin: Double,
    @ColumnInfo(name = "precipitation_sum") val precipitationSum: Double,
    @ColumnInfo(name = "rain_sum") val rainSum: Double,
    @ColumnInfo(name = "snowfall_sum") val snowfallSum: Double,
    @ColumnInfo(name = "precipitation_hours") val precipitationHours: Double,
    @ColumnInfo(name = "wind_direction_10m_dominant") val windDirection10mDominant: Int,
    @ColumnInfo(name = "shortwave_radiation_sum") val shortwaveRadiationSum: Double,
    @ColumnInfo(name = "wind_speed_10m_mean") val windSpeed10mMean: Double,
    @ColumnInfo(name = "cloud_cover_mean") val cloudCoverMean: Int
)
