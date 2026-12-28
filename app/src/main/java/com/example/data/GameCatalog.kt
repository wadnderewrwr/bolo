package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.model.BakeryCustomer
import com.example.ui.model.BakeryThemeDefinition
import com.example.ui.model.BatterItem
import com.example.ui.model.CakeRecipe
import com.example.ui.model.ChallengeDefinition
import com.example.ui.model.ChallengeMetric
import com.example.ui.model.ChallengePeriod
import com.example.ui.model.CustomerType
import com.example.ui.model.FrostingItem
import com.example.ui.model.ItemCategory
import com.example.ui.model.SeasonalEvent
import com.example.ui.model.ToppingItem
import com.example.ui.model.ToppingKind
import com.example.ui.model.UpgradeDefinition
import com.example.ui.theme.BatterCarrot
import com.example.ui.theme.BatterChocolate
import com.example.ui.theme.BatterLemon
import com.example.ui.theme.BatterRedVelvet
import com.example.ui.theme.BatterStrawberry
import com.example.ui.theme.BatterVanilla
import com.example.ui.theme.BerryLavender
import com.example.ui.theme.CaramelGold
import com.example.ui.theme.FrostingBlueberry
import com.example.ui.theme.FrostingBrigadeiro
import com.example.ui.theme.FrostingCaramel
import com.example.ui.theme.FrostingChantilly
import com.example.ui.theme.FrostingLemon
import com.example.ui.theme.FrostingStrawberry
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink

object GameCatalog {

    val batters: List<BatterItem> = listOf(
        BatterItem("batter_vanilla", "Baunilha", BatterVanilla, Color(0xFFD9AE6E), 0, true),
        BatterItem("batter_chocolate", "Chocolate", BatterChocolate, Color(0xFF47271A), 0, true),
        BatterItem("batter_strawberry", "Morango", BatterStrawberry, Color(0xFFDB6E8C), 0, true),
        BatterItem("batter_lemon", "Limão", BatterLemon, Color(0xFFD1BE52), 80),
        BatterItem("batter_red_velvet", "Red Velvet", BatterRedVelvet, Color(0xFF6F1A26), 140),
        BatterItem("batter_carrot", "Cenoura", BatterCarrot, Color(0xFFBF671D), 190)
    )

    val frostings: List<FrostingItem> = listOf(
        FrostingItem("frost_chantilly", "Chantilly", FrostingChantilly, Color.White, 0, true),
        FrostingItem("frost_brigadeiro", "Brigadeiro", FrostingBrigadeiro, Color(0xFF7D4B37), 0, true),
        FrostingItem("frost_strawberry", "Morango", FrostingStrawberry, Color(0xFFFFB8CB), 0, true),
        FrostingItem("frost_lemon", "Limão", FrostingLemon, Color(0xFFF6FCDB), 70),
        FrostingItem("frost_caramel", "Caramelo", FrostingCaramel, Color(0xFFF5C16C), 120),
        FrostingItem("frost_blueberry", "Mirtilo", FrostingBlueberry, Color(0xFFCBB6F5), 175)
    )

    val toppings: List<ToppingItem> = listOf(
        ToppingItem("top_strawberry", ToppingKind.STRAWBERRY, "Morango", Color(0xFFE53955), 0, true),
        ToppingItem("top_sprinkles", ToppingKind.SPRINKLES, "Granulado", Color(0xFFFF6E9E), 0, true),
        ToppingItem("top_cherry", ToppingKind.CHERRY, "Cereja", Color(0xFFD6243D), 0, true),
        ToppingItem("top_choco_chip", ToppingKind.CHOCO_CHIP, "Gotas Choc.", Color(0xFF4E2A1E), 60),
        ToppingItem("top_mint", ToppingKind.MINT_LEAF, "Hortelã", PistachioMint, 85),
        ToppingItem("top_flower", ToppingKind.SUGAR_FLOWER, "Flor Doce", Color(0xFFFFA0C5), 115),
        ToppingItem("top_macaron", ToppingKind.MACARON, "Macaron", BerryLavender, 160),
        ToppingItem("top_candle", ToppingKind.GOLD_CANDLE, "Vela Ouro", CaramelGold, 210)
    )

    val recipes: List<CakeRecipe> = listOf(
        CakeRecipe(
            id = "recipe_strawberry_party",
            name = "Festa de Morango",
            description = "Massa fofinha de baunilha, cobertura rosa e morangos fresquinhos.",
            batterId = "batter_vanilla",
            frostingId = "frost_strawberry",
            toppingIds = listOf("top_strawberry", "top_sprinkles"),
            rewardCoins = 48,
            unlockPrice = 0,
            isFreeStarter = true,
            eventId = "event_strawberry"
        ),
        CakeRecipe(
            id = "recipe_brigadeiro_cloud",
            name = "Nuvem Brigadeiro",
            description = "Clássico brasileiro de chocolate com brigadeiro brilhante e cereja.",
            batterId = "batter_chocolate",
            frostingId = "frost_brigadeiro",
            toppingIds = listOf("top_sprinkles", "top_cherry"),
            rewardCoins = 52,
            unlockPrice = 0,
            isFreeStarter = true,
            eventId = "event_chocolate"
        ),
        CakeRecipe(
            id = "recipe_vanilla_dream",
            name = "Sonho de Baunilha",
            description = "Massa leve de morango coberta com chantilly nevado e cerejas.",
            batterId = "batter_strawberry",
            frostingId = "frost_chantilly",
            toppingIds = listOf("top_cherry", "top_strawberry"),
            rewardCoins = 50,
            unlockPrice = 0,
            isFreeStarter = true,
            eventId = "event_birthday"
        ),
        CakeRecipe(
            id = "recipe_lemon_sun",
            name = "Sol de Limão",
            description = "Toque cítrico vibrante com cobertura de limão e hortelã.",
            batterId = "batter_lemon",
            frostingId = "frost_lemon",
            toppingIds = listOf("top_mint", "top_flower"),
            rewardCoins = 78,
            unlockPrice = 95,
            eventId = "event_special"
        ),
        CakeRecipe(
            id = "recipe_choco_caramel",
            name = "Caramelo Dourado",
            description = "Massa de chocolate com caramelo sedoso e gotas crocantes.",
            batterId = "batter_chocolate",
            frostingId = "frost_caramel",
            toppingIds = listOf("top_choco_chip", "top_cherry"),
            rewardCoins = 86,
            unlockPrice = 130,
            eventId = "event_chocolate"
        ),
        CakeRecipe(
            id = "recipe_red_velvet_royal",
            name = "Red Velvet Real",
            description = "Sofisticado com chantilly cremoso, flor de açúcar e cereja.",
            batterId = "batter_red_velvet",
            frostingId = "frost_chantilly",
            toppingIds = listOf("top_flower", "top_cherry"),
            rewardCoins = 105,
            unlockPrice = 180,
            eventId = "event_valentine"
        ),
        CakeRecipe(
            id = "recipe_carrot_gourmet",
            name = "Cenoura Gourmet",
            description = "Tradicional cenoura fofinha com brigadeiro e gotas de chocolate.",
            batterId = "batter_carrot",
            frostingId = "frost_brigadeiro",
            toppingIds = listOf("top_choco_chip", "top_sprinkles"),
            rewardCoins = 112,
            unlockPrice = 220,
            eventId = "event_christmas"
        ),
        CakeRecipe(
            id = "recipe_macaron_garden",
            name = "Jardim de Macarons",
            description = "Bolo VIP de morango e mirtilo coroado com macarons e vela!",
            batterId = "batter_strawberry",
            frostingId = "frost_blueberry",
            toppingIds = listOf("top_macaron", "top_candle"),
            rewardCoins = 148,
            unlockPrice = 290,
            eventId = "event_birthday"
        )
    )

    val customers: List<BakeryCustomer> = listOf(
        BakeryCustomer(
            id = "cust_clara",
            name = "Clara",
            type = CustomerType.REGULAR,
            greeting = "Oi! Quero um bolinho especial para o café!",
            happyReaction = "Uau, ficou lindíssimo e super fofinho!",
            okayReaction = "Adorei o carinho! Volto logo!",
            sadReaction = "Poxa, precisei sair sem meu bolo...",
            diceBearSeed = "ClaraDoceForno",
            bgHex = "E8F8F5",
            bgColor = Color(0xFFE8F8F5),
            accentColor = PistachioMint,
            localFallbackRes = R.drawable.img_customer_clara_1798486595866
        ),
        BakeryCustomer(
            id = "cust_pedro",
            name = "Pedro",
            type = CustomerType.REGULAR,
            greeting = "Boa tarde! Hoje é dia de comemorar!",
            happyReaction = "Melhor confeitaria da cidade! Nota mil!",
            okayReaction = "Que delícia! Obrigado pelo bolo!",
            sadReaction = "Fica para a próxima visita!",
            diceBearSeed = "PedroBolo",
            bgHex = "EBF5FB",
            bgColor = Color(0xFFEBF5FB),
            accentColor = Color(0xFF4DA8DA),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004
        ),
        BakeryCustomer(
            id = "cust_leo",
            name = "Léo Mirim",
            type = CustomerType.KID,
            greeting = "Quero um bolo bem colorido com confeitos!",
            happyReaction = "Ebaaa! Que bolo mais divertido!",
            okayReaction = "Oba! Tá gostoso!",
            sadReaction = "Aww, eu queria tanto um bolinho...",
            diceBearSeed = "LeoKidSprinkles",
            bgHex = "FFF4CC",
            bgColor = Color(0xFFFFF4CC),
            accentColor = Color(0xFFFF9800),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004
        ),
        BakeryCustomer(
            id = "cust_helena",
            name = "Helena",
            type = CustomerType.PICKY,
            greeting = "Espero que o ponto do forno esteja impecável!",
            happyReaction = "Surpreendente! Textura e visual perfeitos!",
            okayReaction = "Razoável, mas pode caprichar mais.",
            sadReaction = "Que pena, esperava agilidade...",
            diceBearSeed = "HelenaPicky",
            bgHex = "FDEBD0",
            bgColor = Color(0xFFFDEBD0),
            accentColor = Color(0xFFD96B27),
            localFallbackRes = R.drawable.img_customer_clara_1798486595866
        ),
        BakeryCustomer(
            id = "cust_sofia",
            name = "Sofia VIP",
            type = CustomerType.VIP,
            greeting = "Trouxe encomenda especial da festa!",
            happyReaction = "Obra de arte! Toma uma gorjeta extra!",
            okayReaction = "Charmoso! Meus convidados vão amar!",
            sadReaction = "Minha festa já vai começar!",
            diceBearSeed = "SofiaRoyalCake",
            bgHex = "EDE4FF",
            bgColor = Color(0xFFEDE4FF),
            accentColor = CaramelGold,
            localFallbackRes = R.drawable.img_customer_clara_1798486595866,
            isVip = true
        ),
        BakeryCustomer(
            id = "cust_critic",
            name = "Chef Renê",
            type = CustomerType.CRITIC,
            greeting = "Vim avaliar sua confeitaria para a revista!",
            happyReaction = "Cinco estrelas! Sabor e técnica de mestre!",
            okayReaction = "Bom potencial, continue praticando.",
            sadReaction = "Tempo de espera longo demais.",
            diceBearSeed = "ChefReneCritic",
            bgHex = "FFE4E8",
            bgColor = Color(0xFFFFE4E8),
            accentColor = Color(0xFF8C1D40),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004,
            isVip = true
        ),
        BakeryCustomer(
            id = "cust_mystery",
            name = "Dama Misteriosa",
            type = CustomerType.MYSTERY,
            greeting = "Shh... procuro uma receita rara e secreta.",
            happyReaction = "Impressionante! Guarde esta recompensa!",
            okayReaction = "Interessante... voltarei em breve.",
            sadReaction = "O mistério desapareceu na névoa...",
            diceBearSeed = "MysteryLadyDoce",
            bgHex = "E4E2FF",
            bgColor = Color(0xFFE4E2FF),
            accentColor = BerryLavender,
            localFallbackRes = R.drawable.img_customer_clara_1798486595866,
            isVip = true
        ),
        BakeryCustomer(
            id = "cust_bia",
            name = "Bia Surpresa",
            type = CustomerType.SURPRISE,
            greeting = "Quero uma surpresa doce escolhida por você!",
            happyReaction = "Amei a surpresa! Que sabor incrível!",
            okayReaction = "Gostei muito da ideia!",
            sadReaction = "Volto depois para tentar a surpresa!",
            diceBearSeed = "BiaSurpriseCake",
            bgHex = "FFE6F2",
            bgColor = Color(0xFFFFE6F2),
            accentColor = StrawberryPink,
            localFallbackRes = R.drawable.img_customer_clara_1798486595866
        )
    )

    val upgrades: List<UpgradeDefinition> = listOf(
        UpgradeDefinition("oven", "Forno Turbo", "Aumenta a zona dourada e dá brilho especial ao forno.", 3, 85, "+zona perfeita"),
        UpgradeDefinition("mixer", "Batedeira Pro", "Massa aerada rende mais moedas e mistura rápido.", 3, 100, "+12 moedas/bolo"),
        UpgradeDefinition("display", "Vitrine Luxo", "Cobertura rápida e vitrine iluminada no salão.", 3, 120, "+cobertura & luxo"),
        UpgradeDefinition("sign", "Letreiro Gourmet", "Atrai VIPs, críticos e gorjetas maiores.", 3, 140, "+gorjeta VIP")
    )

    val bakeryThemes: List<BakeryThemeDefinition> = listOf(
        BakeryThemeDefinition(
            id = "theme_morning",
            name = "Manhã Pastel",
            description = "Luz solar quentinha com clima suave de padaria.",
            unlockCost = 0,
            topOverlay = Color(0x40FFF8F0),
            bottomOverlay = Color(0x94FFF8F0),
            glowColor = Color(0xFFFFE8A8),
            isFreeStarter = true
        ),
        BakeryThemeDefinition(
            id = "theme_sunset",
            name = "Tarde de Caramelo",
            description = "Ambiente dourado aconchegante de fim de tarde.",
            unlockCost = 140,
            topOverlay = Color(0x47FFDFB8),
            bottomOverlay = Color(0x9CE8B88C),
            glowColor = Color(0xFFFFC16B)
        ),
        BakeryThemeDefinition(
            id = "theme_starlight",
            name = "Noite Estrelada",
            description = "Luzes quentinhas de cafeteria noturna com brilho mágico.",
            unlockCost = 220,
            topOverlay = Color(0x662A1E47),
            bottomOverlay = Color(0x993E2A5C),
            glowColor = Color(0xFFFFD878)
        )
    )

    val seasonalEvents: List<SeasonalEvent> = listOf(
        SeasonalEvent(
            id = "event_chocolate",
            name = "Festival de Chocolate",
            subtitle = "Bônus de +25% nas vendas e charme de cacau!",
            primaryColor = Color(0xFF6B3F2B),
            secondaryColor = Color(0xFFD99038),
            bonusMultiplier = 1.25f,
            featuredRecipeId = "recipe_brigadeiro_cloud",
            decorationLabel = "Cacau Especial"
        ),
        SeasonalEvent(
            id = "event_strawberry",
            name = "Semana dos Morangos",
            subtitle = "Bônus de +25% e clima rosa de confeitaria!",
            primaryColor = Color(0xFFE84C72),
            secondaryColor = Color(0xFFFFB3C6),
            bonusMultiplier = 1.25f,
            featuredRecipeId = "recipe_strawberry_party",
            decorationLabel = "Safra Fresca"
        ),
        SeasonalEvent(
            id = "event_birthday",
            name = "Festa de Aniversário",
            subtitle = "Bandeirinhas festivas e +30% de gorjeta!",
            primaryColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFFF5A623),
            bonusMultiplier = 1.30f,
            featuredRecipeId = "recipe_macaron_garden",
            decorationLabel = "Velas & Festa"
        ),
        SeasonalEvent(
            id = "event_valentine",
            name = "Dia dos Namorados",
            subtitle = "Corações no ar e +30% nos bolos românticos!",
            primaryColor = Color(0xFFD92B5A),
            secondaryColor = Color(0xFFFFD1DF),
            bonusMultiplier = 1.30f,
            featuredRecipeId = "recipe_red_velvet_royal",
            decorationLabel = "Edição Amor"
        ),
        SeasonalEvent(
            id = "event_christmas",
            name = "Natal na Confeitaria",
            subtitle = "Pisca-pisca dourado e +35% em cada entrega!",
            primaryColor = Color(0xFF208A5F),
            secondaryColor = Color(0xFFD63B42),
            bonusMultiplier = 1.35f,
            featuredRecipeId = "recipe_carrot_gourmet",
            decorationLabel = "Luzes de Natal"
        ),
        SeasonalEvent(
            id = "event_special",
            name = "Festival Bolos Especiais",
            subtitle = "Críticos e VIPs chegam com mais frequência (+25%)!",
            primaryColor = Color(0xFFE09412),
            secondaryColor = Color(0xFF4DA8DA),
            bonusMultiplier = 1.25f,
            featuredRecipeId = "recipe_lemon_sun",
            decorationLabel = "Gala Gourmet"
        )
    )

    val challenges: List<ChallengeDefinition> = listOf(
        // Daily
        ChallengeDefinition(
            id = "daily_perfect_oven",
            title = "Forno Dourado",
            description = "Asse 2 bolos no ponto Perfeito!",
            period = ChallengePeriod.DAILY,
            metric = ChallengeMetric.PERFECT_BAKES,
            target = 2,
            rewardCoins = 75,
            rewardXp = 55
        ),
        ChallengeDefinition(
            id = "daily_combo_streak",
            title = "Combo Sem Erros",
            description = "Alcance uma sequência de 2 bolos seguidos.",
            period = ChallengePeriod.DAILY,
            metric = ChallengeMetric.STREAK_REACHED,
            target = 2,
            rewardCoins = 85,
            rewardXp = 65
        ),
        ChallengeDefinition(
            id = "daily_perfect_decor",
            title = "Decoração Perfeita",
            description = "Entregue 2 bolos com todos os confeitos pedidos.",
            period = ChallengePeriod.DAILY,
            metric = ChallengeMetric.PERFECT_DECORATIONS,
            target = 2,
            rewardCoins = 90,
            rewardXp = 70
        ),
        ChallengeDefinition(
            id = "daily_revenue_goal",
            title = "Meta de Faturamento",
            description = "Fature 180 moedas vendendo bolos hoje.",
            period = ChallengePeriod.DAILY,
            metric = ChallengeMetric.COINS_EARNED,
            target = 180,
            rewardCoins = 100,
            rewardXp = 75,
            bonusUnlockId = "top_choco_chip",
            bonusUnlockCategory = ItemCategory.TOPPING,
            bonusLabel = "Gotas Choc."
        ),
        // Weekly
        ChallengeDefinition(
            id = "weekly_special_guests",
            title = "Clientes Especiais",
            description = "Atenda 3 clientes especiais (VIP, Crítico, Criança, Mistério).",
            period = ChallengePeriod.WEEKLY,
            metric = ChallengeMetric.SPECIAL_CUSTOMERS,
            target = 3,
            rewardCoins = 190,
            rewardXp = 140
        ),
        ChallengeDefinition(
            id = "weekly_fast_service",
            title = "Atendimento Relâmpago",
            description = "Entregue 2 pedidos rápidos (com mais de 50% do tempo).",
            period = ChallengePeriod.WEEKLY,
            metric = ChallengeMetric.FAST_ORDERS,
            target = 2,
            rewardCoins = 160,
            rewardXp = 120
        ),
        ChallengeDefinition(
            id = "weekly_cake_marathon",
            title = "Maratona Confeiteira",
            description = "Entregue 6 bolos deliciosos nesta semana.",
            period = ChallengePeriod.WEEKLY,
            metric = ChallengeMetric.CAKES_DELIVERED,
            target = 6,
            rewardCoins = 240,
            rewardXp = 180,
            bonusUnlockId = "recipe_lemon_sun",
            bonusUnlockCategory = ItemCategory.RECIPE,
            bonusLabel = "Receita Sol de Limão"
        )
    )

    private val batterMap = batters.associateBy { it.id }
    private val frostingMap = frostings.associateBy { it.id }
    private val toppingMap = toppings.associateBy { it.id }
    private val recipeMap = recipes.associateBy { it.id }
    private val upgradeMap = upgrades.associateBy { it.key }
    private val themeMap = bakeryThemes.associateBy { it.id }
    private val eventMap = seasonalEvents.associateBy { it.id }
    private val diceBearUrlMap = customers.associate { c ->
        c.id to "https://api.dicebear.com/9.x/adventurer/png?seed=${c.diceBearSeed}&size=256&backgroundColor=${c.bgHex}"
    }

    val starterRecipes: List<CakeRecipe> = recipes.filter { it.isFreeStarter }
    val starterUnlockedIds: Set<String> = buildSet {
        batters.forEach { if (it.isFreeStarter) add(it.id) }
        frostings.forEach { if (it.isFreeStarter) add(it.id) }
        toppings.forEach { if (it.isFreeStarter) add(it.id) }
        starterRecipes.forEach { add(it.id) }
        bakeryThemes.forEach { if (it.isFreeStarter) add(it.id) }
    }

    fun batterById(id: String): BatterItem = batterMap[id] ?: batters.first()
    fun frostingById(id: String): FrostingItem = frostingMap[id] ?: frostings.first()
    fun toppingById(id: String): ToppingItem = toppingMap[id] ?: toppings.first()
    fun recipeById(id: String): CakeRecipe = recipeMap[id] ?: recipes.first()
    fun upgradeByKey(key: String): UpgradeDefinition? = upgradeMap[key]
    fun themeById(id: String): BakeryThemeDefinition = themeMap[id] ?: bakeryThemes.first()
    fun eventById(id: String): SeasonalEvent = eventMap[id] ?: seasonalEvents.first()

    fun upgradeCost(def: UpgradeDefinition, currentLevel: Int): Int {
        return def.baseCost * currentLevel + (currentLevel - 1) * 45
    }

    fun diceBearUrl(customer: BakeryCustomer): String =
        diceBearUrlMap[customer.id]
            ?: "https://api.dicebear.com/9.x/adventurer/png?seed=${customer.diceBearSeed}&size=256&backgroundColor=${customer.bgHex}"
}
