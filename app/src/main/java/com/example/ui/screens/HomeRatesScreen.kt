package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.MetalRates
import com.example.data.StoreInfo
import com.example.ui.components.JewelleryItemCard
import com.example.ui.components.MetalRateCard
import com.example.ui.components.ShowcaseOnlyBanner
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.formatTimestamp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@Composable
fun HomeRatesScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    rates: MetalRates,
    items: List<CatalogueItem>,
    storeInfo: StoreInfo,
    isPreviewRates: Boolean,
    onItemClick: (CatalogueItem) -> Unit,
    onViewAllClick: () -> Unit,
    onBudgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    val featured = remember(items) {
        val list = items.filter { it.featured && it.available }
        if (list.isNotEmpty()) list else items.filter { it.available }.take(4)
    }
    val heroPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_collection) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Editorial Hero Showcase Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .aspectRatio(16f / 10f)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_collection,
                    contentDescription = copy.brandName,
                    placeholder = heroPainter,
                    error = heroPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xF0171C22),
                                0.56f to Color(0xB8171C22),
                                1.0f to Color(0x28171C22)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.72f)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldContainer.copy(alpha = 0.9f),
                        border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = copy.heroBadge,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isAs) storeInfo.nameAs else storeInfo.nameEn,
                        fontFamily = displayFontFor(isAs),
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isAs) 24.sp else 26.sp,
                        lineHeight = 32.sp,
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAs) storeInfo.taglineAs else storeInfo.taglineEn,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = SoftParchment,
                        maxLines = 3
                    )
                }
            }
        }

        // Live Rates Section Header
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.todaysRates,
                            fontFamily = displayFontFor(isAs),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 21.sp,
                            color = WarmIvory
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${copy.updatedByOwner} • ${formatTimestamp(rates.updatedAt)}",
                                fontFamily = bodyFontFor(isAs),
                                fontSize = 11.sp,
                                color = MutedStone
                            )
                        }
                    }
                }

                if (isPreviewRates) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SlateCard,
                        border = BorderStroke(0.8.dp, SlateOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = copy.samplePreviewNote,
                                fontFamily = bodyFontFor(isAs),
                                fontSize = 11.5.sp,
                                color = SoftParchment
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2x2 Grid of 22K, 18K, 9K Gold & Silver rates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetalRateCard(
                        title = copy.gold22kTitle,
                        subtitle = copy.gold22kSub,
                        ratePerGram = rates.gold22kPerGram,
                        bulkLabel = copy.per10g,
                        bulkMultiplier = 10.0,
                        perGramLabel = copy.perGram,
                        isSilver = false,
                        isAssamese = isAs,
                        modifier = Modifier.weight(1f)
                    )
                    MetalRateCard(
                        title = copy.gold18kTitle,
                        subtitle = copy.gold18kSub,
                        ratePerGram = rates.gold18kPerGram,
                        bulkLabel = copy.per10g,
                        bulkMultiplier = 10.0,
                        perGramLabel = copy.perGram,
                        isSilver = false,
                        isAssamese = isAs,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetalRateCard(
                        title = copy.gold9kTitle,
                        subtitle = copy.gold9kSub,
                        ratePerGram = rates.gold9kPerGram,
                        bulkLabel = copy.per10g,
                        bulkMultiplier = 10.0,
                        perGramLabel = copy.perGram,
                        isSilver = false,
                        isAssamese = isAs,
                        modifier = Modifier.weight(1f)
                    )
                    MetalRateCard(
                        title = copy.silverTitle,
                        subtitle = copy.silverSub,
                        ratePerGram = rates.silverPerGram,
                        bulkLabel = copy.per100g,
                        bulkMultiplier = 100.0,
                        perGramLabel = copy.perGram,
                        isSilver = true,
                        isAssamese = isAs,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                val rateNote = if (isAs && rates.makingNoteAs.isNotBlank()) rates.makingNoteAs else rates.makingNoteEn
                if (rateNote.isNotBlank()) {
                    Text(
                        text = "$rateNote  •  ${copy.ownerOnlyEditNote}",
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedStone
                    )
                }
            }
        }

        // Budget Finder CTA Card
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GoldContainer),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onBudgetClick)
                    .testTag("home_budget_cta")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.exploreBudgetCta,
                            fontFamily = displayFontFor(isAs),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = WarmIvory
                        )
                        Text(
                            text = copy.exploreBudgetSub,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = SoftParchment
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Featured Collection Horizontal Showcase
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = copy.featuredTitle,
                    fontFamily = displayFontFor(isAs),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = WarmIvory
                )
                TextButton(
                    onClick = onViewAllClick,
                    modifier = Modifier.testTag("home_view_all_button")
                ) {
                    Text(
                        text = copy.viewAll,
                        fontFamily = bodyFontFor(isAs),
                        color = ChampagneGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured, key = { it.id }) { item ->
                    JewelleryItemCard(
                        item = item,
                        rates = rates,
                        language = language,
                        estLabel = copy.estShowroomValue,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.width(196.dp)
                    )
                }
            }
        }

        // No-Online-Ordering Notice
        item {
            Spacer(modifier = Modifier.height(20.dp))
            ShowcaseOnlyBanner(
                text = copy.showcaseOnlyBanner,
                isAssamese = isAs,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
