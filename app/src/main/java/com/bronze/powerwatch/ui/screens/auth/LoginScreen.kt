package com.bronze.powerwatch.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.bronze.powerwatch.navigation.ROUTE_DASHBOARD
import com.bronze.powerwatch.navigation.ROUTE_REGISTER
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme

// 🔥 Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun LoginScreen(navController: NavController) {

    // 🔥 Firebase instances
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    // ── Form state ─────────────────────────────────────────
    var email        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading    by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // ── Animations ─────────────────────────────────────────
    val headerAlpha  = remember { Animatable(0f) }
    val cardAlpha    = remember { Animatable(0f) }
    val cardOffsetY  = remember { Animatable(32f) }
    val footerAlpha  = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        headerAlpha.animateTo(1f, tween(500))
        cardAlpha.animateTo(1f, tween(500, delayMillis = 150))
        cardOffsetY.animateTo(0f, tween(500, delayMillis = 150))
        footerAlpha.animateTo(1f, tween(400, delayMillis = 350))
    }

    val shimmerAlpha = rememberShimmerAlpha()
    val orb = rememberOrbState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.BgGradient)
    ) {

        AmbientOrbs(orb.orbY, orb.orbOpacity)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(72.dp))

            // ── HEADER ───────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(headerAlpha.value)
            ) {
                Text("⚡", fontSize = 48.sp)

                Text(
                    "PowerWatch",
                    color = AppTheme.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    "SIGN IN TO YOUR ACCOUNT",
                    color = AppTheme.SubText,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(Modifier.height(36.dp))

            // ── LOGIN CARD ───────────────────────────────────
            Box(
                modifier = Modifier
                    .alpha(cardAlpha.value)
                    .offset(y = cardOffsetY.value.dp)
            ) {

                GlassCard {

                    errorMessage?.let {
                        ErrorBanner(it)
                        Spacer(Modifier.height(14.dp))
                    }

                    // Email
                    PwTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        label = "Email Address",
                        placeholder = "you@example.com",
                        keyboardType = KeyboardType.Email,
                        leadingIcon = {
                            Icon(Icons.Default.Email, null, tint = AppTheme.CyanAccent)
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    // Password
                    PwTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        label = "Password",
                        placeholder = "Enter your password",
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (showPassword)
                            VisualTransformation.None
                        else PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null, tint = AppTheme.CyanAccent)
                        },
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(if (showPassword) "HIDE" else "SHOW")
                            }
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    // 🔥 LOGIN BUTTON (FULLY CONNECTED)
                    PwButton(
                        text = "SIGN IN",
                        onClick = {

                            when {
                                email.isBlank() -> errorMessage = "Email is required"
                                password.isBlank() -> errorMessage = "Password is required"
                                !email.contains("@") -> errorMessage = "Enter a valid email"
                                else -> {

                                    isLoading = true

                                    auth.signInWithEmailAndPassword(
                                        email.trim(),
                                        password.trim()
                                    ).addOnCompleteListener { task ->

                                        if (task.isSuccessful) {

                                            val uid = auth.currentUser?.uid ?: ""

                                            // 🔍 Match with RegisterScreen DB
                                            database.child("Users").child(uid)
                                                .get()
                                                .addOnSuccessListener {

                                                    isLoading = false

                                                    if (it.exists()) {
                                                        navController.navigate(ROUTE_DASHBOARD) {
                                                            popUpTo(0) { inclusive = true }
                                                        }
                                                    } else {
                                                        errorMessage = "User not found in database"
                                                    }
                                                }
                                                .addOnFailureListener {
                                                    isLoading = false
                                                    errorMessage = it.message
                                                }

                                        } else {
                                            isLoading = false
                                            errorMessage = task.exception?.message
                                        }
                                    }
                                }
                            }
                        },
                        isLoading = isLoading,
                        loadingText = "SIGNING IN..."
                    )

                    Spacer(Modifier.height(16.dp))

                    // REGISTER NAV
                    TextButton(
                        onClick = { navController.navigate(ROUTE_REGISTER) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Create New Account")
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "Secure • Kenya Power Token System",
                color = AppTheme.SubText,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(footerAlpha.value)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    LoginScreen(rememberNavController())
}