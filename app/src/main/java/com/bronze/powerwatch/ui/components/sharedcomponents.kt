package com.bronze.powerwatch.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bronze.powerwatch.ui.theme.AppTheme

// ── Styled text field ─────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = AppTheme.SubText, fontSize = 12.sp) },
        placeholder = { Text(placeholder, color = AppTheme.SubText.copy(0.45f), fontSize = 13.sp) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor          = AppTheme.White,
            unfocusedTextColor        = AppTheme.White.copy(0.85f),
            disabledTextColor         = AppTheme.SubText,
            focusedBorderColor        = AppTheme.CyanAccent,
            unfocusedBorderColor      = AppTheme.White.copy(0.2f),
            focusedContainerColor     = AppTheme.White.copy(0.07f),
            unfocusedContainerColor   = AppTheme.White.copy(0.04f),
            disabledContainerColor    = AppTheme.White.copy(0.02f),
            cursorColor               = AppTheme.CyanAccent,
            focusedLabelColor         = AppTheme.CyanAccent,
            focusedLeadingIconColor   = AppTheme.CyanAccent,
            unfocusedLeadingIconColor = AppTheme.SubText
        )
    )
}

// ── Primary button ────────────────────────────────────────────────────────────
@Composable
fun PwButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = "Please wait…"
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().height(54.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (enabled && !isLoading) AppTheme.ButtonGradient
                    else Brush.horizontalGradient(listOf(AppTheme.SubText.copy(0.25f), AppTheme.SubText.copy(0.25f)))
                )
        )
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            elevation = ButtonDefaults.buttonElevation(0.dp),
            enabled = enabled && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = AppTheme.White,
                    modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(loadingText, color = AppTheme.White, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                    fontFamily = FontFamily.Monospace)
            } else {
                Text(text, color = AppTheme.White, fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp,
                    fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// ── Error banner ──────────────────────────────────────────────────────────────
@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppTheme.ErrorRed.copy(0.12f))
            .border(1.dp, AppTheme.ErrorRed.copy(0.4f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Icon(Icons.Default.Warning, null, tint = AppTheme.ErrorRed,
            modifier = Modifier.size(16.dp))
        Text(message, color = AppTheme.ErrorRed, fontSize = 12.sp)
    }
}

// ── Glass card ────────────────────────────────────────────────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.SurfaceGlass)
            .border(
                1.dp,
                Brush.linearGradient(listOf(
                    AppTheme.White.copy(0.22f), Color.Transparent, AppTheme.White.copy(0.07f)
                )),
                RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Column(content = content)
    }
}

// ── Bottom nav item ───────────────────────────────────────────────────────────
@Composable
fun RowScope.PwNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        icon = {
            Box(
                modifier = if (selected)
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.CyanAccent.copy(0.18f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                else Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, label,
                    tint = if (selected) AppTheme.CyanAccent else AppTheme.IconDim,
                    modifier = Modifier.size(20.dp))
            }
        },
        label = {
            Text(label,
                color = if (selected) AppTheme.CyanAccent else AppTheme.LabelDim,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                letterSpacing = 0.5.sp)
        },
        selected = selected,
        onClick = onClick,
        colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
    )
}

// ── Top app bar ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwTopBar(
    title: String,
    subtitle: String,
    shimmerAlpha: Float,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxWidth().background(AppTheme.TopBarGradient)) {
        Box(modifier = Modifier.matchParentSize().background(
            Brush.horizontalGradient(listOf(
                Color.Transparent, AppTheme.CyanAccent.copy(shimmerAlpha), Color.Transparent
            ))
        ))
        TopAppBar(
            title = {
                Column {
                    Text(title, fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold, fontSize = 17.sp,
                        letterSpacing = 1.5.sp, color = AppTheme.White)
                    Text(subtitle, fontSize = 10.sp, color = AppTheme.CyanAccent,
                        letterSpacing = 1.sp, fontFamily = FontFamily.Monospace)
                }
            },
            navigationIcon = navigationIcon,
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).align(Alignment.BottomCenter)
            .background(Brush.horizontalGradient(listOf(
                Color.Transparent, AppTheme.CyanAccent.copy(0.55f), Color.Transparent
            ))))
    }
}

// ── Animated ambient orbs (background decoration) ─────────────────────────────
@Composable
fun AmbientOrbs(orbY: Float, orbOpacity: Float) {
    Box(modifier = Modifier.size(200.dp).offset(x = (-50).dp, y = (orbY - 10).dp)
        .background(Brush.radialGradient(
            listOf(AppTheme.CyanAccent.copy(orbOpacity), Color.Transparent)), CircleShape))
    Box(modifier = Modifier.size(150.dp).offset(x = 270.dp, y = (-orbY + 50).dp)
        .background(Brush.radialGradient(
            listOf(AppTheme.GoldAccent.copy(orbOpacity * 0.6f), Color.Transparent)), CircleShape))
}

// ── Shimmer animation helper ──────────────────────────────────────────────────
@Composable
fun rememberShimmerAlpha(): Float {
    val shimmer = rememberInfiniteTransition(label = "shimmer")
    val alpha by shimmer.animateFloat(
        initialValue = 0f, targetValue = 0.06f,
        animationSpec = infiniteRepeatable(tween(2600, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "shimmerAlpha"
    )
    return alpha
}

// ── Orb animation helper ──────────────────────────────────────────────────────
data class OrbState(val orbY: Float, val orbOpacity: Float)

@Composable
fun rememberOrbState(): OrbState {
    val anim = rememberInfiniteTransition(label = "orb")
    val orbY by anim.animateFloat(0f, 18f,
        infiniteRepeatable(tween(2800, easing = EaseInOutSine), RepeatMode.Reverse), label = "orbY")
    val orbOpacity by anim.animateFloat(0.15f, 0.32f,
        infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "orbOp")
    return OrbState(orbY, orbOpacity)
}

// ── Section header with left accent bar ───────────────────────────────────────
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.width(3.dp).height(18.dp)
            .background(AppTheme.CyanAccent, RoundedCornerShape(2.dp)))
        Text(title, color = AppTheme.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

// ── Stat chip for dashboard cards ─────────────────────────────────────────────
@Composable
fun StatChip(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier
        .shadow(8.dp, RoundedCornerShape(16.dp))
        .clip(RoundedCornerShape(16.dp))
        .background(AppTheme.SurfaceGlass)
        .border(1.dp, Brush.linearGradient(listOf(tint.copy(0.22f), Color.Transparent)), RoundedCornerShape(16.dp))
        .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = AppTheme.SubText, fontSize = 9.sp,
                letterSpacing = 1.5.sp, fontFamily = FontFamily.Monospace)
            Text(value, color = tint, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
        }
    }
}