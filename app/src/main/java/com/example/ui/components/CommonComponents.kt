package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.ImagePreset
import com.example.data.MetalRates
import com.example.data.estimatePrice
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.displayName
import com.example.ui.strings.formatGrams
import com.example.ui.strings.formatInr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.PlatinumSilver
import com.example.ui.theme.SilverContainer
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

fun drawableForPreset(preset: ImagePreset): Int = when (preset) {
    ImagePreset.HERO -> R.drawable.img_hero_collection
    ImagePreset.GOLD_NECKLACE -> R.drawable.img_gold_necklace
    ImagePreset.DIAMOND_SET -> R.drawable.img_diamond_set
    ImagePreset.BANGLES_SILVER -> R.drawable.img_bangles_silver
    ImagePreset.CUSTOM -> R.drawable.img_gold_necklace
}

@Composable
fun JewelleryPhoto(
    item: CatalogueItem,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val customBitmap = remember(item.imageData) {
        if (item.imageData.startsWith("data:image")) {
            try {
                val base64Part = item.imageData.substringAfter("base64,", "")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    if (customBitmap != null) {
        Image(
            bitmap = customBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        val drawableRes = drawableForPreset(item.imagePresetEnum())
        val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun BrandTopBar(
    copy: LocalizedCopy,
    language: AppLanguage,
    isOwner: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenOwnerPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    Surface(
        color = SlateSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, AntiqueGold.copy(alpha = 0.65f), CircleShape)
                        .background(SlateCard)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_launcher_crest),
                        contentDescription = copy.brandName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.brandName,
                        fontFamily = displayFontFor(isAs),
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isAs) 19.sp else 18.sp,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = copy.estSince,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 11.sp,
                        color = MutedStone,
                        maxLines = 1
                    )
                }
                LanguageTogglePill(
                    language = language,
                    onClick = onToggleLanguage
                )
                IconButton(
                    onClick = onOpenOwnerPortal,
                    modifier = Modifier.testTag("owner_portal_button")
                ) {
                    Icon(
                        imageVector = if (isOwner) Icons.Outlined.AdminPanelSettings else Icons.Outlined.Lock,
                        contentDescription = copy.ownerPortalTitle,
                        tint = if (isOwner) AntiqueGold else PlatinumSilver,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            HorizontalDivider(
                thickness = 0.8.dp,
                color = AntiqueGold.copy(alpha = 0.22f)
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GoldContainer,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("language_toggle_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Translate,
                contentDescription = "Switch language",
                tint = ChampagneGold,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == AppLanguage.EN) "অসমীয়া" else "EN",
                fontFamily = if (language == AppLanguage.EN) bodyFontFor(true) else bodyFontFor(false),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChampagneGold
            )
        }
    }
}

@Composable
fun ShowcaseOnlyBanner(
    text: String,
    isAssamese: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storefront,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = WarmIvory.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun MetalRateCard(
    title: String,
    subtitle: String,
    ratePerGram: Double,
    bulkLabel: String,
    bulkMultiplier: Double,
    perGramLabel: String,
    isSilver: Boolean,
    isAssamese: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isSilver) PlatinumSilver else AntiqueGold
    val container = if (isSilver) SilverContainer else GoldContainer
    val gradient = Brush.linearGradient(
        colors = if (isSilver) {
            listOf(Color(0xFF2D3744), Color(0xFF222A34))
        } else {
            listOf(Color(0xFF332D1E), Color(0xFF242A32))
        }
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = container
                ) {
                    Text(
                        text = title,
                        fontFamily = bodyFontFor(isAssamese),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formatInr(ratePerGram),
                fontFamily = displayFontFor(false),
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                color = WarmIvory,
                maxLines = 1
            )
            Text(
                text = "$subtitle • $perGramLabel",
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 11.5.sp,
                color = MutedStone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.7.dp, color = accent.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$bulkLabel: ${formatInr(ratePerGram * bulkMultiplier)}",
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = accent.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
fun JewelleryItemCard(
    item: CatalogueItem,
    rates: MetalRates,
    language: AppLanguage,
    estLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    val price = remember(item, rates) { estimatePrice(item, rates) }
    val purity = item.purityEnum()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.65f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("item_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                JewelleryPhoto(
                    item = item,
                    contentDescription = item.title(language),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SlateSurface.copy(alpha = 0.88f),
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = purity.shortTag,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (!item.available) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF4F2428).copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isAs) "গোপন" else "Hidden",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmIvory,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.categoryEnum().displayName(language).uppercase(),
                    fontFamily = bodyFontFor(isAs),
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    color = AntiqueGold.copy(alpha = 0.9f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.title(language),
                    fontFamily = displayFontFor(isAs),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = WarmIvory,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = estLabel,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 10.sp,
                            color = MutedStone
                        )
                        Text(
                            text = formatInr(price.totalEstimate),
                            fontFamily = displayFontFor(false),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = ChampagneGold
                        )
                    }
                    Text(
                        text = formatGrams(item.weightGrams),
                        fontFamily = bodyFontFor(false),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumSilver
                    )
                }
            }
        }
    }
}

@Composable
fun GoldAccentDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        AntiqueGold.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
            )
    )
}
