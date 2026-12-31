package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.MetalRates
import com.example.data.estimatePrice
import com.example.ui.components.JewelleryItemCard
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.formatGrams
import com.example.ui.strings.formatInr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlatinumSilver
import com.example.ui.theme.SilverContainer
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@Composable
fun BudgetScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    rates: MetalRates,
    items: List<CatalogueItem>,
    budgetAmount: Double,
    onBudgetChange: (Double) -> Unit,
    onItemClick: (CatalogueItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    var textValue by remember(budgetAmount.toLong()) { mutableStateOf(budgetAmount.toLong().toString()) }
    val presets = listOf(15000.0, 25000.0, 50000.0, 100000.0, 250000.0, 500000.0)

    val matchingItems = remember(items, rates, budgetAmount) {
        items.filter { it.available && estimatePrice(it, rates).totalEstimate <= budgetAmount }
            .sortedByDescending { estimatePrice(it, rates).totalEstimate }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Interactive Budget Control Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 5.dp))
                        Text(
                            text = copy.budgetTitle,
                            fontFamily = displayFontFor(isAs),
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = WarmIvory
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = copy.budgetSubtitle,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = SoftParchment
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = formatInr(budgetAmount),
                        fontFamily = displayFontFor(false),
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = ChampagneGold
                    )
                    Slider(
                        value = budgetAmount.toFloat().coerceIn(5000f, 600000f),
                        onValueChange = {
                            val stepped = ((it / 5000f).toInt() * 5000).toDouble().coerceAtLeast(5000.0)
                            textValue = stepped.toLong().toString()
                            onBudgetChange(stepped)
                        },
                        valueRange = 5000f..600000f,
                        colors = SliderDefaults.colors(
                            thumbColor = ChampagneGold,
                            activeTrackColor = AntiqueGold,
                            inactiveTrackColor = SlateOutline
                        ),
                        modifier = Modifier.testTag("budget_slider")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presets) { preset ->
                            FilterChip(
                                selected = budgetAmount.toLong() == preset.toLong(),
                                onClick = {
                                    textValue = preset.toLong().toString()
                                    onBudgetChange(preset)
                                },
                                label = {
                                    val label = when {
                                        preset >= 100000.0 -> "₹${(preset / 100000).toInt()}L"
                                        else -> "₹${(preset / 1000).toInt()}K"
                                    }
                                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = ChampagneGold,
                                    containerColor = ObsidianBg,
                                    labelColor = WarmIvory
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(7)
                            textValue = digits
                            digits.toDoubleOrNull()?.takeIf { it >= 5000.0 }?.let { onBudgetChange(it) }
                        },
                        label = {
                            Text(copy.enterBudget, fontFamily = bodyFontFor(isAs))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueGold,
                            unfocusedBorderColor = SlateOutline,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedLabelColor = ChampagneGold,
                            unfocusedLabelColor = MutedStone
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_amount_input")
                    )
                }
            }
        }

        // What Your Budget Buys Weight Breakdown
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = copy.yourBudgetBuys,
                        fontFamily = displayFontFor(isAs),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        color = WarmIvory
                    )
                    Text(
                        text = copy.approxWeightHint,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 11.5.sp,
                        color = MutedStone
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BudgetWeightTile(
                            label = copy.gold22kTitle,
                            grams = budgetAmount / rates.gold22kPerGram.coerceAtLeast(1.0),
                            isSilver = false,
                            isAssamese = isAs,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetWeightTile(
                            label = copy.gold18kTitle,
                            grams = budgetAmount / rates.gold18kPerGram.coerceAtLeast(1.0),
                            isSilver = false,
                            isAssamese = isAs,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BudgetWeightTile(
                            label = copy.gold9kTitle,
                            grams = budgetAmount / rates.gold9kPerGram.coerceAtLeast(1.0),
                            isSilver = false,
                            isAssamese = isAs,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetWeightTile(
                            label = copy.silverTitle,
                            grams = budgetAmount / rates.silverPerGram.coerceAtLeast(1.0),
                            isSilver = true,
                            isAssamese = isAs,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Matching Designs Section Header
        item {
            Text(
                text = "${copy.matchingPieces} (${matchingItems.size})",
                fontFamily = displayFontFor(isAs),
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                color = WarmIvory,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (matchingItems.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = AntiqueGold.copy(alpha = 0.65f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = copy.noBudgetMatches,
                        fontFamily = displayFontFor(isAs),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmIvory,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = copy.noBudgetMatchesSub,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 13.sp,
                        color = MutedStone,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(matchingItems.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        JewelleryItemCard(
                            item = item,
                            rates = rates,
                            language = language,
                            estLabel = copy.estShowroomValue,
                            onClick = { onItemClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BudgetWeightTile(
    label: String,
    grams: Double,
    isSilver: Boolean,
    isAssamese: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isSilver) SilverContainer else GoldContainer
    val accent = if (isSilver) PlatinumSilver else ChampagneGold
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 11.5.sp,
                color = accent.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatGrams(grams),
                fontFamily = displayFontFor(false),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = WarmIvory
            )
        }
    }
}
