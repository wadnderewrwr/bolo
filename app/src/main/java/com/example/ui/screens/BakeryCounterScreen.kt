package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.ui.components.CustomerAvatar
import com.example.ui.components.MiniRecipeCake
import com.example.ui.model.ActiveOrder
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.PistachioSoft
import com.example.ui.theme.StrawberryDark
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

private val ShowcaseCardBrush = Brush.verticalGradient(listOf(Color(0xFFFFFBF6), Color(0xFFFFEFE3)))
private val OrderBubbleShape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)

@Composable
fun BakeryCounterScreen(
    activeOrder: ActiveOrder?,
    upcomingOrders: List<ActiveOrder>,
    progress: BakeryProgressSnapshot,
    unlockedIds: Set<String>,
    onPrepareOrder: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalRecipes = GameCatalog.recipes.size
    val unlockedRecipes = remember(unlockedIds) {
        GameCatalog.recipes.count { it.id in unlockedIds }
    }
    val queueLabel = remember(upcomingOrders) {
        upcomingOrders.joinToString(" • ") { it.customer.name }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(Icons.Rounded.Cake, "Bolos", "${progress.totalCakesDelivered}", StrawberryPink, StrawberrySoft, Modifier.weight(1f))
                StatChip(Icons.Rounded.Whatshot, "Forno", "Nv.${progress.ovenLevel}", CaramelDeep, HoneyGlow.copy(alpha = 0.85f), Modifier.weight(1f))
                StatChip(Icons.Rounded.MenuBook, "Acervo", "$unlockedRecipes/$totalRecipes", PistachioMint, PistachioSoft, Modifier.weight(1f))
            }

            AnimatedContent(
                targetState = activeOrder,
                transitionSpec = {
                    (slideInHorizontally(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { it / 2 } + fadeIn())
                        .togetherWith(slideOutHorizontally { -it / 2 } + fadeOut())
                },
                label = "active_customer_order"
            ) { order ->
                if (order != null) {
                    val batter = remember(order.recipe.batterId) { GameCatalog.batterById(order.recipe.batterId) }
                    val frosting = remember(order.recipe.frostingId) { GameCatalog.frostingById(order.recipe.frostingId) }
                    val toppingsLabel = remember(order.recipe.id) {
                        order.recipe.toppingIds.joinToString(" + ") { GameCatalog.toppingById(it).name }
                    }

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = CreamSurface.copy(alpha = 0.96f),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(3.dp, if (order.customer.isVip) CaramelGold else CreamOutline, RoundedCornerShape(30.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                CustomerAvatar(customer = order.customer, size = 76.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(order.customer.name, style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
                                        Spacer(Modifier.width(6.dp))
                                        Surface(shape = RoundedCornerShape(12.dp), color = StrawberrySoft) {
                                            Text(
                                                text = "#${order.orderNumber}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StrawberryDark,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = OrderBubbleShape,
                                        color = CreamWarmCard,
                                        modifier = Modifier.border(1.5.dp, CreamOutline, RoundedCornerShape(16.dp))
                                    ) {
                                        Text(
                                            text = "\"${order.customer.greeting}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CocoaInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(ShowcaseCardBrush)
                                    .border(2.dp, CreamOutline, RoundedCornerShape(24.dp))
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    MiniRecipeCake(recipe = order.recipe, size = 122.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = order.recipe.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = CocoaInk,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IngredientTag("Massa", batter.name, batter.color)
                                        IngredientTag("Cob.", frosting.name, frosting.color)
                                        IngredientTag("Conf.", toppingsLabel, StrawberryPink)
                                        Spacer(Modifier.height(2.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = HoneyGlow,
                                            modifier = Modifier.border(1.5.dp, CaramelGold, RoundedCornerShape(14.dp))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CaramelDeep, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("${order.recipe.rewardCoins}+ moedas", style = MaterialTheme.typography.labelMedium, color = CocoaInk)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = onPrepareOrder,
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink, contentColor = Color.White),
                                contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .shadow(6.dp, RoundedCornerShape(24.dp), ambientColor = StrawberryDark)
                                    .testTag("start_order_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.btn_prepare_order), style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }

            if (upcomingOrders.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CreamSurface.copy(alpha = 0.92f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth().border(2.dp, CreamOutline, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Na fila da confeitaria", style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                            Text(queueLabel, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                            upcomingOrders.take(2).forEach { next ->
                                CustomerAvatar(customer = next.customer, size = 44.dp, showVipBadge = false)
                            }
                        }
                    }
                }
            }

            Surface(
                onClick = onOpenShop,
                shape = RoundedCornerShape(22.dp),
                color = PistachioSoft.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, PistachioMint.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .testTag("bakery_shop_banner")
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(PistachioMint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Expanda sua confeitaria!", style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                        Text("Compre coberturas, confeitos e melhore seu forno.", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, label: String, value: String, tint: Color, bg: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        shadowElevation = 3.dp,
        modifier = modifier.border(1.5.dp, Color.White, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                Text(label, style = MaterialTheme.typography.labelSmall, color = CocoaMuted, textAlign = TextAlign.Start)
            }
        }
    }
}

@Composable
private fun IngredientTag(label: String, value: String, dotColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(11.dp).clip(CircleShape).background(dotColor).border(1.2.dp, CocoaInk.copy(alpha = 0.5f), CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text("$label: ", style = MaterialTheme.typography.labelMedium, color = CocoaMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = CocoaInk, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
