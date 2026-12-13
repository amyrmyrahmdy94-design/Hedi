package com.example.data.price

import com.example.data.local.TrackedProductEntity
import com.example.data.model.PriceReliability
import com.example.data.model.ProductCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class PriceSyncResult {
    data class Success(val updatedProducts: List<TrackedProductEntity>, val changedCount: Int) : PriceSyncResult()
    data class NotConfigured(val messageFa: String) : PriceSyncResult()
    data class Error(val messageFa: String) : PriceSyncResult()
}

/**
 * Clean, honest price data layer for the Iranian Product Price Explorer ("با پولم چی می‌تونم بخرم؟").
 *
 * - Provides clearly labeled OFFLINE ESTIMATED price ranges so the feature works out of the box without
 *   unauthorized scraping or claiming fake live market prices.
 * - Supports connecting an authorized HTTPS backend proxy (e.g., an authorized partner/backend endpoint
 *   wrapping permitted Torob/Emalls or store feeds) when configured by the user in Settings.
 */
class PriceDataService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun defaultEstimatedCatalog(nowMillis: Long = System.currentTimeMillis()): List<TrackedProductEntity> {
        val source = "برآورد تقریبی بازار ایران (قابل ویرایش)"
        val rel = PriceReliability.ESTIMATED_LOCAL.name
        return listOf(
            // خوراکی
            TrackedProductEntity(
                name = "قهوه اسپرسو یا لاته کافه",
                categoryKey = ProductCategory.FOOD.key,
                minPriceToman = 110_000L,
                maxPriceToman = 190_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "پیتزا دونفره رستورانی",
                categoryKey = ProductCategory.FOOD.key,
                minPriceToman = 380_000L,
                maxPriceToman = 680_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "سبد خواربار هفتگی (میوه، لبنیات و نان)",
                categoryKey = ProductCategory.FOOD.key,
                minPriceToman = 1_200_000L,
                maxPriceToman = 2_200_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "یک کیلوگرم پسته اکبری درجه یک",
                categoryKey = ProductCategory.FOOD.key,
                minPriceToman = 950_000L,
                maxPriceToman = 1_450_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // پوشاک
            TrackedProductEntity(
                name = "تی‌شرت نخی روزمره",
                categoryKey = ProductCategory.CLOTHING.key,
                minPriceToman = 450_000L,
                maxPriceToman = 950_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "کفش کتانی روزمره باکیفیت",
                categoryKey = ProductCategory.CLOTHING.key,
                minPriceToman = 2_400_000L,
                maxPriceToman = 5_800_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "کاپشن یا پالتو پاییزه و زمستانه",
                categoryKey = ProductCategory.CLOTHING.key,
                minPriceToman = 3_200_000L,
                maxPriceToman = 7_500_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // دیجیتال
            TrackedProductEntity(
                name = "پاوربانک ۲۰ هزار میلی‌آمپر",
                categoryKey = ProductCategory.DIGITAL.key,
                minPriceToman = 1_500_000L,
                maxPriceToman = 3_200_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "هدفون بلوتوثی بی‌سیم",
                categoryKey = ProductCategory.DIGITAL.key,
                minPriceToman = 1_800_000L,
                maxPriceToman = 5_500_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "گوشی هوشمند میان‌رده",
                categoryKey = ProductCategory.DIGITAL.key,
                minPriceToman = 14_000_000L,
                maxPriceToman = 24_000_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "لپ‌تاپ اداری و دانشجویی",
                categoryKey = ProductCategory.DIGITAL.key,
                minPriceToman = 32_000_000L,
                maxPriceToman = 55_000_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // لوازم خانه
            TrackedProductEntity(
                name = "کتری برقی یا چای‌ساز خانگی",
                categoryKey = ProductCategory.HOME.key,
                minPriceToman = 2_000_000L,
                maxPriceToman = 4_800_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "دستگاه اسپرسوساز خانگی",
                categoryKey = ProductCategory.HOME.key,
                minPriceToman = 6_500_000L,
                maxPriceToman = 14_000_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "جاروبرقی خانگی باکیفیت",
                categoryKey = ProductCategory.HOME.key,
                minPriceToman = 7_500_000L,
                maxPriceToman = 16_000_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // حمل‌ونقل
            TrackedProductEntity(
                name = "شارژ ماهانه مترو و اتوبوس شهری",
                categoryKey = ProductCategory.TRANSPORT.key,
                minPriceToman = 350_000L,
                maxPriceToman = 700_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "باک بنزین آزاد (۵۰ لیتر)",
                categoryKey = ProductCategory.TRANSPORT.key,
                minPriceToman = 150_000L,
                maxPriceToman = 200_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "بلیط پرواز داخلی یک‌طرفه",
                categoryKey = ProductCategory.TRANSPORT.key,
                minPriceToman = 2_500_000L,
                maxPriceToman = 4_800_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // تفریح
            TrackedProductEntity(
                name = "بلیط سینما (هر نفر)",
                categoryKey = ProductCategory.ENTERTAINMENT.key,
                minPriceToman = 90_000L,
                maxPriceToman = 150_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "شهریه ماهانه باشگاه ورزشی",
                categoryKey = ProductCategory.ENTERTAINMENT.key,
                minPriceToman = 900_000L,
                maxPriceToman = 2_400_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "سفر آخر هفته دو روزه داخلی",
                categoryKey = ProductCategory.ENTERTAINMENT.key,
                minPriceToman = 6_000_000L,
                maxPriceToman = 13_000_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            // سایر کالاها
            TrackedProductEntity(
                name = "کتاب چاپی (رمان یا غیرداستانی)",
                categoryKey = ProductCategory.OTHER.key,
                minPriceToman = 220_000L,
                maxPriceToman = 480_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            ),
            TrackedProductEntity(
                name = "سکه پارسیان (حدود ۲۰۰ سوت)",
                categoryKey = ProductCategory.OTHER.key,
                minPriceToman = 1_400_000L,
                maxPriceToman = 2_100_000L,
                sourceLabel = source,
                reliability = rel,
                lastUpdatedMillis = nowMillis
            )
        )
    }

    /**
     * Fetches updated prices ONLY from an authorized HTTPS endpoint explicitly configured by the user.
     * Expected JSON format:
     * {
     *   "source": "سرویس قیمت مجاز",
     *   "items": [
     *     { "name": "...", "category": "digital", "minPriceToman": 1000000, "maxPriceToman": 1200000 }
     *   ]
     * }
     */
    suspend fun syncFromAuthorizedProvider(
        endpointUrl: String,
        existingProducts: List<TrackedProductEntity>
    ): PriceSyncResult = withContext(Dispatchers.IO) {
        val trimmed = endpointUrl.trim()
        if (trimmed.isEmpty()) {
            return@withContext PriceSyncResult.NotConfigured(
                "سرویس قیمت آنلاین مجاز تنظیم نشده است. قیمت‌ها به‌صورت برآورد تقریبی نمایش داده می‌شوند و می‌توانید هر کالا را دستی به‌روزرسانی کنید."
            )
        }
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return@withContext PriceSyncResult.Error("آدرس سرویس‌دهنده مجاز باید با https:// شروع شود.")
        }

        try {
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext PriceSyncResult.Error("پاسخ نامعتبر از سرویس‌دهنده (کد ${response.code}).")
                }
                val bodyStr = response.body?.string().orEmpty()
                val root = JSONObject(bodyStr)
                val defaultSource = root.optString("source", "سرویس‌دهنده مجاز")
                val arr = root.optJSONArray("items")
                    ?: return@withContext PriceSyncResult.Error("ساختار JSON پاسخ شامل آرایه items نیست.")

                val now = System.currentTimeMillis()
                val byName = existingProducts.associateBy { it.name.trim() }.toMutableMap()
                val updated = mutableListOf<TrackedProductEntity>()
                var changedCount = 0

                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    val minP = obj.optLong("minPriceToman", 0L)
                    val maxP = obj.optLong("maxPriceToman", minP).coerceAtLeast(minP)
                    if (name.isEmpty() || minP <= 0L) continue
                    val cat = ProductCategory.fromKey(obj.optString("category", ProductCategory.OTHER.key)).key
                    val source = obj.optString("source", defaultSource).ifBlank { defaultSource }

                    val prev = byName[name]
                    if (prev != null) {
                        val priceChanged = prev.minPriceToman != minP || prev.maxPriceToman != maxP
                        if (priceChanged) changedCount++
                        updated.add(
                            prev.copy(
                                minPriceToman = minP,
                                maxPriceToman = maxP,
                                sourceLabel = source,
                                reliability = PriceReliability.AUTHORIZED_PROVIDER.name,
                                lastUpdatedMillis = now
                            )
                        )
                    } else {
                        changedCount++
                        updated.add(
                            TrackedProductEntity(
                                name = name,
                                categoryKey = cat,
                                minPriceToman = minP,
                                maxPriceToman = maxP,
                                sourceLabel = source,
                                reliability = PriceReliability.AUTHORIZED_PROVIDER.name,
                                lastUpdatedMillis = now
                            )
                        )
                    }
                }
                PriceSyncResult.Success(updated, changedCount)
            }
        } catch (e: Exception) {
            PriceSyncResult.Error("خطا در اتصال به سرویس‌دهنده مجاز: ${e.localizedMessage ?: "خطای شبکه"}")
        }
    }
}
