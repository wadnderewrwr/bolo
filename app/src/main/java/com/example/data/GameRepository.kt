package com.example.data

import com.example.data.local.BakeryDao
import com.example.data.local.BakeryProgressEntity
import com.example.data.local.UnlockedItemEntity
import com.example.ui.model.BakeryProgressSnapshot
import com.example.ui.model.ItemCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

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
                    signLevel = entity.signLevel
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

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(BakeryProgressEntity())
        }
        val starter = buildList(GameCatalog.starterUnlockedIds.size) {
            GameCatalog.batters.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.BATTER.dbKey)) }
            GameCatalog.frostings.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.FROSTING.dbKey)) }
            GameCatalog.toppings.forEach { if (it.isFreeStarter) add(UnlockedItemEntity(it.id, ItemCategory.TOPPING.dbKey)) }
            GameCatalog.starterRecipes.forEach { add(UnlockedItemEntity(it.id, ItemCategory.RECIPE.dbKey)) }
        }
        dao.insertUnlocked(starter)
    }

    suspend fun recordDelivery(
        coinsEarned: Int,
        xpEarned: Int,
        isGreatCake: Boolean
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
        leveledUp to level
    }

    suspend fun purchaseUnlock(itemId: String, category: ItemCategory, cost: Int): Boolean =
        withContext(Dispatchers.IO) {
            val current = dao.getProgressOnce() ?: BakeryProgressEntity()
            if (current.coins < cost) return@withContext false
            dao.upsertProgress(current.copy(coins = current.coins - cost))
            dao.insertUnlockedOne(UnlockedItemEntity(itemId, category.dbKey))
            true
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
