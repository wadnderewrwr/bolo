package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.ui.components.MiniRecipeCake
import com.example.ui.model.CakeRecipe
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink

@Composable
fun RecipesScreen(
    coins: Int,
    unlockedIds: Set<String>,
    onUnlockRecipe: (CakeRecipe) -> Unit,
    onPracticeRecipe: (CakeRecipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = remember(unlockedIds) {
        GameCatalog.recipes.count { it.id in unlockedIds }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CreamSurface.copy(alpha = 0.94f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CreamOutline, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Livro de Receitas", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                        Text(
                            "Desbloqueie novos bolos para ganhar mais moedas!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted
                        )
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = HoneyGlow) {
                        Text(
                            text = "$unlockedCount/${GameCatalog.recipes.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CocoaInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = GameCatalog.recipes,
                    key = { it.id },
                    contentType = { "recipe" }
                ) { recipe ->
                    val unlocked = recipe.id in unlockedIds
                    val missingLabel = remember(recipe.id, unlockedIds) {
                        buildList {
                            if (recipe.batterId !in unlockedIds) add(GameCatalog.batterById(recipe.batterId).name)
                            if (recipe.frostingId !in unlockedIds) add(GameCatalog.frostingById(recipe.frostingId).name)
                            recipe.toppingIds.forEach { tid ->
                                if (tid !in unlockedIds) add(GameCatalog.toppingById(tid).name)
                            }
                        }.takeIf { it.isNotEmpty() }?.joinToString(", ")
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = CreamSurface.copy(alpha = 0.96f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.dp,
                                color = if (unlocked) PistachioMint.copy(alpha = 0.45f) else CreamOutline,
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniRecipeCake(recipe = recipe, size = 84.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                                Text(recipe.description, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CaramelDeep, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Paga ${recipe.rewardCoins}+ moedas", style = MaterialTheme.typography.labelMedium, color = CaramelDeep)
                                }
                                if (missingLabel != null) {
                                    Text("Falta na loja: $missingLabel", style = MaterialTheme.typography.labelSmall, color = StrawberryPink)
                                }
                                Spacer(Modifier.height(4.dp))
                                if (unlocked) {
                                    Button(
                                        onClick = { onPracticeRecipe(recipe) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.height(48.dp).testTag("practice_${recipe.id}")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Assar Agora", style = MaterialTheme.typography.labelLarge)
                                    }
                                } else {
                                    Button(
                                        onClick = { onUnlockRecipe(recipe) },
                                        enabled = coins >= recipe.unlockPrice,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CaramelGold,
                                            contentColor = CocoaInk,
                                            disabledContainerColor = CreamOutline,
                                            disabledContentColor = CocoaMuted
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.height(48.dp).testTag("unlock_${recipe.id}")
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Desbloquear (${recipe.unlockPrice})", style = MaterialTheme.typography.labelLarge)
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
