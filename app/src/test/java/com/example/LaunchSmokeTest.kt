package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.astro.VedicEphemeris
import com.example.firebase.KundaliChart
import com.example.ui.components.NativeSegmentedPillBar
import com.example.ui.components.StarfieldBackground
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.JyotishVedaTheme
import com.example.viewmodel.AiLoadState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchSmokeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `starfield handles zero size without crashing`() {
        composeTestRule.setContent {
            JyotishVedaTheme {
                StarfieldBackground(modifier = Modifier.size(0.dp)) {
                    Box(modifier = Modifier.size(0.dp))
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `home screen and segmented control compose cleanly`() {
        val panchang = VedicEphemeris.computePanchangNow()
        val events = VedicEphemeris.computeUpcomingCosmicEvents()
        val kundali = VedicEphemeris.computeKundali(KundaliChart(id = "t1", name = "Test Chart"))
        composeTestRule.setContent {
            JyotishVedaTheme {
                StarfieldBackground {
                    HomeScreen(
                        displayName = "Test User",
                        activeKundali = kundali,
                        panchang = panchang,
                        selectedSignIndex = 0,
                        horoscopeState = AiLoadState.Idle,
                        upcomingEvents = events,
                        onSelectSign = {},
                        onRefreshHoroscope = {},
                        onSaveHoroscope = {},
                        onScheduleEventAlert = {},
                        onNavigateToKundali = {},
                        onNavigateToGuruji = {},
                        onNavigateToTools = {},
                        onNavigateToTarot = {},
                        contentPadding = PaddingValues(0.dp)
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot()
    }

    @Test
    fun `segmented pill bar composes cleanly`() {
        composeTestRule.setContent {
            JyotishVedaTheme {
                NativeSegmentedPillBar(
                    options = listOf("Birth Chart", "Transit (Gochar)"),
                    selectedIndex = 0,
                    onSelect = {}
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `main activity onCreate does not crash`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        controller.get()
        controller.pause().stop().destroy()
    }
}
