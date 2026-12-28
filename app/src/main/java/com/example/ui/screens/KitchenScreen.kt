package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.ui.components.CakeCanvas
import com.example.ui.components.MiniRecipeCake
import com.example.ui.components.OvenSteamOverlay
import com.example.ui.components.StarBurstOverlay
import com.example.ui.components.WhiskSwirlOverlay
import com.example.ui.model.ActiveOrder
import com.example.ui.model.BakeQuality
import com.example.ui.model.CakeStep
import com.example.ui.model.KitchenDraft
import com.example.ui.theme.BurntCocoa
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.OvenAmber
import com.example.ui.theme.OvenRed
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.PistachioSoft
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

private val OvenActiveBrush = Brush.verticalGradient(listOf(Color(0xFF6B3A2A), Color(0xFF9C4E2C)))
private val OvenIdleBrush = Brush.verticalGradient(listOf(Color(0xFFFFECD8), Color(0xFFFAD3B4)))
private val WorkbenchBrush = Brush.verticalGradient(listOf(Color(0xFFFFFCF7), Color(0xFFFFEEE2)))
private val GaugeRawColor = Color(0xFFF3E2CA)
private val GaugeBurntColor = BurntCocoa.copy(alpha = 0.8f)

@Composable
fun KitchenScreen(
    activeOrder: ActiveOrder?,
    draft: KitchenDraft,
    unlockedIds: Set<String>,
    ovenLevel: Int,
    reduceAnimations: Boolean,
    onGoToStep: (CakeStep) -> Unit,
    onSelectBatter: (String) -> Unit,
    onStirBatter: () -> Unit,
    onStartBaking: () -> Unit,
    onStopBaking: () -> Unit,
    onRebake: () -> Unit,
    onSelectFrosting: (String) -> Unit,
    onAddFrostingCoverage: (Float, Boolean) -> Unit,
    onCompleteFrosting: () -> Unit,
    onSelectTopping: (String) -> Unit,
    onPlaceTopping: (Float, Float) -> Unit,
    onAutoSprinkle: (String) -> Unit,
    onUndoTopping: () -> Unit,
    onClearToppings: () -> Unit,
    onDeliverCake: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val stageBrush = when {
        draft.step == CakeStep.BAKE && draft.isBaking -> OvenActiveBrush
        draft.step == CakeStep.BAKE -> OvenIdleBrush
        else -> WorkbenchBrush
    }

    val orderSummary = remember(activeOrder?.recipe?.id) {
        activeOrder?.recipe?.let { recipe ->
            val b = GameCatalog.batterById(recipe.batterId).name
            val f = GameCatalog.frostingById(recipe.frostingId).name
            val t = recipe.toppingIds.joinToString(", ") { GameCatalog.toppingById(it).name }
            "$b • $f • $t"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeOrder != null && orderSummary != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CreamSurface.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CreamOutline, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniRecipeCake(recipe = activeOrder.recipe, size = 56.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pedido de ${activeOrder.customer.name}: ${activeOrder.recipe.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CocoaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = orderSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        val timeColor = when {
                            activeOrder.timeFraction < 0.28f -> OvenRed
                            activeOrder.timeFraction < 0.55f -> OvenAmber
                            else -> PistachioMint
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = timeColor.copy(alpha = 0.16f),
                            modifier = Modifier.border(1.5.dp, timeColor, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "${activeOrder.remainingSeconds}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = timeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CakeStep.entries.forEach { step ->
                    val isCurrent = draft.step == step
                    val isDone = step.index < draft.step.index ||
                        (step == CakeStep.BAKE && draft.bakeFinished) ||
                        (step == CakeStep.BATTER && draft.mixProgress >= 1f)
                    Surface(
                        onClick = { onGoToStep(step) },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isCurrent -> StrawberryPink
                            isDone -> PistachioSoft
                            else -> CreamSurface.copy(alpha = 0.9f)
                        },
                        shadowElevation = if (isCurrent) 4.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                width = 1.5.dp,
                                color = when {
                                    isCurrent -> Color.White
                                    isDone -> PistachioMint
                                    else -> CreamOutline
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("step_${step.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            if (isDone && !isCurrent) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = PistachioMint,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                text = "${step.index + 1}. ${step.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCurrent) Color.White else CocoaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = CreamSurface.copy(alpha = 0.97f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, CreamOutline, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.32f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(stageBrush)
                            .border(
                                width = 3.dp,
                                color = if (draft.step == CakeStep.BAKE && draft.isBaking) OvenAmber else CreamOutline,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .pointerInput(draft.step) {
                                detectTapGestures { offset ->
                                    when (draft.step) {
                                        CakeStep.BATTER -> {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onStirBatter()
                                        }
                                        CakeStep.FROST -> {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAddFrostingCoverage(0.18f, true)
                                        }
                                        CakeStep.DECORATE -> {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPlaceTopping(
                                                offset.x / size.width.toFloat(),
                                                offset.y / size.height.toFloat()
                                            )
                                        }
                                        CakeStep.BAKE -> Unit
                                    }
                                }
                            }
                            .pointerInput(draft.step) {
                                if (draft.step == CakeStep.FROST) {
                                    detectDragGestures(
                                        onDragEnd = { onAddFrostingCoverage(0f, true) },
                                        onDragCancel = { onAddFrostingCoverage(0f, true) }
                                    ) { change, _ ->
                                        change.consume()
                                        onAddFrostingCoverage(0.036f, false)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val bounceScale by animateFloatAsState(
                            targetValue = if (draft.step == CakeStep.BATTER) 0.92f + draft.mixProgress * 0.08f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "cake_bounce"
                        )

                        CakeCanvas(
                            batterId = draft.selectedBatterId,
                            frostingId = draft.selectedFrostingId,
                            frostingCoverage = if (draft.step.index >= CakeStep.FROST.index) draft.frostingCoverage else 0f,
                            toppings = if (draft.step == CakeStep.DECORATE) draft.placedToppings else emptyList(),
                            bakeProgress = when (draft.step) {
                                CakeStep.BATTER -> 0f
                                CakeStep.BAKE -> draft.bakeProgress
                                else -> when (draft.bakeQuality) {
                                    BakeQuality.RAW -> 0.25f
                                    BakeQuality.GOLDEN -> 0.72f
                                    BakeQuality.PERFECT -> 0.64f
                                    BakeQuality.BURNT -> 0.95f
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize(0.92f)
                                .scale(bounceScale)
                        )

                        // Player-reactive 2D animation overlays
                        WhiskSwirlOverlay(
                            stirTick = draft.stirTick,
                            reduceAnimations = reduceAnimations
                        )
                        OvenSteamOverlay(
                            isBaking = draft.step == CakeStep.BAKE && draft.isBaking,
                            reduceAnimations = reduceAnimations
                        )
                        StarBurstOverlay(
                            triggerTick = draft.ovenBurstTick,
                            reduceAnimations = reduceAnimations
                        )

                        val hintText = when (draft.step) {
                            CakeStep.BATTER -> if (draft.mixProgress < 1f) "Toque para bater a massa (${(draft.mixProgress * 100).toInt()}%)" else "Massa lisinha e pronta!"
                            CakeStep.BAKE -> when {
                                draft.isBaking -> "Pare na faixa DOURADA!"
                                draft.bakeFinished -> draft.bakeQuality.label
                                else -> "Clique em Assar no Forno!"
                            }
                            CakeStep.FROST -> if (draft.frostingCoverage < 0.98f) "Arraste ou toque para espalhar (${(draft.frostingCoverage * 100).toInt()}%)" else "Cobertura perfeita!"
                            CakeStep.DECORATE -> "Toque no bolo para colocar confeitos!"
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = when (draft.step) {
                                        CakeStep.BAKE -> Icons.Rounded.Whatshot
                                        CakeStep.FROST, CakeStep.DECORATE -> Icons.Rounded.PanToolAlt
                                        CakeStep.BATTER -> Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = if (draft.step == CakeStep.BAKE && draft.isBaking) OvenRed else StrawberryPink,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = hintText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CocoaInk
                                )
                            }
                        }

                        if (draft.step == CakeStep.DECORATE && draft.placedToppings.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.92f), shadowElevation = 2.dp) {
                                    IconButton(
                                        onClick = onUndoTopping,
                                        modifier = Modifier.testTag("undo_topping_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                                            contentDescription = "Desfazer último confeito",
                                            tint = CocoaInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.92f), shadowElevation = 2.dp) {
                                    IconButton(
                                        onClick = onClearToppings,
                                        modifier = Modifier.testTag("clear_toppings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_reset_toppings),
                                            tint = OvenRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    AnimatedContent(targetState = draft.step, label = "kitchen_step_controls") { step ->
                        when (step) {
                            CakeStep.BATTER -> BatterControls(
                                selectedId = draft.selectedBatterId,
                                unlockedIds = unlockedIds,
                                mixProgress = draft.mixProgress,
                                onSelect = onSelectBatter,
                                onStir = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStirBatter()
                                },
                                onNext = { onGoToStep(CakeStep.BAKE) }
                            )
                            CakeStep.BAKE -> BakeControls(
                                draft = draft,
                                ovenLevel = ovenLevel,
                                onStart = onStartBaking,
                                onStop = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStopBaking()
                                },
                                onRebake = onRebake,
                                onNext = { onGoToStep(CakeStep.FROST) }
                            )
                            CakeStep.FROST -> FrostControls(
                                selectedId = draft.selectedFrostingId,
                                unlockedIds = unlockedIds,
                                coverage = draft.frostingCoverage,
                                onSelect = onSelectFrosting,
                                onComplete = onCompleteFrosting,
                                onNext = { onGoToStep(CakeStep.DECORATE) }
                            )
                            CakeStep.DECORATE -> DecorateControls(
                                selectedId = draft.selectedToppingId,
                                unlockedIds = unlockedIds,
                                count = draft.placedToppings.size,
                                onSelect = onSelectTopping,
                                onAutoSprinkle = onAutoSprinkle,
                                onDeliver = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDeliverCake()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun BatterControls(
    selectedId: String,
    unlockedIds: Set<String>,
    mixProgress: Float,
    onSelect: (String) -> Unit,
    onStir: () -> Unit,
    onNext: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Escolha o sabor da massa", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = GameCatalog.batters,
                key = { it.id },
                contentType = { "swatch" }
            ) { batter ->
                ColorSwatchChip(
                    name = batter.name,
                    color = batter.color,
                    selected = batter.id == selectedId,
                    unlocked = batter.id in unlockedIds,
                    price = batter.price,
                    onClick = { onSelect(batter.id) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mixProgress < 1f) {
                Button(
                    onClick = onStir,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CaramelGold, contentColor = CocoaInk),
                    modifier = Modifier.weight(1f).height(52.dp).testTag("stir_batter_button")
                ) {
                    Text("Bater (${(mixProgress * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge)
                }
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mixProgress >= 1f) PistachioMint else StrawberryPink,
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f).height(52.dp).testTag("next_to_oven_button")
            ) {
                Text("Ir ao Forno", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun BakeControls(
    draft: KitchenDraft,
    ovenLevel: Int,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRebake: () -> Unit,
    onNext: () -> Unit
) {
    val halfPerfect = remember(ovenLevel) { 0.09f + (ovenLevel - 1) * 0.035f }
    val sweetStart = (0.64f - halfPerfect).coerceIn(0.2f, 0.8f)
    val sweetEnd = (0.64f + halfPerfect).coerceIn(0.2f, 0.9f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Termômetro do Forno (Nv.$ovenLevel)", style = MaterialTheme.typography.titleMedium, color = CocoaInk)

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val outerCorner = CornerRadius(h / 2f, h / 2f)
                    val needleOuterCorner = CornerRadius(7f, 7f)
                    val needleInnerCorner = CornerRadius(4f, 4f)
                    val goldenLeft = w * 0.36f
                    val goldenW = w * 0.48f
                    val sweetLeft = w * sweetStart
                    val sweetW = w * (sweetEnd - sweetStart)
                    val burntLeft = w * 0.84f
                    val burntW = w * 0.16f

                    onDrawBehind {
                        drawRoundRect(GaugeRawColor, size = Size(w, h), cornerRadius = outerCorner)
                        drawRect(HoneyGlow, topLeft = Offset(goldenLeft, 0f), size = Size(goldenW, h))
                        drawRect(PistachioMint, topLeft = Offset(sweetLeft, 0f), size = Size(sweetW, h))
                        drawRect(GaugeBurntColor, topLeft = Offset(burntLeft, 0f), size = Size(burntW, h))
                        val needleX = (draft.bakeProgress.coerceIn(0f, 1f) * w).coerceIn(8f, w - 8f)
                        drawRoundRect(Color.White, Offset(needleX - 7f, 0f), Size(14f, h), needleOuterCorner)
                        drawRoundRect(CocoaInk, Offset(needleX - 4f, 2f), Size(8f, h - 4f), needleInnerCorner)
                    }
                }
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Cru", style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
            Text("PERFEITO!", style = MaterialTheme.typography.labelSmall, color = PistachioMint, fontWeight = FontWeight.Bold)
            Text("Queimado", style = MaterialTheme.typography.labelSmall, color = BurntCocoa)
        }

        when {
            !draft.isBaking && !draft.bakeFinished -> {
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OvenAmber, contentColor = CocoaInk),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("start_bake_button")
                ) {
                    Icon(Icons.Rounded.Whatshot, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_bake_now), style = MaterialTheme.typography.titleMedium)
                }
            }
            draft.isBaking -> {
                Button(
                    onClick = onStop,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OvenRed, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("stop_bake_button")
                ) {
                    Text(stringResource(R.string.btn_pull_oven), style = MaterialTheme.typography.titleLarge)
                }
            }
            else -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRebake,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(52.dp).testTag("rebake_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Assar de novo", modifier = Modifier.size(20.dp))
                    }
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("next_to_frost_button")
                    ) {
                        Text("Confeitar!", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostControls(
    selectedId: String,
    unlockedIds: Set<String>,
    coverage: Float,
    onSelect: (String) -> Unit,
    onComplete: () -> Unit,
    onNext: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Escolha e espalhe a cobertura", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = GameCatalog.frostings,
                key = { it.id },
                contentType = { "swatch" }
            ) { frost ->
                ColorSwatchChip(
                    name = frost.name,
                    color = frost.color,
                    selected = frost.id == selectedId,
                    unlocked = frost.id in unlockedIds,
                    price = frost.price,
                    onClick = { onSelect(frost.id) }
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (coverage < 0.95f) {
                OutlinedButton(
                    onClick = onComplete,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).height(52.dp).testTag("fill_frosting_button")
                ) {
                    Text("Cobrir Tudo", style = MaterialTheme.typography.labelLarge, color = CocoaInk)
                }
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (coverage >= 0.45f) StrawberryPink else CocoaMuted,
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f).height(52.dp).testTag("next_to_decorate_button")
            ) {
                Text("Confeitos", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun DecorateControls(
    selectedId: String,
    unlockedIds: Set<String>,
    count: Int,
    onSelect: (String) -> Unit,
    onAutoSprinkle: (String) -> Unit,
    onDeliver: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Confeitos ($count/18)", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamWarmCard,
                modifier = Modifier
                    .clickable { onAutoSprinkle(selectedId) }
                    .border(1.5.dp, CreamOutline, RoundedCornerShape(14.dp))
                    .testTag("auto_sprinkle_chip")
            ) {
                Text(
                    text = "+3 Rápido",
                    style = MaterialTheme.typography.labelMedium,
                    color = StrawberryPink,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = GameCatalog.toppings,
                key = { it.id },
                contentType = { "swatch" }
            ) { top ->
                ColorSwatchChip(
                    name = top.name,
                    color = top.color,
                    selected = top.id == selectedId,
                    unlocked = top.id in unlockedIds,
                    price = top.price,
                    onClick = { onSelect(top.id) }
                )
            }
        }
        Button(
            onClick = onDeliver,
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("deliver_cake_button")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.btn_deliver), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ColorSwatchChip(
    name: String,
    color: Color,
    selected: Boolean,
    unlocked: Boolean,
    price: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = when {
            selected -> StrawberrySoft
            unlocked -> CreamWarmCard
            else -> Color(0xFFF0EAE6)
        },
        modifier = Modifier
            .width(82.dp)
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) StrawberryPink else CreamOutline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) color else color.copy(alpha = 0.45f))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Bloqueado",
                        tint = CocoaInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = CocoaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (!unlocked) {
                Text("$price", style = MaterialTheme.typography.labelSmall, color = CaramelDeep)
            }
        }
    }
}
