package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SpaceEventDao {
    @Query("SELECT * FROM space_events ORDER BY dateString ASC")
    fun getAllEventsFlow(): Flow<List<SpaceEvent>>

    @Query("SELECT * FROM space_events ORDER BY dateString ASC")
    suspend fun getAllEvents(): List<SpaceEvent>

    @Query("SELECT * FROM space_events WHERE id = :id")
    fun getEventById(id: Int): Flow<SpaceEvent?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SpaceEvent)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<SpaceEvent>)

    @Query("UPDATE space_events SET reminderEnabled = :enabled WHERE id = :id")
    suspend fun updateReminder(id: Int, enabled: Boolean)

    @Query("SELECT COUNT(*) FROM space_events")
    suspend fun getEventsCount(): Int

    @Delete
    suspend fun deleteEvent(event: SpaceEvent)
}
