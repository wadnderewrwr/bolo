package com.example

import com.example.data.ChallengeTimeHelper
import com.example.data.GameCatalog
import com.example.ui.GameViewModel
import com.example.ui.model.ActiveOrder
import com.example.ui.model.BakeQuality
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.model.ChallengePeriod
import com.example.ui.model.KitchenDraft
import com.example.ui.model.PlacedTopping
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DoceFornoGameTest {

    @Test
    fun catalogLookupsReturnExpectedItems() {
        assertEquals("Baunilha", GameCatalog.batterById("batter_vanilla").name)
        assertEquals("Brigadeiro", GameCatalog.frostingById("frost_brigadeiro").name)
        assertEquals("Macaron", GameCatalog.toppingById("top_macaron").name)
        assertEquals("Festa de Morango", GameCatalog.recipeById("recipe_strawberry_party").name)
        assertTrue(GameCatalog.seasonalEvents.size >= 6)
        assertTrue(GameCatalog.customers.size >= 8)
    }

    @Test
    fun perfectCakeDeliveryAwardsThreeStarsAndMultipliers() {
        val recipe = GameCatalog.recipeById("recipe_strawberry_party")
        val customer = GameCatalog.customers.first { it.id == "cust_sofia" }
        val order = ActiveOrder(
            orderNumber = 1,
            customer = customer,
            recipe = recipe,
            bonusTip = 30,
            timeLimitSeconds = 80,
            remainingSeconds = 60
        )
        val draft = KitchenDraft(
            selectedBatterId = recipe.batterId,
            selectedFrostingId = recipe.frostingId,
            frostingCoverage = 1f,
            bakeQuality = BakeQuality.PERFECT,
            bakeFinished = true,
            placedToppings = recipe.toppingIds.mapIndexed { i, id ->
                PlacedTopping(i.toLong(), id, 0.4f + i * 0.1f, 0.3f, 0f)
            }
        )
        val progress = BakeryProgressSnapshot(
            currentStreak = 3,
            mixerLevel = 2
        )
        val (result, isPerfectDecor, isFast) = GameViewModel.computeDeliveryResult(
            order = order,
            draft = draft,
            progress = progress,
            eventBonusMult = 1.25f
        )

        assertEquals(3, result.stars)
        assertTrue(isPerfectDecor)
        assertTrue(isFast)
        assertEquals(100, result.flavorScore)
        assertTrue(result.appearanceScore >= 90)
        assertTrue(result.eventBonus > 0)
        assertTrue(result.streakBonus > 0)
        assertEquals(1.5f, result.comboMultiplier, 0.01f)
        assertTrue(result.totalEarned > recipe.rewardCoins)
    }

    @Test
    fun comboMultiplierScalesWithStreak() {
        assertEquals(1.0f, BakeryProgressSnapshot(currentStreak = 0).comboMultiplier, 0.01f)
        assertEquals(1.25f, BakeryProgressSnapshot(currentStreak = 2).comboMultiplier, 0.01f)
        assertEquals(1.5f, BakeryProgressSnapshot(currentStreak = 3).comboMultiplier, 0.01f)
        assertEquals(1.75f, BakeryProgressSnapshot(currentStreak = 4).comboMultiplier, 0.01f)
        assertEquals(2.0f, BakeryProgressSnapshot(currentStreak = 6).comboMultiplier, 0.01f)
    }

    @Test
    fun challengePeriodKeysDifferAcrossDaysAndWeeks() {
        val c1 = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 5, 10, 0) }
        val c2 = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 6, 10, 0) }
        val c3 = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 13, 10, 0) }

        assertTrue(ChallengeTimeHelper.currentDailyKey(c1) != ChallengeTimeHelper.currentDailyKey(c2))
        assertTrue(ChallengeTimeHelper.currentWeeklyKey(c1) != ChallengeTimeHelper.currentWeeklyKey(c3))
        assertTrue(ChallengeTimeHelper.remainingLabel(ChallengePeriod.DAILY, c1).contains("h"))
        assertTrue(ChallengeTimeHelper.remainingLabel(ChallengePeriod.WEEKLY, c1).contains("d"))
    }
}
