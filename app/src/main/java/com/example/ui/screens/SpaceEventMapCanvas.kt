package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpaceEvent
import com.example.ui.theme.*
import kotlin.math.sqrt

@Composable
fun SpaceEventMapCanvas(
    events: List<SpaceEvent>,
    selectedEvent: SpaceEvent?,
    userLat: Double,
    userLng: Double,
    userLocationName: String,
    onSelectEvent: (SpaceEvent?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Zoom and pan coordinate offsets
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MapGridDark)
            .testTag("interactive_map_container")
    ) {
        // High-fidelity Space Radar/Tracking Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.6f, 3.5f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .pointerInput(events) {
                    detectTapGestures { tapOffset ->
                        // Calculate which marker is clicked
                        val canvasWidth = size.width.toFloat()
                        val canvasHeight = size.height.toFloat()

                        var clickedEvent: SpaceEvent? = null
                        var minDistance = 100f // Swipe/Touch capture tolerance in pixels

                        events.forEach { event ->
                            // Translate event Lat/Long to screen position
                            val mapX = (((event.longitude + 180) / 360f) * canvasWidth).toFloat()
                            val mapY = (((90 - event.latitude) / 180f) * canvasHeight).toFloat()

                            // Incorporate pan & zoom scale
                            val cx = canvasWidth / 2f
                            val cy = canvasHeight / 2f
                            val screenX = ((mapX - cx) * scale) + cx + offsetX
                            val screenY = ((mapY - cy) * scale) + cy + offsetY

                            val dist = sqrt((tapOffset.x - screenX) * (tapOffset.x - screenX) + (tapOffset.y - screenY) * (tapOffset.y - screenY))
                            if (dist < minDistance) {
                                clickedEvent = event
                                minDistance = dist
                            }
                        }

                        onSelectEvent(clickedEvent)
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // --- DRAW AMBIENT STELLAR PARALLAX PATTERN ---
            // Faint vector stars to give a gorgeous cosmic radar sky vibe
            val starGridSpacing = 40f
            for (x in 0..10) {
                for (y in 0..6) {
                    val starX = (x * starGridSpacing * 3f) + (offsetX * 0.12f)
                    val starY = (y * starGridSpacing * 3f) + (offsetY * 0.12f)
                    // Wrap around
                    val drawX = (starX % w + w) % w
                    val drawY = (starY % h + h) % h
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = 1.5f,
                        center = Offset(drawX, drawY)
                    )
                }
            }

            // --- DRAW LONGITUDE & LATITUDE RADAR RADIAL LINES ---
            // Draw a futuristic tracking network representing earth coordinates
            val gridColor = TextMuted.copy(alpha = 0.15f)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)

            // Horizontal latitude lines
            for (i in -4..4) {
                val gridY = cy + (i * 35f * scale) + offsetY
                if (gridY in 0f..h) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gridY),
                        end = Offset(w, gridY),
                        strokeWidth = 1f,
                        pathEffect = dashEffect
                    )
                }
            }

            // Vertical longitude lines
            for (i in -6..6) {
                val gridX = cx + (i * 45f * scale) + offsetX
                if (gridX in 0f..w) {
                    drawLine(
                        color = gridColor,
                        start = Offset(gridX, 0f),
                        end = Offset(gridX, h),
                        strokeWidth = 1f,
                        pathEffect = dashEffect
                    )
                }
            }

            // --- DRAW FAINT CONTINENTAL ANCHOR CIRCLES ---
            // Adds stylized anchor hubs to make the schematic world map obvious
            val earthAnchorColor = TextSecondary.copy(alpha = 0.08f)
            // Major continent approximations on layout
            val continentAnchors = listOf(
                Offset(cx - 100f, cy - 20f), // North America
                Offset(cx - 60f, cy + 40f),  // South America
                Offset(cx + 20f, cy - 10f),  // Europe
                Offset(cx + 110f, cy - 20f), // Asia
                Offset(cx + 30f, cy + 50f),  // Africa
                Offset(cx + 140f, cy + 60f)  // Australia
            )
            continentAnchors.forEach { anchor ->
                val ax = ((anchor.x - cx) * scale) + cx + offsetX
                val ay = ((anchor.y - cy) * scale) + cy + offsetY
                drawCircle(
                    color = earthAnchorColor,
                    radius = 36f * scale,
                    center = Offset(ax, ay),
                    style = Stroke(width = 1.5f)
                )
            }

            // --- DRAW LINKING ORBITAL TELEMETRY ARC ---
            // Faint orbital ellipse spanning from Cape Canaveral across Atlantic to Munich
            val p1_x = cx + (((-80.604f + 180f) / 360f) * w - cx) * scale + offsetX
            val p1_y = cy + (((90f - 28.608f) / 180f) * h - cy) * scale + offsetY
            val p2_x = cx + (((11.671f + 180f) / 360f) * w - cx) * scale + offsetX
            val p2_y = cy + (((90f - 48.261f) / 180f) * h - cy) * scale + offsetY

            drawLine(
                color = NebulaViolet.copy(alpha = 0.15f),
                start = Offset(p1_x, p1_y),
                end = Offset(p2_x, p2_y),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 10f), 0f)
            )

            // --- DRAW EVENT LOCATIONS ---
            events.forEach { event ->
                val mapX = (((event.longitude + 180) / 360f) * w).toFloat()
                val mapY = (((90 - event.latitude) / 180f) * h).toFloat()

                val screenX = ((mapX - cx) * scale) + cx + offsetX
                val screenY = ((mapY - cy) * scale) + cy + offsetY

                val isThisSelected = (selectedEvent?.id == event.id)

                // Skip drawing if coordinates are completely out of viewport
                if (screenX in -50f..(w + 50f) && screenY in -50f..(h + 50f)) {
                    val themeColor = when (event.type) {
                        "Rocket Launch" -> SpaceCyan
                        "Astronomy Festival" -> StarlightGold
                        else -> NebulaViolet
                    }

                    // Outer pulse boundary
                    val alphaPulse = if (isThisSelected) 0.5f else 0.25f
                    drawCircle(
                        color = themeColor.copy(alpha = alphaPulse),
                        radius = (if (isThisSelected) 16f else 10f) * scale,
                        center = Offset(screenX, screenY),
                        style = Stroke(width = 2f)
                    )

                    // Core marker pinpoint
                    val innerRadius = (if (isThisSelected) 6f else 4.5f) * scale
                    drawCircle(
                        color = themeColor,
                        radius = innerRadius,
                        center = Offset(screenX, screenY)
                    )

                    // Draw targeted reticle cross if selected
                    if (isThisSelected) {
                        val len = 14f * scale
                        drawLine(
                            color = SpaceCyan,
                            start = Offset(screenX - len, screenY),
                            end = Offset(screenX + len, screenY),
                            strokeWidth = 1.5f * scale
                        )
                        drawLine(
                            color = SpaceCyan,
                            start = Offset(screenX, screenY - len),
                            end = Offset(screenX, screenY + len),
                            strokeWidth = 1.5f * scale
                        )

                        // Float text above targeted indicator
                        val textLayoutResult = textMeasurer.measure(
                            text = event.title.take(18) + if (event.title.length > 18) ".." else "",
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        drawContext.canvas.save()
                        drawText(
                            textLayoutResult = textLayoutResult,
                            topLeft = Offset(screenX - textLayoutResult.size.width / 2f, screenY - 24f * scale)
                        )
                        drawContext.canvas.restore()
                    }
                }
            }

            // --- DRAW USER'S LIVE POSITION TRACKING BEACON ---
            // Pulsing gold beacon showing user selected origin
            val userMapX = (((userLng + 180) / 360f) * w).toFloat()
            val userMapY = (((90 - userLat) / 180f) * h).toFloat()
            val userX = ((userMapX - cx) * scale) + cx + offsetX
            val userY = ((userMapY - cy) * scale) + cy + offsetY

            if (userX in 0f..w && userY in 0f..h) {
                // Pulsing outer bounds
                drawCircle(
                    color = StarlightGold.copy(alpha = 0.3f),
                    radius = 22f * scale,
                    center = Offset(userX, userY),
                    style = Stroke(width = 1f)
                )
                // Center pin
                drawCircle(
                    color = StarlightGold,
                    radius = 5f * scale,
                    center = Offset(userX, userY)
                )

                // Target text tag
                val tagLayout = textMeasurer.measure(
                    text = "📍 Your Position",
                    style = TextStyle(
                        color = StarlightGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                )
                drawText(
                    textLayoutResult = tagLayout,
                    topLeft = Offset(userX - tagLayout.size.width / 2f, userY + 8f * scale)
                )
            }
        }

        // --- MAP CONTROLS FLOATING OVERLAY PANEL ---
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FloatingActionButton(
                onClick = { scale = (scale + 0.3f).coerceAtMost(3.5f) },
                containerColor = CosmicSurface.copy(alpha = 0.85f),
                contentColor = SpaceCyan,
                modifier = Modifier.size(36.dp),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Zoom In Map",
                    modifier = Modifier.size(18.dp)
                )
            }

            FloatingActionButton(
                onClick = { scale = (scale - 0.3f).coerceAtLeast(0.6f) },
                containerColor = CosmicSurface.copy(alpha = 0.85f),
                contentColor = SpaceCyan,
                modifier = Modifier.size(36.dp),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Zoom Out Map",
                    modifier = Modifier.size(18.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    offsetX = 0f
                    offsetY = 0f
                    scale = 1f
                },
                containerColor = CosmicSurface.copy(alpha = 0.85f),
                contentColor = TextPrimary,
                modifier = Modifier.size(36.dp),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Reset Map Coordinates",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Faint bottom status tag showing active origin location coordinates
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            color = CosmicMidnight.copy(alpha = 0.75f),
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(SuccessGreen, CircleShape)
                )
                Text(
                    text = "Pos: $userLocationName",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
