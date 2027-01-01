package com.example.widget

import kotlin.math.cos
import kotlin.math.roundToInt

data class MoonSnapshot(
    val phaseName: String,
    val illuminationPercent: Int,
    val ageDays: Double
)

object MoonPhase {
    private const val SYNODIC_MONTH = 29.530588853
    // Known new moon: 2000-01-06 18:14 UTC
    private const val KNOWN_NEW_MOON_JULIAN = 2451550.1

    fun snapshot(timeMillis: Long = System.currentTimeMillis()): MoonSnapshot {
        val age = ageDays(timeMillis)
        val illumination = illuminationPercent(age)
        return MoonSnapshot(phaseName(age), illumination, age)
    }

    fun ageDays(timeMillis: Long): Double {
        val julian = timeMillis / 86400000.0 + 2440587.5
        var age = (julian - KNOWN_NEW_MOON_JULIAN) % SYNODIC_MONTH
        if (age < 0) age += SYNODIC_MONTH
        return age
    }

    fun illuminationPercent(ageDays: Double): Int {
        val phase = (ageDays / SYNODIC_MONTH) * 2.0 * Math.PI
        val illumination = (1.0 - cos(phase)) / 2.0
        return (illumination * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun phaseName(ageDays: Double): String {
        val day = ageDays
        return when {
            day < 1.84566 -> "NEW MOON"
            day < 5.53699 -> "WAXING CRESCENT"
            day < 9.22831 -> "FIRST QUARTER"
            day < 12.91963 -> "WAXING GIBBOUS"
            day < 16.61096 -> "FULL MOON"
            day < 20.30228 -> "WANING GIBBOUS"
            day < 23.99361 -> "LAST QUARTER"
            day < 27.68493 -> "WANING CRESCENT"
            else -> "NEW MOON"
        }
    }
}
