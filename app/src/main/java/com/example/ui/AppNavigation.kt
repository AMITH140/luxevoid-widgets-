package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    var rippleTrigger by remember { mutableStateOf(0) }
    
    LaunchedEffect(currentRoute) {
        if (currentRoute != "splash" && currentRoute != null) {
            rippleTrigger++
        }
    }
    
    val rippleAnim = remember { Animatable(0f) }
    LaunchedEffect(rippleTrigger) {
        if (rippleTrigger > 0) {
            rippleAnim.snapTo(0f)
            rippleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
        navController = navController,
        startDestination = "splash",
        enterTransition = {
            fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.95f, animationSpec = tween(400))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(400)) + scaleOut(targetScale = 1.05f, animationSpec = tween(400))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 1.05f, animationSpec = tween(400))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(400)) + scaleOut(targetScale = 0.95f, animationSpec = tween(400))
        }
    ) {
        composable("splash") {
            SplashScreen(onSplashComplete = {
                navController.navigate("home") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("home") {
            HomeScreen(
                onNavigateToWidgets = { navController.navigate("gallery") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }
        composable("gallery") {
            GalleryScreen(
                onNavigateToHome = { navController.navigate("home") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateToHome = { navController.navigate("home") },
                onNavigateToWidgets = { navController.navigate("gallery") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }
        composable("about") {
            AboutScreen(
                onNavigateToHome = { navController.navigate("home") },
                onNavigateToWidgets = { navController.navigate("gallery") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
    }
    
    if (rippleAnim.value > 0f && rippleAnim.value < 1f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxRadius = size.width.coerceAtLeast(size.height) * 1.5f
            val radius = maxRadius * rippleAnim.value
            val alpha = 1f - rippleAnim.value
            
            // Glow ripple
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.4f),
                radius = radius,
                center = Offset(size.width / 2, size.height)
            )
            // Inner bright ring
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.8f),
                radius = radius,
                center = Offset(size.width / 2, size.height),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 16f * alpha)
            )
        }
    }
}
}
