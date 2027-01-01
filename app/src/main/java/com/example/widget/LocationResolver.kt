package com.example.widget

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import java.util.TimeZone

data class GeoPoint(val latitude: Double, val longitude: Double)

object LocationResolver {
    fun resolve(context: Context): GeoPoint {
        lastKnown(context)?.let { return it }
        return fromTimeZone(TimeZone.getDefault().id)
    }

    fun lastKnown(context: Context): GeoPoint? {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return null
        val manager = context.applicationContext.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        for (provider in providers) {
            val location = try {
                manager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            } catch (_: Throwable) {
                null
            }
            if (location != null) {
                return GeoPoint(location.latitude, location.longitude)
            }
        }
        return null
    }

    fun fromTimeZone(timeZoneId: String): GeoPoint {
        return TIMEZONE_POINTS[timeZoneId] ?: TIMEZONE_POINTS.entries
            .firstOrNull { timeZoneId.startsWith(it.key.substringBefore('/')) }
            ?.value
            ?: GeoPoint(20.0, 0.0)
    }

    private val TIMEZONE_POINTS = mapOf(
        "Pacific/Honolulu" to GeoPoint(21.3, -157.8),
        "America/Anchorage" to GeoPoint(61.2, -149.9),
        "America/Los_Angeles" to GeoPoint(34.05, -118.24),
        "America/Denver" to GeoPoint(39.74, -104.99),
        "America/Chicago" to GeoPoint(41.88, -87.63),
        "America/New_York" to GeoPoint(40.71, -74.01),
        "America/Sao_Paulo" to GeoPoint(-23.55, -46.63),
        "Atlantic/Reykjavik" to GeoPoint(64.15, -21.94),
        "Europe/London" to GeoPoint(51.51, -0.13),
        "Europe/Paris" to GeoPoint(48.86, 2.35),
        "Europe/Berlin" to GeoPoint(52.52, 13.41),
        "Europe/Moscow" to GeoPoint(55.76, 37.62),
        "Africa/Cairo" to GeoPoint(30.04, 31.24),
        "Africa/Johannesburg" to GeoPoint(-26.20, 28.04),
        "Asia/Dubai" to GeoPoint(25.20, 55.27),
        "Asia/Kolkata" to GeoPoint(28.61, 77.21),
        "Asia/Calcutta" to GeoPoint(28.61, 77.21),
        "Asia/Dhaka" to GeoPoint(23.81, 90.41),
        "Asia/Bangkok" to GeoPoint(13.76, 100.50),
        "Asia/Shanghai" to GeoPoint(31.23, 121.47),
        "Asia/Tokyo" to GeoPoint(35.68, 139.69),
        "Asia/Seoul" to GeoPoint(37.57, 126.98),
        "Australia/Sydney" to GeoPoint(-33.87, 151.21),
        "Pacific/Auckland" to GeoPoint(-36.85, 174.76),
        "UTC" to GeoPoint(51.51, -0.13)
    )
}
