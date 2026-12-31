package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.PreferencesStore
import com.example.data.ShinghaRepository
import com.example.ui.JewelleryViewModel
import com.example.ui.components.BrandTopBar
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.CatalogueScreen
import com.example.ui.screens.HomeRatesScreen
import com.example.ui.screens.ItemDetailSheet
import com.example.ui.screens.OwnerPortalScreen
import com.example.ui.screens.ShowroomScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ShinghaJewelleryTheme
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.bodyFontFor
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home),
    CATALOGUE(Icons.Filled.Diamond, Icons.Outlined.Diamond),
    BUDGET(Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    SHOWROOM(Icons.Filled.Storefront, Icons.Outlined.Storefront)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShinghaJewelleryTheme {
                ShinghaApp()
            }
        }
    }
}

@Composable
private fun ShinghaApp() {
    val vm: JewelleryViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                JewelleryViewModel(
                    repository = ShinghaRepository(db),
                    preferences = PreferencesStore(app)
                )
            }
        }
    )

    val language by vm.language.collectAsStateWithLifecycle()
    val copy = remember(language) { stringsFor(language) }
    val isAs = language == AppLanguage.AS

    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val isOwner by vm.isStoreOwner.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val rates by vm.metalRates.collectAsStateWithLifecycle()
    val items by vm.catalogueItems.collectAsStateWithLifecycle()
    val storeInfo by vm.storeInfo.collectAsStateWithLifecycle()
    val budgetAmount by vm.budgetAmount.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedPurity by vm.selectedPurity.collectAsStateWithLifecycle()
    val usingPreviewRates by vm.usingPreviewRates.collectAsStateWithLifecycle()
    val usingPreviewCatalogue by vm.usingPreviewCatalogue.collectAsStateWithLifecycle()
    val bannerMessage by vm.bannerMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showOwnerPortal by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<CatalogueItem?>(null) }
    var itemToEditInPortal by remember { mutableStateOf<CatalogueItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    fun tabLabel(tab: AppTab): String = when (tab) {
        AppTab.HOME -> copy.navHome
        AppTab.CATALOGUE -> copy.navCatalogue
        AppTab.BUDGET -> copy.navBudget
        AppTab.SHOWROOM -> copy.navShowroom
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (!showOwnerPortal) {
                    BrandTopBar(
                        copy = copy,
                        language = language,
                        isOwner = isOwner,
                        onToggleLanguage = vm::toggleLanguage,
                        onOpenOwnerPortal = {
                            itemToEditInPortal = null
                            showOwnerPortal = true
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail && !showOwnerPortal) {
                    NavigationBar(containerColor = SlateSurface) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        fontFamily = bodyFontFor(isAs),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = MutedStone,
                                    unselectedTextColor = MutedStone
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (showOwnerPortal) {
                OwnerPortalScreen(
                    copy = copy,
                    language = language,
                    currentUser = currentUser,
                    isOwner = isOwner,
                    isBusy = isBusy,
                    rates = rates,
                    items = items,
                    storeInfo = storeInfo,
                    usingPreviewData = usingPreviewRates || usingPreviewCatalogue,
                    initialEditingItem = itemToEditInPortal,
                    onBack = {
                        itemToEditInPortal = null
                        showOwnerPortal = false
                    },
                    onShowMessage = vm::publishMessage,
                    onSaveRates = vm::saveRates,
                    onSaveItem = vm::saveItem,
                    onDeleteItem = { id -> vm.deleteItem(id) },
                    onSaveStoreInfo = vm::saveStoreInfo,
                    onSeedStarterCollection = vm::seedStarterCollection,
                    onEncodePhoto = { uri, cb -> vm.encodePhoto(context, uri, cb) },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = SlateSurface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            fontFamily = bodyFontFor(isAs)
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = GoldContainer,
                                        unselectedIconColor = MutedStone,
                                        unselectedTextColor = MutedStone
                                    )
                                )
                            }
                        }
                    }

                    when (currentTab) {
                        AppTab.HOME -> HomeRatesScreen(
                            copy = copy,
                            language = language,
                            rates = rates,
                            items = items,
                            storeInfo = storeInfo,
                            isPreviewRates = usingPreviewRates,
                            onItemClick = { selectedItem = it },
                            onViewAllClick = { currentTab = AppTab.CATALOGUE },
                            onBudgetClick = { currentTab = AppTab.BUDGET },
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.CATALOGUE -> CatalogueScreen(
                            copy = copy,
                            language = language,
                            rates = rates,
                            items = items,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            selectedPurity = selectedPurity,
                            onSearchChange = vm::updateSearchQuery,
                            onCategorySelect = vm::selectCategory,
                            onPuritySelect = vm::selectPurity,
                            onResetFilters = vm::resetFilters,
                            onItemClick = { selectedItem = it },
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.BUDGET -> BudgetScreen(
                            copy = copy,
                            language = language,
                            rates = rates,
                            items = items,
                            budgetAmount = budgetAmount,
                            onBudgetChange = vm::updateBudget,
                            onItemClick = { selectedItem = it },
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.SHOWROOM -> ShowroomScreen(
                            copy = copy,
                            language = language,
                            storeInfo = storeInfo,
                            isOwner = isOwner,
                            onOpenOwnerPortal = {
                                itemToEditInPortal = null
                                showOwnerPortal = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    val activeItem = selectedItem
    if (activeItem != null) {
        ItemDetailSheet(
            item = activeItem,
            rates = rates,
            copy = copy,
            language = language,
            isOwner = isOwner,
            onDismiss = { selectedItem = null },
            onEditItem = { item ->
                selectedItem = null
                itemToEditInPortal = item
                showOwnerPortal = true
            },
            onDeleteItem = { item ->
                vm.deleteItem(item.id) { selectedItem = null }
            }
        )
    }
}
