package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ChainStyle

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigateHome: () -> Unit,
    onNavigateWidgets: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateAbout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(Color(0x1AFFFFFF), androidx.compose.foundation.shape.RoundedCornerShape(36.dp)) // Glass panel
                .border(1.dp, Color(0x33FFFFFF), androidx.compose.foundation.shape.RoundedCornerShape(36.dp))
        ) {
            val (home, widgets, settings, about) = createRefs()
            
            createHorizontalChain(home, widgets, settings, about, chainStyle = ChainStyle.Spread)

            Box(modifier = Modifier.constrainAs(home) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }) {
                NavItem(
                    icon = Icons.Default.Home,
                    label = "HOME",
                    isSelected = currentRoute == "home",
                    onClick = onNavigateHome
                )
            }
            
            Box(modifier = Modifier.constrainAs(widgets) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }) {
                NavItem(
                    icon = Icons.Default.Widgets,
                    label = "WIDGETS",
                    isSelected = currentRoute == "gallery",
                    onClick = onNavigateWidgets
                )
            }

            Box(modifier = Modifier.constrainAs(settings) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }) {
                NavItem(
                    icon = Icons.Default.Settings,
                    label = "SETTINGS",
                    isSelected = currentRoute == "settings",
                    onClick = onNavigateSettings
                )
            }

            Box(modifier = Modifier.constrainAs(about) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }) {
                NavItem(
                    icon = Icons.Default.Info,
                    label = "ABOUT",
                    isSelected = currentRoute == "about",
                    onClick = onNavigateAbout
                )
            }
        }
    }
}

@Composable
fun NavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Column(
        modifier = Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.Crossfade(targetState = isSelected, label = "nav_item_crossfade") { selected ->
                if (selected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
            modifier = Modifier.padding(top = 4.dp),
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

