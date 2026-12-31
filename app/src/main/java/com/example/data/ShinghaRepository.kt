package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

class ShinghaRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireOwnerUid(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Owner must sign in with Google before making changes.")
        return user.uid
    }

    suspend fun checkIsAdminDoc(uid: String): Boolean {
        if (uid.isBlank()) return false
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeMetalRates(): Flow<MetalRates?> =
        db.collection("metal_rates").document("current")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(MetalRates::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.GET, "metal_rates/current")
                throw error
            }

    fun observeCatalogue(includeUnavailable: Boolean): Flow<List<CatalogueItem>> {
        val query = if (includeUnavailable) {
            db.collection("catalogue")
        } else {
            // Matches firestore.rules allow list: if resource.data.available == true || isStoreOwner();
            db.collection("catalogue").whereEqualTo("available", true)
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(CatalogueItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "catalogue")
                throw error
            }
    }

    fun observeStoreInfo(): Flow<StoreInfo?> =
        db.collection("store_info").document("main")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(StoreInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.GET, "store_info/main")
                throw error
            }

    suspend fun saveMetalRates(
        gold22k: Double,
        gold18k: Double,
        gold9k: Double,
        silver: Double,
        noteEn: String,
        noteAs: String
    ): Result<Unit> {
        val docPath = "metal_rates/current"
        return try {
            val uid = requireOwnerUid()
            require(gold22k > 0 && gold22k <= 100000) { "22K rate must be between 1 and 100,000." }
            require(gold18k > 0 && gold18k <= 100000) { "18K rate must be between 1 and 100,000." }
            require(gold9k > 0 && gold9k <= 100000) { "9K rate must be between 1 and 100,000." }
            require(silver > 0 && silver <= 10000) { "Silver rate must be between 1 and 10,000." }

            val payload = mapOf(
                "gold22kPerGram" to gold22k,
                "gold18kPerGram" to gold18k,
                "gold9kPerGram" to gold9k,
                "silverPerGram" to silver,
                "makingNoteEn" to noteEn.trim().take(240),
                "makingNoteAs" to noteAs.trim().take(240),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCatalogueItem(item: CatalogueItem, isNew: Boolean): Result<Unit> {
        val safeId = if (isNew || item.id.isBlank()) {
            "item_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        } else {
            item.id
        }
        val docPath = "catalogue/$safeId"
        return try {
            val uid = requireOwnerUid()
            require(item.titleEn.isNotBlank()) { "English title is required." }
            require(item.titleAs.isNotBlank()) { "Assamese title is required." }
            require(item.weightGrams in 0.0..5000.0) { "Weight must be 0–5000g." }
            require(item.makingCharge in 0.0..2000000.0) { "Making charge out of bounds." }
            require(item.stoneCharge in 0.0..10000000.0) { "Stone charge out of bounds." }
            require(item.imageData.length <= 400000) { "Image is too large; choose a smaller photo." }

            val docRef = db.collection("catalogue").document(safeId)
            val baseMap = mutableMapOf<String, Any?>(
                "titleEn" to item.titleEn.trim().take(120),
                "titleAs" to item.titleAs.trim().take(120),
                "descriptionEn" to item.descriptionEn.trim().take(800),
                "descriptionAs" to item.descriptionAs.trim().take(800),
                "category" to item.categoryEnum().name,
                "metalPurity" to item.purityEnum().name,
                "weightGrams" to item.weightGrams,
                "makingCharge" to item.makingCharge,
                "stoneCharge" to item.stoneCharge,
                "stoneDetailsEn" to item.stoneDetailsEn.trim().take(200),
                "stoneDetailsAs" to item.stoneDetailsAs.trim().take(200),
                "imagePreset" to item.imagePresetEnum().name,
                "imageData" to item.imageData.takeIf { it.isNotBlank() },
                "featured" to item.featured,
                "available" to item.available,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (isNew || item.id.isBlank() || item.createdAt == null) {
                baseMap["ownerUid"] = uid
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                val cleanPayload = baseMap.filterValues { it != null }.mapValues { it.value!! }
                docRef.set(cleanPayload).await()
            } else {
                // Partial update preserving immutable ownerUid & createdAt
                val cleanUpdate = baseMap.filterValues { it != null }.mapValues { it.value!! }
                docRef.update(cleanUpdate).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogueItem(itemId: String): Result<Unit> {
        val docPath = "catalogue/$itemId"
        return try {
            requireOwnerUid()
            require(itemId.isNotBlank()) { "Item ID must not be blank." }
            db.collection("catalogue").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveStoreInfo(info: StoreInfo): Result<Unit> {
        val docPath = "store_info/main"
        return try {
            val uid = requireOwnerUid()
            val payload = mapOf(
                "nameEn" to info.nameEn.trim().ifBlank { "Shingha Jewellery" }.take(80),
                "nameAs" to info.nameAs.trim().ifBlank { "সিংহ জুৱেলৰী" }.take(80),
                "establishedYear" to info.establishedYear.coerceIn(1800L, 2100L),
                "addressEn" to info.addressEn.trim().take(300),
                "addressAs" to info.addressAs.trim().take(300),
                "hoursEn" to info.hoursEn.trim().take(160),
                "hoursAs" to info.hoursAs.trim().take(160),
                "phone" to info.phone.trim().take(40),
                "taglineEn" to info.taglineEn.trim().take(300),
                "taglineAs" to info.taglineAs.trim().take(300),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterCollectionToCloud(): Result<Unit> {
        return try {
            val uid = requireOwnerUid()
            val rates = HeritageDefaults.defaultRates
            saveMetalRates(
                gold22k = rates.gold22kPerGram,
                gold18k = rates.gold18kPerGram,
                gold9k = rates.gold9kPerGram,
                silver = rates.silverPerGram,
                noteEn = rates.makingNoteEn,
                noteAs = rates.makingNoteAs
            ).getOrThrow()

            saveStoreInfo(HeritageDefaults.defaultStoreInfo).getOrThrow()

            for (item in HeritageDefaults.starterItems) {
                val docRef = db.collection("catalogue").document(item.id)
                val payload = mapOf(
                    "titleEn" to item.titleEn,
                    "titleAs" to item.titleAs,
                    "descriptionEn" to item.descriptionEn,
                    "descriptionAs" to item.descriptionAs,
                    "category" to item.category,
                    "metalPurity" to item.metalPurity,
                    "weightGrams" to item.weightGrams,
                    "makingCharge" to item.makingCharge,
                    "stoneCharge" to item.stoneCharge,
                    "stoneDetailsEn" to item.stoneDetailsEn,
                    "stoneDetailsAs" to item.stoneDetailsAs,
                    "imagePreset" to item.imagePreset,
                    "featured" to item.featured,
                    "available" to item.available,
                    "ownerUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }

    suspend fun encodePickedImageToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalStateException("Unable to read image."))
                val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: return@withContext Result.failure(IllegalStateException("Unsupported image format."))
                val maxDim = 640f
                val scale = minOf(maxDim / original.width, maxDim / original.height, 1f)
                val targetW = (original.width * scale).toInt().coerceAtLeast(1)
                val targetH = (original.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(original, targetW, targetH, true)
                var quality = 80
                val out = ByteArrayOutputStream()
                do {
                    out.reset()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    quality -= 10
                } while (out.size() > 180_000 && quality >= 30)
                val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (scaled !== original) scaled.recycle()
                original.recycle()
                Result.success("data:image/jpeg;base64,$base64")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
