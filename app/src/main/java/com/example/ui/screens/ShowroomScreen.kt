package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.StoreInfo
import com.example.ui.components.GoldAccentDivider
import com.example.ui.strings.LocalizedCopy
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnGold
import com.example.ui.theme.PlatinumSilver
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@Composable
fun ShowroomScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    storeInfo: StoreInfo,
    isOwner: Boolean,
    onOpenOwnerPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAs = language == AppLanguage.AS
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Official Shingha Jewellery Logo Emblem Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.img_brand_logo),
                        contentDescription = copy.brandName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    GoldAccentDivider()
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = copy.heritageTitle,
                            fontFamily = displayFontFor(isAs),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = copy.heritageBody,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = SoftParchment,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Assam Showroom Address & Contact Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    InfoRow(
                        icon = Icons.Outlined.LocationOn,
                        title = copy.showroomAddress,
                        value = if (isAs) storeInfo.addressAs else storeInfo.addressEn,
                        isAssamese = isAs
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    InfoRow(
                        icon = Icons.Outlined.Schedule,
                        title = copy.openingHours,
                        value = if (isAs) storeInfo.hoursAs else storeInfo.hoursEn,
                        isAssamese = isAs
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    InfoRow(
                        icon = Icons.Outlined.Call,
                        title = if (isAs) "ফোন নম্বৰ" else "Phone",
                        value = storeInfo.phone,
                        isAssamese = false
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${storeInfo.phone.replace(" ", "")}"))
                                context.startActivity(dialIntent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = OnGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("call_showroom_button")
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.callShowroom, fontFamily = bodyFontFor(isAs), fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                val q = Uri.encode("${storeInfo.nameEn}, ${storeInfo.addressEn}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$q"))
                                context.startActivity(mapIntent)
                            },
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_maps_button")
                        ) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.openMaps, fontFamily = bodyFontFor(isAs), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Visit Showroom Only (No Ordering) Notice Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GoldContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = copy.visitOnlyTitle,
                            fontFamily = displayFontFor(isAs),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            color = WarmIvory
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = copy.visitOnlyBody,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            color = SoftParchment
                        )
                    }
                }
            }
        }

        // Owner Portal Entry Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, if (isOwner) EmeraldAccent.copy(alpha = 0.6f) else SlateOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenOwnerPortal)
                    .testTag("showroom_owner_portal_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isOwner) Icons.Outlined.AdminPanelSettings else Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = if (isOwner) EmeraldAccent else PlatinumSilver,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = copy.ownerPortalTitle,
                                fontFamily = displayFontFor(isAs),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = WarmIvory
                            )
                            if (isOwner) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = EmeraldAccent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = copy.ownerUnlockedBadge,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = copy.ownerPortalSub,
                            fontFamily = bodyFontFor(isAs),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MutedStone
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    isAssamese: Boolean
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AntiqueGold,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChampagneGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = bodyFontFor(isAssamese),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = WarmIvory
            )
        }
    }
}
