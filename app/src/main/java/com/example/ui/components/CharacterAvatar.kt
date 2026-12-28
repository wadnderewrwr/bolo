package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.GameCatalog
import com.example.ui.model.BakeryCustomer
import com.example.ui.model.CustomerMood
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.OvenAmber
import com.example.ui.theme.OvenRed
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink

/**
 * Animated, memory-optimized Coil customer portrait:
 * - Idle breathing/bobbing while waiting
 * - Gentle impatient shake when timer drops low
 * - Joyful hop when celebrating
 * - Archetype badge (VIP, CRÍTICO, CRIANÇA, EXIGENTE, MISTÉRIO, SURPRESA)
 */
@Composable
fun CustomerAvatar(
    customer: BakeryCustomer,
    size: Dp,
    modifier: Modifier = Modifier,
    mood: CustomerMood = CustomerMood.HAPPY,
    reduceAnimations: Boolean = false,
    ringColor: Color = Color.White,
    showBadge: Boolean = true,
    showMoodIcon: Boolean = false
) {
    val isPreview = LocalInspectionMode.current
    val fallbackPainter = painterResource(customer.localFallbackRes)
    val context = LocalContext.current
    val pxSize = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(64) }

    val imageModel = remember(customer.id, pxSize, isPreview) {
        if (isPreview) {
            customer.localFallbackRes
        } else {
            ImageRequest.Builder(context)
                .data(GameCatalog.diceBearUrl(customer))
                .size(pxSize, pxSize)
                .precision(Precision.INEXACT)
                .memoryCacheKey("cust_${customer.id}_$pxSize")
                .diskCacheKey("cust_${customer.id}")
                .allowHardware(true)
                .crossfade(180)
                .build()
        }
    }

    val motion = if (reduceAnimations || isPreview) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "cust_life_${customer.id}")
        val dur = when (mood) {
            CustomerMood.CELEBRATING -> 420
            CustomerMood.IMPATIENT -> 280
            else -> 1600
        }
        val v by inf.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(dur, easing = LinearEasing), RepeatMode.Reverse),
            label = "cust_bob"
        )
        v
    }

    val borderColor = when (mood) {
        CustomerMood.IMPATIENT -> OvenRed
        CustomerMood.SAD -> Color(0xFF9E9E9E)
        CustomerMood.CELEBRATING -> CaramelGold
        else -> if (customer.type.badge.isNotEmpty()) customer.accentColor else ringColor
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                when (mood) {
                    CustomerMood.CELEBRATING -> {
                        translationY = -kotlin.math.abs(motion) * 14f
                        scaleX = 1f + kotlin.math.abs(motion) * 0.04f
                        scaleY = 1f + kotlin.math.abs(motion) * 0.04f
                    }
                    CustomerMood.IMPATIENT -> {
                        translationX = motion * 5f
                        rotationZ = motion * 3.5f
                    }
                    CustomerMood.SAD -> {
                        translationY = 4f
                        scaleY = 0.96f
                    }
                    else -> {
                        translationY = motion * 3.5f
                        scaleY = 1f + motion * 0.015f
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(5.dp, CircleShape, ambientColor = CocoaInk.copy(alpha = 0.2f))
                .clip(CircleShape)
                .background(customer.bgColor)
                .border(3.5.dp, borderColor, CircleShape)
        ) {
            AsyncImage(
                model = imageModel,
                contentDescription = "Cliente ${customer.name}",
                placeholder = fallbackPainter,
                error = fallbackPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showBadge && customer.type.badge.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(customer.accentColor)
                    .border(2.dp, Color.White, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = customer.type.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (customer.accentColor == CaramelGold) CocoaInk else Color.White
                )
            }
        }

        if (showMoodIcon) {
            val (icon, bg) = when (mood) {
                CustomerMood.HAPPY -> Icons.Rounded.SentimentVerySatisfied to PistachioMint
                CustomerMood.WAITING -> Icons.Rounded.SentimentSatisfiedAlt to OvenAmber
                CustomerMood.IMPATIENT -> Icons.Rounded.Warning to OvenRed
                CustomerMood.SAD -> Icons.Rounded.SentimentDissatisfied to Color(0xFF757575)
                CustomerMood.CELEBRATING -> Icons.Rounded.AutoAwesome to CaramelGold
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Humor do cliente",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun BakerMascotAvatar(
    drawableRes: Int,
    contentDescription: String,
    size: Dp,
    modifier: Modifier = Modifier,
    ringColor: Color = StrawberryPink
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val pxSize = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(64) }
    val previewPainter = if (isPreview) painterResource(drawableRes) else null

    val imageModel = remember(drawableRes, pxSize, isPreview) {
        if (isPreview) {
            drawableRes
        } else {
            ImageRequest.Builder(context)
                .data(drawableRes)
                .size(pxSize, pxSize)
                .precision(Precision.INEXACT)
                .allowHardware(true)
                .memoryCacheKey("mascot_${drawableRes}_$pxSize")
                .build()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFFFFF3E0))
            .border(2.5.dp, ringColor, CircleShape)
    ) {
        AsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
