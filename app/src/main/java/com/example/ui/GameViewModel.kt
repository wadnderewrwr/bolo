package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.data.local.DoceFornoDatabase
import com.example.ui.model.ActiveOrder
import com.example.ui.model.AppTab
import com.example.ui.model.BakeQuality
import com.example.ui.model.CakeRecipe
import com.example.ui.model.CakeStep
import com.example.ui.model.DeliveryResult
import com.example.ui.model.GameUiState
import com.example.ui.model.ItemCategory
import com.example.ui.model.KitchenDraft
import com.example.ui.model.PlacedTopping
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        GameRepository(DoceFornoDatabase.getInstance(application).bakeryDao())
    }

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var bakeJob: Job? = null
    private var bannerJob: Job? = null
    private var orderCounter = 1
    private var toppingIdCounter = 1L

    // Concurrency & throttle guards to prevent double-taps and high-frequency drag churn
    private val isTxInFlight = AtomicBoolean(false)
    private var lastFrostUpdateMs = 0L
    private var pendingFrostDelta = 0f
    private var lastToppingTapMs = 0L
    private var lastDeliveryClickMs = 0L

    // Cached base starter recipe pool
    private val quickSprinkleSlots = arrayOf(
        0.34f to 0.28f,
        0.50f to 0.25f,
        0.66f to 0.28f
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            combine(repository.progressFlow, repository.unlockedIdsFlow) { progress, unlocked ->
                progress to unlocked
            }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .collect { (progress, unlocked) ->
                    _uiState.update { state ->
                        val needsOrders = state.activeOrder == null
                        val currentActive = if (needsOrders) {
                            generateOrder(unlocked, progress.signLevel, previousCustomerId = null)
                        } else {
                            state.activeOrder
                        }
                        val currentUpcoming = if (needsOrders || state.upcomingOrders.size < 2) {
                            listOf(
                                generateOrder(unlocked, progress.signLevel, currentActive?.customer?.id),
                                generateOrder(unlocked, progress.signLevel, null)
                            )
                        } else {
                            state.upcomingOrders
                        }
                        val coinIncreased = state.isLoaded && progress.coins > state.progress.coins
                        if (
                            state.isLoaded &&
                            state.progress == progress &&
                            state.unlockedIds == unlocked &&
                            state.activeOrder == currentActive &&
                            state.upcomingOrders == currentUpcoming
                        ) {
                            state
                        } else {
                            state.copy(
                                isLoaded = true,
                                progress = progress,
                                unlockedIds = unlocked,
                                activeOrder = currentActive,
                                upcomingOrders = currentUpcoming,
                                coinBumpTick = if (coinIncreased) state.coinBumpTick + 1 else state.coinBumpTick
                            )
                        }
                    }
                }
        }
    }

    fun dismissWelcome() {
        _uiState.update { if (!it.showWelcomeOverlay) it else it.copy(showWelcomeOverlay = false) }
    }

    fun selectTab(tab: AppTab) {
        if (_uiState.value.activeTab == tab) return
        // Cancel invisible baking timer when navigating away from Kitchen to save CPU
        if (tab != AppTab.KITCHEN && _uiState.value.draft.isBaking) {
            bakeJob?.cancel()
            bakeJob = null
            _uiState.update { it.copy(activeTab = tab, draft = it.draft.copy(isBaking = false)) }
        } else {
            _uiState.update { it.copy(activeTab = tab) }
        }
    }

    fun startOrderInKitchen() {
        cancelBakeJob()
        pendingFrostDelta = 0f
        val state = _uiState.value
        val unlocked = state.unlockedIds
        val firstBatter = GameCatalog.batters.firstOrNull { it.id in unlocked }?.id ?: "batter_vanilla"
        val firstFrosting = GameCatalog.frostings.firstOrNull { it.id in unlocked }?.id ?: "frost_chantilly"
        val firstTopping = GameCatalog.toppings.firstOrNull { it.id in unlocked }?.id ?: "top_strawberry"
        _uiState.update {
            it.copy(
                activeTab = AppTab.KITCHEN,
                draft = KitchenDraft(
                    step = CakeStep.BATTER,
                    selectedBatterId = firstBatter,
                    selectedFrostingId = firstFrosting,
                    selectedToppingId = firstTopping
                )
            )
        }
    }

    fun practiceRecipe(recipe: CakeRecipe) {
        val state = _uiState.value
        if (recipe.id !in state.unlockedIds) {
            showBanner("Desbloqueie essa receita na aba Receitas!")
            return
        }
        cancelBakeJob()
        pendingFrostDelta = 0f
        val cust = GameCatalog.customers.random()
        val customOrder = ActiveOrder(
            orderNumber = orderCounter++,
            customer = cust,
            recipe = recipe,
            bonusTip = if (cust.isVip) 22 + state.progress.signLevel * 6 else 8
        )
        _uiState.update {
            it.copy(
                activeOrder = customOrder,
                activeTab = AppTab.KITCHEN,
                draft = KitchenDraft(
                    step = CakeStep.BATTER,
                    selectedBatterId = if (recipe.batterId in state.unlockedIds) recipe.batterId else "batter_vanilla",
                    selectedFrostingId = if (recipe.frostingId in state.unlockedIds) recipe.frostingId else "frost_chantilly",
                    selectedToppingId = recipe.toppingIds.firstOrNull { t -> t in state.unlockedIds } ?: "top_strawberry"
                )
            )
        }
    }

    fun selectBatter(batterId: String) {
        val state = _uiState.value
        if (state.draft.selectedBatterId == batterId) return
        if (batterId !in state.unlockedIds) {
            showBanner("Compre essa massa na Loja!")
            return
        }
        _uiState.update { it.copy(draft = it.draft.copy(selectedBatterId = batterId)) }
    }

    fun stirBatter() {
        _uiState.update { state ->
            if (state.draft.mixProgress >= 1f) return@update state
            val boost = 0.28f + (state.progress.mixerLevel - 1) * 0.08f
            val next = (state.draft.mixProgress + boost).coerceAtMost(1f)
            state.copy(draft = state.draft.copy(mixProgress = next))
        }
    }

    fun goToStep(step: CakeStep) {
        val current = _uiState.value.draft
        if (current.step == step) return
        if (current.isBaking && step != CakeStep.BAKE) {
            showBanner("Tire o bolo do forno primeiro!")
            return
        }
        if (step.index > CakeStep.BATTER.index && current.mixProgress < 1f) {
            _uiState.update { it.copy(draft = it.draft.copy(mixProgress = 1f, step = step)) }
            return
        }
        if (step.index > CakeStep.BAKE.index && !current.bakeFinished) {
            showBanner("Asse o bolo no forno primeiro!")
            return
        }
        _uiState.update { it.copy(draft = it.draft.copy(step = step)) }
    }

    fun startBaking() {
        val current = _uiState.value.draft
        if (current.isBaking || current.bakeFinished) return
        cancelBakeJob()
        _uiState.update {
            it.copy(draft = it.draft.copy(isBaking = true, bakeProgress = 0f, bakeFinished = false))
        }
        val startMs = SystemClock.elapsedRealtime()
        val durationMs = 4200f
        bakeJob = viewModelScope.launch {
            while (true) {
                delay(33L) // ~30 Hz state ticks interpolated smoothly by Canvas
                val elapsed = (SystemClock.elapsedRealtime() - startMs).toFloat()
                val nextProgress = (elapsed / durationMs).coerceIn(0f, 1f)
                _uiState.update { st ->
                    if (!st.draft.isBaking) st
                    else st.copy(draft = st.draft.copy(bakeProgress = nextProgress))
                }
                if (nextProgress >= 1f) {
                    stopBaking()
                    break
                }
            }
        }
    }

    fun stopBaking() {
        cancelBakeJob()
        val state = _uiState.value
        if (!state.draft.isBaking && state.draft.bakeFinished) return
        val p = state.draft.bakeProgress
        val halfPerfect = 0.09f + (state.progress.ovenLevel - 1) * 0.035f
        val diff = abs(p - 0.64f)
        val quality = when {
            p < 0.36f -> BakeQuality.RAW
            diff <= halfPerfect -> BakeQuality.PERFECT
            p <= 0.84f -> BakeQuality.GOLDEN
            else -> BakeQuality.BURNT
        }
        _uiState.update {
            it.copy(draft = it.draft.copy(isBaking = false, bakeFinished = true, bakeQuality = quality))
        }
        val msg = when (quality) {
            BakeQuality.PERFECT -> "Forno PERFEITO! Douradinho no ponto!"
            BakeQuality.GOLDEN -> "Ótimo ponto! Bolo fofinho!"
            BakeQuality.RAW -> "Ops, tirou um pouquinho cedo!"
            BakeQuality.BURNT -> "Passou do ponto, mas vale a entrega!"
        }
        showBanner(msg)
    }

    fun rebakeCake() {
        cancelBakeJob()
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    isBaking = false,
                    bakeFinished = false,
                    bakeProgress = 0f,
                    bakeQuality = BakeQuality.RAW
                )
            )
        }
    }

    fun selectFrosting(frostingId: String) {
        val state = _uiState.value
        if (state.draft.selectedFrostingId == frostingId) return
        if (frostingId !in state.unlockedIds) {
            showBanner("Compre essa cobertura na Loja!")
            return
        }
        _uiState.update { it.copy(draft = it.draft.copy(selectedFrostingId = frostingId)) }
    }

    // Throttled drag accumulator prevents 60-120Hz StateFlow storms during finger drags
    fun addFrostingCoverage(delta: Float, forceFlush: Boolean = false) {
        val currentCov = _uiState.value.draft.frostingCoverage
        if (currentCov >= 1f) {
            pendingFrostDelta = 0f
            return
        }
        pendingFrostDelta += delta
        val now = SystemClock.elapsedRealtime()
        if (!forceFlush && (now - lastFrostUpdateMs) < 40L) return
        lastFrostUpdateMs = now
        val applied = pendingFrostDelta
        pendingFrostDelta = 0f
        _uiState.update { state ->
            val speedBonus = 1f + (state.progress.displayLevel - 1) * 0.25f
            val updated = (state.draft.frostingCoverage + applied * speedBonus).coerceAtMost(1f)
            if (updated == state.draft.frostingCoverage) state
            else state.copy(draft = state.draft.copy(frostingCoverage = updated))
        }
    }

    fun completeFrostingInstant() {
        pendingFrostDelta = 0f
        _uiState.update { state ->
            if (state.draft.frostingCoverage >= 1f) state
            else state.copy(draft = state.draft.copy(frostingCoverage = 1f))
        }
    }

    fun selectTopping(toppingId: String) {
        val state = _uiState.value
        if (state.draft.selectedToppingId == toppingId) return
        if (toppingId !in state.unlockedIds) {
            showBanner("Compre esse confeito na Loja!")
            return
        }
        _uiState.update { it.copy(draft = it.draft.copy(selectedToppingId = toppingId)) }
    }

    fun placeTopping(normalizedX: Float, normalizedY: Float) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastToppingTapMs < 55L) return // debounce rapid phantom touches
        lastToppingTapMs = now
        _uiState.update { state ->
            val existing = state.draft.placedToppings
            if (existing.size >= 18) return@update state
            val newItem = PlacedTopping(
                id = toppingIdCounter++,
                toppingId = state.draft.selectedToppingId,
                normalizedX = normalizedX.coerceIn(0.18f, 0.82f),
                normalizedY = normalizedY.coerceIn(0.16f, 0.66f),
                rotationDeg = Random.nextFloat() * 24f - 12f
            )
            state.copy(draft = state.draft.copy(placedToppings = existing + newItem))
        }
    }

    fun autoSprinkleTopping(toppingId: String) {
        val state = _uiState.value
        if (toppingId !in state.unlockedIds) return
        _uiState.update { st ->
            val additions = quickSprinkleSlots.map { (x, y) ->
                PlacedTopping(
                    id = toppingIdCounter++,
                    toppingId = toppingId,
                    normalizedX = x + (Random.nextFloat() * 0.06f - 0.03f),
                    normalizedY = y + (Random.nextFloat() * 0.04f - 0.02f),
                    rotationDeg = Random.nextFloat() * 26f - 13f
                )
            }
            val merged = (st.draft.placedToppings + additions).takeLast(18)
            st.copy(draft = st.draft.copy(placedToppings = merged))
        }
    }

    fun undoLastTopping() {
        _uiState.update { state ->
            if (state.draft.placedToppings.isEmpty()) state
            else state.copy(draft = state.draft.copy(placedToppings = state.draft.placedToppings.dropLast(1)))
        }
    }

    fun clearToppings() {
        _uiState.update { state ->
            if (state.draft.placedToppings.isEmpty()) state
            else state.copy(draft = state.draft.copy(placedToppings = emptyList()))
        }
    }

    fun deliverCake() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastDeliveryClickMs < 400L || !isTxInFlight.compareAndSet(false, true)) return
        lastDeliveryClickMs = now

        val state = _uiState.value
        val order = state.activeOrder ?: run {
            isTxInFlight.set(false)
            return
        }
        val draft = state.draft
        val recipe = order.recipe

        viewModelScope.launch {
            try {
                // Compute score breakdown off the main thread
                val result = withContext(Dispatchers.Default) {
                    val matchedBatter = draft.selectedBatterId == recipe.batterId
                    val matchedFrosting = draft.selectedFrostingId == recipe.frostingId && draft.frostingCoverage >= 0.45f
                    val placedIds = HashSet<String>(draft.placedToppings.size).apply {
                        draft.placedToppings.forEach { add(it.toppingId) }
                    }
                    val matchedToppingsCount = recipe.toppingIds.count { it in placedIds }
                    val reqToppings = recipe.toppingIds.size

                    var accuracyPoints = 0
                    if (matchedBatter) accuracyPoints += 2
                    if (matchedFrosting) accuracyPoints += 2
                    accuracyPoints += matchedToppingsCount
                    val accuracyRatio = accuracyPoints.toFloat() / (4 + reqToppings).toFloat()

                    val stars = when {
                        accuracyRatio >= 0.95f && draft.bakeQuality == BakeQuality.PERFECT -> 3
                        accuracyRatio >= 0.65f && draft.bakeQuality != BakeQuality.BURNT -> 2
                        else -> 1
                    }

                    val baseCoins = (recipe.rewardCoins * (0.45f + accuracyRatio * 0.55f)).toInt()
                    val qualityBonus = (baseCoins * (draft.bakeQuality.multiplier - 0.55f)).toInt().coerceAtLeast(0)
                    val mixerBonus = (state.progress.mixerLevel - 1) * 12
                    val vipBonus = if (order.customer.isVip) order.bonusTip + (state.progress.signLevel - 1) * 8 else (order.bonusTip / 2)
                    val upgradeBonus = mixerBonus + vipBonus
                    val streakBonus = if (stars >= 2) (state.progress.currentStreak * 5).coerceAtMost(35) else 0
                    val totalEarned = (baseCoins + qualityBonus + upgradeBonus + streakBonus).coerceAtLeast(15)
                    val xpEarned = 28 + stars * 14 + if (order.customer.isVip) 12 else 0

                    DeliveryResult(
                        customer = order.customer,
                        recipeName = recipe.name,
                        stars = stars,
                        baseCoins = baseCoins,
                        qualityBonus = qualityBonus,
                        upgradeBonus = upgradeBonus,
                        streakBonus = streakBonus,
                        totalEarned = totalEarned,
                        xpEarned = xpEarned,
                        leveledUp = false,
                        newLevel = state.progress.level,
                        matchedBatter = matchedBatter,
                        matchedFrosting = matchedFrosting,
                        matchedToppingsCount = matchedToppingsCount,
                        requiredToppingsCount = reqToppings,
                        bakeQuality = draft.bakeQuality,
                        builtBatterId = draft.selectedBatterId,
                        builtFrostingId = draft.selectedFrostingId,
                        builtToppings = draft.placedToppings
                    )
                }

                val (leveledUp, newLevel) = repository.recordDelivery(
                    coinsEarned = result.totalEarned,
                    xpEarned = result.xpEarned,
                    isGreatCake = result.stars >= 2
                )
                _uiState.update { st ->
                    st.copy(deliveryResult = result.copy(leveledUp = leveledUp, newLevel = newLevel))
                }
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun dismissDeliveryAndNextCustomer() {
        cancelBakeJob()
        pendingFrostDelta = 0f
        val state = _uiState.value
        val next = state.upcomingOrders.firstOrNull()
            ?: generateOrder(state.unlockedIds, state.progress.signLevel, state.activeOrder?.customer?.id)
        val remaining = state.upcomingOrders.drop(1)
        val refilled = remaining + generateOrder(
            state.unlockedIds,
            state.progress.signLevel,
            next.customer.id
        )
        _uiState.update {
            it.copy(
                deliveryResult = null,
                activeOrder = next,
                upcomingOrders = refilled,
                activeTab = AppTab.BAKERY,
                draft = KitchenDraft()
            )
        }
    }

    fun buyUnlock(itemId: String, category: ItemCategory, cost: Int) {
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val ok = repository.purchaseUnlock(itemId, category, cost)
                showBanner(if (ok) "Novo item desbloqueado na sua confeitaria!" else "Moedas insuficientes! Entregue mais bolos!")
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun buyUpgrade(upgradeKey: String) {
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val ok = repository.purchaseUpgrade(upgradeKey)
                showBanner(if (ok) "Confeitaria expandida com sucesso!" else "Junte mais moedas para essa melhoria!")
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(feedbackBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { it.copy(feedbackBanner = null) }
        }
    }

    private fun cancelBakeJob() {
        bakeJob?.cancel()
        bakeJob = null
    }

    private fun generateOrder(
        unlockedIds: Set<String>,
        signLevel: Int,
        previousCustomerId: String?
    ): ActiveOrder {
        val craftableRecipes = GameCatalog.recipes.filter { r ->
            r.id in unlockedIds &&
                r.batterId in unlockedIds &&
                r.frostingId in unlockedIds &&
                r.toppingIds.all { it in unlockedIds }
        }.ifEmpty { GameCatalog.starterRecipes }

        val vipChance = 0.18f + (signLevel - 1) * 0.14f
        val wantVip = Random.nextFloat() < vipChance
        val candidateCustomers = GameCatalog.customers.filter {
            it.id != previousCustomerId && (!wantVip || it.isVip)
        }.ifEmpty { GameCatalog.customers }

        val customer = candidateCustomers.random()
        val recipe = craftableRecipes.random()
        val bonusTip = if (customer.isVip) 24 + signLevel * 8 else 6 + Random.nextInt(10)

        return ActiveOrder(
            orderNumber = orderCounter++,
            customer = customer,
            recipe = recipe,
            bonusTip = bonusTip
        )
    }

    override fun onCleared() {
        cancelBakeJob()
        bannerJob?.cancel()
        bannerJob = null
        super.onCleared()
    }
}
