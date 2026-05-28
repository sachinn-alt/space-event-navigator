package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.SpaceEvent
import com.example.data.SpaceEventRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Simple user-custom location preset
data class LocationPreset(
    val cityName: String,
    val latitude: Double,
    val longitude: Double
)

// Active user alert item tracking
data class SpaceAlert(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isSystemNotification: Boolean = false
)

class SpaceEventViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SpaceEventRepository

    // Search & Filtering State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedType = MutableStateFlow("All") // "All", "Rocket Launch", "Astronomy Festival", "Space Exhibition"
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    private val _selectedDateFilter = MutableStateFlow("All") // "All", "This Summer", "Later in 2026"
    val selectedDateFilter: StateFlow<String> = _selectedDateFilter.asStateFlow()

    // Configurable User Custom Location
    private val _userLatitude = MutableStateFlow(38.888) // Reference: Washington DC default
    val userLatitude: StateFlow<Double> = _userLatitude.asStateFlow()

    private val _userLongitude = MutableStateFlow(-77.020)
    val userLongitude: StateFlow<Double> = _userLongitude.asStateFlow()

    private val _userLocationName = MutableStateFlow("Washington D.C., USA")
    val userLocationName: StateFlow<String> = _userLocationName.asStateFlow()

    // Range search filter in miles: 0 means "Any distance"
    private val _maxDistanceFilterMiles = MutableStateFlow(0.0)
    val maxDistanceFilterMiles: StateFlow<Double> = _maxDistanceFilterMiles.asStateFlow()

    // Canvas interactivity offsets
    val mapOffsetX = MutableStateFlow(0f)
    val mapOffsetY = MutableStateFlow(0f)
    val mapZoomScale = MutableStateFlow(1.0f)

    // Selection
    private val _selectedEvent = MutableStateFlow<SpaceEvent?>(null)
    val selectedEvent: StateFlow<SpaceEvent?> = _selectedEvent.asStateFlow()

    // Custom List of dynamic warnings / alert triggers
    private val _alertsLog = MutableStateFlow<List<SpaceAlert>>(emptyList())
    val alertsLog: StateFlow<List<SpaceAlert>> = _alertsLog.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        repository = SpaceEventRepository(db.spaceEventDao)

        // Asynchronous seed check of sample events
        viewModelScope.launch {
            repository.seedIfEmpty()
            generateInitialAlertLog()
        }
    }

    // Map presets of different cities the user can search/apply to update location
    val locationPresets = listOf(
        LocationPreset("Miami, Florida", 25.7617, -80.1918),
        LocationPreset("London, United Kingdom", 51.5074, -0.1278),
        LocationPreset("Tokyo, Japan", 35.6762, 139.6503),
        LocationPreset("San Francisco, California", 37.7749, -122.4194),
        LocationPreset("Honolulu, Hawaii", 21.3069, -157.8583),
        LocationPreset("Santiago, Chile", -33.4489, -70.6693),
        LocationPreset("Munich, Germany", 48.1351, 11.5820),
        LocationPreset("Cape Town, South Africa", -33.9249, 18.4241),
        LocationPreset("Sydney, Australia", -33.8688, 151.2093)
    )

    // Master stream of filtered/computed space events combined reactively
    val filteredEventsFlow: StateFlow<List<SpaceEvent>> = repository.allEventsFlow
        .combine(_searchQuery) { list, search ->
            if (search.isBlank()) list else {
                list.filter {
                    it.title.contains(search, ignoreCase = true) ||
                    it.locationName.contains(search, ignoreCase = true) ||
                    it.description.contains(search, ignoreCase = true)
                }
            }
        }
        .combine(_selectedType) { list, type ->
            if (type == "All") list else list.filter { it.type == type }
        }
        .combine(_selectedDateFilter) { list, dateFilter ->
            when (dateFilter) {
                "All" -> list
                "June - July 2026" -> list.filter { it.dateString.contains("-06-") || it.dateString.contains("-07-") }
                "August 2026" -> list.filter { it.dateString.contains("-08-") }
                "Sept - Dec 2026" -> list.filter {
                    it.dateString.contains("-09-") || it.dateString.contains("-10-") ||
                    it.dateString.contains("-11-") || it.dateString.contains("-12-")
                }
                else -> list
            }
        }
        .combine(combine(_userLatitude, _userLongitude, _maxDistanceFilterMiles) { lat, lng, maxDist -> Triple(lat, lng, maxDist) }) { list, triple ->
            val userLat = triple.first
            val userLng = triple.second
            val maxDist = triple.third

            if (maxDist <= 0) {
                list // Skip spatial distance filter
            } else {
                list.filter { event ->
                    calculateDistanceMiles(userLat, userLng, event.latitude, event.longitude) <= maxDist
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        // If query matches a location preset name exactly or partially, we can alert or suggest setting it.
        val matchedPreset = locationPresets.firstOrNull { it.cityName.contains(query, ignoreCase = true) }
        if (matchedPreset != null) {
            setUserLocation(matchedPreset.cityName, matchedPreset.latitude, matchedPreset.longitude)
        }
    }

    fun setTypeFilter(type: String) {
        _selectedType.value = type
    }

    fun setDateFilter(filter: String) {
        _selectedDateFilter.value = filter
    }

    fun setMaxDistanceMiles(miles: Double) {
        _maxDistanceFilterMiles.value = miles
    }

    fun setUserLocation(name: String, latitude: Double, longitude: Double) {
        _userLatitude.value = latitude
        _userLongitude.value = longitude
        _userLocationName.value = name
        addStripeAlert(
            title = "Origin Position Synced",
            message = "Your tracking location is now updated to $name (Lat: ${String.format("%.3f", latitude)}, Lng: ${String.format("%.3f", longitude)}). Proximity ranges recalculated."
        )
    }

    // Selects an event and centers the vector map on the event's coordinates
    fun selectEvent(event: SpaceEvent?) {
        _selectedEvent.value = event
        if (event != null) {
            // Center map on the coordinates
            // We translate coordinates to our grid canvas.
            // When we select, reset panning offset relative to center coordinates.
            mapOffsetX.value = 0f
            mapOffsetY.value = 0f
            mapZoomScale.value = 1.2f
        }
    }

    fun toggleReminder(event: SpaceEvent) {
        val newStatus = !event.reminderEnabled
        viewModelScope.launch {
            repository.updateReminder(event.id, newStatus)
            // Re-sync selection detail state
            if (_selectedEvent.value?.id == event.id) {
                _selectedEvent.value = _selectedEvent.value?.copy(reminderEnabled = newStatus)
            }

            // Create notification alert
            val eventTypeLabel = when (event.type) {
                "Rocket Launch" -> "🚀 Core Ignition Reminder"
                "Astronomy Festival" -> "✨ Dark Sky Reminder"
                else -> "🏛️ Cosmic Exhibition Reminder"
            }

            val titleText = if (newStatus) "Reminder Activated!" else "Reminder Removed"
            val bodyText = if (newStatus) {
                "You will receive solar signal alerts 2 hours prior to '$titleText' scheduled for ${event.dateString} at ${event.timeString}."
            } else {
                "Alert notifications cancelled for '${event.title}'."
            }

            addStripeAlert(
                title = "$eventTypeLabel: $titleText",
                message = "$bodyText (Logged at: Location coordinates verified)."
            )
        }
    }

    // Google Maps Intent navigation handler
    fun launchGoogleMapsNavigation(context: Context, event: SpaceEvent) {
        try {
            val intentUri = Uri.parse(event.mapUrl)
            val mapIntent = Intent(Intent.ACTION_VIEW, intentUri)
            mapIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(mapIntent)
            addStripeAlert(
                title = "Maps Navigation Triggered",
                message = "Opening navigation directions to ${event.locationName} via Google Maps External Link."
            )
        } catch (e: Exception) {
            // Fallback web search in case of missing package installer
            val fallbackSearch = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(event.locationName)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackSearch))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            Toast.makeText(context, "Redirecting via web dashboard...", Toast.LENGTH_SHORT).show()
        }
    }

    // Great circle calculation (Haversine formula) in miles
    fun calculateDistanceMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 3958.8 // Radius of Earth in Miles
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    // Generates initial logs for space alerts list
    private fun generateInitialAlertLog() {
        _alertsLog.value = listOf(
            SpaceAlert(
                id = "1",
                title = "🚀 SpaceX Super Heavy Reschedule",
                message = "Starship flight path vector optimization complete. Launch window moved to July 4th for maximum morning solar angles.",
                timestamp = "Just Now",
                isSystemNotification = true
            ),
            SpaceAlert(
                id = "2",
                title = "☄️ Perseids Stargaze Clearing",
                message = "Weather forecast predicts 95% deep cloud clearance near Mauna Kea Summit on August 12-13. Ideal photography conditions.",
                timestamp = "1 Hour Ago"
            ),
            SpaceAlert(
                id = "3",
                title = "✨ System Initialization",
                message = "Orbits updated with 8 major upcoming cosmic activities. Proximity calculation engine active.",
                timestamp = "System Setup"
            )
        )
    }

    fun addStripeAlert(title: String, message: String) {
        val newAlert = SpaceAlert(
            id = System.currentTimeMillis().toString(),
            title = title,
            message = message,
            timestamp = "Just Now"
        )
        _alertsLog.value = listOf(newAlert) + _alertsLog.value
    }

    fun clearAlertsLog() {
        _alertsLog.value = emptyList()
    }
}
