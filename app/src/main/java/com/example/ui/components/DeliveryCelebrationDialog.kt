package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.model.DeliveryResult
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

private val ConfettiColors = arrayOf(
    StrawberryPink.copy(alpha = 0.35f),
    CaramelGold.copy(alpha = 0.35f),
    PistachioMint.copy(alpha = 0.35f),
    Color(0xFF7B61FF).copy(alpha = 0.35f)
)
private val ConfettiNormX = floatArrayOf(0.10f, 0.88f, 0.20f, 0.82f, 0.07f, 0.92f, 0.15f, 0.86f)
private val ConfettiNormY = floatArrayOf(0.08f, 0.07f, 0.16f, 0.18f, 0.30f, 0.32f, 0.88f, 0.90f)

@Composable
fun DeliveryCelebrationDialog(
    result: DeliveryResult,
    onNextCustomer: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }
    val scale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.72f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "delivery_pop"
    )

    Dialog(
        onDismissRequest = onNextCustomer,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = CreamSurface,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .scale(scale)
                    .fillMaxWidth()
                    .border(3.dp, CaramelGold, RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val r = 7.dp.toPx()
                            for (idx in ConfettiNormX.indices) {
                                drawCircle(
                                    color = ConfettiColors[idx % ConfettiColors.size],
                                    radius = r,
                                    center = Offset(size.width * ConfettiNormX[idx], size.height * ConfettiNormY[idx])
                                )
                            }
                        }
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { index ->
                            val filled = index < result.stars
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = if (filled) "Estrela conquistada" else "Estrela vazia",
                                tint = if (filled) CaramelGold else CreamOutline,
                                modifier = Modifier.size(if (index == 1) 46.dp else 36.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (result.stars == 3) "Obra-Prima!" else if (result.stars == 2) "Ficou Delicioso!" else "Entregue!",
                        style = MaterialTheme.typography.displayMedium,
                        color = CocoaInk
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        CustomerAvatar(customer = result.customer, size = 70.dp)
                        Spacer(Modifier.width(12.dp))
                        CakeCanvas(
                            batterId = result.builtBatterId,
                            frostingId = result.builtFrostingId,
                            frostingCoverage = 1f,
                            toppings = result.builtToppings,
                            bakeProgress = 0.64f,
                            modifier = Modifier.size(92.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"${if (result.stars >= 2) result.customer.happyReaction else result.customer.okayReaction}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CocoaMuted,
                        textAlign = TextAlign.Center
                    )

                    if (result.leveledUp) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StrawberrySoft,
                            modifier = Modifier.border(1.5.dp, StrawberryPink, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StrawberryPink, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Subiu para o Nível ${result.newLevel}!", style = MaterialTheme.typography.labelLarge, color = StrawberryPink)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CreamWarmCard, RoundedCornerShape(20.dp))
                            .border(1.5.dp, CreamOutline, RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        BreakdownRow("Pedido (${result.recipeName})", "+${result.baseCoins}")
                        BreakdownRow("Forno (${result.bakeQuality.label})", "+${result.qualityBonus}")
                        if (result.upgradeBonus > 0) BreakdownRow("Gorjeta & Expansão", "+${result.upgradeBonus}")
                        if (result.streakBonus > 0) BreakdownRow("Bônus de Sequência", "+${result.streakBonus}")
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HoneyGlow, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total ganho", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CaramelDeep, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+${result.totalEarned}", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onNextCustomer,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("next_customer_button")
                    ) {
                        Text(
                            text = stringResource(R.string.btn_new_order),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
        Text(value, style = MaterialTheme.typography.titleSmall, color = CocoaInk)
    }
}
