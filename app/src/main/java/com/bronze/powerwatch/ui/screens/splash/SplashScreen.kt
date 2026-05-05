package com.bronze.powerwatch.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.bronze.powerwatch.navigation.ROUTE_LOGIN
import com.bronze.powerwatch.ui.theme.AppTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {

    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Logo pops in
        logoScale.animateTo(1f, tween(600, easing = EaseOutBack))
        logoAlpha.animateTo(1f, tween(400))
        delay(100)
        textAlpha.animateTo(1f, tween(500))
        delay(200)
        subtitleAlpha.animateTo(1f, tween(500))
        // Wait then navigate
        delay(1500)
        navController.navigate(ROUTE_LOGIN) { popUpTo(0) }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(AppTheme.BgGradient),
        contentAlignment = Alignment.Center
    ) {
        // Background orb
        Box(modifier = Modifier.size(300.dp)
            .background(
                Brush.radialGradient(listOf(AppTheme.CyanAccent.copy(0.12f), AppTheme.NavyDark.copy(0f)))
            ))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lightning bolt icon
            Text(
                "⚡",
                fontSize = 72.sp,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )

            // App name
            Text(
                "PowerWatch",
                style = TextStyle(
                    brush = Brush.horizontalGradient(listOf(AppTheme.White, AppTheme.CyanAccent)),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    shadow = Shadow(AppTheme.CyanAccent.copy(0.5f), Offset(0f, 4f), 20f)
                ),
                modifier = Modifier.alpha(textAlpha.value)
            )

            Text(
                "Kenya Token Management",
                color = AppTheme.SubText,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )

            Spacer(Modifier.height(32.dp))

            // Loading dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(subtitleAlpha.value)
            ) {
                repeat(3) { i ->
                    val dotAlpha = remember { Animatable(0.2f) }
                    LaunchedEffect(Unit) {
                        delay(i * 200L)
                        while (true) {
                            dotAlpha.animateTo(1f, tween(400))
                            dotAlpha.animateTo(0.2f, tween(400))
                        }
                    }
                    Box(modifier = Modifier.size(8.dp)
                        .alpha(dotAlpha.value)
                        .background(AppTheme.CyanAccent, androidx.compose.foundation.shape.CircleShape))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashPreview() { SplashScreen(rememberNavController()) }