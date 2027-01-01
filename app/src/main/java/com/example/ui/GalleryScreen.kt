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
                "Chronos Clock" to "Live time, weekday, date, and temperature.",
                "Chronos Widget" to "Seconds clock with date and current conditions.",
                "Battery Status" to "Percentage, charging state, and estimated time remaining.",
                "Weather Widget" to "Current temperature, conditions, feels-like, high, and low.",
                "Sunrise & Sunset" to "Local sunrise and sunset times.",
                "Moon Phase" to "Current phase name and illumination.",
                "Music Player" to "Now playing title, artist, progress, and transport controls.",
                "Stats Widget" to "Storage and memory usage."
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
