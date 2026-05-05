package com.bronze.powerwatch.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bronze.powerwatch.ui.components.GlassCard
import com.bronze.powerwatch.ui.theme.AppTheme

@Composable
fun DashboardMeterCard(
    meter: MeterUi,
    onPay: () -> Unit,
    onHistory: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    // ── Confirm-delete dialog ─────────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = AppTheme.NavyDark,
            title = { Text("Remove Meter", color = AppTheme.White, fontWeight = FontWeight.Bold) },
            text  = { Text("Remove \"${meter.meterName}\"? This cannot be undone.", color = AppTheme.SubText) },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                    Text("Remove", color = AppTheme.ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = AppTheme.SubText)
                }
            }
        )
    }

    GlassCard {

        // ── Header row: name + type badge ─────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = null,
                    tint = AppTheme.CyanAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = meter.meterName,
                    color = AppTheme.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Prepaid / Postpaid badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                AppTheme.CyanAccent.copy(alpha = 0.25f),
                                AppTheme.BrandBlue.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        AppTheme.CyanAccent.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = meter.meterType,
                    color = AppTheme.CyanAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Meter number ──────────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                tint = AppTheme.SubText,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = meter.meterNumber,
                color = AppTheme.SubText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // ── Location (if present) ─────────────────────────────────────────────
        if (meter.location.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = AppTheme.GoldAccent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = meter.location,
                    color = AppTheme.SubText,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // ── Token balance ─────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            AppTheme.CyanAccent.copy(alpha = 0.08f),
                            AppTheme.BrandBlue.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(1.dp, AppTheme.CyanAccent.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Token Balance", color = AppTheme.SubText, fontSize = 12.sp)
                Text(
                    text = "kWh %.2f".format(meter.tokenBalance),
                    color = AppTheme.CyanAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Action buttons ────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Pay / Buy Tokens
            Button(
                onClick = onPay,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AppTheme.CyanAccent),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Pay", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            // History
            OutlinedButton(
                onClick = onHistory,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AppTheme.CyanAccent.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.List, null, tint = AppTheme.CyanAccent, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("History", color = AppTheme.CyanAccent, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Delete
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AppTheme.ErrorRed.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Delete, null, tint = AppTheme.ErrorRed, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Remove", color = AppTheme.ErrorRed, fontSize = 13.sp)
            }
        }
    }
}