package com.example.ui.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class AppTab(val route: String) {
    BAKERY("bakery"),
    KITCHEN("kitchen"),
    CHALLENGES("challenges"),
    SHOP("shop"),
    RECIPES("recipes")
}

enum class CakeStep(val index: Int, val label: String) {
    BATTER(0, "Massa"),
    BAKE(1, "Forno"),
    FROST(2, "Cobertura"),
    DECORATE(3, "Confeitos")
}

enum class BakeQuality(val label: String, val multiplier: Float) {
    RAW("Meio cru", 0.65f),
    GOLDEN("Bem dourado", 0.9f),
    PERFECT("Perfeito!", 1.25f),
    BURNT("Passou do ponto", 0.5f)
}

enum class ItemCategory(val dbKey: String) {
    BATTER("BATTER"),
    FROSTING("FROSTING"),
    TOPPING("TOPPING"),
    RECIPE("RECIPE")
}

enum class CustomerType(val badge: String, val tipBonus: Int, val strictQuality: Boolean) {
    REGULAR("", 6, false),
    KID("CRIANÇA", 12, false),
    PICKY("EXIGENTE", 20, true),
    VIP("VIP", 34, false),
    CRITIC("CRÍTICO", 42, true),
    MYSTERY("MISTÉRIO", 48, false),
    SURPRISE("SURPRESA", 28, false)
}

enum class CustomerMood {
    HAPPY,
    WAITING,
    IMPATIENT,
    SAD,
    CELEBRATING
}

enum class ChallengePeriod(val label: String) {
    DAILY("Diário"),
    WEEKLY("Semanal")
}

enum class ChallengeMetric {
    CAKES_DELIVERED,
    PERFECT_BAKES,
    PERFECT_DECORATIONS,
    SPECIAL_CUSTOMERS,
    COINS_EARNED,
    FAST_ORDERS,
    STREAK_REACHED
}

@Immutable
data class BatterItem(
    val id: String,
    val name: String,
    val color: Color,
    val accentColor: Color,
    val price: Int,
    val isFreeStarter: Boolean = false
)

@Immutable
data class FrostingItem(
    val id: String,
    val name: String,
    val color: Color,
    val highlightColor: Color,
    val price: Int,
    val isFreeStarter: Boolean = false
)

enum class ToppingKind {
    STRAWBERRY,
    SPRINKLES,
    CHERRY,
    CHOCO_CHIP,
    SUGAR_FLOWER,
    MACARON,
    MINT_LEAF,
    GOLD_CANDLE
}

@Immutable
data class ToppingItem(
    val id: String,
    val kind: ToppingKind,
    val name: String,
    val color: Color,
    val price: Int,
    val isFreeStarter: Boolean = false
)

@Immutable
data class CakeRecipe(
    val id: String,
    val name: String,
    val description: String,
    val batterId: String,
    val frostingId: String,
    val toppingIds: List<String>,
    val rewardCoins: Int,
    val unlockPrice: Int,
    val isFreeStarter: Boolean = false,
    val eventId: String? = null
)

@Immutable
data class BakeryCustomer(
    val id: String,
    val name: String,
    val type: CustomerType = CustomerType.REGULAR,
    val greeting: String,
    val happyReaction: String,
    val okayReaction: String,
    val sadReaction: String,
    val diceBearSeed: String,
    val bgHex: String,
    val bgColor: Color,
    val accentColor: Color,
    val localFallbackRes: Int,
    val isVip: Boolean = false
)

@Immutable
data class UpgradeDefinition(
    val key: String,
    val name: String,
    val description: String,
    val maxLevel: Int,
    val baseCost: Int,
    val bonusPerLevelLabel: String
)

@Immutable
data class BakeryThemeDefinition(
    val id: String,
    val name: String,
    val description: String,
    val unlockCost: Int,
    val topOverlay: Color,
    val bottomOverlay: Color,
    val glowColor: Color,
    val isFreeStarter: Boolean = false
)

@Immutable
data class SeasonalEvent(
    val id: String,
    val name: String,
    val subtitle: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val bonusMultiplier: Float,
    val featuredRecipeId: String,
    val decorationLabel: String
)

@Immutable
data class ChallengeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val period: ChallengePeriod,
    val metric: ChallengeMetric,
    val target: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val bonusUnlockId: String? = null,
    val bonusUnlockCategory: ItemCategory? = null,
    val bonusLabel: String? = null
)

@Immutable
data class ChallengeItemState(
    val definition: ChallengeDefinition,
    val progress: Int,
    val claimed: Boolean,
    val timeRemainingLabel: String
) {
    val isCompleted: Boolean get() = progress >= definition.target
    val fraction: Float get() = (progress.toFloat() / definition.target.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class PlacedTopping(
    val id: Long,
    val toppingId: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val rotationDeg: Float,
    val placedAtMs: Long = 0L
)

@Immutable
data class ActiveOrder(
    val orderNumber: Int,
    val customer: BakeryCustomer,
    val recipe: CakeRecipe,
    val bonusTip: Int,
    val timeLimitSeconds: Int = 75,
    val remainingSeconds: Int = 75,
    val isSurpriseOrder: Boolean = false
) {
    val timeFraction: Float
        get() = (remainingSeconds.toFloat() / timeLimitSeconds.toFloat()).coerceIn(0f, 1f)

    val mood: CustomerMood
        get() = when {
            remainingSeconds <= 0 -> CustomerMood.SAD
            timeFraction < 0.28f -> CustomerMood.IMPATIENT
            timeFraction < 0.60f -> CustomerMood.WAITING
            else -> CustomerMood.HAPPY
        }
}

@Immutable
data class KitchenDraft(
    val step: CakeStep = CakeStep.BATTER,
    val selectedBatterId: String = "batter_vanilla",
    val mixProgress: Float = 0f,
    val stirTick: Int = 0,
    val isBaking: Boolean = false,
    val bakeProgress: Float = 0f,
    val bakeFinished: Boolean = false,
    val bakeQuality: BakeQuality = BakeQuality.RAW,
    val ovenBurstTick: Int = 0,
    val selectedFrostingId: String = "frost_chantilly",
    val frostingCoverage: Float = 0f,
    val selectedToppingId: String = "top_strawberry",
    val placedToppings: List<PlacedTopping> = emptyList()
)

@Immutable
data class DeliveryResult(
    val customer: BakeryCustomer,
    val recipeName: String,
    val stars: Int,
    val flavorScore: Int,      // 0..100
    val appearanceScore: Int,  // 0..100
    val speedScore: Int,       // 0..100
    val comboMultiplier: Float,
    val baseCoins: Int,
    val qualityBonus: Int,
    val speedBonus: Int,
    val upgradeBonus: Int,
    val eventBonus: Int,
    val streakBonus: Int,
    val totalEarned: Int,
    val xpEarned: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val matchedBatter: Boolean,
    val matchedFrosting: Boolean,
    val matchedToppingsCount: Int,
    val requiredToppingsCount: Int,
    val bakeQuality: BakeQuality,
    val builtBatterId: String,
    val builtFrostingId: String,
    val builtToppings: List<PlacedTopping>
)

@Immutable
data class AudioSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.80f,
    val reduceAnimations: Boolean = false
)

@Immutable
data class BakeryProgressSnapshot(
    val coins: Int = 120,
    val xp: Int = 0,
    val level: Int = 1,
    val totalCakesDelivered: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val ovenLevel: Int = 1,
    val mixerLevel: Int = 1,
    val displayLevel: Int = 1,
    val signLevel: Int = 1,
    val activeEventId: String = "event_chocolate",
    val selectedThemeId: String = "theme_morning",
    val audioSettings: AudioSettings = AudioSettings()
) {
    val xpForNextLevel: Int get() = 100 + (level - 1) * 55
    val xpFraction: Float get() = (xp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
    val comboMultiplier: Float
        get() = when {
            currentStreak >= 5 -> 2.0f
            currentStreak == 4 -> 1.75f
            currentStreak == 3 -> 1.5f
            currentStreak == 2 -> 1.25f
            else -> 1.0f
        }
}

@Immutable
data class GameUiState(
    val isLoaded: Boolean = false,
    val showWelcomeOverlay: Boolean = true,
    val showSettingsDialog: Boolean = false,
    val activeTab: AppTab = AppTab.BAKERY,
    val progress: BakeryProgressSnapshot = BakeryProgressSnapshot(),
    val unlockedIds: Set<String> = emptySet(),
    val activeOrder: ActiveOrder? = null,
    val upcomingOrders: List<ActiveOrder> = emptyList(),
    val draft: KitchenDraft = KitchenDraft(),
    val deliveryResult: DeliveryResult? = null,
    val orderExpiredBanner: String? = null,
    val challenges: List<ChallengeItemState> = emptyList(),
    val feedbackBanner: String? = null,
    val coinBumpTick: Int = 0,
    val coinCelebrationTick: Int = 0
)
