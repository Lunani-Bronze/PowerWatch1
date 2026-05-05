package com.bronze.powerwatch.ui.screens.meter

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bronze.powerwatch.navigation.ROUTE_DASHBOARD
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme

// 🔥 Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun AddMeterScreen(navController: NavController) {

    // 🔥 Firebase
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    var meterName    by remember { mutableStateOf("") }
    var meterNumber  by remember { mutableStateOf("") }
    var meterType    by remember { mutableStateOf("Prepaid") }
    var location     by remember { mutableStateOf("") }
    var isLoading    by remember { mutableStateOf(false) }
    var isSuccess    by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val meterTypes   = listOf("Prepaid", "Postpaid")
    val successScale = remember { Animatable(0f) }
    val shimmerAlpha = rememberShimmerAlpha()
    val orb          = rememberOrbState()

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            successScale.animateTo(1.1f, tween(300, easing = EaseOutBack))
            successScale.animateTo(1f, tween(150))
        }
    }

    Scaffold(
        topBar = {
            PwTopBar(
                title = "ADD METER",
                subtitle = "Register New Meter",
                shimmerAlpha = shimmerAlpha,
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AppTheme.White)
                    }
                }
            )
        },
        containerColor = Color.Transparent
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(AppTheme.BgGradient)
        ) {

            AmbientOrbs(orb.orbY, orb.orbOpacity)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text("New Meter Account", color = AppTheme.White, fontSize = 22.sp)
                Text("Fill in your meter details to get started.", color = AppTheme.SubText)

                GlassCard {

                    PwTextField(
                        meterName,
                        { meterName = it; errorMessage = null },
                        "Meter Name *",
                        "Home Meter"
                    )

                    Spacer(Modifier.height(12.dp))

                    PwTextField(
                        meterNumber,
                        { meterNumber = it; errorMessage = null },
                        "Meter Number *",
                        "12345678901",
                        keyboardType = KeyboardType.Number
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("Meter Type", color = AppTheme.SubText)

                    Row {
                        meterTypes.forEach {
                            TextButton(onClick = { meterType = it }) {
                                Text(it)
                            }
                        }
                    }
                }

                GlassCard {
                    PwTextField(
                        location,
                        { location = it },
                        "Location",
                        "Nairobi"
                    )
                }

                errorMessage?.let { ErrorBanner(it) }

                // 🔥 SAVE BUTTON
                PwButton(
                    text = if (isSuccess) "✓  METER ADDED  —  ADD ANOTHER" else "ADD METER ACCOUNT",
                    onClick = {

                        if (isSuccess) {
                            // Reset
                            meterName = ""
                            meterNumber = ""
                            location = ""
                            meterType = "Prepaid"
                            isSuccess = false
                            return@PwButton
                        }

                        val user = auth.currentUser
                        val uid = user?.uid

                        if (uid == null) {
                            errorMessage = "User not logged in"
                            return@PwButton
                        }

                        if (meterName.isBlank() || meterNumber.isBlank()) {
                            errorMessage = "Fill all required fields"
                            return@PwButton
                        }

                        isLoading = true

                        val meterId = database.child("Users")
                            .child(uid)
                            .child("meters")
                            .push().key

                        val meterData = mapOf(
                            "meterId" to meterId,
                            "meterName" to meterName,
                            "meterNumber" to meterNumber,
                            "meterType" to meterType,
                            "location" to location
                        )

                        if (meterId != null) {
                            database.child("Users")
                                .child(uid)
                                .child("meters")
                                .child(meterId)
                                .setValue(meterData)
                                .addOnSuccessListener {
                                    isLoading = false
                                    isSuccess = true
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    errorMessage = it.message
                                }
                        }
                    },
                    isLoading = isLoading,
                    loadingText = "SAVING..."
                )

                if (isSuccess) {
                    Text(
                        "Meter Added Successfully!",
                        color = AppTheme.SuccessGreen
                    )

                    TextButton(
                        onClick = {
                            navController.navigate(ROUTE_DASHBOARD)
                        }
                    ) {
                        Text("Go to Dashboard")
                    }
                }
            }
        }
    }
}