package com.example.widget

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import java.util.Locale
import kotlin.math.roundToInt

data class StorageSnapshot(
    val usedGb: Long,
    val totalGb: Long,
    val percent: Int
)

data class MemorySnapshot(
    val usedGb: Float,
    val totalGb: Float,
    val percent: Int
)

object DeviceStats {
    fun storage(): StorageSnapshot {
        val stat = StatFs(Environment.getDataDirectory().path)
        return storageFromBytes(stat.totalBytes, stat.availableBytes)
    }

    fun storageFromBytes(totalBytes: Long, availableBytes: Long): StorageSnapshot {
        val totalGb = totalBytes / GIB
        val availableGb = availableBytes / GIB
        val usedGb = (totalGb - availableGb).coerceAtLeast(0)
        val percent = if (totalBytes > 0) {
            (((totalBytes - availableBytes).coerceAtLeast(0) * 100.0) / totalBytes).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
        return StorageSnapshot(usedGb, totalGb, percent)
    }

    fun memory(context: Context): MemorySnapshot {
        val activityManager = context.applicationContext.getSystemService(ActivityManager::class.java)
        val info = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(info)
        return memoryFromBytes(info.totalMem, info.availMem)
    }

    fun memoryFromBytes(totalMem: Long, availMem: Long): MemorySnapshot {
        val totalGb = totalMem / GIB_F
        val availGb = availMem / GIB_F
        val usedGb = (totalGb - availGb).coerceAtLeast(0f)
        val percent = if (totalGb > 0f) ((usedGb * 100f) / totalGb).roundToInt().coerceIn(0, 100) else 0
        return MemorySnapshot(usedGb, totalGb, percent)
    }

    fun formatGb(value: Float): String = String.format(Locale.US, "%.1fGB", value)

    fun formatStorage(snapshot: StorageSnapshot): String = "${snapshot.usedGb}GB / ${snapshot.totalGb}GB"

    fun formatMemory(snapshot: MemorySnapshot): String =
        "${formatGb(snapshot.usedGb)} / ${formatGb(snapshot.totalGb)}"

    private const val GIB = 1024L * 1024L * 1024L
    private const val GIB_F = 1024f * 1024f * 1024f
}
