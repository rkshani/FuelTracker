package com.fuel.tracker.data

import androidx.room.*
import com.fuel.tracker.data.FuelEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelDao {

    @Insert
    suspend fun insertEntry(entry: FuelEntry)

    @Query("SELECT * FROM fuel_entries ORDER BY id DESC")
    fun getAllEntries(): Flow<List<FuelEntry>>

    @Query("SELECT * FROM fuel_entries ORDER BY id DESC LIMIT 1")
    suspend fun getLastEntry(): FuelEntry?

    @Update
    suspend fun updateEntry(entry: FuelEntry)

    @Delete
    suspend fun deleteEntry(entry: FuelEntry)

    @Query("SELECT * FROM fuel_entries WHERE date LIKE :month || '%'")
    fun getEntriesByMonth(month: String): Flow<List<FuelEntry>>
}
