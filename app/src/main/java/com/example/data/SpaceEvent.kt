package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "space_events")
data class SpaceEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val type: String, // "Rocket Launch", "Astronomy Festival", "Space Exhibition"
    val dateString: String, // "2026-08-15"
    val timeString: String, // "09:45 AM UTC"
    val locationName: String, // e.g., "Kennedy Space Center, FL"
    val latitude: Double, // for map position mapping (-90 to +90)
    val longitude: Double, // for map position mapping (-180 to +180)
    val mapUrl: String, // URL to trigger Google Maps Navigation intent
    val status: String, // "Scheduled", "Live", "Postponed", "Completed"
    val reminderEnabled: Boolean = false, // Set toggled alerts
    val imageUrl: String? = null // Optional image placeholder indicator
)
