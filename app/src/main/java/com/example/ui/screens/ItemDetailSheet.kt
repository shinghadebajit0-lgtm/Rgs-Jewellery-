package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.MetalRates
import com.example.data.estimatePrice
import com.example.ui.components.JewelleryPhoto
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.displayName
import com.example.ui.strings.formatGrams
import com.example.ui.strings.formatInr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.RubyAccent
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailSheet(
    item: CatalogueItem,
    rates: MetalRates,
    copy: LocalizedCopy,
    language: AppLanguage,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onEditItem: (CatalogueItem) -> Unit,
    onDeleteItem: (CatalogueItem) -> Unit
) {
    val isAs = language == AppLanguage.AS
    val price = remember(item, rates) { estimatePrice(item, rates) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = WarmIvory
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldContainer,
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "${item.purityEnum().displayName(language)} • ${item.categoryEnum().displayName(language)}",
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = copy.close, tint = SoftParchment)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            JewelleryPhoto(
                item = item,
                contentDescription = item.title(language),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(18.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = item.title(language),
                fontFamily = displayFontFor(isAs),
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                lineHeight = 30.sp,
                color = WarmIvory
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.description(language),
                fontFamily = bodyFontFor(isAs),
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = SoftParchment
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Live Price Breakdown Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.38f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BreakdownRow(copy.purityLabel, item.purityEnum().displayName(language), isAs)
                    Spacer(modifier = Modifier.height(8.dp))
                    BreakdownRow(copy.weightLabel, formatGrams(item.weightGrams), isAs)
                    Spacer(modifier = Modifier.height(8.dp))
                    BreakdownRow(
                        copy.metalValueLabel,
                        "${formatInr(price.metalValue)} (${formatInr(price.ratePerGram)}/g)",
                        isAs
                    )
                    if (price.makingCharge > 0.0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownRow(copy.makingChargeLabel, formatInr(price.makingCharge), isAs)
                    }
                    if (price.stoneCharge > 0.0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownRow(copy.stoneChargeLabel, formatInr(price.stoneCharge), isAs)
                    }
                    val stoneText = item.stoneDetails(language)
                    if (stoneText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownRow(copy.stoneDetailsLabel, stoneText, isAs)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = SlateOutline)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = copy.estShowroomValue,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmIvory
                        )
                        Text(
                            text = formatInr(price.totalEstimate),
                            fontFamily = displayFontFor(false),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Visit Showroom Notice (Strictly NO Buy / Order button)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldContainer.copy(alpha = 0.72f),
                border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = copy.visitOnlyBody,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = WarmIvory.copy(alpha = 0.9f)
                    )
                }
            }

            // Owner-only Edit / Delete Controls
            if (isOwner) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEditItem(item) },
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.editItem, fontFamily = bodyFontFor(isAs))
                    }
                    OutlinedButton(
                        onClick = { onDeleteItem(item) },
                        border = BorderStroke(1.dp, RubyAccent.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RubyAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.deleteItem, fontFamily = bodyFontFor(isAs))
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, isAssamese: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = bodyFontFor(isAssamese),
            fontSize = 13.sp,
            color = MutedStone
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = bodyFontFor(isAssamese),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = WarmIvory
        )
    }
}
