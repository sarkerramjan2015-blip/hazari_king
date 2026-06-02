package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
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
@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel7Pro)
class HazariScreenshotTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun testHazariScreen() {
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.lobby.HazariLobbyScreen()
            }
        }
        composeTestRule.onRoot().captureRoboImage()
    }
}
