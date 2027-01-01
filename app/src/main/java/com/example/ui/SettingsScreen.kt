package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.widget.WidgetScheduler

@Composable
fun SettingsScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val context = LocalContext.current
    var notificationEnabled by remember {
        mutableStateOf(NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName))
    }
    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted
        if (granted) {
            WidgetScheduler.enqueueWeather(context, replace = true)
            WidgetScheduler.refreshAll(context)
        }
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
            BottomNavBar("settings", onNavigateToHome, onNavigateToWidgets, { }, onNavigateToAbout)
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("SETTINGS", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            GalleryItem(
                "Notification Access",
                if (notificationEnabled) "Enabled. Music widgets can read now playing."
                else "Required for the music widget to show live playback."
            )
            Button(onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                notificationEnabled = NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            }) {
                Text("Open notification access")
            }
            Spacer(modifier = Modifier.height(16.dp))
            GalleryItem(
                "Location",
                if (locationGranted) "Coarse location is on for local weather and sunrise."
                else "Optional. Without it, weather uses your time zone."
            )
            Button(onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }) {
                Text("Allow location")
            }
            Spacer(modifier = Modifier.height(16.dp))
            GalleryItem("Refresh widgets", "Updates every home-screen widget immediately.")
            Button(onClick = {
                WidgetScheduler.ensureScheduled(context)
                WidgetScheduler.refreshAll(context)
            }) {
                Text("Refresh now")
            }
        }
    }
}
