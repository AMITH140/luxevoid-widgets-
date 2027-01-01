package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.provider.Settings
import android.content.Intent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.core.app.NotificationManagerCompat

import com.example.R

@Composable
fun HomeScreen(
    onNavigateToWidgets: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showPermissionDialog by remember { androidx.compose.runtime.mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val enabledListeners = NotificationManagerCompat.getEnabledListenerPackages(context)
        if (!enabledListeners.contains(context.packageName)) {
            showPermissionDialog = true
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Notification Access Required") },
            text = { Text("To display real-time music metadata in the widget, Luxe Void needs Notification Access. Please enable it in Settings.") },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionDialog = false
                    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    context.startActivity(intent)
                }) {
                    Text("Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Later")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .drawBehind {
                        drawLine(
                            color = Color(0x1AFFFFFF),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LUXE VOID",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
            }
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = "home",
                onNavigateHome = { },
                onNavigateWidgets = onNavigateToWidgets,
                onNavigateSettings = onNavigateToSettings,
                onNavigateAbout = onNavigateToAbout
            )
        },
        containerColor = Color.Black // Immersive UI Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp) // 1.5rem
        ) {
            
            // System Status
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFF56D9D9), CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text("SYSTEM STATUS", color = Color(0xFF56D9D9), fontSize = 12.sp, letterSpacing = 2.sp)
            }
            Text(
                "System Active",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "Welcome to your command center. All widgets are synchronized and operating at optimal efficiency.",
                color = Color(0x99FFFFFF), // white/60
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )
            
            // Widget Previews
            Text(
                "FEATURED WIDGETS",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            val widgetLayouts = listOf(
                R.layout.widget_weather,
                R.layout.widget_battery,
                R.layout.widget_moon,
                R.layout.widget_music,
                R.layout.widget_sun,
                R.layout.widget_stats,
                R.layout.widget_chronos,
                R.layout.widget_clock
            )

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                widgetLayouts.forEach { layoutResId ->
                    WidgetXmlPreview(layoutResId = layoutResId, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun WidgetXmlPreview(layoutResId: Int, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var refreshTrigger by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
    
    androidx.compose.runtime.DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: android.content.Context?, intent: android.content.Intent?) {
                refreshTrigger++
            }
        }
        val filter = android.content.IntentFilter().apply {
            addAction(android.content.Intent.ACTION_BATTERY_CHANGED)
            addAction(com.example.widget.MusicWidgetState.ACTION_UPDATE)
            addAction(android.content.Intent.ACTION_TIME_TICK)
        }
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2.2f)
            .clip(RoundedCornerShape(32.dp))
    ) {
        androidx.compose.ui.viewinterop.AndroidView(
            factory = { context ->
                val wrapper = object : android.widget.FrameLayout(context) {
                    var scale: Float = 1f
                    
                    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                        val availableWidth = MeasureSpec.getSize(widthMeasureSpec)
                        val availableHeight = MeasureSpec.getSize(heightMeasureSpec)
                        
                        val targetWidthPx = context.resources.displayMetrics.density * 550f
                        
                        if (availableWidth > 0 && targetWidthPx > 0) {
                            scale = availableWidth / targetWidthPx
                        }
                        
                        val scaledWidthSpec = MeasureSpec.makeMeasureSpec(targetWidthPx.toInt(), MeasureSpec.EXACTLY)
                        val scaledHeightSpec = MeasureSpec.makeMeasureSpec((targetWidthPx / 2.2f).toInt(), MeasureSpec.EXACTLY)
                        
                        // Measure child with the target width/height
                        if (childCount > 0) {
                            getChildAt(0).measure(scaledWidthSpec, scaledHeightSpec)
                        }
                        
                        // But report our size as the available size so we fit in Compose
                        setMeasuredDimension(availableWidth, availableHeight)
                    }

                    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
                        if (childCount > 0) {
                            val child = getChildAt(0)
                            child.layout(0, 0, child.measuredWidth, child.measuredHeight)
                        }
                    }
                    
                    override fun dispatchDraw(canvas: android.graphics.Canvas) {
                        canvas.save()
                        canvas.scale(scale, scale)
                        super.dispatchDraw(canvas)
                        canvas.restore()
                    }
                }
                
                val child = android.view.LayoutInflater.from(context).inflate(layoutResId, wrapper, false)
                com.example.ui.updatePreviewData(context, layoutResId, child)
                wrapper.addView(child, android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                ))
                wrapper
            },
            modifier = Modifier.fillMaxSize(),
            update = { wrapper ->
                val dummy = refreshTrigger
                if (wrapper.childCount > 0) {
                    val child = wrapper.getChildAt(0)
                    com.example.ui.updatePreviewData(context, layoutResId, child)
                }
            }
        )
    }
}

fun updatePreviewData(context: android.content.Context, layoutResId: Int, view: android.view.View) {
    try {
        when (layoutResId) {
            com.example.R.layout.widget_battery -> {
                val snapshot = com.example.widget.BatteryStats.read(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.batteryLevelSmall)?.text = "${snapshot.percent}%"
                view.findViewById<android.widget.TextView>(com.example.R.id.batteryLevelLarge)?.text = "${snapshot.percent}%"
                view.findViewById<android.widget.ProgressBar>(com.example.R.id.batteryProgress)?.progress = snapshot.percent
                view.findViewById<android.widget.TextView>(com.example.R.id.batteryStatus)?.text = snapshot.statusLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.batteryPower)?.text = snapshot.powerLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.batteryTime)?.text = snapshot.remainingLabel
            }
            com.example.R.layout.widget_music -> {
                val snapshot = com.example.widget.MusicWidgetState.load(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.songTitle)?.text = snapshot.title
                view.findViewById<android.widget.TextView>(com.example.R.id.songArtist)?.text = snapshot.artist
                view.findViewById<android.widget.ProgressBar>(com.example.R.id.musicProgress)?.progress = snapshot.progressPercent
                view.findViewById<android.widget.ImageView>(com.example.R.id.playPauseIcon)?.setImageResource(snapshot.playIcon)
                view.findViewById<android.widget.TextView>(com.example.R.id.musicElapsed)?.text =
                    com.example.widget.MusicWidgetState.formatTime(snapshot.progressMs)
                view.findViewById<android.widget.TextView>(com.example.R.id.musicDuration)?.text =
                    com.example.widget.MusicWidgetState.formatTime(snapshot.durationMs)
            }
            com.example.R.layout.widget_stats -> {
                val storage = com.example.widget.DeviceStats.storage()
                val memory = com.example.widget.DeviceStats.memory(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.storageStats)?.text =
                    com.example.widget.DeviceStats.formatStorage(storage)
                view.findViewById<android.widget.ProgressBar>(com.example.R.id.storageProgress)?.progress = storage.percent
                view.findViewById<android.widget.TextView>(com.example.R.id.ramStats)?.text =
                    com.example.widget.DeviceStats.formatMemory(memory)
                view.findViewById<android.widget.ProgressBar>(com.example.R.id.ramProgress)?.progress = memory.percent
            }
            com.example.R.layout.widget_moon -> {
                val moon = com.example.widget.MoonPhase.snapshot()
                view.findViewById<android.widget.TextView>(com.example.R.id.moonPhase)?.text = moon.phaseName
                view.findViewById<android.widget.TextView>(com.example.R.id.moonIllumination)?.text =
                    "ILLUMINATION ${moon.illuminationPercent}%"
            }
            com.example.R.layout.widget_sun -> {
                val point = com.example.widget.LocationResolver.resolve(context)
                val sun = com.example.widget.SunTimes.snapshot(point.latitude, point.longitude)
                view.findViewById<android.widget.TextView>(com.example.R.id.sunriseTime)?.text = sun.sunriseLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.sunsetTime)?.text = sun.sunsetLabel
            }
            com.example.R.layout.widget_weather -> {
                val weather = com.example.widget.WeatherRepository.cached(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.weatherTemp)?.text = weather.temperatureLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.weatherCondition)?.text = weather.condition
                view.findViewById<android.widget.TextView>(com.example.R.id.weatherFeelsLike)?.text = weather.feelsLikeLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.weatherHigh)?.text = weather.highLabel
                view.findViewById<android.widget.TextView>(com.example.R.id.weatherLow)?.text = weather.lowLabel
                view.findViewById<android.widget.ImageView>(com.example.R.id.weatherIcon)?.setImageResource(weather.iconRes)
            }
            com.example.R.layout.widget_clock -> {
                val weather = com.example.widget.WeatherRepository.cached(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.clockWeatherTemp)?.text = weather.temperatureLabel
                view.findViewById<android.widget.ImageView>(com.example.R.id.clockWeatherIcon)?.setImageResource(weather.iconRes)
            }
            com.example.R.layout.widget_chronos -> {
                val weather = com.example.widget.WeatherRepository.cached(context)
                view.findViewById<android.widget.TextView>(com.example.R.id.chronosWeatherTemp)?.text = weather.chronosTempLabel
                view.findViewById<android.widget.ImageView>(com.example.R.id.chronosWeatherIcon)?.setImageResource(weather.iconRes)
            }
        }
    } catch (_: Exception) {
        // Preview binding should never crash the home screen.
    }
}



