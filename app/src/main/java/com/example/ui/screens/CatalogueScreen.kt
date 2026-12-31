package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.JewelleryCategory
import com.example.data.MetalPurity
import com.example.data.MetalRates
import com.example.ui.components.JewelleryItemCard
import com.example.ui.components.ShowcaseOnlyBanner
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.displayName
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@Composable
fun CatalogueScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    rates: MetalRates,
    items: List<CatalogueItem>,
    searchQuery: String,
    selectedCategory: JewelleryCategory?,
    selectedPurity: MetalPurity?,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (JewelleryCategory?) -> Unit,
    onPuritySelect: (MetalPurity?) -> Unit,
    onResetFilters: () -> Unit,
    onItemClick: (CatalogueItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    val filtered = remember(items, searchQuery, selectedCategory, selectedPurity) {
        val q = searchQuery.trim().lowercase()
        items.filter { item ->
            val catOk = selectedCategory == null || item.categoryEnum() == selectedCategory
            val purOk = selectedPurity == null || item.purityEnum() == selectedPurity
            val qOk = q.isEmpty() ||
                item.titleEn.lowercase().contains(q) ||
                item.titleAs.lowercase().contains(q) ||
                item.descriptionEn.lowercase().contains(q) ||
                item.descriptionAs.lowercase().contains(q) ||
                item.category.lowercase().contains(q)
            catOk && purOk && qOk
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                ShowcaseOnlyBanner(
                    text = copy.showcaseOnlyBanner,
                    isAssamese = isAs
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = copy.searchPlaceholder,
                            fontFamily = bodyFontFor(isAs),
                            color = MutedStone
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = AntiqueGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "Clear search",
                                    tint = MutedStone
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = SlateOutline,
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalogue_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategorySelect(null) },
                            label = {
                                Text(
                                    copy.allCategories,
                                    fontFamily = bodyFontFor(isAs),
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold,
                                containerColor = SlateCard,
                                labelColor = WarmIvory
                            )
                        )
                    }
                    items(JewelleryCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onCategorySelect(if (selectedCategory == category) null else category) },
                            label = {
                                Text(
                                    category.displayName(language),
                                    fontFamily = bodyFontFor(isAs),
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold,
                                containerColor = SlateCard,
                                labelColor = WarmIvory
                            )
                        )
                    }
                }

                // Purity Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedPurity == null,
                            onClick = { onPuritySelect(null) },
                            label = {
                                Text(
                                    copy.allPurities,
                                    fontFamily = bodyFontFor(isAs),
                                    fontSize = 11.5.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold,
                                containerColor = SlateCard,
                                labelColor = MutedStone
                            )
                        )
                    }
                    items(MetalPurity.entries) { purity ->
                        FilterChip(
                            selected = selectedPurity == purity,
                            onClick = { onPuritySelect(if (selectedPurity == purity) null else purity) },
                            label = {
                                Text(
                                    purity.displayName(language),
                                    fontFamily = bodyFontFor(isAs),
                                    fontSize = 11.5.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold,
                                containerColor = SlateCard,
                                labelColor = MutedStone
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Diamond,
                        contentDescription = null,
                        tint = AntiqueGold.copy(alpha = 0.65f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = copy.noItemsMatch,
                        fontFamily = displayFontFor(isAs),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = copy.noItemsMatchSub,
                        fontFamily = bodyFontFor(isAs),
                        fontSize = 13.sp,
                        color = MutedStone,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onResetFilters,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold)
                    ) {
                        Text(copy.resetFilters, fontFamily = bodyFontFor(isAs))
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                JewelleryItemCard(
                    item = item,
                    rates = rates,
                    language = language,
                    estLabel = copy.estShowroomValue,
                    onClick = { onItemClick(item) }
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
