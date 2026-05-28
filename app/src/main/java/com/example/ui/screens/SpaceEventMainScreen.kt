package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SpaceEvent
import com.example.ui.theme.*
import com.example.ui.viewmodel.SpaceAlert
import com.example.ui.viewmodel.SpaceEventViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceEventMainScreen(
    viewModel: SpaceEventViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Observe StateFlow lists reactively
    val filteredEvents by viewModel.filteredEventsFlow.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedDateFilter by viewModel.selectedDateFilter.collectAsStateWithLifecycle()

    val userLat by viewModel.userLatitude.collectAsStateWithLifecycle()
    val userLng by viewModel.userLongitude.collectAsStateWithLifecycle()
    val userLocationName by viewModel.userLocationName.collectAsStateWithLifecycle()
    val maxDistanceFilterMiles by viewModel.maxDistanceFilterMiles.collectAsStateWithLifecycle()

    val selectedEvent by viewModel.selectedEvent.collectAsStateWithLifecycle()
    val alertsLog by viewModel.alertsLog.collectAsStateWithLifecycle()

    var showOriginMenu by remember { mutableStateOf(false) }
    var showTelemetryConsole by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicMidnight),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Cosmic Compass Launcher Logo",
                            tint = SpaceCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "SPACE NAVIGATOR",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CosmicMidnight,
                    titleContentColor = TextPrimary
                ),
                actions = {
                    // Alert signals bell displaying pending notification counts
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CosmicSurface)
                            .clickable { showTelemetryConsole = !showTelemetryConsole }
                            .testTag("telemetry_gala_bell_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        BadgedBox(
                            badge = {
                                if (alertsLog.isNotEmpty()) {
                                    Badge(
                                        containerColor = AlertOrange,
                                        contentColor = CosmicMidnight
                                    ) {
                                        Text(
                                            text = alertsLog.size.toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (showTelemetryConsole) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Toggle Orbit Security Logs",
                                tint = if (showTelemetryConsole) SpaceCyan else TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
        },
        containerColor = CosmicMidnight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Interlocking Vector Star Map Canvas
            SpaceEventMapCanvas(
                events = filteredEvents,
                selectedEvent = selectedEvent,
                userLat = userLat,
                userLng = userLng,
                userLocationName = userLocationName,
                onSelectEvent = { evt ->
                    viewModel.selectEvent(evt)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TextMuted.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            )

            // 2. Interactive Search Area with user tracker positioning dropdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = {
                        Text(
                            "Search events, cities, keywords...",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search Key Coordinates",
                            tint = SpaceCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear Search", tint = TextSecondary)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("event_search_field"),
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = SpaceCyan,
                        unfocusedBorderColor = TextMuted,
                        focusedContainerColor = CosmicSurface,
                        unfocusedContainerColor = CosmicSurface
                    )
                )

                // Positioning Hub dropdown picker
                Box {
                    Button(
                        onClick = { showOriginMenu = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showOriginMenu) SpaceCyan else CosmicSurface,
                            contentColor = if (showOriginMenu) NebulaViolet else SpaceCyan
                        ),
                        border = BorderStroke(1.dp, if (showOriginMenu) SpaceCyan else TextMuted),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("origin_configurator_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.MyLocation,
                                contentDescription = "Configure Tracker Coordinates Pinpoint",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Origin",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Interactive Custom Coordinates Presets Dropdown Menu
                    DropdownMenu(
                        expanded = showOriginMenu,
                        onDismissRequest = { showOriginMenu = false },
                        modifier = Modifier
                            .background(CosmicSurface)
                            .border(1.dp, SpaceCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "SET SOURCE POSITION BEACON",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = StarlightGold
                                )
                            },
                            onClick = {},
                            enabled = false
                        )

                        HorizontalDivider(color = CosmicSurfaceElevated)

                        viewModel.locationPresets.forEach { preset ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (userLocationName == preset.cityName) "📍" else "🛰️",
                                            fontSize = 12.sp
                                        )
                                        Column {
                                            Text(
                                                preset.cityName,
                                                color = if (userLocationName == preset.cityName) SpaceCyan else TextPrimary,
                                                fontWeight = if (userLocationName == preset.cityName) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                "Lat: ${preset.latitude}, Lng: ${preset.longitude}",
                                                color = TextSecondary,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.setUserLocation(preset.cityName, preset.latitude, preset.longitude)
                                    showOriginMenu = false
                                },
                                modifier = Modifier.testTag("location_preset_${preset.cityName.replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            // 3. Category selector chips + Date Timeline selection
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Event Type Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val types = listOf("All", "Rocket Launch", "Astronomy Festival", "Space Exhibition")
                    items(types) { type ->
                        val selected = selectedType == type
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setTypeFilter(type) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val icon = when (type) {
                                        "Rocket Launch" -> Icons.Default.Launch
                                        "Astronomy Festival" -> Icons.Default.Star
                                        "Space Exhibition" -> Icons.Default.Place
                                        else -> Icons.Default.Brightness5
                                    }
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Text(type, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CosmicSurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = SpaceCyan,
                                selectedLabelColor = NebulaViolet
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = TextMuted,
                                selectedBorderColor = SpaceCyan
                            ),
                            shape = CircleShape,
                            modifier = Modifier.testTag("type_chip_$type")
                        )
                    }
                }

                // Event Date Timeline Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val dateFilters = listOf("All", "June - July 2026", "August 2026", "Sept - Dec 2026")
                    items(dateFilters) { dateFilter ->
                        val selected = selectedDateFilter == dateFilter
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setDateFilter(dateFilter) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Text(dateFilter, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CosmicSurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = SpaceCyan,
                                selectedLabelColor = NebulaViolet
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = TextMuted,
                                selectedBorderColor = SpaceCyan
                            ),
                            shape = CircleShape,
                            modifier = Modifier.testTag("date_chip_$dateFilter")
                        )
                    }
                }

                // Spatial Radial Distance constraints selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Max Outer Distance:",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    val rangeMiles = listOf(0.0, 1500.0, 4000.0, 8000.0)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(rangeMiles) { miles ->
                            val isSelected = maxDistanceFilterMiles == miles
                            val labelText = if (miles == 0.0) "Global (Any Distance)" else "< ${miles.toInt()} mi"

                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) SpaceCyan.copy(alpha = 0.15f) else CosmicSurface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) SpaceCyan else TextMuted
                                ),
                                modifier = Modifier
                                    .clickable { viewModel.setMaxDistanceMiles(miles) }
                                    .testTag("distance_chip_${miles.toInt()}")
                            ) {
                                Text(
                                    text = labelText,
                                    color = if (isSelected) SpaceCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. MAIN CONTENT AREA: Combined Feed List or Alert Sliders
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Background stars animation/atmosphere behind feed
                Column {
                    // Headline total count
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STATION EVENTS LISTING (${filteredEvents.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (filteredEvents.isNotEmpty()) SpaceCyan else TextMuted
                        )

                        if (selectedEvent != null) {
                            Text(
                                "Clear Selection",
                                color = AlertOrange,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { viewModel.selectEvent(null) }
                                    .testTag("clear_selection_link")
                            )
                        }
                    }

                    if (filteredEvents.isEmpty()) {
                        // High quality empty state
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CosmicSurface.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, CosmicSurfaceElevated),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = "Cosmo explorer signal lost icon",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Orbit Out of Target Coordinates",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "No space events matched your selected filter bounds. Try broadening your distance limits or resetting search text.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        viewModel.setSearchQuery("")
                                        viewModel.setTypeFilter("All")
                                        viewModel.setDateFilter("All")
                                        viewModel.setMaxDistanceMiles(0.0)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpaceCyan)
                                ) {
                                    Text("Reset Orbital Target", color = CosmicMidnight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("space_events_list")
                        ) {
                            items(filteredEvents, key = { it.id }) { event ->
                                val isSelected = selectedEvent?.id == event.id
                                val distanceMiles = viewModel.calculateDistanceMiles(
                                    userLat, userLng, event.latitude, event.longitude
                                )

                                SpaceEventItemCard(
                                    event = event,
                                    isSelected = isSelected,
                                    distanceMiles = distanceMiles,
                                    onSelect = { viewModel.selectEvent(event) },
                                    onToggleReminder = { viewModel.toggleReminder(event) },
                                    onNavigate = { viewModel.launchGoogleMapsNavigation(context, event) }
                                )
                            }
                        }
                    }
                }

                // Expanded Telemetry Control center channel panel slider (Notification System)
                Column(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = showTelemetryConsole,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 6.dp),
                            shape = RoundedCornerShape(28.dp),
                            color = CosmicSurface,
                            border = BorderStroke(1.dp, TextMuted)
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Sensors,
                                        contentDescription = "Active satellite channel indicators",
                                        tint = SpaceCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        "COSMIC TRACKING BACKLOG",
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextPrimary,
                                        fontSize = 14.sp
                                    )
                                }

                                IconButton(
                                    onClick = { showTelemetryConsole = false },
                                    modifier = Modifier.testTag("close_telemetry_button")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Telemetry Console Logs", tint = TextSecondary)
                                }
                            }

                            Text(
                                "Live system event transmissions and local scheduled reminder alarms are cached in this encrypted terminal block below.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )

                            if (alertsLog.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Terminal secure. Alarms list is empty.", color = TextMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        "Flush Logs",
                                        color = AlertOrange,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .clickable { viewModel.clearAlertsLog() }
                                            .testTag("flush_logs_link")
                                    )
                                }

                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(alertsLog) { alert ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            color = CosmicMidnight,
                                            border = BorderStroke(1.dp, TextMuted)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        alert.title,
                                                        color = if (alert.isSystemNotification) SpaceCyan else StarlightGold,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        alert.timestamp,
                                                        color = TextMuted,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                                Text(
                                                    alert.message,
                                                    color = TextPrimary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { showTelemetryConsole = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SpaceCyan,
                                    contentColor = NebulaViolet
                                ),
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Resume Sky-Map Positioning", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun SpaceEventItemCard(
    event: SpaceEvent,
    isSelected: Boolean,
    distanceMiles: Double,
    onSelect: () -> Unit,
    onToggleReminder: () -> Unit,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColor = when (event.type) {
        "Rocket Launch" -> SpaceCyan
        "Astronomy Festival" -> StarlightGold
        else -> NebulaViolet
    }

    Surface(
        onClick = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(28.dp),
        color = CosmicSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) SpaceCyan else TextMuted
        ),
        tonalElevation = if (isSelected) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row with event badge and distance indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Categorized Capsule Badge
                Surface(
                    color = themeColor.copy(alpha = 0.15f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, themeColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val icon = when (event.type) {
                            "Rocket Launch" -> Icons.Default.Launch
                            "Astronomy Festival" -> Icons.Default.Star
                            else -> Icons.Default.Place
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = event.type.uppercase(),
                            color = themeColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Spatial Proximity Label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = "Geodesic coordinate space range indicator",
                        tint = SpaceCyan,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "${distanceMiles.toInt()} mi away",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Title and Description block
            Column {
                Text(
                    text = event.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = event.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            HorizontalDivider(color = TextMuted.copy(alpha = 0.3f))

            // Logistics panel: Calendar date, clock time, location
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = "Date Frame", tint = TextMuted, modifier = Modifier.size(12.dp))
                    Text(
                        text = "Date: ${event.dateString}",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(Icons.Default.Schedule, contentDescription = "Time Frame", tint = TextMuted, modifier = Modifier.size(12.dp))
                    Text(
                        text = event.timeString,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = "Observation Site Marker", tint = TextMuted, modifier = Modifier.size(12.dp))
                    Text(
                        text = event.locationName,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Expandable dynamic action row (Only renders in detail expanded state or by default on cards!)
            // To ensure 100% beautiful user experience, we expand actions directly when selected!
            AnimatedVisibility(
                visible = isSelected,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = SpaceCyan.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Alerts Toggler Activator
                        Button(
                            onClick = onToggleReminder,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (event.reminderEnabled) SuccessGreen.copy(alpha = 0.15f) else CosmicSurfaceElevated,
                                contentColor = if (event.reminderEnabled) SuccessGreen else TextPrimary
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (event.reminderEnabled) SuccessGreen else TextMuted
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reminder_button_${event.id}"),
                            shape = CircleShape
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (event.reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                    contentDescription = "Set space notification reminder",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (event.reminderEnabled) "Reminder Active" else "Track Reminders",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Google Maps direct launcher button
                        Button(
                            onClick = onNavigate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpaceCyan,
                                contentColor = NebulaViolet
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("navigate_button_${event.id}"),
                            shape = CircleShape
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Directions,
                                    contentDescription = "Trigger Google Maps Navigation Direction Links",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Navigate Map",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
