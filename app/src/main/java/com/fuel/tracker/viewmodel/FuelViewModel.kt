package com.fuel.tracker.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abid.fueltracker.data.FuelDatabase
import com.fuel.tracker.data.FuelEntry
import com.fuel.tracker.data.FuelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FuelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FuelRepository
    val allEntries: StateFlow<List<FuelEntry>>
        get() = _allEntries

    private val _allEntries = MutableStateFlow<List<FuelEntry>>(emptyList())

    init {
        val fuelDao = FuelDatabase.getDatabase(application).fuelDao()
        repository = FuelRepository(fuelDao)

        viewModelScope.launch {
            repository.allEntries.collect { entries ->
                _allEntries.value = entries
            }
        }
    }

    fun addEntry(
        odometerReading: Double,
        pricePerLitre: Double,
        litres: Double
    ) {
        viewModelScope.launch {
            val lastEntry = repository.getLastEntry()

            // Date format
            val dateFormat = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            // Mileage calculate karein
            val calculatedMileage = if (lastEntry != null) {
                val distance = odometerReading - lastEntry.odometerReading
                if (distance > 0 && litres > 0) {
                    distance / litres
                } else 0.0
            } else 0.0

            // Total cost
            val totalCost = litres * pricePerLitre

            val newEntry = FuelEntry(
                date = currentDate,
                odometerReading = odometerReading,
                pricePerLitre = pricePerLitre,
                litres = litres,
                calculatedMileage = calculatedMileage,
                totalCost = totalCost
            )

            repository.insertEntry(newEntry)
        }
    }

    fun deleteEntry(entry: FuelEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }


    fun updateEntry(entry: FuelEntry) {
        viewModelScope.launch {
            repository.updateEntry(entry) // Make sure repository has update function
        }
    }



    // Monthly total calculate karein
    fun getCurrentMonthTotal(): Double {
        val currentMonth = SimpleDateFormat("MMM-yyyy", Locale.getDefault()).format(Date())
        return _allEntries.value
            .filter { it.date.contains(currentMonth) }
            .sumOf { it.totalCost }
    }
}
