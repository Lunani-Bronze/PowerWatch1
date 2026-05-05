package com.bronze.powerwatch.ui.screens.token

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme

// 🔥 Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private const val KES_PER_KWH = 17.30

// ─────────────────────────────────────────────────────────────────────────────
// DATA MODEL
// ─────────────────────────────────────────────────────────────────────────────
data class TokenUi(
    val id: String = "",
    val meterNumber: String = "",
    val tokenCode: String = "",
    val amountPaid: Double = 0.0,
    val unitsBought: Double = 0.0,
    val paymentMethod: String = "",
    val status: String = "",
    val date: String = "",
    val time: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenHistoryScreen(
    navController: NavController,
    meterNumber: String
) {
    val auth     = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    // ── STATE ─────────────────────────────────────────────────────────────────
    val tokens = remember { mutableStateListOf<TokenUi>() }
    var isLoading     by remember { mutableStateOf(true) }
    var refreshTick   by remember { mutableIntStateOf(0) }   // increment to force re-fetch

    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Success", "Pending", "Failed")

    val shimmerAlpha = rememberShimmerAlpha()
    val orb          = rememberOrbState()

    // ── FIREBASE LISTENER ─────────────────────────────────────────────────────
    // Key on `refreshTick` so the listener is re-registered whenever the user
    // taps Refresh. The previous listener is removed in the DisposableEffect
    // cleanup to avoid duplicate listeners / memory leaks.
    DisposableEffect(refreshTick) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            isLoading = false
            return@DisposableEffect onDispose {}
        }

        isLoading = true

        // ✅ Correct path: tokens are stored per-meter under
        //    Users/{uid}/meters/{meterId}/tokens
        //    We find the meter whose meterNumber matches, then read its tokens.
        // If you store tokens at a flat path Users/{uid}/tokens, swap the
        // reference below to:
        //    database.child("Users").child(uid).child("tokens")
        // and remove the meterNumber filter — the field is already on each token.

        val metersRef = database.child("Users").child(uid).child("meters")

        val metersListener = object : ValueEventListener {
            override fun onDataChange(metersSnap: DataSnapshot) {
                tokens.clear()

                for (meterSnap in metersSnap.children) {
                    val storedNumber = meterSnap.child("meterNumber").value?.toString() ?: ""
                    if (storedNumber != meterNumber) continue   // skip other meters

                    for (tokenSnap in meterSnap.child("tokens").children) {
                        tokens.add(
                            TokenUi(
                                id            = tokenSnap.key ?: "",
                                meterNumber   = storedNumber,
                                tokenCode     = tokenSnap.child("tokenCode").value?.toString()     ?: "",
                                amountPaid    = tokenSnap.child("amountPaid").value?.toString()?.toDoubleOrNull()  ?: 0.0,
                                unitsBought   = tokenSnap.child("unitsBought").value?.toString()?.toDoubleOrNull() ?: 0.0,
                                paymentMethod = tokenSnap.child("paymentMethod").value?.toString() ?: "",
                                status        = tokenSnap.child("status").value?.toString()        ?: "",
                                date          = tokenSnap.child("date").value?.toString()          ?: "",
                                time          = tokenSnap.child("time").value?.toString()          ?: ""
                            )
                        )
                    }
                }

                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        }

        metersRef.addValueEventListener(metersListener)

        onDispose {
            metersRef.removeEventListener(metersListener)   // ✅ prevent duplicate listeners
        }
    }

    // ── DERIVED STATE ─────────────────────────────────────────────────────────
    val filteredTokens = remember(tokens.toList(), selectedFilter) {
        when (selectedFilter) {
            "Success" -> tokens.filter { it.status.lowercase() == "success" }
            "Pending" -> tokens.filter { it.status.lowercase() == "pending" }
            "Failed"  -> tokens.filter { it.status.lowercase() == "failed"  }
            else      -> tokens.toList()
        }
    }

    val totalUnits = remember(tokens.toList()) {
        tokens.filter { it.status.lowercase() == "success" }.sumOf { it.unitsBought }
    }
    val totalSpent = remember(tokens.toList()) {
        tokens.filter { it.status.lowercase() == "success" }.sumOf { it.amountPaid }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            PwTopBar(
                title    = "HISTORY",
                subtitle = "Token Purchases — $meterNumber",
                shimmerAlpha = shimmerAlpha,
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = AppTheme.White)
                    }
                },
                actions = {
                    // ✅ Refresh actually re-triggers the DisposableEffect
                    IconButton(onClick = { refreshTick++ }) {
                        Icon(Icons.Default.Refresh, null, tint = AppTheme.CyanAccent)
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

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppTheme.CyanAccent)
                    }
                }

                tokens.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⚡", fontSize = 36.sp)
                            Text("No transaction history yet", color = AppTheme.White,
                                fontWeight = FontWeight.Bold)
                            Text("Purchases for $meterNumber will appear here.",
                                color = AppTheme.SubText, fontSize = 12.sp)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // ── SUMMARY ───────────────────────────────────────────
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(AppTheme.SurfaceGlass)
                                    .border(1.dp, AppTheme.CyanAccent.copy(0.2f), RoundedCornerShape(20.dp))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("TOTAL UNITS", color = AppTheme.SubText, fontSize = 10.sp)
                                        Text("${"%.2f".format(totalUnits)} kWh",
                                            color = AppTheme.CyanAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("TRANSACTIONS", color = AppTheme.SubText, fontSize = 10.sp)
                                        Text("${tokens.size}",
                                            color = AppTheme.White, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("TOTAL SPENT", color = AppTheme.SubText, fontSize = 10.sp)
                                        Text("KES ${"%.0f".format(totalSpent)}",
                                            color = AppTheme.GoldAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // ── FILTERS ───────────────────────────────────────────
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                filters.forEach { filter ->
                                    val active = selectedFilter == filter
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (active) AppTheme.CyanAccent.copy(0.3f)
                                                else AppTheme.White.copy(0.05f)
                                            )
                                            .clickable { selectedFilter = filter }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            filter,
                                            color = if (active) AppTheme.CyanAccent else AppTheme.SubText,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // ── EMPTY FILTER RESULT ───────────────────────────────
                        if (filteredTokens.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No $selectedFilter transactions found.",
                                        color = AppTheme.SubText, fontSize = 13.sp)
                                }
                            }
                        }

                        // ── TOKEN ROWS ────────────────────────────────────────
                        itemsIndexed(filteredTokens) { index, token ->
                            HistoryRow(token, index)
                        }

                        item { Spacer(Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ROW COMPONENT
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HistoryRow(token: TokenUi, index: Int) {

    val alpha  = remember { Animatable(0f) }
    val offset = remember { Animatable(30f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 60L)
        alpha.animateTo(1f, tween(400))
        offset.animateTo(0f, tween(400))
    }

    val statusColor = when (token.status.lowercase()) {
        "success" -> AppTheme.SuccessGreen
        "pending" -> AppTheme.GoldAccent
        else      -> AppTheme.ErrorRed
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha.value; translationY = offset.value }
            .clip(RoundedCornerShape(16.dp))
            .background(AppTheme.SurfaceGlass)
            .border(1.dp, statusColor.copy(0.2f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

            // Date + status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${token.date}  •  ${token.time}",
                    color = AppTheme.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        token.status.replaceFirstChar { it.uppercase() },
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                "KES ${"%.2f".format(token.amountPaid)}  →  ${"%.2f".format(token.unitsBought)} kWh",
                color = AppTheme.CyanAccent,
                fontSize = 12.sp
            )

            if (token.paymentMethod.isNotBlank()) {
                Text(token.paymentMethod, color = AppTheme.SubText, fontSize = 11.sp)
            }

            if (token.status.lowercase() == "success" && token.tokenCode.isNotBlank()) {
                Text(
                    token.tokenCode,
                    color = AppTheme.CyanAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}