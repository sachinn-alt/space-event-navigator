package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.SpaceEvent
import com.example.ui.screens.SpaceEventItemCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockEvent = SpaceEvent(
        id = 1,
        title = "Apollo Flight Anniversary",
        type = "Space Exhibition",
        dateString = "2026-07-20",
        timeString = "14:00 EST",
        locationName = "Space Center Houston, TX",
        latitude = 29.560,
        longitude = -95.097,
        mapUrl = "",
        description = "Celebrating the legacy of the Apollo moon landings with original historical artifacts and rocket tours.",
        status = "Scheduled",
        reminderEnabled = true
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        SpaceEventItemCard(
            event = mockEvent,
            isSelected = true,
            distanceMiles = 340.0,
            onSelect = {},
            onToggleReminder = {},
            onNavigate = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
