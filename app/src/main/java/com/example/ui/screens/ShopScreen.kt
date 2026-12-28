package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Blender
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.model.ItemCategory
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.PistachioSoft
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

@Composable
fun ShopScreen(
    progress: BakeryProgressSnapshot,
    unlockedIds: Set<String>,
    onBuyUnlock: (String, ItemCategory, Int) -> Unit,
    onBuyUpgrade: (String) -> Unit,
    onBuyOrSelectTheme: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CreamSurface.copy(alpha = 0.92f))
                    .border(2.dp, CreamOutline, RoundedCornerShape(22.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ShopSegmentButton("Ingredientes", selectedTab == 0, { selectedTab = 0 }, Modifier.weight(1f).testTag("shop_tab_ingredients"))
                ShopSegmentButton("Expansão", selectedTab == 1, { selectedTab = 1 }, Modifier.weight(1f).testTag("shop_tab_upgrades"))
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    item(key = "hdr_batters", contentType = "header") { SectionHeader("Massas Especiais") }
                    items(GameCatalog.batters, key = { it.id }, contentType = { "ingredient" }) { batter ->
                        ShopIngredientCard(
                            name = "Massa de ${batter.name}",
                            subtitle = "Sabor artesanal para seus bolos",
                            swatch = batter.color,
                            price = batter.price,
                            unlocked = batter.id in unlockedIds,
                            canAfford = progress.coins >= batter.price,
                            onBuy = { onBuyUnlock(batter.id, ItemCategory.BATTER, batter.price) }
                        )
                    }
                    item(key = "hdr_frostings", contentType = "header") {
                        Spacer(Modifier.height(6.dp))
                        SectionHeader("Coberturas Cremosas")
                    }
                    items(GameCatalog.frostings, key = { it.id }, contentType = { "ingredient" }) { frost ->
                        ShopIngredientCard(
                            name = "Cobertura de ${frost.name}",
                            subtitle = "Calda brilhante e irresistível",
                            swatch = frost.color,
                            price = frost.price,
                            unlocked = frost.id in unlockedIds,
                            canAfford = progress.coins >= frost.price,
                            onBuy = { onBuyUnlock(frost.id, ItemCategory.FROSTING, frost.price) }
                        )
                    }
                    item(key = "hdr_toppings", contentType = "header") {
                        Spacer(Modifier.height(6.dp))
                        SectionHeader("Confeitos Finos")
                    }
                    items(GameCatalog.toppings, key = { it.id }, contentType = { "ingredient" }) { top ->
                        ShopIngredientCard(
                            name = top.name,
                            subtitle = "Decoração charmosa para finalizar",
                            swatch = top.color,
                            price = top.price,
                            unlocked = top.id in unlockedIds,
                            canAfford = progress.coins >= top.price,
                            onBuy = { onBuyUnlock(top.id, ItemCategory.TOPPING, top.price) }
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    item(key = "hdr_equip", contentType = "header") { SectionHeader("Equipamentos da Confeitaria") }
                    items(GameCatalog.upgrades, key = { it.key }, contentType = { "upgrade" }) { def ->
                        val level = when (def.key) {
                            "oven" -> progress.ovenLevel
                            "mixer" -> progress.mixerLevel
                            "display" -> progress.displayLevel
                            else -> progress.signLevel
                        }
                        val isMax = level >= def.maxLevel
                        val cost = GameCatalog.upgradeCost(def, level)
                        val icon = when (def.key) {
                            "oven" -> Icons.Rounded.Whatshot
                            "mixer" -> Icons.Rounded.Blender
                            "display" -> Icons.Rounded.Storefront
                            else -> Icons.Rounded.AutoAwesome
                        }
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = CreamSurface.copy(alpha = 0.96f),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth().border(2.dp, CreamOutline, RoundedCornerShape(24.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(HoneyGlow).border(2.dp, CaramelGold, RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = def.name, tint = CaramelDeep, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.name, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                                    Text(def.description, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        repeat(def.maxLevel) { idx ->
                                            Box(
                                                modifier = Modifier.width(24.dp).height(7.dp).clip(CircleShape)
                                                    .background(if (idx < level) PistachioMint else CreamOutline)
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Text(def.bonusPerLevelLabel, style = MaterialTheme.typography.labelSmall, color = PistachioMint)
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                if (isMax) {
                                    Surface(shape = RoundedCornerShape(16.dp), color = PistachioSoft) {
                                        Text("MÁX", style = MaterialTheme.typography.labelMedium, color = PistachioMint, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                                    }
                                } else {
                                    Button(
                                        onClick = { onBuyUpgrade(def.key) },
                                        enabled = progress.coins >= cost,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = StrawberryPink,
                                            contentColor = Color.White,
                                            disabledContainerColor = CreamOutline,
                                            disabledContentColor = CocoaMuted
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.height(48.dp).testTag("upgrade_${def.key}_button")
                                    ) {
                                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("$cost", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "hdr_themes", contentType = "header") {
                        Spacer(Modifier.height(6.dp))
                        SectionHeader("Ambientes Desbloqueáveis")
                    }
                    items(GameCatalog.bakeryThemes, key = { it.id }, contentType = { "theme" }) { theme ->
                        val owned = theme.id in unlockedIds
                        val selected = theme.id == progress.selectedThemeId
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = CreamSurface.copy(alpha = 0.96f),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, if (selected) CaramelGold else CreamOutline, RoundedCornerShape(22.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(theme.glowColor).border(3.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = CocoaInk, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(theme.name, style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                                    Text(theme.description, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    selected -> Surface(shape = RoundedCornerShape(16.dp), color = PistachioSoft) {
                                        Text("Em Uso", style = MaterialTheme.typography.labelMedium, color = PistachioMint, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
                                    }
                                    owned -> Button(
                                        onClick = { onBuyOrSelectTheme(theme.id, 0) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
                                        modifier = Modifier.height(48.dp).testTag("select_${theme.id}")
                                    ) {
                                        Text("Usar", style = MaterialTheme.typography.labelLarge)
                                    }
                                    else -> Button(
                                        onClick = { onBuyOrSelectTheme(theme.id, theme.unlockCost) },
                                        enabled = progress.coins >= theme.unlockCost,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CaramelGold,
                                            contentColor = CocoaInk,
                                            disabledContainerColor = CreamOutline,
                                            disabledContentColor = CocoaMuted
                                        ),
                                        modifier = Modifier.height(48.dp).testTag("buy_${theme.id}")
                                    ) {
                                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${theme.unlockCost}", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopSegmentButton(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = if (selected) StrawberryPink else Color.Transparent, modifier = modifier.height(48.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else CocoaInk)
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = StrawberrySoft.copy(alpha = 0.92f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = CocoaInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
    }
}

@Composable
private fun ShopIngredientCard(
    name: String,
    subtitle: String,
    swatch: Color,
    price: Int,
    unlocked: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CreamSurface.copy(alpha = 0.96f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().border(1.8.dp, if (unlocked) PistachioMint.copy(alpha = 0.45f) else CreamOutline, RoundedCornerShape(22.dp))
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(swatch).border(3.dp, Color.White, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
            }
            if (unlocked) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PistachioSoft).padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Liberado", tint = PistachioMint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tem!", style = MaterialTheme.typography.labelMedium, color = PistachioMint)
                }
            } else {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CaramelGold,
                        contentColor = CocoaInk,
                        disabledContainerColor = CreamOutline,
                        disabledContentColor = CocoaMuted
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$price", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
