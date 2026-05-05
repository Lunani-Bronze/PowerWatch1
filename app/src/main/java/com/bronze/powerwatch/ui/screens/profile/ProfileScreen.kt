package com.example.yourapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme

@Composable
fun ProfileScreen() {

    val context = LocalContext.current

    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // ── Shared UI state helpers (same pattern as AddMeterScreen) ──────────────
    val shimmerAlpha = rememberShimmerAlpha()
    val orb = rememberOrbState()

    LaunchedEffect(Unit) {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            database.child("Users").child(uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        fullName = snapshot.child("fullName").value?.toString() ?: ""
                        phone = snapshot.child("phone").value?.toString() ?: ""
                        email = snapshot.child("email").value?.toString() ?: ""
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to load data", Toast.LENGTH_SHORT).show()
                }
        }
    }

    Scaffold(
        topBar = {
            PwTopBar(
                title = "PROFILE",
                subtitle = "Your Account Details",
                shimmerAlpha = shimmerAlpha,
                navigationIcon = {
                    // Back arrow kept for consistency; wire to navController if available
                    IconButton(onClick = { /* navController.popBackStack() */ }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppTheme.White
                        )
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
            // Ambient animated orbs — identical to AddMeterScreen
            AmbientOrbs(orb.orbY, orb.orbOpacity)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Page heading ──────────────────────────────────────────────
                Column {
                    Text(
                        text = "Account Profile",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(AppTheme.White, AppTheme.CyanAccent)
                            ),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            shadow = Shadow(
                                AppTheme.CyanAccent.copy(alpha = 0.3f),
                                Offset(0f, 3f),
                                blurRadius = 10f
                            )
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isEditing) "Make your changes and save below."
                        else "Tap Edit Profile to update your info.",
                        color = AppTheme.SubText,
                        fontSize = 13.sp
                    )
                }

                // ── Personal details card ─────────────────────────────────────
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = AppTheme.CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Personal Details",
                            color = AppTheme.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    // Full Name
                    PwTextField(
                        value = fullName,
                        onValueChange = { if (isEditing) fullName = it },
                        label = "Full Name",
                        placeholder = "e.g. Jane Doe",
                        enabled = isEditing,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                tint = AppTheme.CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    // Phone
                    PwTextField(
                        value = phone,
                        onValueChange = { if (isEditing) phone = it },
                        label = "Phone",
                        placeholder = "e.g. +254 700 000 000",
                        enabled = isEditing,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                tint = AppTheme.CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // ── Email card (always read-only, matches AddMeter location card) ──
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = AppTheme.GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Email Address",
                            color = AppTheme.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    PwTextField(
                        value = email,
                        onValueChange = { /* email is always read-only */ },
                        label = "Email",
                        placeholder = "your@email.com",
                        enabled = false,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = AppTheme.CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // ── Action button ─────────────────────────────────────────────
                if (!isEditing) {
                    PwButton(
                        text = "EDIT PROFILE",
                        onClick = { isEditing = true },
                        isLoading = false
                    )
                } else {
                    PwButton(
                        text = "SAVE CHANGES",
                        onClick = {
                            isSaving = true
                            val uid = auth.currentUser?.uid
                            if (uid != null) {
                                val updatedData = mapOf(
                                    "fullName" to fullName,
                                    "phone" to phone,
                                    "email" to email
                                )
                                database.child("Users").child(uid)
                                    .setValue(updatedData)
                                    .addOnSuccessListener {
                                        isSaving = false
                                        isEditing = false
                                        Toast.makeText(
                                            context, "Profile updated", Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .addOnFailureListener {
                                        isSaving = false
                                        Toast.makeText(
                                            context, "Update failed", Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }
                        },
                        isLoading = isSaving,
                        loadingText = "SAVING…"
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}