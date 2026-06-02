package com.example.data.shop

import androidx.compose.ui.graphics.Color

data class CoinPackage(
    val id: String,
    val name: String,
    val coins: Long,
    val price: String,
    val priceValue: Double,
    val bonus: Int = 0, // Percentage bonus
    val isPopular: Boolean = false,
    val isBestValue: Boolean = false,
    val color: Color
)

data class GemPackage(
    val id: String,
    val name: String,
    val gems: Int,
    val price: String,
    val priceValue: Double,
    val bonus: Int = 0,
    val color: Color
)

data class SpecialOffer(
    val id: String,
    val name: String,
    val description: String,
    val coins: Long,
    val gems: Int,
    val price: String,
    val priceValue: Double,
    val originalPrice: String,
    val discount: Int,
    val emoji: String,
    val color: Color
)

object ShopData {

    val coinPackages = listOf(
        CoinPackage(
            id = "coins_1000",
            name = "Starter Pack",
            coins = 1000,
            price = "৳10",
            priceValue = 10.0,
            color = Color(0xFF10B981)
        ),
        CoinPackage(
            id = "coins_5000",
            name = "Value Pack",
            coins = 5000,
            price = "৳45",
            priceValue = 45.0,
            bonus = 10,
            color = Color(0xFF3B82F6)
        ),
        CoinPackage(
            id = "coins_12000",
            name = "Pro Pack",
            coins = 12000,
            price = "৳100",
            priceValue = 100.0,
            bonus = 20,
            isPopular = true,
            color = Color(0xFF8B5CF6)
        ),
        CoinPackage(
            id = "coins_25000",
            name = "Elite Pack",
            coins = 25000,
            price = "৳200",
            priceValue = 200.0,
            bonus = 25,
            color = Color(0xFFF59E0B)
        ),
        CoinPackage(
            id = "coins_50000",
            name = "King Pack",
            coins = 50000,
            price = "৳350",
            priceValue = 350.0,
            bonus = 40,
            isBestValue = true,
            color = Color(0xFFEF4444)
        ),
        CoinPackage(
            id = "coins_100000",
            name = "Royal Pack",
            coins = 100000,
            price = "৳600",
            priceValue = 600.0,
            bonus = 60,
            color = Color(0xFFFCD34D)
        )
    )

    val gemPackages = listOf(
        GemPackage(
            id = "gems_50",
            name = "Handful of Gems",
            gems = 50,
            price = "৳20",
            priceValue = 20.0,
            color = Color(0xFF3B82F6)
        ),
        GemPackage(
            id = "gems_120",
            name = "Pouch of Gems",
            gems = 120,
            price = "৳45",
            priceValue = 45.0,
            bonus = 10,
            color = Color(0xFF8B5CF6)
        ),
        GemPackage(
            id = "gems_300",
            name = "Chest of Gems",
            gems = 300,
            price = "৳100",
            priceValue = 100.0,
            bonus = 20,
            color = Color(0xFFF59E0B)
        ),
        GemPackage(
            id = "gems_800",
            name = "Vault of Gems",
            gems = 800,
            price = "৳250",
            priceValue = 250.0,
            bonus = 35,
            color = Color(0xFFEF4444)
        )
    )

    val specialOffers = listOf(
        SpecialOffer(
            id = "starter_bundle",
            name = "Starter Bundle",
            description = "Perfect for new players!",
            coins = 10000,
            gems = 100,
            price = "৳75",
            priceValue = 75.0,
            originalPrice = "৳150",
            discount = 50,
            emoji = "🎁",
            color = Color(0xFF10B981)
        ),
        SpecialOffer(
            id = "weekend_special",
            name = "Weekend Special",
            description = "Limited time offer!",
            coins = 25000,
            gems = 250,
            price = "৳150",
            priceValue = 150.0,
            originalPrice = "৳350",
            discount = 57,
            emoji = "🌟",
            color = Color(0xFFF59E0B)
        ),
        SpecialOffer(
            id = "king_bundle",
            name = "King's Bundle",
            description = "The ultimate package!",
            coins = 75000,
            gems = 500,
            price = "৳300",
            priceValue = 300.0,
            originalPrice = "৳700",
            discount = 57,
            emoji = "👑",
            color = Color(0xFFFCD34D)
        )
    )

    // Free rewards
    data class FreeReward(
        val id: String,
        val name: String,
        val description: String,
        val reward: String,
        val emoji: String,
        val cooldownHours: Int = 0
    )

    val freeRewards = listOf(
        FreeReward(
            id = "daily_bonus",
            name = "Daily Bonus",
            description = "Claim your daily coins!",
            reward = "500 coins",
            emoji = "🎁",
            cooldownHours = 24
        ),
        FreeReward(
            id = "watch_ad",
            name = "Watch Ad",
            description = "Watch a short video for coins",
            reward = "200 coins",
            emoji = "📺",
            cooldownHours = 0
        ),
        FreeReward(
            id = "lucky_spin",
            name = "Lucky Spin",
            description = "Spin the wheel for prizes!",
            reward = "Up to 5000 coins",
            emoji = "🎰",
            cooldownHours = 8
        )
    )
}
