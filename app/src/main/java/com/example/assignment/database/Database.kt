package com.example.assignment.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

// Build database if it does not exist.
object DatabaseProvider {
    fun provideDB(context: Context): AppDB {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDB::class.java,
            "HistoricalWeatherData.db"
        ).build()
    }
}

// Link database with the DAO.
@Database(entities = [HistoricalWeatherData::class], version = 1, exportSchema = false)
abstract class AppDB : RoomDatabase() {
    abstract fun historicalWeatherDataDao(): HistoricalWeatherDataDao
}