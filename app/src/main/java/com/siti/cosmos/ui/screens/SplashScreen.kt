package com.siti.cosmos.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siti.cosmos.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    // ── Animations ─────────────────────────────────────────────────────────────
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.75f) }
    val ringScale = remember { Animatable(0.6f) }
    val ringAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Ring pulse in
        ringScale.animateTo(1f, tween(900, easing = EaseOutCubic))
        ringAlpha.animateTo(1f, tween(600, easing = EaseOutCubic))

        // Logo fade + scale in
        alpha.animateTo(1f, tween(600, easing = EaseOutCubic))
        scale.animateTo(1f, tween(700, easing = EaseOutBack))

        // Tagline fade in
        delay(200)
        taglineAlpha.animateTo(1f, tween(500))

        delay(1400)

        // Fade out everything
        alpha.animateTo(0f, tween(400))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBlack),
        contentAlignment = Alignment.Center
    ) {
        // ── Ambient glow blobs ──────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(380.dp)
                .scale(ringScale.value)
                .alpha(ringAlpha.value * 0.35f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.5f), Color.Transparent)
                    )
                )
                .blur(60.dp)
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-60).dp, y = 80.dp)
                .alpha(ringAlpha.value * 0.25f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SoftViolet.copy(alpha = 0.6f), Color.Transparent)
                    )
                )
                .blur(50.dp)
        )

        // ── Main content ────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Orbital ring decoration
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .alpha(ringAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                // Outer ring
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricBlue.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Inner ring
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricBlue.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Core
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricBlue.copy(alpha = 0.4f),
                                    SpaceNavy
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", fontSize = 22.sp, color = White90)
                }
            }

            Spacer(Modifier.height(28.dp))

            // App name
            Text(
                text          = "COSMOS",
                fontSize      = 46.sp,
                fontWeight    = FontWeight.Black,
                color         = White,
                letterSpacing = 10.sp,
                textAlign     = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            // Gradient divider line
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, ElectricBlue, Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(10.dp))

            // Tagline
            Text(
                modifier      = Modifier.alpha(taglineAlpha.value),
                text          = "Space Explorer",
                fontSize      = 15.sp,
                fontWeight    = FontWeight.Light,
                color         = White50,
                letterSpacing = 4.sp,
                textAlign     = TextAlign.Center
            )
        }

        // ── Bottom caption ──────────────────────────────────────────────────────
        Text(
            text     = "Powered by NASA Open APIs",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .alpha(taglineAlpha.value * alpha.value),
            fontSize  = 11.sp,
            color     = White30,
            textAlign = TextAlign.Center
        )
    }
}
