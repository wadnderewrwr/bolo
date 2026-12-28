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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.model.AppTab
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.theme.CaramelDeep
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.OvenAmber
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft
import kotlinx.coroutines.delay

@Composable
fun DoceFornoTopHud(
    progress: BakeryProgressSnapshot,
    coinBumpTick: Int,
    modifier: Modifier = Modifier
) {
    var bump by remember { mutableStateOf(false) }
    LaunchedEffect(coinBumpTick) {
        if (coinBumpTick > 0) {
            bump = true
            delay(180)
            bump = false
        }
    }
    val coinScale by animateFloatAsState(
        targetValue = if (bump) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "coin_scale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Baker mascot + level & XP pill
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CreamSurface.copy(alpha = 0.95f),
            shadowElevation = 4.dp,
            modifier = Modifier.border(2.dp, CreamOutline, RoundedCornerShape(28.dp))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
            ) {
                BakerMascotAvatar(
                    drawableRes = R.drawable.img_baker_mascot_1798486594713,
                    contentDescription = stringResource(R.string.cd_baker_mascot),
                    size = 38.dp
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Nível ${progress.level}",
                        style = MaterialTheme.typography.titleSmall,
                        color = CocoaInk
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(StrawberrySoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.xpFraction.coerceAtLeast(0.08f))
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(PistachioMint)
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (progress.currentStreak >= 2) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = OvenAmber.copy(alpha = 0.95f),
                    shadowElevation = 3.dp,
                    modifier = Modifier.border(2.dp, Color.White, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Sequência de acertos",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${progress.currentStreak}x",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Coin Pill
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = HoneyGlow,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .scale(coinScale)
                    .border(2.dp, CaramelGold, RoundedCornerShape(24.dp))
                    .testTag("coins_hud")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = stringResource(R.string.cd_coins_icon),
                        tint = CaramelDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${progress.coins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CocoaInk
                    )
                }
            }
        }
    }
}

@Composable
fun DoceFornoBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = CreamSurface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = modifier
            .shadow(10.dp)
            .border(width = 1.dp, color = CreamOutline)
    ) {
        val items = listOf(
            Triple(AppTab.BAKERY, R.string.nav_bakery, Icons.Rounded.Storefront to Icons.Outlined.Storefront),
            Triple(AppTab.KITCHEN, R.string.nav_kitchen, Icons.Rounded.Whatshot to Icons.Outlined.Whatshot),
            Triple(AppTab.SHOP, R.string.nav_shop, Icons.Rounded.BakeryDining to Icons.Outlined.BakeryDining),
            Triple(AppTab.RECIPES, R.string.nav_recipes, Icons.Rounded.AutoStories to Icons.Outlined.AutoStories)
        )
        items.forEach { (tab, labelRes, iconPair) ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.route}"),
                icon = {
                    Icon(
                        imageVector = if (selected) iconPair.first else iconPair.second,
                        contentDescription = stringResource(labelRes),
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StrawberryPink,
                    selectedTextColor = StrawberryPink,
                    indicatorColor = StrawberrySoft,
                    unselectedIconColor = CocoaInk.copy(alpha = 0.6f),
                    unselectedTextColor = CocoaInk.copy(alpha = 0.65f)
                )
            )
        }
    }
}
