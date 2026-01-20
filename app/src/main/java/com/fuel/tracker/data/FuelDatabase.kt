package com.abid.fueltracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fuel.tracker.data.FuelDao
import com.fuel.tracker.data.FuelEntry

@Database(
    entities = [FuelEntry::class],
    version = 1,
    exportSchema = false
)
abstract class FuelDatabase : RoomDatabase() {

    abstract fun fuelDao(): FuelDao

    companion object {
        @Volatile
        private var INSTANCE: FuelDatabase? = null

        fun getDatabase(context: Context): FuelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FuelDatabase::class.java,
                    "fuel_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}