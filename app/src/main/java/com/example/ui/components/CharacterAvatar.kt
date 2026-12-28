package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StrawberryPink

/**
 * Memory-optimized Coil avatar component:
 * - Uses pre-parsed customer.bgColor (no Color.parseColor in composition)
 * - Remembers ImageRequest with exact pixel decode bounds to cap RAM usage
 * - Falls back smoothly to bundled custom character portraits
 */
@Composable
fun CustomerAvatar(
    customer: BakeryCustomer,
    size: Dp,
    modifier: Modifier = Modifier,
    ringColor: Color = Color.White,
    showVipBadge: Boolean = true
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

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(5.dp, CircleShape, ambientColor = CocoaInk.copy(alpha = 0.2f))
                .clip(CircleShape)
                .background(customer.bgColor)
                .border(3.5.dp, if (customer.isVip) CaramelGold else ringColor, CircleShape)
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

        if (showVipBadge && customer.isVip) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaramelGold)
                    .border(2.dp, Color.White, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "VIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = CocoaInk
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
