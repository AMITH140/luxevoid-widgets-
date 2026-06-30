package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GalleryScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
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
            BottomNavBar("gallery", onNavigateToHome, { }, onNavigateToSettings, onNavigateToAbout)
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
            Text("WIDGET GALLERY", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            val widgets = listOf(
                "Digital Neon Clock" to "large 96sp time, glass background, resizable.",
                "Analog-Digital Hybrid Clock" to "analog dial with digital overlay, neon hands.",
                "World Clock Cluster" to "2-4 clocks showing different time zones, each in its own glass panel.",
                "Battery Gauge" to "circular progress, neon-white percentage, smooth pulse on charging.",
                "Battery Health Tracker" to "shows current capacity vs design capacity.",
                "Weather Overview" to "current temp, icon, and high/low, glass background.",
                "Sunrise / Sunset Timeline" to "animated sun arc across the glass panel.",
                "Air Quality Index" to "AQI number with color-coded background (green-white).",
                "Quick Look Calendar" to "month view with today highlighted, minimal dates.",
                "Event Countdown" to "days-hours-minutes to next calendar event.",
                "Music Player" to "play/pause/next buttons, album art placeholder, neon progress bar.",
                "Podcast Player" to "episode title, progress, animated waveform.",
                "Media Volume Slider" to "vertical slider with neon thumb.",
                "News Ticker" to "scrolling headlines in neon white.",
                "Todo List" to "top-3 tasks with checkbox icons.",
                "Fitness Steps Counter" to "step count with animated step icon.",
                "Heart Rate Monitor" to "realtime BPM gauge with pulsing animation.",
                "Sleep Tracker" to "hours slept, deep/light percentages.",
                "Screen Time Summary" to "daily usage bar chart, neon accents.",
                "Network Speed" to "download/upload speed meters.",
                "Wi-Fi Signal Strength" to "bar graph with neon glow.",
                "Storage Usage" to "used/available with circular progress.",
                "Crypto Price Ticker" to "top 3 coins, price change arrows.",
                "Stock Market Widget" to "index value, daily change.",
                "Daily Horoscope" to "zodiac icon, one-line summary.",
                "AI Assistant Quick Reply" to "microphone icon with animated wave.",
                "Smart Home Control" to "toggle icons for lights, thermostat.",
                "Location Weather Card" to "current city, temperature, weather icon.",
                "Calendar Events List" to "next 3 events with time stamps.",
                "Quote of the Day" to "decorative typography on glass panel."
            )
            
            widgets.forEach { (title, desc) ->
                GalleryItem(title, desc)
            }
        }
    }
}

@Composable
fun GalleryItem(title: String, desc: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .background(Color(0x1AFFFFFF), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = Color(0x99FFFFFF), fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
