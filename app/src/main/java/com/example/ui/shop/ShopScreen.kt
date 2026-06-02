package com.example.ui.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.shop.CoinPackage
import com.example.data.shop.GemPackage
import com.example.data.shop.ShopData
import com.example.data.shop.SpecialOffer
import com.example.data.storage.PlayerStats

@Composable
fun ShopScreen(
    stats: PlayerStats,
    onBack: () -> Unit,
    onPurchaseCoins: (CoinPackage) -> Unit,
    onPurchaseGems: (GemPackage) -> Unit,
    onPurchaseOffer: (SpecialOffer) -> Unit,
    onClaimDaily: () -> Unit,
    onWatchAd: () -> Unit,
    onLuckySpin: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Coins", "Gems", "Special", "Free")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B0D11), Color(0xFF0F172A), Color(0xFF0B0D11))
                )
            )
    ) {
        // Top bar with balance
        ShopTopBar(stats = stats, onBack = onBack)

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF1E293B),
            contentColor = Color(0xFFD97706)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) Color(0xFFD97706) else Color(0xFF94A3B8)
                        )
                    }
                )
            }
        }

        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        SectionHeader("Coin Packages")
                    }
                    items(ShopData.coinPackages) { pkg ->
                        CoinPackageCard(pkg = pkg, onClick = { onPurchaseCoins(pkg) })
                    }
                }
                1 -> {
                    item {
                        SectionHeader("Gem Packages")
                    }
                    items(ShopData.gemPackages) { pkg ->
                        GemPackageCard(pkg = pkg, onClick = { onPurchaseGems(pkg) })
                    }
                }
                2 -> {
                    item {
                        SectionHeader("Special Offers")
                    }
                    items(ShopData.specialOffers) { offer ->
                        SpecialOfferCard(offer = offer, onClick = { onPurchaseOffer(offer) })
                    }
                }
                3 -> {
                    item {
                        SectionHeader("Free Rewards")
                    }
                    item {
                        FreeRewardCard(
                            name = "Daily Bonus",
                            description = "Claim 500 coins every day!",
                            emoji = "🎁",
                            buttonText = "Claim",
                            onClick = onClaimDaily
                        )
                    }
                    item {
                        FreeRewardCard(
                            name = "Watch Ad",
                            description = "Watch a short video for 200 coins",
                            emoji = "📺",
                            buttonText = "Watch",
                            onClick = onWatchAd
                        )
                    }
                    item {
                        FreeRewardCard(
                            name = "Lucky Spin",
                            description = "Spin the wheel for up to 5000 coins!",
                            emoji = "🎰",
                            buttonText = "Spin",
                            onClick = onLuckySpin
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTopBar(stats: PlayerStats, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E293B))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFD97706))
        }
        Text("Shop", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.weight(1f))

        // Balance display
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coins
            Row(
                modifier = Modifier
                    .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color(0xFFD97706), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    formatNumber(stats.coins),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Gems
            Row(
                modifier = Modifier
                    .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("💎", fontSize = 14.sp)
                Text(
                    "${stats.gems}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        color = Color(0xFFD97706),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun CoinPackageCard(pkg: CoinPackage, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coin icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(pkg.color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.AttachMoney,
                    "Coins",
                    tint = pkg.color,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pkg.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (pkg.isPopular) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White
                        ) {
                            Text("POPULAR", fontSize = 8.sp)
                        }
                    }
                    if (pkg.isBestValue) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = Color(0xFFFCD34D),
                            contentColor = Color.Black
                        ) {
                            Text("BEST VALUE", fontSize = 8.sp)
                        }
                    }
                }
                Text(
                    formatNumber(pkg.coins) + " Coins",
                    color = pkg.color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (pkg.bonus > 0) {
                    Text(
                        "+${pkg.bonus}% Bonus!",
                        color = Color(0xFF10B981),
                        fontSize = 12.sp
                    )
                }
            }

            // Price
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = pkg.color),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    pkg.price,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GemPackageCard(pkg: GemPackage, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gem icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(pkg.color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("💎", fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    pkg.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${pkg.gems} Gems",
                    color = pkg.color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (pkg.bonus > 0) {
                    Text(
                        "+${pkg.bonus}% Bonus!",
                        color = Color(0xFF10B981),
                        fontSize = 12.sp
                    )
                }
            }

            // Price
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = pkg.color),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    pkg.price,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SpecialOfferCard(offer: SpecialOffer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with emoji and discount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(offer.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            offer.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            offer.description,
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                }

                // Discount badge
                Box(
                    modifier = Modifier
                        .background(Color(0xFFEF4444), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "-${offer.discount}%",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rewards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatNumber(offer.coins),
                        color = Color(0xFFFCD34D),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Coins", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${offer.gems}",
                        color = Color(0xFF3B82F6),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Gems", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Price with original price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    offer.originalPrice,
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = offer.color),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        offer.price,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FreeRewardCard(
    name: String,
    description: String,
    emoji: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFF0F172A), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    description,
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }

            // Claim button
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    buttonText,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatNumber(number: Long): String {
    return when {
        number >= 1_000_000 -> "${number / 1_000_000}M"
        number >= 1_000 -> "${number / 1_000}K"
        else -> "$number"
    }
}
