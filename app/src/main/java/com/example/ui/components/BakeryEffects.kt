package com.example.ui.components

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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.model.BakeryThemeDefinition
import com.example.ui.model.SeasonalEvent
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val BurstStarColors = arrayOf(
    Color(0xFFFFD166),
    Color(0xFFFF6B9E),
    Color(0xFF47C998),
    Color(0xFFFFFFFF)
)
private val CoinOuterColor = CaramelGold
private val CoinInnerColor = Color(0xFFFFE99A)
private val CoinEdgeColor = CaramelDeep

/**
 * Progressive visual evolution layer drawn over the sunlit bakery background.
 * Reflects player upgrades (lights, showcase shimmer, gourmet sign) and active seasonal event.
 */
@Composable
fun BakeryEnvironmentOverlay(
    progress: BakeryProgressSnapshot,
    theme: BakeryThemeDefinition,
    event: SeasonalEvent,
    reduceAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    val shimmer = if (reduceAnimations) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "bakery_lights")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
            label = "glow_pulse"
        )
        v
    }

    val lightsCount = 3 + progress.displayLevel * 2 + progress.signLevel

    Box(modifier = modifier.fillMaxSize()) {
        // Theme atmospheric tint
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(theme.topOverlay, theme.topOverlay.copy(alpha = theme.topOverlay.alpha * 0.85f), theme.bottomOverlay)
                    )
                )
        )

        // Progressive hanging fairy lights & seasonal garlands
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val wireY = h * 0.09f

            // Ambient corner glow when display/oven upgraded
            if (progress.ovenLevel >= 2 || progress.displayLevel >= 2) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.glowColor.copy(alpha = 0.22f + shimmer * 0.1f), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.65f),
                        radius = w * 0.55f
                    ),
                    center = Offset(w * 0.85f, h * 0.65f),
                    radius = w * 0.55f
                )
            }

            // Hanging festive lights reflecting bakery evolution
            val stepX = w / (lightsCount + 1)
            for (i in 1..lightsCount) {
                val lx = stepX * i
                val sag = sin((i.toFloat() / (lightsCount + 1)) * PI).toFloat() * 26.dp.toPx()
                val ly = wireY + sag
                val pulse = if ((i % 2) == 0) shimmer else (1f - shimmer)
                val bulbColor = when {
                    event.id == "event_christmas" -> if (i % 2 == 0) Color(0xFFFF595E) else Color(0xFF47C998)
                    event.id == "event_valentine" -> if (i % 2 == 0) Color(0xFFFF85A2) else Color(0xFFFFD6E0)
                    else -> if (i % 2 == 0) theme.glowColor else event.secondaryColor
                }
                // Halo
                drawCircle(
                    color = bulbColor.copy(alpha = 0.18f + pulse * 0.18f),
                    radius = (11f + pulse * 5f).dp.toPx(),
                    center = Offset(lx, ly)
                )
                // Bulb core
                drawCircle(
                    color = bulbColor.copy(alpha = 0.72f + pulse * 0.25f),
                    radius = 4.5.dp.toPx(),
                    center = Offset(lx, ly)
                )
            }
        }

        // Subtle unlocked Gourmet Sign badge on high sign levels
        if (progress.signLevel >= 2) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 64.dp, end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = event.primaryColor.copy(alpha = 0.88f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(1.5.dp, CaramelGold, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CaramelGold, modifier = Modifier.size(12.dp))
                        Text(
                            text = if (progress.signLevel >= 3) "Patisserie 5★" else event.decorationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Rising golden coin burst overlay triggered on cake deliveries and challenge claims.
 */
@Composable
fun FlyingCoinsOverlay(
    triggerTick: Int,
    reduceAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    if (triggerTick <= 0 || reduceAnimations) return
    val progress = remember(triggerTick) { Animatable(0f) }
    LaunchedEffect(triggerTick) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing))
    }
    val p = progress.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val startX = size.width * 0.5f
        val startY = size.height * 0.55f
        val targetX = size.width * 0.82f
        val targetY = size.height * 0.06f
        val alpha = (1f - p * p).coerceIn(0f, 1f)

        for (i in 0 until 8) {
            val spreadX = ((i - 3.5f) * 38f) * (1f - p * 0.5f)
            val arcLift = sin(p * PI).toFloat() * (120f + (i % 3) * 45f)
            val cx = startX + (targetX - startX) * p + spreadX * (1f - p)
            val cy = startY + (targetY - startY) * p - arcLift
            val r = (12f - p * 3f).dp.toPx()
            drawCircle(CoinOuterColor.copy(alpha = alpha), r, Offset(cx, cy))
            drawCircle(CoinInnerColor.copy(alpha = alpha), r * 0.68f, Offset(cx, cy))
            drawCircle(CoinEdgeColor.copy(alpha = alpha), r, Offset(cx, cy), style = Stroke(2.dp.toPx()))
        }
    }
}

/**
 * One-shot sparkle star burst rendered over the cake when baking hits the PERFECT spot.
 */
@Composable
fun StarBurstOverlay(
    triggerTick: Int,
    reduceAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    if (triggerTick <= 0 || reduceAnimations) return
    val anim = remember(triggerTick) { Animatable(0f) }
    LaunchedEffect(triggerTick) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(720, easing = FastOutSlowInEasing))
    }
    val p = anim.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.42f
        val maxR = size.minDimension * 0.42f
        val alpha = (1f - p).coerceIn(0f, 1f)
        for (i in 0 until 10) {
            val angle = (i / 10f) * 2f * PI.toFloat()
            val dist = p * maxR * (0.65f + (i % 2) * 0.35f)
            val px = cx + cos(angle) * dist
            val py = cy + sin(angle) * dist
            drawCircle(
                color = BurstStarColors[i % BurstStarColors.size].copy(alpha = alpha),
                radius = (7.5f * (1f - p * 0.4f)).dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Animated steam puffs drifting gently upward while the cake bakes inside the oven.
 */
@Composable
fun OvenSteamOverlay(
    isBaking: Boolean,
    reduceAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isBaking || reduceAnimations) return
    val inf = rememberInfiniteTransition(label = "oven_steam")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "steam_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (i in 0 until 4) {
            val p = (phase + i * 0.25f) % 1f
            val x = size.width * (0.30f + i * 0.13f) + sin(p * PI * 2f).toFloat() * 14f
            val y = size.height * (0.58f - p * 0.46f)
            val alpha = sin(p * PI).toFloat() * 0.36f
            val r = (10f + p * 18f).dp.toPx()
            drawCircle(color = Color.White.copy(alpha = alpha), radius = r, center = Offset(x, y))
        }
    }
}

/**
 * Subtle rotating whisk arc animation reacting directly to player stir taps.
 */
@Composable
fun WhiskSwirlOverlay(
    stirTick: Int,
    reduceAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    if (stirTick <= 0 || reduceAnimations) return
    val anim = remember(stirTick) { Animatable(0f) }
    LaunchedEffect(stirTick) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
    }
    val p = anim.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.50f
        val rx = size.width * 0.25f
        val ry = size.height * 0.08f
        val a = p * 2f * PI.toFloat()
        val wx = cx + cos(a) * rx
        val wy = cy + sin(a) * ry
        drawCircle(color = Color.White.copy(alpha = (1f - p) * 0.85f), radius = 12.dp.toPx(), center = Offset(wx, wy))
        drawCircle(color = CocoaInk.copy(alpha = (1f - p) * 0.4f), radius = 18.dp.toPx(), center = Offset(wx, wy), style = Stroke(3.dp.toPx()))
    }
}
