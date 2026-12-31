package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CatalogueItem
import com.example.data.HeritageDefaults
import com.example.data.JewelleryCategory
import com.example.data.MetalPurity
import com.example.data.MetalRates
import com.example.data.PreferencesStore
import com.example.data.ShinghaRepository
import com.example.data.StoreInfo
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class JewelleryViewModel(
    private val repository: ShinghaRepository,
    private val preferences: PreferencesStore
) : ViewModel() {

    private val auth = Firebase.auth

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isAdminDoc = MutableStateFlow(false)

    private val _isStoreOwner = MutableStateFlow(false)
    val isStoreOwner: StateFlow<Boolean> = _isStoreOwner.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<JewelleryCategory?>(null)
    val selectedCategory: StateFlow<JewelleryCategory?> = _selectedCategory.asStateFlow()

    private val _selectedPurity = MutableStateFlow<MetalPurity?>(null)
    val selectedPurity: StateFlow<MetalPurity?> = _selectedPurity.asStateFlow()

    private val _usingPreviewRates = MutableStateFlow(true)
    val usingPreviewRates: StateFlow<Boolean> = _usingPreviewRates.asStateFlow()

    private val _usingPreviewCatalogue = MutableStateFlow(true)
    val usingPreviewCatalogue: StateFlow<Boolean> = _usingPreviewCatalogue.asStateFlow()

    val language: StateFlow<AppLanguage> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.EN)

    val budgetAmount: StateFlow<Double> = preferences.lastBudgetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 75000.0)

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        refreshOwnerStatus(user)
    }

    init {
        auth.addAuthStateListener(authListener)
        refreshOwnerStatus(auth.currentUser)
    }

    private fun refreshOwnerStatus(user: FirebaseUser?) {
        if (user == null) {
            _isAdminDoc.value = false
            _isStoreOwner.value = false
            return
        }
        val emailMatch = user.isEmailVerified &&
            user.email?.equals(HeritageDefaults.OWNER_EMAIL, ignoreCase = true) == true
        _isStoreOwner.value = emailMatch || _isAdminDoc.value
        viewModelScope.launch {
            val isAdmin = repository.checkIsAdminDoc(user.uid)
            _isAdminDoc.value = isAdmin
            _isStoreOwner.value = emailMatch || isAdmin
        }
    }

    val metalRates: StateFlow<MetalRates> = repository.observeMetalRates()
        .map { remote ->
            if (remote != null) {
                _usingPreviewRates.value = false
                remote
            } else {
                _usingPreviewRates.value = true
                HeritageDefaults.defaultRates
            }
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Falling back to preview rates", fsError ?: error)
            _usingPreviewRates.value = true
            emit(HeritageDefaults.defaultRates)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), HeritageDefaults.defaultRates)

    val catalogueItems: StateFlow<List<CatalogueItem>> = isStoreOwner
        .flatMapLatest { owner ->
            repository.observeCatalogue(includeUnavailable = owner)
        }
        .map { remoteList ->
            if (remoteList.isNotEmpty()) {
                _usingPreviewCatalogue.value = false
                remoteList
            } else {
                _usingPreviewCatalogue.value = true
                HeritageDefaults.starterItems
            }
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Falling back to starter catalogue preview", fsError ?: error)
            _usingPreviewCatalogue.value = true
            emit(HeritageDefaults.starterItems)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), HeritageDefaults.starterItems)

    val storeInfo: StateFlow<StoreInfo> = repository.observeStoreInfo()
        .map { it ?: HeritageDefaults.defaultStoreInfo }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Falling back to default Assam store info", fsError ?: error)
            emit(HeritageDefaults.defaultStoreInfo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), HeritageDefaults.defaultStoreInfo)

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.EN) AppLanguage.AS else AppLanguage.EN
        viewModelScope.launch { preferences.setLanguage(next) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { preferences.setLanguage(lang) }
    }

    fun updateBudget(value: Double) {
        viewModelScope.launch { preferences.setLastBudget(value) }
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun selectCategory(category: JewelleryCategory?) {
        _selectedCategory.value = category
    }

    fun selectPurity(purity: MetalPurity?) {
        _selectedPurity.value = purity
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedPurity.value = null
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun publishMessage(msg: String) {
        _bannerMessage.value = msg
    }

    fun saveRates(
        gold22k: Double,
        gold18k: Double,
        gold9k: Double,
        silver: Double,
        noteEn: String,
        noteAs: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveMetalRates(gold22k, gold18k, gold9k, silver, noteEn, noteAs)
            _isBusy.value = false
            _bannerMessage.value = result.fold(
                onSuccess = {
                    if (language.value == AppLanguage.AS) "লাইভ দৰ সফলতাৰে আপডেট কৰা হৈছে।" else "Live rates published successfully."
                },
                onFailure = { e -> e.localizedMessage ?: "Failed to update rates." }
            )
        }
    }

    fun saveItem(item: CatalogueItem, isNew: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveCatalogueItem(item, isNew)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _bannerMessage.value = if (language.value == AppLanguage.AS) {
                        "সামগ্ৰী সফলতাৰে সংৰক্ষণ কৰা হৈছে।"
                    } else {
                        "Catalogue item saved."
                    }
                    onSuccess()
                },
                onFailure = { e ->
                    _bannerMessage.value = e.localizedMessage ?: "Failed to save item."
                }
            )
        }
    }

    fun deleteItem(itemId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteCatalogueItem(itemId)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _bannerMessage.value = if (language.value == AppLanguage.AS) {
                        "সামগ্ৰী আঁতৰোৱা হৈছে।"
                    } else {
                        "Item removed from catalogue."
                    }
                    onSuccess()
                },
                onFailure = { e ->
                    _bannerMessage.value = e.localizedMessage ?: "Failed to delete item."
                }
            )
        }
    }

    fun saveStoreInfo(info: StoreInfo) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveStoreInfo(info)
            _isBusy.value = false
            _bannerMessage.value = result.fold(
                onSuccess = {
                    if (language.value == AppLanguage.AS) "শ্ব'ৰূমৰ তথ্য আপডেট কৰা হৈছে।" else "Showroom details updated."
                },
                onFailure = { e -> e.localizedMessage ?: "Failed to save showroom info." }
            )
        }
    }

    fun seedStarterCollection() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.seedStarterCollectionToCloud()
            _isBusy.value = false
            _bannerMessage.value = result.fold(
                onSuccess = {
                    if (language.value == AppLanguage.AS) "প্ৰাৰম্ভিক সংগ্ৰহ ক্লাউডত প্ৰকাশ কৰা হৈছে।" else "Starter collection published to cloud."
                },
                onFailure = { e -> e.localizedMessage ?: "Failed to publish starter collection." }
            )
        }
    }

    fun encodePhoto(context: Context, uri: Uri, onReady: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.encodePickedImageToBase64(context, uri)
            _isBusy.value = false
            result.fold(
                onSuccess = onReady,
                onFailure = { e ->
                    _bannerMessage.value = e.localizedMessage ?: "Failed to load selected photo."
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
    }

    private companion object {
        const val TAG = "JewelleryVM"
    }
}
