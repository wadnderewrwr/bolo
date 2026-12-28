package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BakeryAudioEngine
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.data.local.DoceFornoDatabase
import com.example.ui.model.ActiveOrder
import com.example.ui.model.AppTab
import com.example.ui.model.AudioSettings
import com.example.ui.model.BakeQuality
import com.example.ui.model.CakeRecipe
import com.example.ui.model.CakeStep
import com.example.ui.model.ChallengeDefinition
import com.example.ui.model.CustomerType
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        GameRepository(DoceFornoDatabase.getInstance(application).bakeryDao())
    }
    private val audioEngine = BakeryAudioEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var bakeJob: Job? = null
    private var bannerJob: Job? = null
    private var orderTimerJob: Job? = null
    private var orderCounter = 1
    private var toppingIdCounter = 1L

    private val isTxInFlight = AtomicBoolean(false)
    private var lastFrostUpdateMs = 0L
    private var pendingFrostDelta = 0f
    private var lastToppingTapMs = 0L
    private var lastDeliveryClickMs = 0L

    private val quickSprinkleSlots = arrayOf(
        0.34f to 0.28f,
        0.50f to 0.25f,
        0.66f to 0.28f
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            combine(
                repository.progressFlow,
                repository.unlockedIdsFlow,
                repository.challengesFlow
            ) { progress, unlocked, challenges ->
                Triple(progress, unlocked, challenges)
            }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .collect { (progress, unlocked, challenges) ->
                    audioEngine.updateSettings(progress.audioSettings)
                    _uiState.update { state ->
                        val needsOrders = state.activeOrder == null
                        val currentActive = if (needsOrders) {
                            generateOrder(unlocked, progress.signLevel, progress.activeEventId, null)
                        } else {
                            state.activeOrder
                        }
                        val currentUpcoming = if (needsOrders || state.upcomingOrders.size < 2) {
                            listOf(
                                generateOrder(unlocked, progress.signLevel, progress.activeEventId, currentActive?.customer?.id),
                                generateOrder(unlocked, progress.signLevel, progress.activeEventId, null)
                            )
                        } else {
                            state.upcomingOrders
                        }
                        val coinIncreased = state.isLoaded && progress.coins > state.progress.coins
                        state.copy(
                            isLoaded = true,
                            progress = progress,
                            unlockedIds = unlocked,
                            challenges = challenges,
                            activeOrder = currentActive,
                            upcomingOrders = currentUpcoming,
                            coinBumpTick = if (coinIncreased) state.coinBumpTick + 1 else state.coinBumpTick
                        )
                    }
                    ensureOrderTimerRunning()
                }
        }
    }

    fun onAppForegroundChanged(foreground: Boolean) {
        audioEngine.setForeground(foreground)
        if (foreground) {
            ensureOrderTimerRunning()
        } else {
            orderTimerJob?.cancel()
            orderTimerJob = null
            if (_uiState.value.draft.isBaking) {
                cancelBakeJob()
                _uiState.update { it.copy(draft = it.draft.copy(isBaking = false)) }
            }
        }
    }

    fun dismissWelcome() {
        audioEngine.playBell()
        _uiState.update { if (!it.showWelcomeOverlay) it else it.copy(showWelcomeOverlay = false) }
        ensureOrderTimerRunning()
    }

    fun openSettings() {
        audioEngine.playClick()
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun closeSettings() {
        audioEngine.playClick()
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun updateAudioSettings(updated: AudioSettings) {
        audioEngine.updateSettings(updated)
        _uiState.update { it.copy(progress = it.progress.copy(audioSettings = updated)) }
        viewModelScope.launch { repository.saveAudioSettings(updated) }
    }

    fun selectTab(tab: AppTab) {
        if (_uiState.value.activeTab == tab) return
        audioEngine.playClick()
        if (tab != AppTab.KITCHEN && _uiState.value.draft.isBaking) {
            cancelBakeJob()
            _uiState.update { it.copy(activeTab = tab, draft = it.draft.copy(isBaking = false)) }
        } else {
            _uiState.update { it.copy(activeTab = tab) }
        }
    }

    fun startOrderInKitchen() {
        audioEngine.playClick()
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
                orderExpiredBanner = null,
                draft = KitchenDraft(
                    step = CakeStep.BATTER,
                    selectedBatterId = firstBatter,
                    selectedFrostingId = firstFrosting,
                    selectedToppingId = firstTopping
                )
            )
        }
        ensureOrderTimerRunning()
    }

    fun practiceRecipe(recipe: CakeRecipe) {
        val state = _uiState.value
        if (recipe.id !in state.unlockedIds) {
            showBanner("Desbloqueie essa receita na aba Receitas!")
            return
        }
        audioEngine.playBell()
        cancelBakeJob()
        pendingFrostDelta = 0f
        val cust = GameCatalog.customers.random()
        val timeLimit = (75 + (state.progress.signLevel - 1) * 10)
        val customOrder = ActiveOrder(
            orderNumber = orderCounter++,
            customer = cust,
            recipe = recipe,
            bonusTip = cust.type.tipBonus + state.progress.signLevel * 4,
            timeLimitSeconds = timeLimit,
            remainingSeconds = timeLimit,
            isSurpriseOrder = cust.type == CustomerType.SURPRISE
        )
        _uiState.update {
            it.copy(
                activeOrder = customOrder,
                activeTab = AppTab.KITCHEN,
                orderExpiredBanner = null,
                draft = KitchenDraft(
                    step = CakeStep.BATTER,
                    selectedBatterId = if (recipe.batterId in state.unlockedIds) recipe.batterId else "batter_vanilla",
                    selectedFrostingId = if (recipe.frostingId in state.unlockedIds) recipe.frostingId else "frost_chantilly",
                    selectedToppingId = recipe.toppingIds.firstOrNull { t -> t in state.unlockedIds } ?: "top_strawberry"
                )
            )
        }
        ensureOrderTimerRunning()
    }

    fun selectBatter(batterId: String) {
        val state = _uiState.value
        if (state.draft.selectedBatterId == batterId) return
        if (batterId !in state.unlockedIds) {
            showBanner("Compre essa massa na Loja!")
            return
        }
        audioEngine.playClick()
        _uiState.update { it.copy(draft = it.draft.copy(selectedBatterId = batterId)) }
    }

    fun stirBatter() {
        audioEngine.playMixer()
        _uiState.update { state ->
            if (state.draft.mixProgress >= 1f) return@update state
            val boost = 0.28f + (state.progress.mixerLevel - 1) * 0.08f
            val next = (state.draft.mixProgress + boost).coerceAtMost(1f)
            state.copy(draft = state.draft.copy(mixProgress = next, stirTick = state.draft.stirTick + 1))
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
            audioEngine.playClick()
            _uiState.update { it.copy(draft = it.draft.copy(mixProgress = 1f, step = step)) }
            return
        }
        if (step.index > CakeStep.BAKE.index && !current.bakeFinished) {
            showBanner("Asse o bolo no forno primeiro!")
            return
        }
        audioEngine.playClick()
        _uiState.update { it.copy(draft = it.draft.copy(step = step)) }
    }

    fun startBaking() {
        val current = _uiState.value.draft
        if (current.isBaking || current.bakeFinished) return
        cancelBakeJob()
        audioEngine.playOvenStart()
        _uiState.update {
            it.copy(draft = it.draft.copy(isBaking = true, bakeProgress = 0f, bakeFinished = false))
        }
        val startMs = SystemClock.elapsedRealtime()
        val durationMs = 4200f
        bakeJob = viewModelScope.launch {
            while (true) {
                delay(33L)
                val elapsed = (SystemClock.elapsedRealtime() - startMs).toFloat()
                val nextProgress = (elapsed / durationMs).coerceIn(0f, 1f)
                if (nextProgress > 0.48f && nextProgress < 0.80f) {
                    audioEngine.playOvenTick()
                }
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
        audioEngine.playOvenResult(quality == BakeQuality.PERFECT || quality == BakeQuality.GOLDEN)
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    isBaking = false,
                    bakeFinished = true,
                    bakeQuality = quality,
                    ovenBurstTick = if (quality == BakeQuality.PERFECT) it.draft.ovenBurstTick + 1 else it.draft.ovenBurstTick
                )
            )
        }
        val msg = when (quality) {
            BakeQuality.PERFECT -> "Forno PERFEITO! Douradinho e cheiroso!"
            BakeQuality.GOLDEN -> "Ótimo ponto! Bolo fofinho!"
            BakeQuality.RAW -> "Ops, tirou um pouquinho cedo!"
            BakeQuality.BURNT -> "Passou do ponto, mas vale a entrega!"
        }
        showBanner(msg)
    }

    fun rebakeCake() {
        cancelBakeJob()
        audioEngine.playClick()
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
        audioEngine.playClick()
        _uiState.update { it.copy(draft = it.draft.copy(selectedFrostingId = frostingId)) }
    }

    fun addFrostingCoverage(delta: Float, forceFlush: Boolean = false) {
        val currentCov = _uiState.value.draft.frostingCoverage
        if (currentCov >= 1f) {
            pendingFrostDelta = 0f
            return
        }
        if (delta > 0f) audioEngine.playFrostSpread()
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
        audioEngine.playFrostSpread()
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
        audioEngine.playClick()
        _uiState.update { it.copy(draft = it.draft.copy(selectedToppingId = toppingId)) }
    }

    fun placeTopping(normalizedX: Float, normalizedY: Float) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastToppingTapMs < 55L) return
        lastToppingTapMs = now
        audioEngine.playToppingPop()
        _uiState.update { state ->
            val existing = state.draft.placedToppings
            if (existing.size >= 18) return@update state
            val newItem = PlacedTopping(
                id = toppingIdCounter++,
                toppingId = state.draft.selectedToppingId,
                normalizedX = normalizedX.coerceIn(0.18f, 0.82f),
                normalizedY = normalizedY.coerceIn(0.16f, 0.66f),
                rotationDeg = Random.nextFloat() * 24f - 12f,
                placedAtMs = now
            )
            state.copy(draft = state.draft.copy(placedToppings = existing + newItem))
        }
    }

    fun autoSprinkleTopping(toppingId: String) {
        val state = _uiState.value
        if (toppingId !in state.unlockedIds) return
        audioEngine.playToppingPop()
        val now = SystemClock.elapsedRealtime()
        _uiState.update { st ->
            val additions = quickSprinkleSlots.map { (x, y) ->
                PlacedTopping(
                    id = toppingIdCounter++,
                    toppingId = toppingId,
                    normalizedX = x + (Random.nextFloat() * 0.06f - 0.03f),
                    normalizedY = y + (Random.nextFloat() * 0.04f - 0.02f),
                    rotationDeg = Random.nextFloat() * 26f - 13f,
                    placedAtMs = now
                )
            }
            val merged = (st.draft.placedToppings + additions).takeLast(18)
            st.copy(draft = st.draft.copy(placedToppings = merged))
        }
    }

    fun undoLastTopping() {
        audioEngine.playClick()
        _uiState.update { state ->
            if (state.draft.placedToppings.isEmpty()) state
            else state.copy(draft = state.draft.copy(placedToppings = state.draft.placedToppings.dropLast(1)))
        }
    }

    fun clearToppings() {
        audioEngine.playClick()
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
        val activeEvent = GameCatalog.eventById(state.progress.activeEventId)
        orderTimerJob?.cancel()
        orderTimerJob = null

        viewModelScope.launch {
            try {
                val (result, isPerfectDecor, isFastOrder) = withContext(Dispatchers.Default) {
                    computeDeliveryResult(
                        order = order,
                        draft = draft,
                        progress = state.progress,
                        eventBonusMult = activeEvent.bonusMultiplier
                    )
                }

                val isSpecial = order.customer.type != CustomerType.REGULAR
                val (leveledUp, newLevel) = repository.recordDelivery(
                    coinsEarned = result.totalEarned,
                    xpEarned = result.xpEarned,
                    isGreatCake = result.stars >= 2,
                    isPerfectBake = draft.bakeQuality == BakeQuality.PERFECT,
                    isPerfectDecor = isPerfectDecor,
                    isSpecialCustomer = isSpecial,
                    isFastOrder = isFastOrder
                )

                audioEngine.playCoinBurst()
                if (result.stars == 3 || leveledUp) {
                    audioEngine.playCelebration()
                }

                _uiState.update { st ->
                    st.copy(
                        deliveryResult = result.copy(leveledUp = leveledUp, newLevel = newLevel),
                        coinCelebrationTick = st.coinCelebrationTick + 1
                    )
                }
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun dismissDeliveryAndNextCustomer() {
        cancelBakeJob()
        pendingFrostDelta = 0f
        audioEngine.playBell()
        val state = _uiState.value
        val next = state.upcomingOrders.firstOrNull()
            ?: generateOrder(state.unlockedIds, state.progress.signLevel, state.progress.activeEventId, state.activeOrder?.customer?.id)
        val freshNext = next.copy(remainingSeconds = next.timeLimitSeconds)
        val remaining = state.upcomingOrders.drop(1)
        val refilled = remaining + generateOrder(
            state.unlockedIds,
            state.progress.signLevel,
            state.progress.activeEventId,
            freshNext.customer.id
        )
        _uiState.update {
            it.copy(
                deliveryResult = null,
                activeOrder = freshNext,
                upcomingOrders = refilled,
                activeTab = AppTab.BAKERY,
                draft = KitchenDraft()
            )
        }
        ensureOrderTimerRunning()
    }

    fun claimChallengeReward(def: ChallengeDefinition) {
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val (leveledUp, _) = repository.claimChallenge(def)
                audioEngine.playCelebration()
                val bonusText = def.bonusLabel?.let { " + $it!" } ?: ""
                val lvlText = if (leveledUp) " Você subiu de nível!" else ""
                showBanner("Recompensa resgatada: +${def.rewardCoins} moedas$bonusText$lvlText")
                _uiState.update { it.copy(coinCelebrationTick = it.coinCelebrationTick + 1) }
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun buyUnlock(itemId: String, category: ItemCategory, cost: Int) {
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val ok = repository.purchaseUnlock(itemId, category, cost)
                if (ok) audioEngine.playUpgrade()
                showBanner(if (ok) "Novo item desbloqueado na sua confeitaria!" else "Moedas insuficientes! Entregue mais bolos!")
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun buyOrSelectTheme(themeId: String, cost: Int) {
        val state = _uiState.value
        if (themeId in state.unlockedIds) {
            audioEngine.playClick()
            viewModelScope.launch { repository.selectTheme(themeId) }
            showBanner("Ambiente atualizado!")
            return
        }
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val ok = repository.purchaseUnlock(themeId, "THEME", cost)
                if (ok) {
                    repository.selectTheme(themeId)
                    audioEngine.playUpgrade()
                    showBanner("Novo ambiente desbloqueado e aplicado!")
                } else {
                    showBanner("Junte mais moedas para esse ambiente!")
                }
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    fun selectEvent(eventId: String) {
        if (_uiState.value.progress.activeEventId == eventId) return
        audioEngine.playUpgrade()
        viewModelScope.launch { repository.selectEvent(eventId) }
        val event = GameCatalog.eventById(eventId)
        showBanner("${event.name} ativado! ${event.subtitle}")
    }

    fun buyUpgrade(upgradeKey: String) {
        if (!isTxInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val ok = repository.purchaseUpgrade(upgradeKey)
                if (ok) audioEngine.playUpgrade()
                showBanner(if (ok) "Confeitaria expandida com sucesso!" else "Junte mais moedas para essa melhoria!")
            } finally {
                isTxInFlight.set(false)
            }
        }
    }

    private fun ensureOrderTimerRunning() {
        val st = _uiState.value
        if (st.showWelcomeOverlay || st.deliveryResult != null || st.activeOrder == null) {
            orderTimerJob?.cancel()
            orderTimerJob = null
            return
        }
        if (orderTimerJob?.isActive == true) return

        orderTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = _uiState.value
                if (current.showWelcomeOverlay || current.deliveryResult != null) continue
                val order = current.activeOrder ?: continue
                if (current.showSettingsDialog) continue // pause timer while player is in settings!
                if (order.remainingSeconds <= 1) {
                    handleOrderExpired(order)
                } else {
                    _uiState.update {
                        it.copy(activeOrder = it.activeOrder?.copy(remainingSeconds = (it.activeOrder.remainingSeconds - 1).coerceAtLeast(0)))
                    }
                }
            }
        }
    }

    private suspend fun handleOrderExpired(expiredOrder: ActiveOrder) {
        audioEngine.playOrderLost()
        repository.resetStreakOnMissedOrder()
        val state = _uiState.value
        val next = state.upcomingOrders.firstOrNull()
            ?: generateOrder(state.unlockedIds, state.progress.signLevel, state.progress.activeEventId, expiredOrder.customer.id)
        val freshNext = next.copy(remainingSeconds = next.timeLimitSeconds)
        val remaining = state.upcomingOrders.drop(1)
        val refilled = remaining + generateOrder(
            state.unlockedIds,
            state.progress.signLevel,
            state.progress.activeEventId,
            freshNext.customer.id
        )
        cancelBakeJob()
        _uiState.update {
            it.copy(
                activeOrder = freshNext,
                upcomingOrders = refilled,
                activeTab = AppTab.BAKERY,
                draft = KitchenDraft(),
                orderExpiredBanner = "${expiredOrder.customer.name}: \"${expiredOrder.customer.sadReaction}\""
            )
        }
        showBanner("Pedido perdido! Um novo cliente chegou.")
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(feedbackBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(2800L)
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
        activeEventId: String,
        previousCustomerId: String?
    ): ActiveOrder {
        val craftableRecipes = GameCatalog.recipes.filter { r ->
            r.id in unlockedIds &&
                r.batterId in unlockedIds &&
                r.frostingId in unlockedIds &&
                r.toppingIds.all { it in unlockedIds }
        }.ifEmpty { GameCatalog.starterRecipes }

        val event = GameCatalog.eventById(activeEventId)
        val featuredRecipe = craftableRecipes.firstOrNull { it.id == event.featuredRecipeId }
        val recipe = if (featuredRecipe != null && Random.nextFloat() < 0.35f) {
            featuredRecipe
        } else {
            craftableRecipes.random()
        }

        val specialChance = 0.36f + (signLevel - 1) * 0.14f
        val wantSpecial = Random.nextFloat() < specialChance
        val candidates = GameCatalog.customers.filter { c ->
            c.id != previousCustomerId && (!wantSpecial || c.type != CustomerType.REGULAR)
        }.ifEmpty { GameCatalog.customers }

        val customer = candidates.random()
        val bonusTip = customer.type.tipBonus + (signLevel - 1) * 6 + Random.nextInt(8)
        val timeLimit = when (customer.type) {
            CustomerType.CRITIC, CustomerType.PICKY -> 65
            CustomerType.VIP, CustomerType.MYSTERY -> 75
            else -> 85
        } + (signLevel - 1) * 5

        return ActiveOrder(
            orderNumber = orderCounter++,
            customer = customer,
            recipe = recipe,
            bonusTip = bonusTip,
            timeLimitSeconds = timeLimit,
            remainingSeconds = timeLimit,
            isSurpriseOrder = customer.type == CustomerType.SURPRISE
        )
    }

    override fun onCleared() {
        cancelBakeJob()
        bannerJob?.cancel()
        orderTimerJob?.cancel()
        audioEngine.release()
        super.onCleared()
    }

    companion object {
        fun computeDeliveryResult(
            order: ActiveOrder,
            draft: KitchenDraft,
            progress: com.example.ui.model.BakeryProgressSnapshot,
            eventBonusMult: Float
        ): Triple<DeliveryResult, Boolean, Boolean> {
            val recipe = order.recipe
            val matchedBatter = draft.selectedBatterId == recipe.batterId
            val matchedFrosting = draft.selectedFrostingId == recipe.frostingId && draft.frostingCoverage >= 0.45f
            val placedIds = HashSet<String>(draft.placedToppings.size).apply {
                draft.placedToppings.forEach { add(it.toppingId) }
            }
            val matchedToppingsCount = recipe.toppingIds.count { it in placedIds }
            val reqToppings = recipe.toppingIds.size
            val isPerfectDecor = matchedToppingsCount == reqToppings && draft.frostingCoverage >= 0.70f

            // 3-Factor Rating: Flavor, Appearance, Speed
            val flavorScore = (
                (if (matchedBatter) 50 else 15) +
                    (if (matchedFrosting) 50 else if (draft.selectedFrostingId == recipe.frostingId) 30 else 12)
                ).coerceIn(0, 100)

            val decorPart = ((matchedToppingsCount.toFloat() / reqToppings.coerceAtLeast(1).toFloat()) * 45f).toInt()
            val frostPart = (draft.frostingCoverage * 25f).toInt()
            val bakePart = when (draft.bakeQuality) {
                BakeQuality.PERFECT -> 30
                BakeQuality.GOLDEN -> 22
                BakeQuality.RAW -> 10
                BakeQuality.BURNT -> 4
            }
            val appearanceScore = (decorPart + frostPart + bakePart).coerceIn(0, 100)

            val speedScore = (order.timeFraction * 100f).toInt().coerceIn(0, 100)
            val isFastOrder = order.timeFraction >= 0.50f

            val weightedTotal = flavorScore * 0.42f + appearanceScore * 0.42f + speedScore * 0.16f
            val strictPenalty = if (order.customer.type.strictQuality && draft.bakeQuality != BakeQuality.PERFECT) 8f else 0f
            val finalScore = weightedTotal - strictPenalty

            val stars = when {
                finalScore >= 82f && draft.bakeQuality != BakeQuality.BURNT -> 3
                finalScore >= 58f -> 2
                else -> 1
            }

            val comboMult = if (stars >= 2) progress.comboMultiplier else 1.0f
            val baseCoins = (recipe.rewardCoins * (0.45f + (finalScore / 100f) * 0.55f)).toInt()
            val qualityBonus = (baseCoins * (draft.bakeQuality.multiplier - 0.55f)).toInt().coerceAtLeast(0)
            val speedBonus = if (isFastOrder) 10 + (speedScore / 10) else 0
            val mixerBonus = (progress.mixerLevel - 1) * 12
            val upgradeBonus = mixerBonus + order.bonusTip
            val eventBonus = ((baseCoins + qualityBonus) * (eventBonusMult - 1f)).toInt().coerceAtLeast(0)
            val preCombo = baseCoins + qualityBonus + speedBonus + upgradeBonus + eventBonus
            val streakBonus = ((preCombo * (comboMult - 1f))).toInt().coerceAtLeast(0)
            val totalEarned = (preCombo + streakBonus).coerceAtLeast(18)

            val xpEarned = 30 + stars * 16 + if (order.customer.type != CustomerType.REGULAR) 14 else 0

            val result = DeliveryResult(
                customer = order.customer,
                recipeName = recipe.name,
                stars = stars,
                flavorScore = flavorScore,
                appearanceScore = appearanceScore,
                speedScore = speedScore,
                comboMultiplier = comboMult,
                baseCoins = baseCoins,
                qualityBonus = qualityBonus,
                speedBonus = speedBonus,
                upgradeBonus = upgradeBonus,
                eventBonus = eventBonus,
                streakBonus = streakBonus,
                totalEarned = totalEarned,
                xpEarned = xpEarned,
                leveledUp = false,
                newLevel = progress.level,
                matchedBatter = matchedBatter,
                matchedFrosting = matchedFrosting,
                matchedToppingsCount = matchedToppingsCount,
                requiredToppingsCount = reqToppings,
                bakeQuality = draft.bakeQuality,
                builtBatterId = draft.selectedBatterId,
                builtFrostingId = draft.selectedFrostingId,
                builtToppings = draft.placedToppings
            )
            return Triple(result, isPerfectDecor, isFastOrder)
        }
    }
}
