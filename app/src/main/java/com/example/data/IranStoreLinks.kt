package com.example.data

import android.net.Uri
import com.example.data.model.StoreOffer

data class QuickStoreLink(
    val storeName: String,
    val subtitle: String,
    val url: String
)

object IranStoreLinks {
    private val trustedStoreDomains = listOf(
        "digikala.com",
        "torob.com",
        "technolife.ir",
        "technolife.com",
        "emalls.ir",
        "mobile.ir",
        "19kala.com",
        "kalatik.com",
        "darsoo.com",
        "lipak.com",
        "mobit.ir",
        "hamrahtel.com",
        "gooshi.online",
        "meghdadit.com",
        "zitro.ir"
    )

    fun sanitizeStoreUrl(rawUrl: String?, fallbackStoreName: String, modelName: String): String {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            val host = runCatching { Uri.parse(trimmed).host?.lowercase().orEmpty() }.getOrDefault("")
            if (trustedStoreDomains.any { domain -> host == domain || host.endsWith(".$domain") }) {
                return trimmed
            }
        }
        return buildDirectSearchUrl(fallbackStoreName, modelName)
    }

    fun buildDirectSearchUrl(storeName: String, modelName: String): String {
        val encoded = Uri.encode(modelName.trim())
        val lower = storeName.lowercase()
        return when {
            lower.contains("دیجی") || lower.contains("digikala") ->
                "https://www.digikala.com/search/category-mobile-phone/?q=$encoded"
            lower.contains("تکنولایف") || lower.contains("technolife") ->
                "https://www.technolife.ir/product/list/search?keywords=$encoded"
            lower.contains("ایمالز") || lower.contains("emalls") ->
                "https://emalls.ir/Search/?kw=$encoded"
            lower.contains("موبایل") || lower.contains("mobile.ir") ->
                "https://www.mobile.ir/phones/search.aspx?terms=$encoded"
            else ->
                "https://torob.com/search/?query=$encoded"
        }
    }

    fun quickLinksForModel(modelName: String): List<QuickStoreLink> {
        val encoded = Uri.encode(modelName.trim())
        return listOf(
            QuickStoreLink(
                storeName = "ترب",
                subtitle = "مقایسه قیمت فروشندگان",
                url = "https://torob.com/search/?query=$encoded"
            ),
            QuickStoreLink(
                storeName = "دیجی‌کالا",
                subtitle = "خرید با گارانتی",
                url = "https://www.digikala.com/search/category-mobile-phone/?q=$encoded"
            ),
            QuickStoreLink(
                storeName = "تکنولایف",
                subtitle = "تخصصی موبایل",
                url = "https://www.technolife.ir/product/list/search?keywords=$encoded"
            ),
            QuickStoreLink(
                storeName = "ایمالز",
                subtitle = "استعلام بازار",
                url = "https://emalls.ir/Search/?kw=$encoded"
            ),
            QuickStoreLink(
                storeName = "موبایل.آی‌آر",
                subtitle = "فروشندگان و مشخصات",
                url = "https://www.mobile.ir/phones/search.aspx?terms=$encoded"
            )
        )
    }

    fun enrichOffers(rawOffers: List<StoreOffer>, modelName: String): List<StoreOffer> {
        if (rawOffers.isEmpty()) {
            return listOf(
                StoreOffer(
                    storeName = "ترب (استعلام زنده)",
                    variant = "همه ظرفیت‌ها",
                    priceToman = "مشاهده قیمت لحظه‌ای",
                    warrantyNote = "مقایسه فروشندگان معتبر ایران",
                    url = buildDirectSearchUrl("torob", modelName)
                ),
                StoreOffer(
                    storeName = "دیجی‌کالا",
                    variant = "نسخه رجیستر شده",
                    priceToman = "مشاهده قیمت لحظه‌ای",
                    warrantyNote = "گارانتی ۱۸ ماهه شرکتی",
                    url = buildDirectSearchUrl("digikala", modelName)
                ),
                StoreOffer(
                    storeName = "تکنولایف",
                    variant = "نسخه رجیستر شده",
                    priceToman = "مشاهده قیمت لحظه‌ای",
                    warrantyNote = "ارسال سریع با گارانتی معتبر",
                    url = buildDirectSearchUrl("technolife", modelName)
                )
            )
        }
        return rawOffers.map { offer ->
            offer.copy(
                url = sanitizeStoreUrl(offer.url, offer.storeName, modelName)
            )
        }
    }
}
