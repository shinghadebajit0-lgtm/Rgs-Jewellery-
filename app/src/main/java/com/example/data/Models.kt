package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "EN"),
    AS("AS", "অসমীয়া");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class JewelleryCategory(val labelEn: String, val labelAs: String) {
    BRIDAL("Bridal", "কইনাৰ ছেট"),
    NECKLACE("Necklace", "হাৰ"),
    DIAMOND("Diamond", "হীৰা"),
    BANGLES("Bangles", "খাৰু / গামখাৰু"),
    EARRINGS("Earrings", "কাণফুলি"),
    RINGS("Rings", "আঙঠি"),
    SILVER("Silver", "ৰূপ"),
    STONES("Precious Stones", "বহুমূলীয়া পাথৰ");

    companion object {
        fun fromRaw(raw: String?): JewelleryCategory =
            entries.firstOrNull { it.name == raw } ?: NECKLACE
    }
}

enum class MetalPurity(val labelEn: String, val labelAs: String, val shortTag: String) {
    GOLD_22K("22K Gold (916)", "২২ কেৰেট সোণ (৯১৬)", "22K"),
    GOLD_18K("18K Gold (750)", "১৮ কেৰেট সোণ (৭৫০)", "18K"),
    GOLD_9K("9K Gold (375)", "৯ কেৰেট সোণ (৩৭৫)", "9K"),
    SILVER("Fine Silver", "বিশুদ্ধ ৰূপ", "Silver");

    companion object {
        fun fromRaw(raw: String?): MetalPurity =
            entries.firstOrNull { it.name == raw } ?: GOLD_22K
    }
}

enum class ImagePreset(val labelEn: String, val labelAs: String) {
    HERO("Bridal Suite", "কইনাৰ ছেট"),
    GOLD_NECKLACE("Gold Golpota", "সোণৰ গলপতা"),
    DIAMOND_SET("Diamond Set", "হীৰাৰ ছেট"),
    BANGLES_SILVER("Gamkharu & Silver", "গামখাৰু ও ৰূপ"),
    CUSTOM("Custom Photo", "নিজা ফটো");

    companion object {
        fun fromRaw(raw: String?): ImagePreset =
            entries.firstOrNull { it.name == raw } ?: GOLD_NECKLACE
    }
}

@Keep
@IgnoreExtraProperties
data class MetalRates(
    val gold22kPerGram: Double = 7650.0,
    val gold18kPerGram: Double = 6260.0,
    val gold9kPerGram: Double = 3130.0,
    val silverPerGram: Double = 98.0,
    val makingNoteEn: String = "Rates exclude making charges & 3% GST.",
    val makingNoteAs: String = "দৰত গঢ়ণি খৰচ আৰু ৩% জিএছটি অন্তৰ্ভুক্ত নহয়।",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogueItem(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleAs: String = "",
    val descriptionEn: String = "",
    val descriptionAs: String = "",
    val category: String = JewelleryCategory.NECKLACE.name,
    val metalPurity: String = MetalPurity.GOLD_22K.name,
    val weightGrams: Double = 0.0,
    val makingCharge: Double = 0.0,
    val stoneCharge: Double = 0.0,
    val stoneDetailsEn: String = "",
    val stoneDetailsAs: String = "",
    val imagePreset: String = ImagePreset.GOLD_NECKLACE.name,
    val imageData: String = "",
    val featured: Boolean = false,
    val available: Boolean = true,
    val ownerUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): JewelleryCategory = JewelleryCategory.fromRaw(category)
    fun purityEnum(): MetalPurity = MetalPurity.fromRaw(metalPurity)
    fun imagePresetEnum(): ImagePreset = ImagePreset.fromRaw(imagePreset)
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.AS && titleAs.isNotBlank()) titleAs else titleEn
    fun description(lang: AppLanguage): String =
        if (lang == AppLanguage.AS && descriptionAs.isNotBlank()) descriptionAs else descriptionEn
    fun stoneDetails(lang: AppLanguage): String =
        if (lang == AppLanguage.AS && stoneDetailsAs.isNotBlank()) stoneDetailsAs else stoneDetailsEn
}

@Keep
@IgnoreExtraProperties
data class StoreInfo(
    val nameEn: String = "Shingha Jewellery",
    val nameAs: String = "সিংহ জুৱেলৰী",
    val establishedYear: Long = 1925L,
    val addressEn: String = "Main Road, Fancy Bazar, Guwahati, Assam – 781001",
    val addressAs: String = "মেইন ৰোড, ফেন্সী বজাৰ, গুৱাহাটী, অসম – ৭৮১০০১",
    val hoursEn: String = "Mon – Sat: 10:30 AM – 8:00 PM (Sun Closed)",
    val hoursAs: String = "সোম – শনি: পুৱা ১০:৩০ – নিশা ৮:০০ (দেওবাৰ বন্ধ)",
    val phone: String = "+91 361 254 1925",
    val taglineEn: String = "Finest quality gold, silver, and diamond jewellery with precious gemstones since 1925.",
    val taglineAs: String = "আমাৰ ইয়াত সৰ্বোত্তম গুণৰ সোণ, ৰূপ আৰু হীৰাৰ অলংকাৰৰ সৈতে বহুমূলীয়া পাথৰ পোৱা যায়।",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPreference(
    val userId: String = "",
    val language: String = AppLanguage.EN.code,
    val savedBudget: Double = 75000.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class PriceBreakdown(
    val ratePerGram: Double,
    val metalValue: Double,
    val makingCharge: Double,
    val stoneCharge: Double,
    val totalEstimate: Double
)

fun ratePerGramFor(purity: MetalPurity, rates: MetalRates): Double = when (purity) {
    MetalPurity.GOLD_22K -> rates.gold22kPerGram
    MetalPurity.GOLD_18K -> rates.gold18kPerGram
    MetalPurity.GOLD_9K -> rates.gold9kPerGram
    MetalPurity.SILVER -> rates.silverPerGram
}

fun estimatePrice(item: CatalogueItem, rates: MetalRates): PriceBreakdown {
    val rate = ratePerGramFor(item.purityEnum(), rates)
    val metal = item.weightGrams * rate
    val total = metal + item.makingCharge + item.stoneCharge
    return PriceBreakdown(
        ratePerGram = rate,
        metalValue = metal,
        makingCharge = item.makingCharge,
        stoneCharge = item.stoneCharge,
        totalEstimate = total
    )
}

object HeritageDefaults {
    const val OWNER_EMAIL = "shinghadebajit0@gmail.com"

    val defaultRates = MetalRates(
        gold22kPerGram = 7650.0,
        gold18kPerGram = 6260.0,
        gold9kPerGram = 3130.0,
        silverPerGram = 98.0,
        makingNoteEn = "Indicative showroom rates; making charges & 3% GST extra.",
        makingNoteAs = "শ্ব'ৰূমৰ নিৰ্ধাৰিত দৰ; গঢ়ণি খৰচ আৰু ৩% জিএছটি অতিৰিক্ত।"
    )

    val defaultStoreInfo = StoreInfo()

    val starterItems: List<CatalogueItem> = listOf(
        CatalogueItem(
            id = "heritage_bridal_suite",
            titleEn = "Royal Assamese Bridal Suite",
            titleAs = "ৰাজকীয় অসমীয়া কইনাৰ ছেট",
            descriptionEn = "Signature heritage 22K gold bridal necklace paired with delicate solitaire diamond drop earrings. Hand-finished by Assam master artisans.",
            descriptionAs = "অসমৰ দক্ষ কাৰিকৰৰ হাতে গঢ়া ২২ কেৰেট সোণৰ কইনাৰ হাৰ আৰু হীৰাৰ কাণফুলিৰ অনন্য ছেট।",
            category = JewelleryCategory.BRIDAL.name,
            metalPurity = MetalPurity.GOLD_22K.name,
            weightGrams = 54.0,
            makingCharge = 28500.0,
            stoneCharge = 14000.0,
            stoneDetailsEn = "Natural diamond accents",
            stoneDetailsAs = "প্ৰাকৃতিক হীৰা জৰিত",
            imagePreset = ImagePreset.HERO.name,
            featured = true,
            available = true
        ),
        CatalogueItem(
            id = "golpota_filigree",
            titleEn = "Golpota & Dugdugi Gold Haar",
            titleAs = "গলপতা আৰু দুগদুগি সোণৰ হাৰ",
            descriptionEn = "Classic Assamese bridal Golpota necklace featuring intricate filigree granulation and subtle ruby accents in 916 hallmark gold.",
            descriptionAs = "৯১৬ হলমাৰ্ক সোণত সূক্ষ্ম ফুল-পতা কাৰুকাৰ্য আৰু ৰুবী পাথৰৰ সৈতে পৰম্পৰাগত অসমীয়া গলপতা হাৰ।",
            category = JewelleryCategory.NECKLACE.name,
            metalPurity = MetalPurity.GOLD_22K.name,
            weightGrams = 32.5,
            makingCharge = 17500.0,
            stoneCharge = 4500.0,
            stoneDetailsEn = "Selected crimson rubies",
            stoneDetailsAs = "বাছনি কৰা ৰঙা ৰুবী পাথৰ",
            imagePreset = ImagePreset.GOLD_NECKLACE.name,
            featured = true,
            available = true
        ),
        CatalogueItem(
            id = "diamond_halo_set",
            titleEn = "Celestial Diamond Pendant Set",
            titleAs = "উজ্জ্বল হীৰাৰ পেনডেণ্ট ছেট",
            descriptionEn = "Certified natural diamond halo necklace with matching studs crafted in 18K rose and yellow gold.",
            descriptionAs = "১৮ কেৰেট সোণত নিৰ্মিত প্ৰমাণিত প্ৰাকৃতিক হীৰাৰ পেনডেণ্ট আৰু যোৰা কাণফুলিৰ ছেট।",
            category = JewelleryCategory.DIAMOND.name,
            metalPurity = MetalPurity.GOLD_18K.name,
            weightGrams = 11.8,
            makingCharge = 9800.0,
            stoneCharge = 68000.0,
            stoneDetailsEn = "0.95 ct IJ-VS certified diamonds",
            stoneDetailsAs = "০.৯৫ কেৰেট প্ৰমাণিত হীৰা",
            imagePreset = ImagePreset.DIAMOND_SET.name,
            featured = true,
            available = true
        ),
        CatalogueItem(
            id = "gamkharu_pair",
            titleEn = "Heritage Carved Gamkharu Pair",
            titleAs = "পৰম্পৰাগত গামখাৰু যোৰ",
            descriptionEn = "Iconic wide Assamese Gamkharu bangles deeply embossed with traditional floral motifs in lustrous 22K gold.",
            descriptionAs = "উজ্জ্বল ২২ কেৰেট সোণত পৰম্পৰাগত ফুলৰ কাৰুকাৰ্যৰে গঢ়া অসমীয়া গামখাৰু যোৰ।",
            category = JewelleryCategory.BANGLES.name,
            metalPurity = MetalPurity.GOLD_22K.name,
            weightGrams = 24.0,
            makingCharge = 13200.0,
            stoneCharge = 0.0,
            stoneDetailsEn = "Pure BIS 916 gold",
            stoneDetailsAs = "বিশুদ্ধ বিআইএছ ৯১৬ সোণ",
            imagePreset = ImagePreset.BANGLES_SILVER.name,
            featured = false,
            available = true
        ),
        CatalogueItem(
            id = "everyday_9k_ring",
            titleEn = "Minimalist 9K Solitaire Ring",
            titleAs = "৯ কেৰেট দৈনন্দিন হীৰাৰ আঙঠি",
            descriptionEn = "Lightweight, durable 9K hallmarked gold ring suited for everyday elegance and thoughtful gifting.",
            descriptionAs = "দৈনন্দিন ব্যৱহাৰ আৰু উপহাৰৰ বাবে উপযোগী লঘু আৰু টেকসই ৯ কেৰেট হলমাৰ্ক সোণৰ আঙঠি।",
            category = JewelleryCategory.RINGS.name,
            metalPurity = MetalPurity.GOLD_9K.name,
            weightGrams = 3.6,
            makingCharge = 2800.0,
            stoneCharge = 9500.0,
            stoneDetailsEn = "0.14 ct natural diamond",
            stoneDetailsAs = "০.১৪ কেৰেট প্ৰাকৃতিক হীৰা",
            imagePreset = ImagePreset.DIAMOND_SET.name,
            featured = false,
            available = true
        ),
        CatalogueItem(
            id = "silver_temple_anklet",
            titleEn = "925 Silver Anklets & Heritage Coin",
            titleAs = "৯২৫ ৰূপৰ নূপুৰ আৰু স্মাৰক মুদ্ৰা",
            descriptionEn = "Finely sculpted sterling silver anklets paired with an auspicious silver coin ideal for Bihu and weddings.",
            descriptionAs = "বিহু আৰু বিবাহৰ বাবে শুভ ৯২৫ বিশুদ্ধ ৰূপৰ নূপুৰ আৰু স্মাৰক মুদ্ৰা।",
            category = JewelleryCategory.SILVER.name,
            metalPurity = MetalPurity.SILVER.name,
            weightGrams = 85.0,
            makingCharge = 2400.0,
            stoneCharge = 0.0,
            stoneDetailsEn = "925 Sterling Silver",
            stoneDetailsAs = "৯২৫ বিশুদ্ধ ৰূপ",
            imagePreset = ImagePreset.BANGLES_SILVER.name,
            featured = false,
            available = true
        )
    )
}
