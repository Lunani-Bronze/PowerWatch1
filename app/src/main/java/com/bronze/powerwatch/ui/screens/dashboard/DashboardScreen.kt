package com.bronze.powerwatch.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.bronze.powerwatch.navigation.*
import com.bronze.powerwatch.ui.components.*
import com.bronze.powerwatch.ui.theme.AppTheme

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class MeterUi(
    val meterId: String = "",
    val meterName: String = "",
    val meterNumber: String = "",
    val meterType: String = "",
    val location: String = "",
    val tokenBalance: Double = 0.0
)

@Composable
fun DashboardScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    var selectedIndex by remember { mutableIntStateOf(0) }
    val meters = remember { mutableStateListOf<MeterUi>() }
    var isLoading by remember { mutableStateOf(true) }

    val shimmerAlpha = rememberShimmerAlpha()
    val orb = rememberOrbState()

    // 🔥 SINGLE REALTIME LISTENER (no duplication)
    DisposableEffect(Unit) {

        val uid = auth.currentUser?.uid
        if (uid == null) return@DisposableEffect onDispose {}

        val ref = database.child("Users").child(uid).child("meters")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                meters.clear()

                snapshot.children.forEach { meterSnap ->
                    meters.add(
                        MeterUi(
                            meterId = meterSnap.key ?: "",
                            meterName = meterSnap.child("meterName").value?.toString() ?: "",
                            meterNumber = meterSnap.child("meterNumber").value?.toString() ?: "",
                            meterType = meterSnap.child("meterType").value?.toString() ?: "",
                            location = meterSnap.child("location").value?.toString() ?: "",
                            tokenBalance = meterSnap.child("tokenBalance").value
                                ?.toString()?.toDoubleOrNull() ?: 0.0
                        )
                    )
                }

                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        }

        ref.addValueEventListener(listener)

        onDispose {
            ref.removeEventListener(listener)
        }
    }

    fun refreshMeters() {
        val uid = auth.currentUser?.uid ?: return
        isLoading = true

        database.child("Users").child(uid).child("meters")
            .get().addOnSuccessListener {
                meters.clear()
                it.children.forEach { snap ->
                    meters.add(
                        MeterUi(
                            meterId = snap.key ?: "",
                            meterName = snap.child("meterName").value?.toString() ?: "",
                            meterNumber = snap.child("meterNumber").value?.toString() ?: "",
                            meterType = snap.child("meterType").value?.toString() ?: "",
                            location = snap.child("location").value?.toString() ?: "",
                            tokenBalance = snap.child("tokenBalance").value
                                ?.toString()?.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            PwTopBar(
                title = "POWERWATCH",
                subtitle = "My Meters",
                shimmerAlpha = shimmerAlpha,
                actions = {
                    IconButton(onClick = { refreshMeters() }) {
                        Icon(Icons.Default.Refresh, null, tint = AppTheme.CyanAccent)
                    }
                    IconButton(onClick = {
                        auth.signOut()
                        navController.navigate(ROUTE_LOGIN) { popUpTo(0) }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = AppTheme.ErrorRed)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                PwNavItem(Icons.Default.Home, "Dashboard", selectedIndex == 0) { selectedIndex = 0 }
                PwNavItem(Icons.Default.Add, "Add Meter", selectedIndex == 1) {
                    selectedIndex = 1
                    navController.navigate(ROUTE_ADD_METER)
                }
                PwNavItem(Icons.Default.Person, "Profile", selectedIndex == 2) {
                    selectedIndex = 2
                    navController.navigate(ROUTE_PROFILE)
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ROUTE_ADD_METER) },
                containerColor = AppTheme.CyanAccent
            ) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->

        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(AppTheme.BgGradient)
        ) {

            AmbientOrbs(orb.orbY, orb.orbOpacity)

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppTheme.CyanAccent)
                }
            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        Text("Hello 👋", color = AppTheme.White, fontSize = 22.sp)
                    }

                    item {
                        Text("Meters: ${meters.size}", color = AppTheme.SubText)
                    }

                    items(meters) { meter ->
                        DashboardMeterCard(
                            meter = meter,
                            onPay = { navController.navigate(ROUTE_PAY_TOKEN) },
                            onHistory = { navController.navigate(historyRoute(meter.meterNumber)) },
                            onEdit = { navController.navigate(editMeterRoute(meter.meterNumber)) },
                            onDelete = {
                                val uid = auth.currentUser?.uid ?: return@DashboardMeterCard
                                database.child("Users")
                                    .child(uid)
                                    .child("meters")
                                    .child(meter.meterId)
                                    .removeValue()
                            }
                        )
                    }

                    if (meters.isEmpty()) {
                        item {
                            Text("No meters yet", color = AppTheme.White)
                        }
                    }
                }
            }
        }
    }
}