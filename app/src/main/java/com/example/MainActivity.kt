package com.example

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.Coil
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.GameCatalog
import com.example.ui.GameViewModel
import com.example.ui.components.BakerMascotAvatar
import com.example.ui.components.BakeryEnvironmentOverlay
import com.example.ui.components.DeliveryCelebrationDialog
import com.example.ui.components.DoceFornoBottomBar
import com.example.ui.components.DoceFornoTopHud
import com.example.ui.components.FlyingCoinsOverlay
import com.example.ui.components.SettingsDialog
import com.example.ui.model.AppTab
import com.example.ui.model.ItemCategory
import com.example.ui.screens.BakeryCounterScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.KitchenScreen
import com.example.ui.screens.RecipesScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DoceFornoTheme
import com.example.ui.theme.StrawberryDark
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureCoilCache()
        enableEdgeToEdge()
        setContent {
            DoceFornoTheme {
                DoceFornoApp()
            }
        }
    }

    private fun configureCoilCache() {
        if (isCoilConfigured) return
        isCoilConfigured = true
        val loader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(24L * 1024 * 1024)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
        Coil.setImageLoader(loader)
    }

    companion object {
        @Volatile
        private var isCoilConfigured = false
    }
}

@Composable
fun DoceFornoApp(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val previewBg = if (isPreview) painterResource(R.drawable.img_bakery_bg_1798486595229) else null
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause background music and timers cleanly when app loses foreground
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val bgRequest = remember(isPreview) {
        if (isPreview) {
            R.drawable.img_bakery_bg_1798486595229
        } else {
            ImageRequest.Builder(context)
                .data(R.drawable.img_bakery_bg_1798486595229)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .precision(Precision.INEXACT)
                .allowHardware(true)
                .memoryCacheKey("bg_bakery_main")
                .build()
        }
    }

    val activeTheme = remember(state.progress.selectedThemeId) {
        GameCatalog.themeById(state.progress.selectedThemeId)
    }
    val activeEvent = remember(state.progress.activeEventId) {
        GameCatalog.eventById(state.progress.activeEventId)
    }
    val hasClaimable = remember(state.challenges) {
        state.challenges.any { it.isCompleted && !it.claimed }
    }
    val reduceAnim = state.progress.audioSettings.reduceAnimations

    BackHandler(enabled = !state.showWelcomeOverlay && state.activeTab != AppTab.BAKERY) {
        viewModel.selectTab(AppTab.BAKERY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = bgRequest,
            contentDescription = stringResource(R.string.cd_bakery_bg),
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Progressive visual evolution (lights, garlands, theme lighting, gourmet sign)
        BakeryEnvironmentOverlay(
            progress = state.progress,
            theme = activeTheme,
            event = activeEvent,
            reduceAnimations = reduceAnim
        )

        if (state.showWelcomeOverlay) {
            WelcomeSplashOverlay(onStart = viewModel::dismissWelcome)
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    DoceFornoTopHud(
                        progress = state.progress,
                        coinBumpTick = state.coinBumpTick,
                        onOpenSettings = viewModel::openSettings
                    )
                },
                bottomBar = {
                    DoceFornoBottomBar(
                        activeTab = state.activeTab,
                        hasClaimableChallenge = hasClaimable,
                        onSelectTab = viewModel::selectTab
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.BAKERY -> BakeryCounterScreen(
                                activeOrder = state.activeOrder,
                                upcomingOrders = state.upcomingOrders,
                                progress = state.progress,
                                activeEvent = activeEvent,
                                unlockedIds = state.unlockedIds,
                                expiredOrderMessage = state.orderExpiredBanner,
                                onPrepareOrder = viewModel::startOrderInKitchen,
                                onOpenShop = { viewModel.selectTab(AppTab.SHOP) },
                                onOpenChallenges = { viewModel.selectTab(AppTab.CHALLENGES) }
                            )
                            AppTab.KITCHEN -> KitchenScreen(
                                activeOrder = state.activeOrder,
                                draft = state.draft,
                                unlockedIds = state.unlockedIds,
                                ovenLevel = state.progress.ovenLevel,
                                reduceAnimations = reduceAnim,
                                onGoToStep = viewModel::goToStep,
                                onSelectBatter = viewModel::selectBatter,
                                onStirBatter = viewModel::stirBatter,
                                onStartBaking = viewModel::startBaking,
                                onStopBaking = viewModel::stopBaking,
                                onRebake = viewModel::rebakeCake,
                                onSelectFrosting = viewModel::selectFrosting,
                                onAddFrostingCoverage = viewModel::addFrostingCoverage,
                                onCompleteFrosting = viewModel::completeFrostingInstant,
                                onSelectTopping = viewModel::selectTopping,
                                onPlaceTopping = viewModel::placeTopping,
                                onAutoSprinkle = viewModel::autoSprinkleTopping,
                                onUndoTopping = viewModel::undoLastTopping,
                                onClearToppings = viewModel::clearToppings,
                                onDeliverCake = viewModel::deliverCake
                            )
                            AppTab.CHALLENGES -> ChallengesScreen(
                                challenges = state.challenges,
                                activeEventId = state.progress.activeEventId,
                                currentStreak = state.progress.currentStreak,
                                bestStreak = state.progress.bestStreak,
                                onClaimChallenge = viewModel::claimChallengeReward,
                                onSelectEvent = viewModel::selectEvent
                            )
                            AppTab.SHOP -> ShopScreen(
                                progress = state.progress,
                                unlockedIds = state.unlockedIds,
                                onBuyUnlock = viewModel::buyUnlock,
                                onBuyUpgrade = viewModel::buyUpgrade,
                                onBuyOrSelectTheme = viewModel::buyOrSelectTheme
                            )
                            AppTab.RECIPES -> RecipesScreen(
                                coins = state.progress.coins,
                                unlockedIds = state.unlockedIds,
                                onUnlockRecipe = { recipe ->
                                    viewModel.buyUnlock(recipe.id, ItemCategory.RECIPE, recipe.unlockPrice)
                                },
                                onPracticeRecipe = viewModel::practiceRecipe
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.feedbackBanner != null,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                    ) {
                        state.feedbackBanner?.let { message ->
                            Surface(shape = RoundedCornerShape(22.dp), color = CocoaInk.copy(alpha = 0.92f), shadowElevation = 6.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(message, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Flying coin burst across the screen after deliveries & challenge claims
        FlyingCoinsOverlay(
            triggerTick = state.coinCelebrationTick,
            reduceAnimations = reduceAnim
        )

        if (state.showSettingsDialog) {
            SettingsDialog(
                settings = state.progress.audioSettings,
                onUpdateSettings = viewModel::updateAudioSettings,
                onDismiss = viewModel::closeSettings
            )
        }

        state.deliveryResult?.let { result ->
            DeliveryCelebrationDialog(
                result = result,
                reduceAnimations = reduceAnim,
                onNextCustomer = viewModel::dismissDeliveryAndNextCustomer
            )
        }
    }
}

@Composable
private fun WelcomeSplashOverlay(onStart: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = CreamSurface.copy(alpha = 0.95f),
            shadowElevation = 14.dp,
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().border(3.5.dp, Color.White, RoundedCornerShape(36.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = StrawberrySoft) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BakeryDining, contentDescription = null, tint = StrawberryPink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Confeitaria Artesanal", style = MaterialTheme.typography.labelMedium, color = StrawberryDark)
                    }
                }

                BakerMascotAvatar(
                    drawableRes = R.drawable.img_baker_mascot_1798486594713,
                    contentDescription = stringResource(R.string.cd_baker_mascot),
                    size = 142.dp,
                    ringColor = Color.White
                )

                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayLarge, color = CocoaInk, textAlign = TextAlign.Center)
                Text(stringResource(R.string.bakery_tagline), style = MaterialTheme.typography.bodyLarge, color = CocoaMuted, textAlign = TextAlign.Center)

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 16.dp, horizontal = 28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(8.dp, RoundedCornerShape(26.dp), ambientColor = StrawberryDark)
                        .border(2.dp, CreamOutline.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
                        .testTag("open_bakery_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_play), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
