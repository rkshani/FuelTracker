package com.fuel.tracker.data

import com.fuel.tracker.data.FuelEntry
import kotlinx.coroutines.flow.Flow

class FuelRepository(private val fuelDao: FuelDao) {

    val allEntries: Flow<List<FuelEntry>> = fuelDao.getAllEntries()

    suspend fun insertEntry(entry: FuelEntry) {
        fuelDao.insertEntry(entry)
    }

    suspend fun getLastEntry(): FuelEntry? {
        return fuelDao.getLastEntry()
    }

    suspend fun deleteEntry(entry: FuelEntry) {
        fuelDao.deleteEntry(entry)
    }
    suspend fun updateEntry(entry: FuelEntry) {
        fuelDao.updateEntry(entry)
    }

    fun getEntriesByMonth(month: String): Flow<List<FuelEntry>> {
        return fuelDao.getEntriesByMonth(month)
    }
}