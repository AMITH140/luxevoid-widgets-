package com.example.widget

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlin.math.max
import kotlin.math.roundToInt

data class BatterySnapshot(
    val percent: Int,
    val charging: Boolean,
    val statusLabel: String,
    val powerLabel: String,
    val remainingLabel: String
)

object BatteryStats {
    fun read(context: Context): BatterySnapshot {
        val appContext = context.applicationContext
        val batteryManager = appContext.getSystemService(BatteryManager::class.java)
        val sticky = readStickyBatteryIntent(appContext)

        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val managerPercent = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        val percent = percent(level, scale, managerPercent)

        val status = sticky?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val plugged = sticky?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val charging = batteryManager?.isCharging == true ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return BatterySnapshot(
            percent = percent,
            charging = charging,
            statusLabel = statusLabel(status, charging),
            powerLabel = powerLabel(plugged, charging),
            remainingLabel = remainingLabel(percent, charging)
        )
    }

    fun percent(level: Int, scale: Int, managerPercent: Int): Int {
        if (level >= 0 && scale > 0) {
            return ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
        }
        if (managerPercent in 0..100) return managerPercent
        return 0
    }

    fun statusLabel(status: Int, charging: Boolean): String = when (status) {
        BatteryManager.BATTERY_STATUS_FULL -> "FULL"
        BatteryManager.BATTERY_STATUS_CHARGING -> "CHARGING"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NOT CHARGING"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "DISCHARGING"
        else -> if (charging) "CHARGING" else "DISCHARGING"
    }

    fun powerLabel(plugged: Int, charging: Boolean): String = when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC POWER"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB POWER"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "WIRELESS"
        BatteryManager.BATTERY_PLUGGED_DOCK -> "DOCK POWER"
        else -> if (charging) "CHARGING" else "ON BATTERY"
    }

    fun remainingMinutes(percent: Int, charging: Boolean): Int {
        val clamped = percent.coerceIn(0, 100)
        return if (charging) max(0, (100 - clamped) * 2) else clamped * 4
    }

    fun remainingLabel(percent: Int, charging: Boolean): String {
        val total = remainingMinutes(percent, charging)
        val hours = total / 60
        val minutes = total % 60
        return "${hours}H ${minutes}M"
    }

    private fun readStickyBatteryIntent(context: Context): Intent? {
        return try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Throwable) {
            null
        }
    }
}
