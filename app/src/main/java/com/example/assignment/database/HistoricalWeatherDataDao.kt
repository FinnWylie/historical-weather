package com.example.assignment.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query

@Dao
interface HistoricalWeatherDataDao {
    @Insert
    suspend fun insert(historicalWeatherData: HistoricalWeatherData)

    @Query(
"""
        SELECT * FROM HistoricalWeatherData
        """
    )
    suspend fun getHistoricalWeatherData(): List<HistoricalWeatherData>


    @Query(
"""
        SELECT * FROM HistoricalWeatherData
        WHERE date LIKE :userDatePattern AND latitude = :userLatitude AND longitude = :userLongitude
        """
    )
    suspend fun getHistoricalWeatherDataByCoordinatesAndDate(
        userDatePattern: String,
        userLatitude: Double,
        userLongitude: Double
    ): List<HistoricalWeatherData>


    @Query(
"""
        SELECT date FROM HistoricalWeatherData
        WHERE date LIKE :userDatePattern AND latitude = :userLatitude AND longitude = :userLongitude
        ORDER BY date DESC
        LIMIT 1
        """
    )
    suspend fun getMostRecentHistoricalWeatherDataDate(
        userDatePattern: String,
        userLatitude: Double,
        userLongitude: Double
    ): String
}