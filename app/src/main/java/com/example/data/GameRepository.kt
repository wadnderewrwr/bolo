package com.example.data

import com.example.data.local.BakeryDao
import com.example.data.local.BakeryProgressEntity
import com.example.data.local.ChallengeProgressEntity
import com.example.data.local.UnlockedItemEntity
import com.example.ui.model.AudioSettings
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.model.ChallengeDefinition
import com.example.ui.model.ChallengeItemState
import com.example.ui.model.ChallengeMetric
import com.example.ui.model.ChallengePeriod
import com.example.ui.model.ItemCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar

object ChallengeTimeHelper {
    fun currentDailyKey(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val d = calendar.get(Calendar.DAY_OF_YEAR)
        return "D-$y-$d"
    }

    fun currentWeeklyKey(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val w = calendar.get(Calendar.WEEK_OF_YEAR)
        return "W-$y-$w"
    }

    fun keyFor(period: ChallengePeriod): String =
        if (period == ChallengePeriod.DAILY) currentDailyKey() else currentWeeklyKey()

    fun remainingLabel(period: ChallengePeriod, now: Calendar = Calendar.getInstance()): String {
        return if (period == ChallengePeriod.DAILY) {
            val hoursLeft = (23 - now.get(Calendar.HOUR_OF_DAY)).coerceAtLeast(0)
            val minsLeft = (59 - now.get(Calendar.MINUTE)).coerceAtLeast(0)
            "${hoursLeft}h ${minsLeft}m"
        } else {
            val dow = now.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
            val daysUntilMonday = when (dow) {
                Calendar.SUNDAY -> 1
                else -> (8 - dow).coerceAtLeast(1)
            }
            val hoursLeft = (23 - now.get(Calendar.HOUR_OF_DAY)).coerceAtLeast(0)
            "${daysUntilMonday}d ${hoursLeft}h"
        }
    }
}

class GameRepository(private val dao: BakeryDao) {

    val progressFlow: Flow<BakeryProgressSnapshot> = dao.observeProgress()
        .map { entity ->
            if (entity == null) {
                BakeryProgressSnapshot()
            } else {
                BakeryProgressSnapshot(
                    coins = entity.coins,
                    xp = entity.xp,
                    level = entity.level,
                    totalCakesDelivered = entity.totalCakesDelivered,
                    currentStreak = entity.currentStreak,
                    bestStreak = entity.bestStreak,
                    ovenLevel = entity.ovenLevel,
                    mixerLevel = entity.mixerLevel,
                    displayLevel = entity.displayLevel,
                    signLevel = entity.signLevel,
                    activeEventId = entity.activeEventId,
                    selectedThemeId = entity.selectedThemeId,
                    audioSettings = AudioSettings(
                        musicEnabled = entity.musicEnabled,
                        sfxEnabled = entity.sfxEnabled,
                        musicVolume = entity.musicVolume,
                        sfxVolume = entity.sfxVolume,
                        reduceAnimations = entity.reduceAnimations
                    )
                )
            }
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val unlockedIdsFlow: Flow<Set<String>> = dao.observeUnlockedIds()
        .map { list ->
            if (list.isEmpty()) {
                GameCatalog.starterUnlockedIds
            } else {
                buildSet(list.size + GameCatalog.starterUnlockedIds.size) {
                    addAll(GameCatalog.starterUnlockedIds)
                    addAll(list)
                }
            }
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val challengesFlow: Flow<List<ChallengeItemState>> = dao.observeChallenges()
        .map { entities ->
            val byId = entities.associateBy { it.challengeId }
            val now = Calendar.getInstance()
            val dailyKey = ChallengeTimeHelper.currentDailyKey(now)
            val weeklyKey = ChallengeTimeHelper.currentWeeklyKey(now)
            val dailyRemaining = ChallengeTimeHelper.remainingLabel(ChallengePeriod.DAILY, now)
            val weeklyRemaining = ChallengeTimeHelper.remainingLabel(ChallengePeriod.WEEKLY, now)

            GameCatalog.challenges.map { def ->
                val expectedKey = if (def.period == ChallengePeriod.DAILY) dailyKey else weeklyKey
                val saved = byId[def.id]
                val valid = saved != null && saved.periodKey == expectedKey
                ChallengeItemState(
                    definition = def,
                    progress = if (valid) saved.progress else 0,
                    claimed = if (valid) saved.claimed else false,
                    timeRemainingLabel = if (def.period == ChallengePeriod.DAILY) dailyRemaining else weeklyRemaining
                )
            }
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(BakeryProgressEntity())
        }
        val starter = buildList(GameCatalog.starterUnlockedIds.size) {
            GameCatalog.batters.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.BATTER.dbKey)) }
            GameCatalog.frostings.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.FROSTING.dbKey)) }
            GameCatalog.toppings.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.TOPPING.dbKey)) }
            GameCatalog.starterRecipes.forEach { add(UnlockedItemEntity(it.id, ItemCategory.RECIPE.dbKey)) }
            GameCatalog.bakeryThemes.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, "THEME")) }
        }
        dao.insertUnlocked(starter)
    }

    suspend fun recordDelivery(
        coinsEarned: Int,
        xpEarned: Int,
        isGreatCake: Boolean,
        isPerfectBake: Boolean,
        isPerfectDecor: Boolean,
        isSpecialCustomer: Boolean,
        isFastOrder: Boolean
    ): Pair<Boolean, Int> = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        var xp = current.xp + xpEarned
        var level = current.level
        var leveledUp = false
        while (xp >= (100 + (level - 1) * 55)) {
            xp -= (100 + (level - 1) * 55)
            level++
            leveledUp = true
        }
        val newStreak = if (isGreatCake) current.currentStreak + 1 else 0
        dao.upsertProgress(
            current.copy(
                coins = current.coins + coinsEarned,
                xp = xp,
                level = level,
                totalCakesDelivered = current.totalCakesDelivered + 1,
                currentStreak = newStreak,
                bestStreak = maxOf(current.bestStreak, newStreak)
            )
        )

        // Advance active daily & weekly challenges in the same background operation
        for (def in GameCatalog.challenges) {
            val delta = when (def.metric) {
                ChallengeMetric.CAKES_DELIVERED -> 1
                ChallengeMetric.PERFECT_BAKES -> if (isPerfectBake) 1 else 0
                ChallengeMetric.PERFECT_DECORATIONS -> if (isPerfectDecor) 1 else 0
                ChallengeMetric.SPECIAL_CUSTOMERS -> if (isSpecialCustomer) 1 else 0
                ChallengeMetric.COINS_EARNED -> coinsEarned
                ChallengeMetric.FAST_ORDERS -> if (isFastOrder) 1 else 0
                ChallengeMetric.STREAK_REACHED -> 0
            }
            val key = ChallengeTimeHelper.keyFor(def.period)
            val saved = dao.getChallengeOnce(def.id)
            val validSaved = saved != null && saved.periodKey == key
            val baseProgress = if (validSaved) saved.progress else 0
            val alreadyClaimed = if (validSaved) saved.claimed else false

            val nextProgress = if (def.metric == ChallengeMetric.STREAK_REACHED) {
                maxOf(baseProgress, newStreak).coerceAtMost(def.target)
            } else {
                (baseProgress + delta).coerceAtMost(def.target)
            }

            if (nextProgress != baseProgress || !validSaved) {
                dao.upsertChallenge(
                    ChallengeProgressEntity(
                        challengeId = def.id,
                        periodKey = key,
                        progress = nextProgress,
                        claimed = alreadyClaimed
                    )
                )
            }
        }

        leveledUp to level
    }

    suspend fun claimChallenge(def: ChallengeDefinition): Pair<Boolean, Int> = withContext(Dispatchers.IO) {
        val key = ChallengeTimeHelper.keyFor(def.period)
        val saved = dao.getChallengeOnce(def.id) ?: return@withContext (false to 0)
        if (saved.periodKey != key || saved.claimed || saved.progress < def.target) {
            return@withContext (false to 0)
        }
        dao.upsertChallenge(saved.copy(claimed = true))

        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        var xp = current.xp + def.rewardXp
        var level = current.level
        var leveledUp = false
        while (xp >= (100 + (level - 1) * 55)) {
            xp -= (100 + (level - 1) * 55)
            level++
            leveledUp = true
        }
        dao.upsertProgress(
            current.copy(
                coins = current.coins + def.rewardCoins,
                xp = xp,
                level = level
            )
        )
        if (def.bonusUnlockId != null && def.bonusUnlockCategory != null) {
            dao.insertUnlockedOne(UnlockedItemEntity(def.bonusUnlockId, def.bonusUnlockCategory.dbKey))
        }
        leveledUp to level
    }

    suspend fun resetStreakOnMissedOrder() = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        if (current.currentStreak != 0) {
            dao.upsertProgress(current.copy(currentStreak = 0))
        }
    }

    suspend fun purchaseUnlock(itemId: String, categoryKey: String, cost: Int): Boolean =
        withContext(Dispatchers.IO) {
            val current = dao.getProgressOnce() ?: BakeryProgressEntity()
            if (current.coins < cost) return@withContext false
            dao.upsertProgress(current.copy(coins = current.coins - cost))
            dao.insertUnlockedOne(UnlockedItemEntity(itemId, categoryKey))
            true
        }

    suspend fun purchaseUnlock(itemId: String, category: ItemCategory, cost: Int): Boolean =
        purchaseUnlock(itemId, category.dbKey, cost)

    suspend fun selectTheme(themeId: String) = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        dao.upsertProgress(current.copy(selectedThemeId = themeId))
    }

    suspend fun selectEvent(eventId: String) = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        dao.upsertProgress(current.copy(activeEventId = eventId))
    }

    suspend fun saveAudioSettings(settings: AudioSettings) = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        dao.upsertProgress(
            current.copy(
                musicEnabled = settings.musicEnabled,
                sfxEnabled = settings.sfxEnabled,
                musicVolume = settings.musicVolume.coerceIn(0f, 1f),
                sfxVolume = settings.sfxVolume.coerceIn(0f, 1f),
                reduceAnimations = settings.reduceAnimations
            )
        )
    }

    suspend fun purchaseUpgrade(upgradeKey: String): Boolean = withContext(Dispatchers.IO) {
        val def = GameCatalog.upgradeByKey(upgradeKey) ?: return@withContext false
        val current = dao.getProgressOnce() ?: BakeryProgressEntity()
        val level = when (upgradeKey) {
            "oven" -> current.ovenLevel
            "mixer" -> current.mixerLevel
            "display" -> current.displayLevel
            "sign" -> current.signLevel
            else -> return@withContext false
        }
        if (level >= def.maxLevel) return@withContext false
        val cost = GameCatalog.upgradeCost(def, level)
        if (current.coins < cost) return@withContext false
        val updated = when (upgradeKey) {
            "oven" -> current.copy(coins = current.coins - cost, ovenLevel = level + 1)
            "mixer" -> current.copy(coins = current.coins - cost, mixerLevel = level + 1)
            "display" -> current.copy(coins = current.coins - cost, displayLevel = level + 1)
            "sign" -> current.copy(coins = current.coins - cost, signLevel = level + 1)
            else -> return@withContext false
        }
        dao.upsertProgress(updated)
        true
    }
}
