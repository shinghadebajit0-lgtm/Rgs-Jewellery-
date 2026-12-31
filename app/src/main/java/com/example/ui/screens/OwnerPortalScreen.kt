package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.ImagePreset
import com.example.data.JewelleryCategory
import com.example.data.MetalPurity
import com.example.data.MetalRates
import com.example.data.StoreInfo
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutGoogle
import com.example.ui.components.JewelleryPhoto
import com.example.ui.strings.LocalizedCopy
import com.example.ui.strings.displayName
import com.example.ui.strings.formatGrams
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnGold
import com.example.ui.theme.RubyAccent
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor
import com.google.firebase.auth.FirebaseUser

@Composable
fun OwnerPortalScreen(
    copy: LocalizedCopy,
    language: AppLanguage,
    currentUser: FirebaseUser?,
    isOwner: Boolean,
    isBusy: Boolean,
    rates: MetalRates,
    items: List<CatalogueItem>,
    storeInfo: StoreInfo,
    usingPreviewData: Boolean,
    initialEditingItem: CatalogueItem? = null,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSaveRates: (Double, Double, Double, Double, String, String) -> Unit,
    onSaveItem: (CatalogueItem, Boolean, () -> Unit) -> Unit,
    onDeleteItem: (String) -> Unit,
    onSaveStoreInfo: (StoreInfo) -> Unit,
    onSeedStarterCollection: () -> Unit,
    onEncodePhoto: (android.net.Uri, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isAs = language == AppLanguage.AS
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isAuthLoading by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(if (initialEditingItem != null) 1 else 0) }
    var editingItem by remember { mutableStateOf(initialEditingItem) }
    var creatingNewItem by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CatalogueItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Portal Header
        Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("owner_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = copy.close,
                        tint = ChampagneGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.ownerPortalTitle,
                        fontFamily = displayFontFor(isAs),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = WarmIvory
                    )
                    if (isOwner) {
                        Text(
                            text = copy.ownerUnlockedBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )
                    }
                }
                if (currentUser != null) {
                    IconButton(
                        onClick = {
                            signOutGoogle(credentialManager, scope) {
                                onShowMessage(if (isAs) "লগ আউট কৰা হৈছে।" else "Signed out.")
                            }
                        },
                        modifier = Modifier.testTag("owner_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Logout,
                            contentDescription = copy.signOut,
                            tint = SoftParchment
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = AntiqueGold.copy(alpha = 0.25f))

        when {
            currentUser == null -> {
                // Google Sign-In Gate via Jetpack Credential Manager
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = copy.ownerPortalTitle,
                                fontFamily = displayFontFor(isAs),
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = WarmIvory
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = copy.ownerPortalSub,
                                fontFamily = bodyFontFor(isAs),
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = SoftParchment,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            Button(
                                onClick = {
                                    isAuthLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = { isAuthLoading = false },
                                        onAuthError = { msg ->
                                            isAuthLoading = false
                                            onShowMessage(msg)
                                        },
                                        onAuthCancelled = { isAuthLoading = false }
                                    )
                                },
                                enabled = !isAuthLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AntiqueGold,
                                    contentColor = OnGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isAuthLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = OnGold,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = copy.signInWithGoogle,
                                        fontFamily = bodyFontFor(isAs),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            !isOwner -> {
                // Non-owner customer read-only view
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, RubyAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = RubyAccent,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "${copy.signedInAs}: ${currentUser.email ?: ""}",
                                fontSize = 12.5.sp,
                                color = ChampagneGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = copy.customerReadOnlyNotice,
                                fontFamily = bodyFontFor(isAs),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = WarmIvory,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            OutlinedButton(
                                onClick = { signOutGoogle(credentialManager, scope) },
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold)
                            ) {
                                Text(copy.signOut, fontFamily = bodyFontFor(isAs))
                            }
                        }
                    }
                }
            }

            else -> {
                // Verified Owner Management Dashboard
                if (usingPreviewData) {
                    Surface(
                        color = GoldContainer,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = ChampagneGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    copy.publishStarterCloud,
                                    fontFamily = bodyFontFor(isAs),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = WarmIvory
                                )
                                Text(
                                    copy.publishStarterCloudSub,
                                    fontFamily = bodyFontFor(isAs),
                                    fontSize = 11.sp,
                                    color = SoftParchment
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onSeedStarterCollection,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AntiqueGold,
                                    contentColor = OnGold
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("publish_starter_button")
                            ) {
                                Text(if (isAs) "প্ৰকাশ" else "Publish", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SlateSurface,
                    contentColor = ChampagneGold,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = AntiqueGold
                        )
                    }
                ) {
                    listOf(copy.tabRates, copy.tabCatalogue, copy.tabShowroom).forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontFamily = bodyFontFor(isAs),
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> RatesEditorTab(
                        copy = copy,
                        isAs = isAs,
                        rates = rates,
                        isBusy = isBusy,
                        onSave = onSaveRates
                    )
                    1 -> CatalogueManagerTab(
                        copy = copy,
                        language = language,
                        items = items,
                        onAddClick = {
                            editingItem = CatalogueItem()
                            creatingNewItem = true
                        },
                        onEditClick = { item ->
                            editingItem = item
                            creatingNewItem = false
                        },
                        onDeleteClick = { pendingDelete = it }
                    )
                    2 -> ShowroomEditorTab(
                        copy = copy,
                        isAs = isAs,
                        storeInfo = storeInfo,
                        isBusy = isBusy,
                        onSave = onSaveStoreInfo
                    )
                }
            }
        }
    }

    // Add / Edit Item Dialog
    val itemToEdit = editingItem
    if (itemToEdit != null) {
        CatalogueItemEditorDialog(
            copy = copy,
            language = language,
            initialItem = itemToEdit,
            isNew = creatingNewItem,
            isBusy = isBusy,
            onEncodePhoto = onEncodePhoto,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onSaveItem(updated, creatingNewItem) { editingItem = null }
            }
        )
    }

    // Confirm Delete Dialog
    val del = pendingDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SlateCard,
            title = { Text(copy.deleteItem, color = WarmIvory, fontFamily = displayFontFor(isAs)) },
            text = {
                Text(
                    "${copy.confirmDelete}\n\n${del.title(language)}",
                    color = SoftParchment,
                    fontFamily = bodyFontFor(isAs)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(del.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RubyAccent, contentColor = WarmIvory)
                ) { Text(copy.deleteItem) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(copy.cancel, color = ChampagneGold)
                }
            }
        )
    }
}

@Composable
private fun RatesEditorTab(
    copy: LocalizedCopy,
    isAs: Boolean,
    rates: MetalRates,
    isBusy: Boolean,
    onSave: (Double, Double, Double, Double, String, String) -> Unit
) {
    var g22 by remember(rates.gold22kPerGram) { mutableStateOf(rates.gold22kPerGram.toString()) }
    var g18 by remember(rates.gold18kPerGram) { mutableStateOf(rates.gold18kPerGram.toString()) }
    var g9 by remember(rates.gold9kPerGram) { mutableStateOf(rates.gold9kPerGram.toString()) }
    var silver by remember(rates.silverPerGram) { mutableStateOf(rates.silverPerGram.toString()) }
    var noteEn by remember(rates.makingNoteEn) { mutableStateOf(rates.makingNoteEn) }
    var noteAs by remember(rates.makingNoteAs) { mutableStateOf(rates.makingNoteAs) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PortalField("${copy.gold22kTitle} (₹ / g)", g22, { g22 = it }, true, "rate_22k_input")
        PortalField("${copy.gold18kTitle} (₹ / g)", g18, { g18 = it }, true, "rate_18k_input")
        PortalField("${copy.gold9kTitle} (₹ / g)", g9, { g9 = it }, true, "rate_9k_input")
        PortalField("${copy.silverTitle} (₹ / g)", silver, { silver = it }, true, "rate_silver_input")
        PortalField("Rate Note (English)", noteEn, { noteEn = it }, false, "rate_note_en")
        PortalField("দৰৰ টোকা (Assamese)", noteAs, { noteAs = it }, false, "rate_note_as")

        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = {
                val r22 = g22.toDoubleOrNull() ?: return@Button
                val r18 = g18.toDoubleOrNull() ?: return@Button
                val r9 = g9.toDoubleOrNull() ?: return@Button
                val rs = silver.toDoubleOrNull() ?: return@Button
                onSave(r22, r18, r9, rs, noteEn, noteAs)
            },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = OnGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_rates_button")
        ) {
            if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), color = OnGold, strokeWidth = 2.dp)
            else Text(copy.saveRates, fontFamily = bodyFontFor(isAs), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CatalogueManagerTab(
    copy: LocalizedCopy,
    language: AppLanguage,
    items: List<CatalogueItem>,
    onAddClick: () -> Unit,
    onEditClick: (CatalogueItem) -> Unit,
    onDeleteClick: (CatalogueItem) -> Unit
) {
    val isAs = language == AppLanguage.AS
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = OnGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("owner_add_item_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(copy.addItem, fontFamily = bodyFontFor(isAs), fontWeight = FontWeight.Bold)
            }
        }
        items(items, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(0.8.dp, SlateOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    JewelleryPhoto(
                        item = item,
                        contentDescription = item.title(language),
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title(language),
                            fontFamily = bodyFontFor(isAs),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = WarmIvory,
                            maxLines = 1
                        )
                        Text(
                            text = "${item.purityEnum().shortTag} • ${formatGrams(item.weightGrams)} • ${item.categoryEnum().displayName(language)}",
                            fontSize = 11.5.sp,
                            color = ChampagneGold
                        )
                    }
                    IconButton(onClick = { onEditClick(item) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = copy.editItem, tint = ChampagneGold)
                    }
                    IconButton(onClick = { onDeleteClick(item) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = copy.deleteItem, tint = RubyAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowroomEditorTab(
    copy: LocalizedCopy,
    isAs: Boolean,
    storeInfo: StoreInfo,
    isBusy: Boolean,
    onSave: (StoreInfo) -> Unit
) {
    var addrEn by remember(storeInfo.addressEn) { mutableStateOf(storeInfo.addressEn) }
    var addrAs by remember(storeInfo.addressAs) { mutableStateOf(storeInfo.addressAs) }
    var hoursEn by remember(storeInfo.hoursEn) { mutableStateOf(storeInfo.hoursEn) }
    var hoursAs by remember(storeInfo.hoursAs) { mutableStateOf(storeInfo.hoursAs) }
    var phone by remember(storeInfo.phone) { mutableStateOf(storeInfo.phone) }
    var taglineEn by remember(storeInfo.taglineEn) { mutableStateOf(storeInfo.taglineEn) }
    var taglineAs by remember(storeInfo.taglineAs) { mutableStateOf(storeInfo.taglineAs) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PortalField("Assam Address (English)", addrEn, { addrEn = it }, false, "store_addr_en")
        PortalField("অসমৰ ঠিকনা (Assamese)", addrAs, { addrAs = it }, false, "store_addr_as")
        PortalField("Opening Hours (English)", hoursEn, { hoursEn = it }, false, "store_hours_en")
        PortalField("খোলা থকা সময় (Assamese)", hoursAs, { hoursAs = it }, false, "store_hours_as")
        PortalField("Phone Number", phone, { phone = it }, false, "store_phone")
        PortalField("Tagline (English)", taglineEn, { taglineEn = it }, false, "store_tag_en")
        PortalField("বাণী (Assamese)", taglineAs, { taglineAs = it }, false, "store_tag_as")

        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = {
                onSave(
                    storeInfo.copy(
                        addressEn = addrEn,
                        addressAs = addrAs,
                        hoursEn = hoursEn,
                        hoursAs = hoursAs,
                        phone = phone,
                        taglineEn = taglineEn,
                        taglineAs = taglineAs
                    )
                )
            },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = OnGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_showroom_button")
        ) {
            if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), color = OnGold, strokeWidth = 2.dp)
            else Text(copy.saveShowroom, fontFamily = bodyFontFor(isAs), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CatalogueItemEditorDialog(
    copy: LocalizedCopy,
    language: AppLanguage,
    initialItem: CatalogueItem,
    isNew: Boolean,
    isBusy: Boolean,
    onEncodePhoto: (android.net.Uri, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (CatalogueItem) -> Unit
) {
    val isAs = language == AppLanguage.AS
    var titleEn by remember { mutableStateOf(initialItem.titleEn) }
    var titleAs by remember { mutableStateOf(initialItem.titleAs) }
    var descEn by remember { mutableStateOf(initialItem.descriptionEn) }
    var descAs by remember { mutableStateOf(initialItem.descriptionAs) }
    var category by remember { mutableStateOf(initialItem.categoryEnum()) }
    var purity by remember { mutableStateOf(initialItem.purityEnum()) }
    var weight by remember { mutableStateOf(if (initialItem.weightGrams > 0) initialItem.weightGrams.toString() else "") }
    var making by remember { mutableStateOf(if (initialItem.makingCharge > 0) initialItem.makingCharge.toString() else "0") }
    var stone by remember { mutableStateOf(if (initialItem.stoneCharge > 0) initialItem.stoneCharge.toString() else "0") }
    var stoneDetailsEn by remember { mutableStateOf(initialItem.stoneDetailsEn) }
    var stoneDetailsAs by remember { mutableStateOf(initialItem.stoneDetailsAs) }
    var preset by remember { mutableStateOf(initialItem.imagePresetEnum()) }
    var imageData by remember { mutableStateOf(initialItem.imageData) }
    var featured by remember { mutableStateOf(initialItem.featured) }
    var available by remember { mutableStateOf(initialItem.available) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onEncodePhoto(uri) { encoded ->
                imageData = encoded
                preset = ImagePreset.CUSTOM
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text(
                text = if (isNew) copy.addItem else copy.editItem,
                fontFamily = displayFontFor(isAs),
                color = ChampagneGold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PortalField("Title (English)*", titleEn, { titleEn = it }, false, "item_title_en")
                PortalField("নাম (Assamese)*", titleAs, { titleAs = it }, false, "item_title_as")
                PortalField("Description (English)", descEn, { descEn = it }, false, "item_desc_en")
                PortalField("বিৱৰণ (Assamese)", descAs, { descAs = it }, false, "item_desc_as")

                Text(copy.purityLabel, fontSize = 12.sp, color = ChampagneGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MetalPurity.entries) { p ->
                        FilterChip(
                            selected = purity == p,
                            onClick = { purity = p },
                            label = { Text(p.shortTag, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }

                Text(if (isAs) "শ্ৰেণী" else "Category", fontSize = 12.sp, color = ChampagneGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(JewelleryCategory.entries) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.displayName(language), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }

                PortalField("Net Weight (grams)*", weight, { weight = it }, true, "item_weight")
                PortalField("Making Charge (₹)", making, { making = it }, true, "item_making")
                PortalField("Diamond / Stone Charge (₹)", stone, { stone = it }, true, "item_stone_charge")
                PortalField("Stone Details (EN)", stoneDetailsEn, { stoneDetailsEn = it }, false, "item_stone_en")
                PortalField("পাথৰৰ বিৱৰণ (AS)", stoneDetailsAs, { stoneDetailsAs = it }, false, "item_stone_as")

                // Photo Picker (Zero-permission Android Photo Picker) + Presets
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(copy.pickPhoto, fontFamily = bodyFontFor(isAs))
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ImagePreset.entries.filter { it != ImagePreset.CUSTOM }) { pr ->
                        FilterChip(
                            selected = preset == pr,
                            onClick = {
                                preset = pr
                                imageData = ""
                            },
                            label = { Text(pr.labelEn, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAs) "বিশেষ প্ৰদৰ্শন" else "Featured on Home", color = WarmIvory, fontSize = 13.sp)
                    Switch(
                        checked = featured,
                        onCheckedChange = { featured = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AntiqueGold)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAs) "গ্ৰাহকক দেখুৱাওক" else "Visible to Customers", color = WarmIvory, fontSize = 13.sp)
                    Switch(
                        checked = available,
                        onCheckedChange = { available = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weight.toDoubleOrNull() ?: 0.0
                    val mk = making.toDoubleOrNull() ?: 0.0
                    val st = stone.toDoubleOrNull() ?: 0.0
                    if (titleEn.isBlank() || titleAs.isBlank()) return@Button
                    onSave(
                        initialItem.copy(
                            titleEn = titleEn,
                            titleAs = titleAs,
                            descriptionEn = descEn,
                            descriptionAs = descAs,
                            category = category.name,
                            metalPurity = purity.name,
                            weightGrams = w,
                            makingCharge = mk,
                            stoneCharge = st,
                            stoneDetailsEn = stoneDetailsEn,
                            stoneDetailsAs = stoneDetailsAs,
                            imagePreset = preset.name,
                            imageData = imageData,
                            featured = featured,
                            available = available
                        )
                    )
                },
                enabled = !isBusy && titleEn.isNotBlank() && titleAs.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = OnGold)
            ) {
                Text(copy.saveItem, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(copy.cancel, color = SoftParchment)
            }
        }
    )
}

@Composable
private fun PortalField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean,
    tag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = !label.contains("Description") && !label.contains("বিৱৰণ"),
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        shape = RoundedCornerShape(12.dp),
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
            .testTag(tag)
    )
}
