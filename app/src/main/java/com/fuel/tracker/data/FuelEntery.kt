package com.fuel.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fuel_entries")
data class FuelEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val date: String,              // "14-Nov-2025"
    val odometerReading: Double,      // 45350
    val pricePerLitre: Double,     // 280.0
    val litres: Double,            // 25.0
    val calculatedMileage: Double, // 14.0 km/L
    val totalCost: Double          // 7000.0
)