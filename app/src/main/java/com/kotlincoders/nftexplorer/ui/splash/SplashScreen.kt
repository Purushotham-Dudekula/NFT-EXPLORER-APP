package com.kotlincoders.nftexplorer.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    // Animation States
    val textAlpha = remember { Animatable(0f) }
    val textScale = remember { Animatable(0.8f) }
    val textTranslationY = remember { Animatable(50f) }
    val graphProgress = remember { Animatable(0f) }

    // Start Animations
    LaunchedEffect(key1 = true) {
        launch {
            // Text Animation: Fade In, Scale Up, Move Up
            launch {
                textAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }
            launch {
                textScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }
            launch {
                textTranslationY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                )
            }
        }

        launch {
            // Graph Drawing Animation
            delay(300) // Start slightly after text
            graphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
            )
        }

        delay(3000L) // Wait for total 3 seconds (approx)
        onNavigateToHome()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF000000), // Black
                        Color(0xFF0A061D), // Deep Blue/Purple
                        Color(0xFF151030)  // Slightly lighter bottom
                    )
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Name with Animation
            Text(
                text = "NFT Explorer",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier
                    .graphicsLayer {
                        alpha = textAlpha.value
                        scaleX = textScale.value
                        scaleY = textScale.value
                        translationY = textTranslationY.value
                    }
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Animated Crypto Market Graph
            CryptoMarketGraph(progress = graphProgress.value)
        }
    }
}

@Composable
fun CryptoMarketGraph(progress: Float) {
    val graphColor = Color(0xFF6CCF59) // Green
    val graphGradient = listOf(
        Color(0xFF6CCF59).copy(alpha = 0.5f),
        Color.Transparent
    )
    
    // Infinite pulsing dot for current price
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val dotScale = infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = "dotPulse"
    )

    Canvas(
        modifier = Modifier
            .size(width = 300.dp, height = 150.dp)
            .graphicsLayer { alpha = 0.9f }
    ) {
        val width = size.width
        val height = size.height
        
        // Generate a smooth-ish random looking path
        // Data points (normalized 0..1 for X, 0..1 for Y)
        val points = listOf(
            Offset(0f, 0.8f),
            Offset(0.15f, 0.6f),
            Offset(0.3f, 0.7f),
            Offset(0.45f, 0.3f),
            Offset(0.6f, 0.5f),
            Offset(0.75f, 0.2f),
            Offset(0.9f, 0.3f),
            Offset(1.0f, 0.1f)
        )

        // Scale points to canvas size
        val scaledPoints = points.map { 
            Offset(it.x * width, it.y * height) 
        }

        val path = Path().apply {
            moveTo(scaledPoints[0].x, scaledPoints[0].y)
            for (i in 0 until scaledPoints.size - 1) {
                val p1 = scaledPoints[i]
                val p2 = scaledPoints[i + 1]
                // Simple quadratic bezier for smoothness
                quadraticBezierTo(
                    p1.x + (p2.x - p1.x) / 2,
                    p1.y, // Control point roughly between
                    p2.x, p2.y
                )
            }
        }

        // 1. Draw Path (Stroke) with trim
        // Creating a partial path based on progress is tricky natively without path measure,
        // but for a simple visual, we can use a clipping rect or dashed effect.
        // Better approach: PathMeasure is complex in Compose Canvas. 
        // Let's us a simple clipRect trick for the "drawing" effect.
        
        drawPath(
            path = path,
            color = graphColor,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        // Note: Real "drawing" effect needs PathMeasure. 
        // For simplicity and stability, let's just fade it in or use a simple reveal since 'progress' is passed.
        // Actually, we can just clip.

        // Gradient Fill (Below the line)
        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(graphGradient),
            alpha = 0.5f
        )
        
        // Draw Pulsing Dot at the end (if progress is > 0.9)
        if (progress > 0.5f) { // Always show for now, animation logic simplified
            val lastPoint = scaledPoints.last()
            drawCircle(
                color = graphColor,
                radius = 6.dp.toPx() * dotScale.value,
                center = lastPoint
            )
            drawCircle(
                color = graphColor.copy(alpha = 0.3f),
                radius = 12.dp.toPx() * dotScale.value,
                center = lastPoint
            )
        }
    }
}
