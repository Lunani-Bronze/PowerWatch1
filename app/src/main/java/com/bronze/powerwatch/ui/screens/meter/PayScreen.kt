package com.bronze.powerwatch.ui.screens.token

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme
import com.bronze.powerwatch.ui.screens.dashboard.MeterUi
import kotlinx.coroutines.launch
import com.bronze.powerwatch.data.model.TokenUi

// 🔥 Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private const val KES_PER_KWH = 17.30

// 🔥 Token Model (NO HARDCODE)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayTokenScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance().reference

    // ── STATE ─────────────────────────────────────────────
    val meters = remember { mutableStateListOf<MeterUi>() }
    val history = remember { mutableStateListOf<TokenUi>() }

    var selectedMeterIndex by remember { mutableIntStateOf(-1) }
    var amountInput by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("M-Pesa") }

    var isLoading by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var lastTokenCode by remember { mutableStateOf("") }

    val shimmerAlpha = rememberShimmerAlpha()
    val orb = rememberOrbState()

    val calculatedKwh = (amountInput.toDoubleOrNull() ?: 0.0) / KES_PER_KWH

    // ── LOAD METERS REALTIME ──────────────────────────────
    LaunchedEffect(Unit) {
        val uid = auth.currentUser?.uid ?: return@LaunchedEffect

        db.child("Users").child(uid).child("meters")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    meters.clear()
                    snapshot.children.forEach {
                        meters.add(
                            MeterUi(
                                meterId = it.key ?: "",
                                meterName = it.child("meterName").value.toString(),
                                meterNumber = it.child("meterNumber").value.toString(),
                                meterType = it.child("meterType").value.toString(),
                                location = it.child("location").value.toString(),
                                tokenBalance = it.child("tokenBalance").value
                                    ?.toString()?.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ── LOAD HISTORY REALTIME ─────────────────────────────
    LaunchedEffect(Unit) {
        val uid = auth.currentUser?.uid ?: return@LaunchedEffect

        db.child("Users").child(uid).child("tokenHistory")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    history.clear()
                    snapshot.children.forEach {
                        history.add(
                            TokenUi(
                                id = it.key ?: "",
                                tokenCode = it.child("tokenCode").value.toString(),
                                amountPaid = it.child("amountPaid").value.toString().toDoubleOrNull() ?: 0.0,
                                unitsBought = it.child("unitsBought").value.toString().toDoubleOrNull() ?: 0.0,
                                paymentMethod = it.child("paymentMethod").value.toString(),
                                status = it.child("status").value.toString(),
                                date = it.child("date").value.toString(),
                                time = it.child("time").value.toString()
                            )
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ── UI ───────────────────────────────────────────────
    Scaffold(
        topBar = {
            PwTopBar(
                title = "PAY TOKEN",
                subtitle = "Buy Electricity",
                shimmerAlpha = shimmerAlpha,
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = AppTheme.White)
                    }
                }
            )
        },
        containerColor = Color.Transparent
    ) { padding ->

        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(AppTheme.BgGradient)
        ) {

            AmbientOrbs(orb.orbY, orb.orbOpacity)

            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── SELECT METER ─────────────────────────
                item {
                    GlassCard {
                        Text("Select Meter", color = AppTheme.White)

                        meters.forEachIndexed { i, meter ->
                            Text(
                                meter.meterName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMeterIndex = i }
                                    .padding(10.dp),
                                color = if (selectedMeterIndex == i)
                                    AppTheme.CyanAccent else AppTheme.SubText
                            )
                        }
                    }
                }

                // ── INPUT ────────────────────────────────
                item {
                    PwTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = "Amount",
                        keyboardType = KeyboardType.Number,
                        placeholder = ""
                    )
                }

                // ── PAY BUTTON ───────────────────────────
                item {
                    PwButton(
                        text = "PAY",
                        onClick = {

                            val uid = auth.currentUser?.uid ?: return@PwButton
                            val meter = meters.getOrNull(selectedMeterIndex)

                            val amount = amountInput.toDoubleOrNull() ?: 0.0

                            if (meter == null || amount <= 0) {
                                errorMessage = "Invalid input"
                                return@PwButton
                            }

                            isLoading = true

                            val units = amount / KES_PER_KWH

                            val tokenCode = (1..20)
                                .map { (0..9).random() }
                                .joinToString("")
                                .chunked(4)
                                .joinToString(" ")

                            val now = System.currentTimeMillis()

                            val tokenData = mapOf(
                                "tokenCode" to tokenCode,
                                "amountPaid" to amount,
                                "unitsBought" to units,
                                "paymentMethod" to paymentMethod,
                                "status" to "success",
                                "date" to now.toString(),
                                "time" to now.toString()
                            )

                            // 🔥 SAVE HISTORY
                            db.child("Users").child(uid)
                                .child("tokenHistory")
                                .push()
                                .setValue(tokenData)

                            // 🔥 UPDATE BALANCE
                            db.child("Users").child(uid)
                                .child("meters")
                                .child(meter.meterId)
                                .child("tokenBalance")
                                .setValue(meter.tokenBalance + units)

                            lastTokenCode = tokenCode
                            isSuccess = true
                            isLoading = false
                        }
                    )
                }

                // ── SUCCESS ──────────────────────────────
                if (isSuccess) {
                    item {
                        Text("SUCCESS: $lastTokenCode", color = AppTheme.SuccessGreen)
                    }
                }

                // ── HISTORY ──────────────────────────────
                items(history.reversed()) { token ->
                    Column {
                        Text("KES ${token.amountPaid}", color = AppTheme.White)
                        Text(token.tokenCode, color = AppTheme.CyanAccent)
                    }
                }
            }
        }
    }
}