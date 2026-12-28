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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.ui.model.ChallengeDefinition
import com.example.ui.model.ChallengeItemState
import com.example.ui.model.ChallengePeriod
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
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

@Composable
fun ChallengesScreen(
    challenges: List<ChallengeItemState>,
    activeEventId: String,
    currentStreak: Int,
    bestStreak: Int,
    onClaimChallenge: (ChallengeDefinition) -> Unit,
    onSelectEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyItems = remember(challenges) { challenges.filter { it.definition.period == ChallengePeriod.DAILY } }
    val weeklyItems = remember(challenges) { challenges.filter { it.definition.period == ChallengePeriod.WEEKLY } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            // Header Combo Banner
            item(key = "header_combo", contentType = "header") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CreamSurface.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth().border(2.dp, CaramelGold, RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(HoneyGlow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = CaramelDeep, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Desafios & Eventos", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                                Text("Sequência atual: ${currentStreak}x • Recorde: ${bestStreak}x", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                            }
                        }
                    }
                }
            }

            // Seasonal Events Selector
            item(key = "events_section", contentType = "events") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Eventos Especiais Ativos", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            items = GameCatalog.seasonalEvents,
                            key = { it.id },
                            contentType = { "event_card" }
                        ) { event ->
                            val isActive = event.id == activeEventId
                            Surface(
                                onClick = { onSelectEvent(event.id) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isActive) event.primaryColor else CreamSurface.copy(alpha = 0.95f),
                                shadowElevation = if (isActive) 6.dp else 2.dp,
                                modifier = Modifier
                                    .width(205.dp)
                                    .border(
                                        width = if (isActive) 2.5.dp else 1.5.dp,
                                        color = if (isActive) CaramelGold else CreamOutline,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .testTag("event_${event.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isActive) Color.White.copy(alpha = 0.22f) else StrawberrySoft
                                        ) {
                                            Text(
                                                text = "+${((event.bonusMultiplier - 1f) * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) Color.White else StrawberryPink,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (isActive) {
                                            Text("ATIVO", style = MaterialTheme.typography.labelSmall, color = CaramelGold, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(event.name, style = MaterialTheme.typography.titleSmall, color = if (isActive) Color.White else CocoaInk)
                                    Text(event.decorationLabel, style = MaterialTheme.typography.labelSmall, color = if (isActive) Color.White.copy(alpha = 0.9f) else CocoaMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Daily section
            item(key = "daily_hdr", contentType = "header") {
                SectionBadge("Desafios Diários", dailyItems.firstOrNull()?.timeRemainingLabel ?: "Hoje", StrawberrySoft, StrawberryPink)
            }
            items(dailyItems, key = { it.definition.id }, contentType = { "challenge" }) { item ->
                ChallengeCard(item = item, onClaim = { onClaimChallenge(item.definition) })
            }

            // Weekly section
            item(key = "weekly_hdr", contentType = "header") {
                Spacer(Modifier.height(4.dp))
                SectionBadge("Desafios Semanais", weeklyItems.firstOrNull()?.timeRemainingLabel ?: "Semana", PistachioSoft, PistachioMint)
            }
            items(weeklyItems, key = { it.definition.id }, contentType = { "challenge" }) { item ->
                ChallengeCard(item = item, onClaim = { onClaimChallenge(item.definition) })
            }
        }
    }
}

@Composable
private fun SectionBadge(title: String, remaining: String, bg: Color, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(shape = RoundedCornerShape(14.dp), color = bg) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CocoaInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
        }
        Surface(shape = RoundedCornerShape(12.dp), color = CreamSurface.copy(alpha = 0.9f)) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reinicia em $remaining", style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
            }
        }
    }
}

@Composable
private fun ChallengeCard(
    item: ChallengeItemState,
    onClaim: () -> Unit
) {
    val def = item.definition
    val readyToClaim = item.isCompleted && !item.claimed

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CreamSurface.copy(alpha = 0.96f),
        shadowElevation = if (readyToClaim) 6.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (readyToClaim) 2.5.dp else 1.5.dp,
                color = when {
                    readyToClaim -> CaramelGold
                    item.claimed -> PistachioMint.copy(alpha = 0.5f)
                    else -> CreamOutline
                },
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(def.title, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                    Text(def.description, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                }
                Spacer(Modifier.width(8.dp))
                when {
                    item.claimed -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(PistachioSoft).padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Resgatado", tint = PistachioMint, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Feito!", style = MaterialTheme.typography.labelMedium, color = PistachioMint)
                        }
                    }
                    readyToClaim -> {
                        Button(
                            onClick = onClaim,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CaramelGold, contentColor = CocoaInk),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.height(48.dp).testTag("claim_${def.id}")
                        ) {
                            Text("Resgatar!", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    else -> {
                        Surface(shape = RoundedCornerShape(12.dp), color = CreamWarmCard) {
                            Text(
                                text = "${item.progress}/${def.target}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CocoaInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(StrawberrySoft)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.fraction.coerceAtLeast(if (item.progress > 0) 0.04f else 0f))
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(if (item.isCompleted) PistachioMint else StrawberryPink)
                )
            }

            // Reward tags
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RewardPill(Icons.Rounded.MonetizationOn, "+${def.rewardCoins}", HoneyGlow, CaramelDeep)
                RewardPill(Icons.Rounded.AutoAwesome, "+${def.rewardXp} XP", PistachioSoft, PistachioMint)
                def.bonusLabel?.let { bonus ->
                    RewardPill(Icons.Rounded.EmojiEvents, bonus, StrawberrySoft, StrawberryPink)
                }
            }
        }
    }
}

@Composable
private fun RewardPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, bg: Color, tint: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
        Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = CocoaInk)
        }
    }
}
