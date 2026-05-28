package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SpaceEventRepository(private val dao: SpaceEventDao) {

    val allEventsFlow: Flow<List<SpaceEvent>> = dao.getAllEventsFlow()

    suspend fun updateReminder(id: Int, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dao.updateReminder(id, enabled)
        }
    }

    suspend fun insertEvent(event: SpaceEvent) {
        withContext(Dispatchers.IO) {
            dao.insertEvent(event)
        }
    }

    suspend fun seedIfEmpty() {
        withContext(Dispatchers.IO) {
            val count = dao.getEventsCount()
            if (count == 0) {
                val presets = listOf(
                    SpaceEvent(
                        title = "Artemis III Crewed Lunar Prep Flight",
                        type = "Rocket Launch",
                        dateString = "2026-08-15",
                        timeString = "09:45 AM UTC",
                        locationName = "Launch Pad 39B, Kennedy Space Center, Florida",
                        latitude = 28.608,
                        longitude = -80.604,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Launch+Pad+39B+Kennedy+Space+Center",
                        description = "A critical test flight for NASA's Space Launch System (SLS) booster preparing for human return to the South Pole of the Moon.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "Perseids Meteor Shower Peak Festival",
                        type = "Astronomy Festival",
                        dateString = "2026-08-12",
                        timeString = "21:00 PM Local Time",
                        locationName = "Mauna Kea Observatories, Hawaii, USA",
                        latitude = 19.821,
                        longitude = -155.468,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Mauna+Kea+Observatories+Hawaii",
                        description = "Stargazers gather at 9,000 feet for one of the brightest meteor showers of the year. Astronomy experts provide telescopes and active constellation mapping.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "Cosmic Horizons Interactive Exhibition",
                        type = "Space Exhibition",
                        dateString = "2026-06-20",
                        timeString = "10:00 AM – 18:00 PM",
                        locationName = "National Museum of Emerging Science, Tokyo, Japan",
                        latitude = 35.619,
                        longitude = 139.776,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Miraikan+Tokyo+Japan",
                        description = "Explore human habitable colony models on Mars with full digital planetarium overlays, virtual reality jetpack simulators, and deep-space telemetry visualizations.",
                        status = "Live",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "SpaceX Starship Mars Colonizer Test",
                        type = "Rocket Launch",
                        dateString = "2026-07-04",
                        timeString = "12:00 PM CST",
                        locationName = "Starbase Boca Chica, Texas, USA",
                        latitude = 25.997,
                        longitude = -97.157,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Starbase+Boca+Chica+Texas",
                        description = "Breathtaking high-altitude suborbital flight testing structural propellant transfers and stainless-steel heat shield plasma re-entry boundaries.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "Andromeda Star Photography Festival",
                        type = "Astronomy Festival",
                        dateString = "2026-09-18",
                        timeString = "18:00 PM Local Time",
                        locationName = "Atacama Desert Dark Sky Sanctuary, Chile",
                        latitude = -23.863,
                        longitude = -67.859,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Atacama+Desert+Chile",
                        description = "Join professional astrophotographers in the driest desert on Earth to capture the core of the Andromeda Galaxy and dust columns of the Milky Way with extreme clarity.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "Hubble Space Deep Field Display",
                        type = "Space Exhibition",
                        dateString = "2026-10-05",
                        timeString = "09:00 AM – 17:00 PM",
                        locationName = "National Air & Space Museum, Washington D.C.",
                        latitude = 38.888,
                        longitude = -77.020,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Smithsonian+National+Air+and+Space+Museum",
                        description = "Witness original plates, galactic expansion projections, and interactive physical scale displays celebrating 35+ years of Hubble Deep Field imagery.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "Jupiter Red Spot Alignment Stargaze",
                        type = "Astronomy Festival",
                        dateString = "2026-07-22",
                        timeString = "20:00 PM Local Time",
                        locationName = "Royal Observatory, Greenwich, London, UK",
                        latitude = 51.477,
                        longitude = -0.001,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=Royal+Observatory+Greenwich",
                        description = "A special evening constellation viewing of Jupiter as its iconic Great Red Spot aligns direct-facing to earth's observers. Includes a curated celestial history lecture.",
                        status = "Scheduled",
                        reminderEnabled = false
                    ),
                    SpaceEvent(
                        title = "ESO Cosmic Supernova Planetarium Gala",
                        type = "Space Exhibition",
                        dateString = "2026-11-12",
                        timeString = "19:30 PM",
                        locationName = "ESO Supernova Planetarium, Munich, Germany",
                        latitude = 48.261,
                        longitude = 11.671,
                        mapUrl = "https://www.google.com/maps/search/?api=1&query=ESO+Supernova+Planetarium+Garching",
                        description = "An immersive event presenting spectacular 360-degree dome projections of black hole event horizons and active telemetry from the Extremely Large Telescope project.",
                        status = "Scheduled",
                        reminderEnabled = false
                    )
                )
                dao.insertEvents(presets)
            }
        }
    }
}
