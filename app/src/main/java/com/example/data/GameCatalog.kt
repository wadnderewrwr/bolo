package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.model.BakeryCustomer
import com.example.ui.model.BatterItem
import com.example.ui.model.CakeRecipe
import com.example.ui.model.FrostingItem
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
            isFreeStarter = true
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
            isFreeStarter = true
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
            isFreeStarter = true
        ),
        CakeRecipe(
            id = "recipe_lemon_sun",
            name = "Sol de Limão",
            description = "Toque cítrico vibrante com cobertura de limão e hortelã.",
            batterId = "batter_lemon",
            frostingId = "frost_lemon",
            toppingIds = listOf("top_mint", "top_flower"),
            rewardCoins = 78,
            unlockPrice = 95
        ),
        CakeRecipe(
            id = "recipe_choco_caramel",
            name = "Caramelo Dourado",
            description = "Massa de chocolate com caramelo sedoso e gotas crocantes.",
            batterId = "batter_chocolate",
            frostingId = "frost_caramel",
            toppingIds = listOf("top_choco_chip", "top_cherry"),
            rewardCoins = 86,
            unlockPrice = 130
        ),
        CakeRecipe(
            id = "recipe_red_velvet_royal",
            name = "Red Velvet Real",
            description = "Sofisticado com chantilly cremoso, flor de açúcar e cereja.",
            batterId = "batter_red_velvet",
            frostingId = "frost_chantilly",
            toppingIds = listOf("top_flower", "top_cherry"),
            rewardCoins = 105,
            unlockPrice = 180
        ),
        CakeRecipe(
            id = "recipe_carrot_gourmet",
            name = "Cenoura Gourmet",
            description = "Tradicional cenoura fofinha com brigadeiro e gotas de chocolate.",
            batterId = "batter_carrot",
            frostingId = "frost_brigadeiro",
            toppingIds = listOf("top_choco_chip", "top_sprinkles"),
            rewardCoins = 112,
            unlockPrice = 220
        ),
        CakeRecipe(
            id = "recipe_macaron_garden",
            name = "Jardim de Macarons",
            description = "Bolo VIP de morango e mirtilo coroado com macarons e vela!",
            batterId = "batter_strawberry",
            frostingId = "frost_blueberry",
            toppingIds = listOf("top_macaron", "top_candle"),
            rewardCoins = 148,
            unlockPrice = 290
        )
    )

    val customers: List<BakeryCustomer> = listOf(
        BakeryCustomer(
            id = "cust_clara",
            name = "Clara",
            greeting = "Oi! Quero um bolinho especial para o café!",
            happyReaction = "Uau, ficou lindíssimo e super fofinho!",
            okayReaction = "Adorei o carinho! Volto logo!",
            diceBearSeed = "ClaraDoceForno",
            bgHex = "E8F8F5",
            bgColor = Color(0xFFE8F8F5),
            localFallbackRes = R.drawable.img_customer_clara_1798486595866
        ),
        BakeryCustomer(
            id = "cust_pedro",
            name = "Pedro",
            greeting = "Boa tarde! Hoje é dia de comemorar!",
            happyReaction = "Melhor confeitaria da cidade! Nota mil!",
            okayReaction = "Que delícia! Obrigado pelo bolo!",
            diceBearSeed = "PedroBolo",
            bgHex = "EBF5FB",
            bgColor = Color(0xFFEBF5FB),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004
        ),
        BakeryCustomer(
            id = "cust_maya",
            name = "Maya",
            greeting = "Hummm, esse cheirinho está incrível!",
            happyReaction = "Perfeito! Vou postar foto desse bolo!",
            okayReaction = "Muito bom, obrigada chef!",
            diceBearSeed = "MayaPatisserie",
            bgHex = "FFE4EC",
            bgColor = Color(0xFFFFE4EC),
            localFallbackRes = R.drawable.img_customer_clara_1798486595866
        ),
        BakeryCustomer(
            id = "cust_lucas",
            name = "Lucas",
            greeting = "Pode caprichar na cobertura hoje?",
            happyReaction = "Sensacional! Meu bolo favorito!",
            okayReaction = "Valeu! Ficou bem saboroso!",
            diceBearSeed = "LucasDoce",
            bgHex = "FFF3D6",
            bgColor = Color(0xFFFFF3D6),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004
        ),
        BakeryCustomer(
            id = "cust_sofia",
            name = "Sofia VIP",
            greeting = "Trouxe encomenda especial da festa!",
            happyReaction = "Obra de arte! Toma uma gorjeta extra!",
            okayReaction = "Charmoso! Meus convidados vão amar!",
            diceBearSeed = "SofiaRoyalCake",
            bgHex = "EDE4FF",
            bgColor = Color(0xFFEDE4FF),
            localFallbackRes = R.drawable.img_customer_clara_1798486595866,
            isVip = true
        ),
        BakeryCustomer(
            id = "cust_theo",
            name = "Théo",
            greeting = "Quero surpreender minha mãe hoje!",
            happyReaction = "Ela vai chorar de alegria! Obrigado!",
            okayReaction = "Ficou bem bonito! Valeu!",
            diceBearSeed = "TheoSmile",
            bgHex = "DDF6EE",
            bgColor = Color(0xFFDDF6EE),
            localFallbackRes = R.drawable.img_customer_pedro_1798486596004
        )
    )

    val upgrades: List<UpgradeDefinition> = listOf(
        UpgradeDefinition("oven", "Forno Turbo", "Aumenta a zona dourada para assar no ponto perfeito com facilidade.", 3, 85, "+zona perfeita"),
        UpgradeDefinition("mixer", "Batedeira Pro", "Massa mais aerada rende moedas extras em cada entrega.", 3, 100, "+12 moedas/bolo"),
        UpgradeDefinition("display", "Vitrine Luxo", "Cobertura mais suave e clientes mais encantados na vitrine.", 3, 120, "+cobertura rápida"),
        UpgradeDefinition("sign", "Letreiro Gourmet", "Atrai mais clientes VIP com gorjetas generosas.", 3, 140, "+gorjeta VIP")
    )

    // Precomputed O(1) lookup indices to avoid linear scans in Canvas/render loops
    private val batterMap: Map<String, BatterItem> = batters.associateBy { it.id }
    private val frostingMap: Map<String, FrostingItem> = frostings.associateBy { it.id }
    private val toppingMap: Map<String, ToppingItem> = toppings.associateBy { it.id }
    private val recipeMap: Map<String, CakeRecipe> = recipes.associateBy { it.id }
    private val upgradeMap: Map<String, UpgradeDefinition> = upgrades.associateBy { it.key }
    private val diceBearUrlMap: Map<String, String> = customers.associate { c ->
        c.id to "https://api.dicebear.com/9.x/adventurer/png?seed=${c.diceBearSeed}&size=256&backgroundColor=${c.bgHex}"
    }

    val starterRecipes: List<CakeRecipe> = recipes.filter { it.isFreeStarter }
    val starterUnlockedIds: Set<String> = buildSet {
        batters.forEach { if (it.isFreeStarter) add(it.id) }
        frostings.forEach { if (it.isFreeStarter) add(it.id) }
        toppings.forEach { if (it.isFreeStarter) add(it.id) }
        starterRecipes.forEach { add(it.id) }
    }

    fun batterById(id: String): BatterItem = batterMap[id] ?: batters.first()
    fun frostingById(id: String): FrostingItem = frostingMap[id] ?: frostings.first()
    fun toppingById(id: String): ToppingItem = toppingMap[id] ?: toppings.first()
    fun recipeById(id: String): CakeRecipe = recipeMap[id] ?: recipes.first()
    fun upgradeByKey(key: String): UpgradeDefinition? = upgradeMap[key]

    fun upgradeCost(def: UpgradeDefinition, currentLevel: Int): Int {
        return def.baseCost * currentLevel + (currentLevel - 1) * 45
    }

    fun diceBearUrl(customer: BakeryCustomer): String =
        diceBearUrlMap[customer.id]
            ?: "https://api.dicebear.com/9.x/adventurer/png?seed=${customer.diceBearSeed}&size=256&backgroundColor=${customer.bgHex}"
}
