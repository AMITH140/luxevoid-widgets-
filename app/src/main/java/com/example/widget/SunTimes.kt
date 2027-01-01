package com.example.widget

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class SunSnapshot(
    val sunriseLabel: String,
    val sunsetLabel: String
)

object SunTimes {
    fun snapshot(
        latitude: Double,
        longitude: Double,
        timeMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): SunSnapshot {
        val calendar = Calendar.getInstance(timeZone).apply { this.timeInMillis = timeMillis }
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val sunrise = eventMinutes(latitude, longitude, dayOfYear, sunrise = true, timeZone, calendar)
        val sunset = eventMinutes(latitude, longitude, dayOfYear, sunrise = false, timeZone, calendar)
        return SunSnapshot(formatMinutes(sunrise), formatMinutes(sunset))
    }

    fun formatMinutes(minutesFromMidnight: Int?): String {
        if (minutesFromMidnight == null) return "--:--"
        val normalized = ((minutesFromMidnight % 1440) + 1440) % 1440
        val hour24 = normalized / 60
        val minute = normalized % 60
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm)
    }

    private fun eventMinutes(
        latitude: Double,
        longitude: Double,
        dayOfYear: Int,
        sunrise: Boolean,
        timeZone: TimeZone,
        calendar: Calendar
    ): Int? {
        val lngHour = longitude / 15.0
        val t = if (sunrise) {
            dayOfYear + ((6 - lngHour) / 24.0)
        } else {
            dayOfYear + ((18 - lngHour) / 24.0)
        }
        val m = (0.9856 * t) - 3.289
        var l = m + (1.916 * sin(Math.toRadians(m))) + (0.020 * sin(Math.toRadians(2 * m))) + 282.634
        l = normalizeDegrees(l)
        var ra = Math.toDegrees(atan(0.91764 * tan(Math.toRadians(l))))
        ra = normalizeDegrees(ra)
        val lQuad = kotlin.math.floor(l / 90.0) * 90.0
        val raQuad = kotlin.math.floor(ra / 90.0) * 90.0
        ra = (ra + (lQuad - raQuad)) / 15.0
        val sinDec = 0.39782 * sin(Math.toRadians(l))
        val cosDec = cos(asin(sinDec))
        val zenith = 90.833
        val cosH = (cos(Math.toRadians(zenith)) - (sinDec * sin(Math.toRadians(latitude)))) /
            (cosDec * cos(Math.toRadians(latitude)))
        if (cosH > 1 || cosH < -1) return null
        val h = if (sunrise) {
            360.0 - Math.toDegrees(acos(cosH))
        } else {
            Math.toDegrees(acos(cosH))
        } / 15.0
        val localMean = h + ra - (0.06571 * t) - 6.622
        var utcHours = localMean - lngHour
        utcHours = ((utcHours % 24) + 24) % 24
        val offsetHours = timeZone.getOffset(calendar.timeInMillis) / 3600000.0
        var localHours = utcHours + offsetHours
        localHours = ((localHours % 24) + 24) % 24
        return (localHours * 60.0).toInt()
    }

    private fun atan(value: Double): Double = kotlin.math.atan(value)

    private fun normalizeDegrees(value: Double): Double {
        var result = value % 360.0
        if (result < 0) result += 360.0
        return result
    }
}
