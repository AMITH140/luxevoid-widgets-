package com.example.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetLogicTest {

    @Test
    fun batteryPercentUsesScale() {
        assertEquals(82, BatteryStats.percent(82, 100, -1))
        assertEquals(50, BatteryStats.percent(50, 100, 10))
        assertEquals(41, BatteryStats.percent(-1, 0, 41))
        assertEquals(0, BatteryStats.percent(-1, 0, -1))
    }

    @Test
    fun batteryRemainingLabel() {
        assertEquals("5H 28M", BatteryStats.remainingLabel(82, charging = false))
        assertEquals("0H 36M", BatteryStats.remainingLabel(82, charging = true))
    }

    @Test
    fun moonPhaseNamesCoverCycle() {
        assertEquals("NEW MOON", MoonPhase.phaseName(0.2))
        assertEquals("WAXING CRESCENT", MoonPhase.phaseName(3.0))
        assertEquals("FIRST QUARTER", MoonPhase.phaseName(7.0))
        assertEquals("FULL MOON", MoonPhase.phaseName(14.8))
        assertEquals("WANING CRESCENT", MoonPhase.phaseName(26.0))
        val illumination = MoonPhase.illuminationPercent(14.76)
        assertTrue(illumination in 90..100)
    }

    @Test
    fun sunTimesFormatAndCompute() {
        assertEquals("06:24 AM", SunTimes.formatMinutes(6 * 60 + 24))
        assertEquals("07:42 PM", SunTimes.formatMinutes(19 * 60 + 42))
        val snapshot = SunTimes.snapshot(
            latitude = 28.61,
            longitude = 77.21,
            timeMillis = 1_704_067_200_000L, // 2024-01-01
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        )
        assertTrue(snapshot.sunriseLabel.contains("AM"))
        assertTrue(snapshot.sunsetLabel.contains("PM"))
    }

    @Test
    fun weatherParserReadsOpenMeteoPayload() {
        val json = """
            {
              "current": {
                "temperature_2m": 27.6,
                "apparent_temperature": 29.2,
                "weather_code": 2
              },
              "daily": {
                "temperature_2m_max": [31.1],
                "temperature_2m_min": [22.4]
              }
            }
        """.trimIndent()
        val snapshot = WeatherRepository.parse(json, fetchedAtMillis = 10L)
        assertEquals(28, snapshot.temperatureC)
        assertEquals(29, snapshot.feelsLikeC)
        assertEquals(31, snapshot.highC)
        assertEquals(22, snapshot.lowC)
        assertEquals("PARTLY CLOUDY", snapshot.condition)
    }

    @Test
    fun musicProgressAndTimeFormat() {
        val snapshot = MusicSnapshot("A", "B", true, 84_000L, 275_000L)
        assertEquals(30, snapshot.progressPercent)
        assertEquals("1:24", MusicWidgetState.formatTime(84_000L))
        assertEquals("4:35", MusicWidgetState.formatTime(275_000L))
        assertEquals("0:00", MusicWidgetState.formatTime(0L))
    }

    @Test
    fun storageAndMemoryPercents() {
        val storage = DeviceStats.storageFromBytes(128L * 1024 * 1024 * 1024, 64L * 1024 * 1024 * 1024)
        assertEquals(64, storage.usedGb)
        assertEquals(128, storage.totalGb)
        assertEquals(50, storage.percent)
        val memory = DeviceStats.memoryFromBytes(8L * 1024 * 1024 * 1024, 4L * 1024 * 1024 * 1024)
        assertEquals(50, memory.percent)
    }
}
