package io.github.hammer1900.stumpery.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.NightMode
import io.github.hammer1900.stumpery.record.Ladder
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.TankState
import io.github.hammer1900.stumpery.ui.theme.StumperyTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/**
 * Home only, four goldens. Paparazzi renders through LayoutLib on the JVM; a green golden is not
 * proof of what a phone shows, so one device pass is still required before a release.
 */
class HomeScreenshotTest {
    private val device = DeviceConfig.NEXUS_5.copy(softButtons = false)

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = device,
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    @Test
    fun `360 light font one`() {
        paparazzi.unsafeUpdateConfig(
            deviceConfig = device.copy(
                screenWidth = 1080,
                screenHeight = 2400,
                xdpi = 480,
                ydpi = 480,
                density = Density.XXHIGH,
                fontScale = 1f,
                nightMode = NightMode.NOTNIGHT,
            ),
        )
        paparazzi.snapshot(name = "home_360_light") {
            StumperyTheme(darkTheme = false) {
                HomeScreen(state(listOf(50, 35, 20)), onRecordSlip = {})
            }
        }
    }

    @Test
    fun `320 dark font two`() {
        paparazzi.unsafeUpdateConfig(
            deviceConfig = device.copy(
                screenWidth = 960,
                screenHeight = 3000,
                xdpi = 480,
                ydpi = 480,
                density = Density.XXHIGH,
                fontScale = 2f,
                nightMode = NightMode.NIGHT,
            ),
        )
        paparazzi.snapshot(name = "home_320_dark_font2") {
            StumperyTheme(darkTheme = true) {
                HomeScreen(state(listOf(8, 9, 10)), onRecordSlip = {})
            }
        }
    }

    @Test
    fun `split with one tank empty`() {
        paparazzi.unsafeUpdateConfig(
            deviceConfig = device.copy(
                screenWidth = 1080,
                screenHeight = 2400,
                xdpi = 480,
                ydpi = 480,
                density = Density.XXHIGH,
                fontScale = 1f,
                nightMode = NightMode.NOTNIGHT,
            ),
        )
        paparazzi.snapshot(name = "home_split_one_empty") {
            StumperyTheme(darkTheme = false) {
                HomeScreen(state(listOf(0, 30, 30)), onRecordSlip = {})
            }
        }
    }

    @Test
    fun `all tanks empty`() {
        paparazzi.unsafeUpdateConfig(
            deviceConfig = device.copy(
                screenWidth = 1080,
                screenHeight = 2400,
                xdpi = 480,
                ydpi = 480,
                density = Density.XXHIGH,
                fontScale = 1f,
                nightMode = NightMode.NOTNIGHT,
            ),
        )
        paparazzi.snapshot(name = "home_all_empty") {
            StumperyTheme(darkTheme = false) {
                HomeScreen(state(listOf(0, 0, 0)), onRecordSlip = {})
            }
        }
    }

    private fun state(days: List<Int>): ReplayResult {
        val mean = days.average()
        val rank = Ladder.rankForMean(mean)
        return ReplayResult(
            vesselId = "vessel",
            mode = if (days.size == 1) Mode.TOGETHER else Mode.SPLIT,
            setupDate = LocalDate.of(2026, 1, 1),
            today = LocalDate.of(2026, 2, 13),
            tanks = days.mapIndexed { index, value ->
                TankState(index, listOf("Mornings", "Evenings", "Nights")[index], value)
            },
            mean = mean,
            rank = rank,
            fill = Ladder.fill(mean, rank),
            slips = emptyList(),
        )
    }
}
