package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import com.example.data.GameCatalog
import com.example.ui.model.CakeRecipe
import com.example.ui.model.PlacedTopping
import com.example.ui.model.ToppingKind
import com.example.ui.theme.BurntCocoa
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.GoldenCrust
import com.example.ui.theme.PistachioMint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Preallocated reusable constants to minimize GC allocations during 60fps Canvas draws
private val PlateShadowColor = CocoaInk.copy(alpha = 0.13f)
private val PlateFootColor = Color(0xFFE7DCD2)
private val PlateStemColor = Color(0xFFF4ECE4)
private val PlateRimColor = Color(0xFFDCCBBC)
private val PlateGradient = listOf(Color.White, Color(0xFFEDE2D8))
private val CreamStripeColor = Color(0xFFFFF8EC).copy(alpha = 0.88f)
private val OutlineInkColor = CocoaInk.copy(alpha = 0.72f)
private val FrostOutlineColor = CocoaInk.copy(alpha = 0.5f)
private val BerryRed = Color(0xFFE53955)
private val BerrySeedColor = Color(0xFFFFE58F)
private val BerryOutline = CocoaInk.copy(alpha = 0.55f)
private val CherryStemColor = Color(0xFF4CAF50)
private val CherryRed = Color(0xFFD6243D)
private val CherryOutline = CocoaInk.copy(alpha = 0.45f)
private val ChocoColor = Color(0xFF4E2A1E)
private val ChocoHighlight = Color(0xFF8A5A46)
private val FlowerPetal = Color(0xFFFFA8C8)
private val FlowerCenter = Color(0xFFFFD166)
private val MacaronCream = Color(0xFFFFFBF2)
private val MintLight = Color(0xFF47C998)
private val CandleStripe = Color(0xFFFFF4C9)
private val FlameOuter = Color(0xFFFF9800)
private val FlameInner = Color(0xFFFFEB3B)

private val SprinklePalette = listOf(
    Color(0xFFFF5C8A),
    Color(0xFF39C69B),
    Color(0xFFFFC93C),
    Color(0xFF6B8AFF)
)
private val SprinkleAngles = floatArrayOf(28f, -32f, 12f, -18f, 45f)
private val SprinkleNormX = floatArrayOf(-0.5f, 0.35f, 0f, -0.35f, 0.55f)
private val SprinkleNormY = floatArrayOf(-0.25f, -0.35f, 0.25f, 0.45f, 0.2f)
private val RosetteAnglesCos = FloatArray(7) { i -> cos((i.toFloat() / 7f) * 2f * PI.toFloat() + 0.2f) }
private val RosetteAnglesSin = FloatArray(7) { i -> sin((i.toFloat() / 7f) * 2f * PI.toFloat() + 0.2f) }
private val FlowerCos = FloatArray(5) { i -> cos(i * (2f * PI.toFloat() / 5f)) }
private val FlowerSin = FloatArray(5) { i -> sin(i * (2f * PI.toFloat() / 5f)) }
private val DripWave = FloatArray(6) { i -> sin((i + 0.5f) / 6f * PI).toFloat() }

/**
 * Zero-churn Jetpack Compose Canvas renderer using drawWithCache to reuse Paths,
 * Strokes, and Brushes across frames instead of reallocating during baking or drags.
 */
@Composable
fun CakeCanvas(
    batterId: String,
    frostingId: String,
    frostingCoverage: Float,
    toppings: List<PlacedTopping>,
    modifier: Modifier = Modifier,
    bakeProgress: Float = 0.64f,
    showPedestal: Boolean = true
) {
    val batter = remember(batterId) { GameCatalog.batterById(batterId) }
    val frosting = remember(frostingId) { GameCatalog.frostingById(frostingId) }

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val centerX = w / 2f

            // Preallocate geometry objects cached for the slot dimensions
            val plateBrush = Brush.verticalGradient(
                colors = PlateGradient,
                startY = h * 0.735f,
                endY = h * 0.855f
            )
            val bodyStroke = Stroke(width = w * 0.014f, cap = StrokeCap.Round)
            val rimStroke = Stroke(width = w * 0.012f)
            val frostStroke = Stroke(width = w * 0.011f)
            val stripeStroke = Stroke(width = h * 0.032f, cap = StrokeCap.Round)

            // Preallocate reusable Paths mutated cleanly inside onDraw
            val bodyPath = Path()
            val tempPath = Path()

            val bodyWidth = w * 0.66f
            val bodyLeft = centerX - bodyWidth / 2f
            val baseY = h * 0.77f
            val ellipseH = h * 0.15f
            val toppingRadius = w * 0.075f
            val berryOutlineStroke = Stroke(toppingRadius * 0.14f)
            val cherryOutlineStroke = Stroke(toppingRadius * 0.13f)
            val cherryStemStroke = Stroke(width = toppingRadius * 0.2f, cap = StrokeCap.Round)

            onDrawBehind {
                val bakedTint = when {
                    bakeProgress < 0.64f -> lerp(batter.color, GoldenCrust, (bakeProgress / 0.64f) * 0.18f)
                    bakeProgress < 0.85f -> lerp(batter.color, GoldenCrust, 0.28f)
                    else -> lerp(batter.color, BurntCocoa, ((bakeProgress - 0.85f) / 0.15f).coerceIn(0f, 0.65f))
                }
                val sideShadow = lerp(bakedTint, CocoaInk, 0.22f)
                val rise = 0.78f + (bakeProgress.coerceIn(0f, 0.7f) / 0.7f) * 0.22f

                if (showPedestal) {
                    val standTopY = h * 0.78f
                    drawOval(
                        color = PlateShadowColor,
                        topLeft = Offset(centerX - w * 0.30f, h * 0.90f),
                        size = Size(w * 0.60f, h * 0.08f)
                    )
                    drawOval(
                        color = PlateFootColor,
                        topLeft = Offset(centerX - w * 0.17f, h * 0.86f),
                        size = Size(w * 0.34f, h * 0.07f)
                    )
                    drawRect(
                        color = PlateStemColor,
                        topLeft = Offset(centerX - w * 0.055f, standTopY + h * 0.02f),
                        size = Size(w * 0.11f, h * 0.09f)
                    )
                    drawOval(
                        brush = plateBrush,
                        topLeft = Offset(centerX - w * 0.42f, standTopY - h * 0.045f),
                        size = Size(w * 0.84f, h * 0.12f)
                    )
                    drawOval(
                        color = PlateRimColor,
                        topLeft = Offset(centerX - w * 0.42f, standTopY - h * 0.045f),
                        size = Size(w * 0.84f, h * 0.12f),
                        style = rimStroke
                    )
                }

                val bodyHeight = h * 0.40f * rise
                val topY = baseY - bodyHeight

                bodyPath.reset()
                bodyPath.moveTo(bodyLeft, topY + ellipseH / 2f)
                bodyPath.lineTo(bodyLeft, baseY - ellipseH / 2f)
                bodyPath.arcTo(
                    rect = Rect(bodyLeft, baseY - ellipseH, bodyLeft + bodyWidth, baseY),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                bodyPath.lineTo(bodyLeft + bodyWidth, topY + ellipseH / 2f)
                bodyPath.close()

                drawPath(
                    path = bodyPath,
                    brush = Brush.horizontalGradient(
                        0f to sideShadow,
                        0.35f to bakedTint,
                        0.7f to bakedTint,
                        1f to sideShadow,
                        startX = bodyLeft,
                        endX = bodyLeft + bodyWidth
                    )
                )

                val stripeY = topY + bodyHeight * 0.56f
                drawArc(
                    color = CreamStripeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(bodyLeft + 1f, stripeY - ellipseH * 0.52f),
                    size = Size(bodyWidth - 2f, ellipseH * 0.9f),
                    style = stripeStroke
                )

                val dotColor = sideShadow.copy(alpha = 0.35f)
                drawCircle(dotColor, w * 0.011f, Offset(bodyLeft + bodyWidth * 0.2f, topY + bodyHeight * 0.35f))
                drawCircle(dotColor, w * 0.009f, Offset(bodyLeft + bodyWidth * 0.78f, topY + bodyHeight * 0.40f))
                drawCircle(dotColor, w * 0.012f, Offset(bodyLeft + bodyWidth * 0.32f, topY + bodyHeight * 0.76f))
                drawCircle(dotColor, w * 0.009f, Offset(bodyLeft + bodyWidth * 0.68f, topY + bodyHeight * 0.73f))

                drawOval(
                    color = lerp(bakedTint, Color.White, 0.08f),
                    topLeft = Offset(bodyLeft, topY),
                    size = Size(bodyWidth, ellipseH)
                )
                drawPath(path = bodyPath, color = OutlineInkColor, style = bodyStroke)

                val cov = frostingCoverage.coerceIn(0f, 1f)
                if (cov > 0.02f) {
                    val scaleW = bodyWidth * (0.45f + 0.57f * cov)
                    val fLeft = centerX - scaleW / 2f
                    val fTop = topY - h * 0.01f
                    val fEllipseH = ellipseH * (0.55f + 0.52f * cov)

                    if (cov > 0.32f) {
                        val dripFactor = ((cov - 0.32f) / 0.68f).coerceIn(0f, 1f)
                        val stepW = scaleW / 6f
                        for (i in 0 until 6) {
                            val dripX = fLeft + stepW * (i + 0.5f)
                            val baseDripH = if (i % 2 == 0) h * 0.11f else h * 0.068f
                            val dripH = baseDripH * dripFactor
                            val dripW = stepW * 0.52f
                            val dropStartY = fTop + fEllipseH * 0.55f + DripWave[i] * (fEllipseH * 0.38f)

                            drawRoundRect(
                                color = frosting.color,
                                topLeft = Offset(dripX - dripW / 2f, dropStartY - h * 0.02f),
                                size = Size(dripW, dripH),
                                cornerRadius = CornerRadius(dripW / 2f, dripW / 2f)
                            )
                            drawCircle(
                                color = frosting.highlightColor.copy(alpha = 0.7f),
                                radius = dripW * 0.14f,
                                center = Offset(dripX - dripW * 0.16f, dropStartY + dripH * 0.45f)
                            )
                        }
                    }

                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(frosting.highlightColor, frosting.color),
                            startY = fTop,
                            endY = fTop + fEllipseH
                        ),
                        topLeft = Offset(fLeft, fTop),
                        size = Size(scaleW, fEllipseH)
                    )
                    drawOval(
                        color = FrostOutlineColor,
                        topLeft = Offset(fLeft, fTop),
                        size = Size(scaleW, fEllipseH),
                        style = frostStroke
                    )

                    if (cov >= 0.72f) {
                        val puffColor = lerp(frosting.color, Color.White, 0.45f)
                        val puffHighlight = Color.White.copy(alpha = 0.85f)
                        val pr = w * 0.048f
                        val rx = scaleW * 0.39f
                        val ry = fEllipseH * 0.32f
                        val cy = fTop + fEllipseH * 0.50f
                        for (i in 0 until 7) {
                            val px = centerX + RosetteAnglesCos[i] * rx
                            val py = cy + RosetteAnglesSin[i] * ry
                            drawCircle(color = puffColor, radius = pr, center = Offset(px, py))
                            drawCircle(color = puffHighlight, radius = pr * 0.48f, center = Offset(px - pr * 0.2f, py - pr * 0.2f))
                        }
                    }
                }

                for (i in toppings.indices) {
                    val placed = toppings[i]
                    val item = GameCatalog.toppingById(placed.toppingId)
                    val tx = placed.normalizedX * w
                    val ty = placed.normalizedY * h
                    rotate(degrees = placed.rotationDeg, pivot = Offset(tx, ty)) {
                        drawToppingCached(
                            kind = item.kind,
                            center = Offset(tx, ty),
                            radius = toppingRadius,
                            color = item.color,
                            path = tempPath,
                            berryStroke = berryOutlineStroke,
                            cherryStroke = cherryOutlineStroke,
                            stemStroke = cherryStemStroke
                        )
                    }
                }
            }
        }
    )
}

private fun DrawScope.drawToppingCached(
    kind: ToppingKind,
    center: Offset,
    radius: Float,
    color: Color,
    path: Path,
    berryStroke: Stroke,
    cherryStroke: Stroke,
    stemStroke: Stroke
) {
    when (kind) {
        ToppingKind.STRAWBERRY -> {
            path.reset()
            path.moveTo(center.x, center.y + radius * 1.15f)
            path.cubicTo(
                center.x - radius * 1.1f, center.y + radius * 0.2f,
                center.x - radius * 0.9f, center.y - radius * 0.85f,
                center.x, center.y - radius * 0.65f
            )
            path.cubicTo(
                center.x + radius * 0.9f, center.y - radius * 0.85f,
                center.x + radius * 1.1f, center.y + radius * 0.2f,
                center.x, center.y + radius * 1.15f
            )
            path.close()
            drawPath(path, color = BerryRed)
            drawPath(path, color = BerryOutline, style = berryStroke)
            drawCircle(BerrySeedColor, radius * 0.10f, Offset(center.x - radius * 0.28f, center.y))
            drawCircle(BerrySeedColor, radius * 0.10f, Offset(center.x + radius * 0.28f, center.y))
            drawCircle(BerrySeedColor, radius * 0.10f, Offset(center.x, center.y + radius * 0.42f))
            drawOval(
                color = PistachioMint,
                topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.95f),
                size = Size(radius * 1.1f, radius * 0.45f)
            )
        }

        ToppingKind.CHERRY -> {
            path.reset()
            path.moveTo(center.x, center.y - radius * 0.45f)
            path.quadraticTo(
                center.x + radius * 0.35f, center.y - radius * 1.35f,
                center.x + radius * 0.85f, center.y - radius * 1.25f
            )
            drawPath(path, color = CherryStemColor, style = stemStroke)
            drawCircle(color = CherryRed, radius = radius * 0.82f, center = center)
            drawCircle(color = CherryOutline, radius = radius * 0.82f, center = center, style = cherryStroke)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = radius * 0.22f,
                center = Offset(center.x - radius * 0.26f, center.y - radius * 0.28f)
            )
        }

        ToppingKind.SPRINKLES -> {
            val sprW = radius * 0.72f
            val sprH = radius * 0.26f
            val corner = CornerRadius(radius * 0.13f, radius * 0.13f)
            for (idx in 0 until 5) {
                val px = center.x + SprinkleNormX[idx] * radius
                val py = center.y + SprinkleNormY[idx] * radius
                rotate(SprinkleAngles[idx], pivot = Offset(px, py)) {
                    drawRoundRect(
                        color = SprinklePalette[idx % SprinklePalette.size],
                        topLeft = Offset(px - sprW / 2f, py - sprH / 2f),
                        size = Size(sprW, sprH),
                        cornerRadius = corner
                    )
                }
            }
        }

        ToppingKind.CHOCO_CHIP -> {
            path.reset()
            path.moveTo(center.x, center.y - radius * 0.9f)
            path.quadraticTo(center.x + radius * 0.9f, center.y + radius * 0.1f, center.x + radius * 0.65f, center.y + radius * 0.6f)
            path.quadraticTo(center.x, center.y + radius * 0.85f, center.x - radius * 0.65f, center.y + radius * 0.6f)
            path.quadraticTo(center.x - radius * 0.9f, center.y + radius * 0.1f, center.x, center.y - radius * 0.9f)
            path.close()
            drawPath(path, color = ChocoColor)
            drawCircle(ChocoHighlight, radius * 0.18f, Offset(center.x - radius * 0.22f, center.y + radius * 0.1f))
        }

        ToppingKind.SUGAR_FLOWER -> {
            val d = radius * 0.55f
            val pr = radius * 0.44f
            for (i in 0 until 5) {
                drawCircle(color = FlowerPetal, radius = pr, center = Offset(center.x + FlowerCos[i] * d, center.y + FlowerSin[i] * d))
            }
            drawCircle(color = FlowerCenter, radius = radius * 0.36f, center = center)
        }

        ToppingKind.MACARON -> {
            drawOval(
                color = color,
                topLeft = Offset(center.x - radius * 0.95f, center.y - radius * 0.15f),
                size = Size(radius * 1.9f, radius * 0.78f)
            )
            drawRoundRect(
                color = MacaronCream,
                topLeft = Offset(center.x - radius * 0.9f, center.y - radius * 0.18f),
                size = Size(radius * 1.8f, radius * 0.28f),
                cornerRadius = CornerRadius(radius * 0.14f, radius * 0.14f)
            )
            drawOval(
                color = lerp(color, Color.White, 0.22f),
                topLeft = Offset(center.x - radius * 0.95f, center.y - radius * 0.72f),
                size = Size(radius * 1.9f, radius * 0.72f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.56f),
                size = Size(radius * 0.6f, radius * 0.24f)
            )
        }

        ToppingKind.MINT_LEAF -> {
            rotate(-24f, pivot = center) {
                drawOval(
                    color = PistachioMint,
                    topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.42f),
                    size = Size(radius * 1.25f, radius * 0.75f)
                )
            }
            rotate(24f, pivot = center) {
                drawOval(
                    color = MintLight,
                    topLeft = Offset(center.x - radius * 0.35f, center.y - radius * 0.42f),
                    size = Size(radius * 1.25f, radius * 0.75f)
                )
            }
        }

        ToppingKind.GOLD_CANDLE -> {
            drawRoundRect(
                color = CaramelGold,
                topLeft = Offset(center.x - radius * 0.28f, center.y - radius * 0.95f),
                size = Size(radius * 0.56f, radius * 1.55f),
                cornerRadius = CornerRadius(radius * 0.18f, radius * 0.18f)
            )
            drawLine(
                color = CandleStripe,
                start = Offset(center.x - radius * 0.24f, center.y - radius * 0.3f),
                end = Offset(center.x + radius * 0.24f, center.y - radius * 0.65f),
                strokeWidth = radius * 0.16f
            )
            drawOval(
                color = FlameOuter,
                topLeft = Offset(center.x - radius * 0.26f, center.y - radius * 1.75f),
                size = Size(radius * 0.52f, radius * 0.82f)
            )
            drawOval(
                color = FlameInner,
                topLeft = Offset(center.x - radius * 0.14f, center.y - radius * 1.58f),
                size = Size(radius * 0.28f, radius * 0.50f)
            )
        }
    }
}

@Composable
fun MiniRecipeCake(
    recipe: CakeRecipe,
    size: Dp,
    modifier: Modifier = Modifier
) {
    // Remember generated preview toppings list so scrolling/recomposition never reallocates
    val previewToppings = remember(recipe.id) {
        recipe.toppingIds.mapIndexed { idx, tid ->
            val x = when (recipe.toppingIds.size) {
                1 -> 0.50f
                2 -> if (idx == 0) 0.37f else 0.63f
                else -> 0.30f + idx * 0.20f
            }
            PlacedTopping(
                id = idx.toLong(),
                toppingId = tid,
                normalizedX = x,
                normalizedY = 0.26f,
                rotationDeg = if (idx % 2 == 0) -6f else 6f
            )
        }
    }
    CakeCanvas(
        batterId = recipe.batterId,
        frostingId = recipe.frostingId,
        frostingCoverage = 1f,
        toppings = previewToppings,
        bakeProgress = 0.64f,
        showPedestal = true,
        modifier = modifier.size(size)
    )
}
