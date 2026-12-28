package com.example.ui.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class AppTab(val route: String) {
    BAKERY("bakery"),
    KITCHEN("kitchen"),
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
    val isFreeStarter: Boolean = false
)

@Immutable
data class BakeryCustomer(
    val id: String,
    val name: String,
    val greeting: String,
    val happyReaction: String,
    val okayReaction: String,
    val diceBearSeed: String,
    val bgHex: String,
    val bgColor: Color,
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
data class PlacedTopping(
    val id: Long,
    val toppingId: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val rotationDeg: Float
)

@Immutable
data class ActiveOrder(
    val orderNumber: Int,
    val customer: BakeryCustomer,
    val recipe: CakeRecipe,
    val bonusTip: Int
)

@Immutable
data class KitchenDraft(
    val step: CakeStep = CakeStep.BATTER,
    val selectedBatterId: String = "batter_vanilla",
    val mixProgress: Float = 0f,
    val isBaking: Boolean = false,
    val bakeProgress: Float = 0f,
    val bakeFinished: Boolean = false,
    val bakeQuality: BakeQuality = BakeQuality.RAW,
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
    val baseCoins: Int,
    val qualityBonus: Int,
    val upgradeBonus: Int,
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
    val signLevel: Int = 1
) {
    val xpForNextLevel: Int get() = 100 + (level - 1) * 55
    val xpFraction: Float get() = (xp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class GameUiState(
    val isLoaded: Boolean = false,
    val showWelcomeOverlay: Boolean = true,
    val activeTab: AppTab = AppTab.BAKERY,
    val progress: BakeryProgressSnapshot = BakeryProgressSnapshot(),
    val unlockedIds: Set<String> = emptySet(),
    val activeOrder: ActiveOrder? = null,
    val upcomingOrders: List<ActiveOrder> = emptyList(),
    val draft: KitchenDraft = KitchenDraft(),
    val deliveryResult: DeliveryResult? = null,
    val feedbackBanner: String? = null,
    val coinBumpTick: Int = 0
)
