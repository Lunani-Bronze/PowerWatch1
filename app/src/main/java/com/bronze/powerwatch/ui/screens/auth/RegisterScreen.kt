package com.bronze.powerwatch.ui.screens.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bronze.powerwatch.navigation.ROUTE_DASHBOARD
import com.bronze.powerwatch.navigation.ROUTE_LOGIN
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun RegisterScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    // ── Form state ─────────────────────────────────────────
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val passwordStrength = remember(password) {
        var score = 0
        if (password.length >= 8) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        score
    }

    val headerAlpha = remember { Animatable(0f) }
    val cardAlpha = remember { Animatable(0f) }
    val cardOffsetY = remember { Animatable(32f) }

    LaunchedEffect(Unit) {
        headerAlpha.animateTo(1f, tween(500))
        cardAlpha.animateTo(1f, tween(500, delayMillis = 150))
        cardOffsetY.animateTo(0f, tween(500, delayMillis = 150))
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(56.dp))

            // HEADER
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(headerAlpha.value)
            ) {

                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        Text("Back to Login")
                    }
                }

                Text("Create Account", fontSize = 26.sp)
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .alpha(cardAlpha.value)
                    .offset(y = cardOffsetY.value.dp)
            ) {

                GlassCard {

                    errorMessage?.let {
                        ErrorBanner(it)
                        Spacer(Modifier.height(10.dp))
                    }

                    PwTextField(fullName, { fullName = it }, "Full Name", "John Doe")
                    PwTextField(phone, { phone = it }, "Phone", "07...")
                    PwTextField(email, { email = it }, "Email", "you@email.com")

                    PwTextField(
                        password,
                        { password = it },
                        "Password",
                        "********",
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    PwTextField(
                        confirmPassword,
                        { confirmPassword = it },
                        "Confirm Password",
                        "********",
                        visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    Spacer(Modifier.height(20.dp))

                    // 🔥 FIREBASE BUTTON
                    PwButton(
                        text = "CREATE ACCOUNT",
                        onClick = {

                            if (fullName.isBlank() || phone.isBlank() || email.isBlank() ||
                                password.isBlank() || confirmPassword.isBlank()
                            ) {
                                errorMessage = "Please fill all fields"
                                return@PwButton
                            }

                            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                errorMessage = "Invalid email"
                                return@PwButton
                            }

                            if (password.length < 8) {
                                errorMessage = "Password must be at least 8 characters"
                                return@PwButton
                            }

                            if (password != confirmPassword) {
                                errorMessage = "Passwords do not match"
                                return@PwButton
                            }

                            isLoading = true

                            auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                                .addOnCompleteListener { task ->

                                    if (task.isSuccessful) {

                                        val uid = auth.currentUser?.uid ?: ""

                                        val userData = mapOf(
                                            "uid" to uid,
                                            "fullName" to fullName,
                                            "phone" to phone,
                                            "email" to email
                                        )

                                        database.child("Users").child(uid)
                                            .setValue(userData)
                                            .addOnCompleteListener {

                                                isLoading = false

                                                if (it.isSuccessful) {
                                                    Toast.makeText(
                                                        context,
                                                        "Account created!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    navController.navigate(ROUTE_DASHBOARD) {
                                                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                                                    }

                                                } else {
                                                    errorMessage = it.exception?.message
                                                }
                                            }

                                    } else {
                                        isLoading = false
                                        errorMessage = task.exception?.message
                                    }
                                }
                        },
                        isLoading = isLoading,
                        loadingText = "CREATING..."
                    )
                }
            }
        }
    }
}