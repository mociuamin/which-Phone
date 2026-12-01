package com.example.ai

import android.util.Log
import com.example.data.IranStoreLinks
import com.example.data.model.AdvisorResult
import com.example.data.model.BatteryLabSpecs
import com.example.data.model.BenchmarkSpecs
import com.example.data.model.BudgetTier
import com.example.data.model.CameraLabSpecs
import com.example.data.model.CategoryWinner
import com.example.data.model.ComparisonSpecRow
import com.example.data.model.DisplayLabSpecs
import com.example.data.model.ForensicPhoneReview
import com.example.data.model.GroundedSource
import com.example.data.model.IranMarketSpecs
import com.example.data.model.LabScores
import com.example.data.model.PhoneComparisonResult
import com.example.data.model.PriorityFocus
import com.example.data.model.RecommendedPhone
import com.example.data.model.StoreOffer
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "PhoneAiRepository"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val REQUEST_TIMEOUT_MS = 60_000L

class PhoneAiRepository {

    private val systemPrompt = content {
        text(
            """
            شما «گوشی‌سنج»، دقیق‌ترین آزمایشگاه مستقل بررسی موبایل و مشاور خرید در بازار ایران هستید.
            اصول کاری شما:
            1. تمام تحلیل‌ها، توضیحات و جمع‌بندی‌ها باید به زبان فارسی روان، دقیق، تخصصی و بی‌طرفانه باشد. نام مدل‌ها، تراشه‌ها، سنسورها و استانداردهای فنی را به انگلیسی دقیق بنویسید.
            2. برای قیمت و لینک خرید، حتماً بر اساس جستجوی زنده در فروشگاه‌های معتبر ایرانی (دیجی‌کالا، ترب، تکنولایف، ایمالز، موبایل.آی‌آر) قیمت تقریبی واقعی به تومان و لینک معتبر همان فروشگاه را ارائه دهید.
            3. برای بررسی مشخصات فنی، از دقیق‌ترین داده‌های آزمایشگاهی جهانی (GSMArena, DxOMark, Notebookcheck, Geekbench 6, AnTuTu v10, 3DMark Wild Life Extreme) استفاده کنید: روشنایی واقعی HBM به نیت، فرکانس PWM نمایشگر، پایداری حرارتی و افت عملکرد (Throttling)، مدل دقیق سنسور دوربین، استاندارد UFS و LPDDR، و وضعیت آنتن‌دهی 5G و رجیستری در ایران را با دقت ذکر کنید.
            4. هرگز ضعف‌های پنهان (مثل پرش نور PWM، داغ شدن، حذف شارژر، سنسور مجاورت مجازی، لگ شاتر یا هزینه رجیستری) را پنهان نکنید.
            """.trimIndent()
        )
    }

    private fun buildModel(schema: Schema, withGoogleSearch: Boolean): GenerativeModel {
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            temperature = 0.35f
        }
        return if (withGoogleSearch) {
            Firebase.ai.generativeModel(
                modelName = MODEL_NAME,
                generationConfig = config,
                tools = listOf(Tool.googleSearch()),
                systemInstruction = systemPrompt
            )
        } else {
            Firebase.ai.generativeModel(
                modelName = MODEL_NAME,
                generationConfig = config,
                systemInstruction = systemPrompt
            )
        }
    }

    private val advisorModelGrounded by lazy { buildModel(PhoneAiSchemas.advisorResponseSchema, true) }
    private val advisorModelPlain by lazy { buildModel(PhoneAiSchemas.advisorResponseSchema, false) }

    private val forensicModelGrounded by lazy { buildModel(PhoneAiSchemas.forensicReviewSchema, true) }
    private val forensicModelPlain by lazy { buildModel(PhoneAiSchemas.forensicReviewSchema, false) }

    private val compareModelGrounded by lazy { buildModel(PhoneAiSchemas.comparisonResponseSchema, true) }
    private val compareModelPlain by lazy { buildModel(PhoneAiSchemas.comparisonResponseSchema, false) }

    private val followUpModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            tools = listOf(Tool.googleSearch()),
            systemInstruction = systemPrompt
        )
    }

    private suspend fun executeWithGroundingFallback(
        groundedModel: GenerativeModel,
        plainModel: GenerativeModel,
        prompt: String
    ): GenerateContentResponse {
        return try {
            withTimeout(REQUEST_TIMEOUT_MS) {
                groundedModel.generateContent(prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            val isSchemaToolConflict =
                msg.contains("response_mime_type") ||
                    msg.contains("responseschema") ||
                    msg.contains("controlled generation") ||
                    (msg.contains("tool") && msg.contains("json"))
            if (isSchemaToolConflict) {
                Log.w(TAG, "Grounded + JSON schema conflict, retrying structured model directly", e)
                withTimeout(REQUEST_TIMEOUT_MS) {
                    plainModel.generateContent(prompt)
                }
            } else {
                throw e
            }
        }
    }

    suspend fun findBestPhones(
        expectations: String,
        budgetTier: BudgetTier,
        customMinMillion: String,
        customMaxMillion: String,
        priorities: Set<PriorityFocus>,
        preferredBrands: Set<String>
    ): AdvisorResult {
        val budgetText = buildString {
            append(budgetTier.rangeDescription)
            if (customMinMillion.isNotBlank() || customMaxMillion.isNotBlank()) {
                append(" (بازه دقیق کاربر: از ")
                append(customMinMillion.ifBlank { "۰" })
                append(" تا ")
                append(customMaxMillion.ifBlank { "نامحدود" })
                append(" میلیون تومان)")
            }
        }
        val priorityText = if (priorities.isEmpty()) {
            "متعادل در همه بخش‌ها"
        } else {
            priorities.joinToString(" | ") { "${it.labelFa} (${it.promptHint})" }
        }
        val brandText = if (preferredBrands.isEmpty()) {
            "همه برندهای معتبر موجود در بازار ایران"
        } else {
            preferredBrands.joinToString("، ")
        }

        val prompt = """
            کاربر به دنبال خرید گوشی موبایل در بازار ایران با این مشخصات و انتظارات است:
            - توضیحات و انتظارات کاربر: ${expectations.ifBlank { "بهترین گوشی متناسب با بودجه و اولویت‌های انتخاب‌شده" }}
            - بودجه: $budgetText
            - اولویت‌های اصلی: $priorityText
            - برندهای مدنظر: $brandText

            لطفاً در فروشگاه‌های آنلاین ایرانی (ترب، دیجی‌کالا، تکنولایف، ایمالز، موبایل.آی‌آر) جستجو کن و دقیقاً ۴ گوشی برتر و موجود در بازار ایران را که بیشترین تطابق را با انتظارات کاربر دارند، به ترتیب امتیاز تطابق معرفی کن.
            برای هر گوشی، قیمت واقعی روز به تومان در فروشگاه‌های ایرانی، لینک خرید یا صفحه محصول، امتیازهای ۶گانه بر اساس تست‌های آزمایشگاهی جهانی (GSMArena، DxOMark، Notebookcheck، Geekbench) و مهم‌ترین نکته مثبت و ضعف پنهان را دقیقاً در قالب JSON خواسته‌شده برگردان.
        """.trimIndent()

        val response = executeWithGroundingFallback(advisorModelGrounded, advisorModelPlain, prompt)
        val rawJson = response.text ?: throw IllegalStateException("پاسخی از مدل هوشمند دریافت نشد.")
        val json = JSONObject(rawJson)
        val sources = extractGroundedSources(response)

        val recsArray = json.optJSONArray("recommendations") ?: JSONArray()
        val recommendations = (0 until recsArray.length()).map { i ->
            val obj = recsArray.getJSONObject(i)
            val modelName = obj.optString("modelName", "Unknown Model")
            RecommendedPhone(
                modelName = modelName,
                brand = obj.optString("brand", ""),
                releaseYear = obj.optString("releaseYear", ""),
                matchPercent = obj.optInt("matchPercent", 85).coerceIn(50, 99),
                badge = obj.optString("badge", "پیشنهاد تخصصی"),
                approxPriceIran = obj.optString("approxPriceIran", "استعلام لحظه‌ای"),
                whyItFits = obj.optString("whyItFits", ""),
                chipset = obj.optString("chipset", ""),
                displaySummary = obj.optString("displaySummary", ""),
                cameraSummary = obj.optString("cameraSummary", ""),
                batterySummary = obj.optString("batterySummary", ""),
                keyHighlight = obj.optString("keyHighlight", ""),
                mainCaveat = obj.optString("mainCaveat", ""),
                scores = parseLabScores(obj.optJSONObject("scores")),
                storeOffers = IranStoreLinks.enrichOffers(
                    parseStoreOffers(obj.optJSONArray("storeOffers")),
                    modelName
                )
            )
        }

        return AdvisorResult(
            marketSummary = json.optString("marketSummary", ""),
            recommendations = recommendations,
            groundedSources = sources
        )
    }

    suspend fun analyzePhoneForensically(phoneModel: String): ForensicPhoneReview {
        val prompt = """
            یک بررسی کاملاً موشکافانه، فنی و آزمایشگاهی از گوشی «$phoneModel» ارائه بده.
            1. در فروشگاه‌های ایرانی (دیجی‌کالا، ترب، تکنولایف، ایمالز، موبایل.آی‌آر) قیمت روز نسخه رجیسترشده (و در صورت لزوم وضعیت رجیستری) و لینک خرید را جستجو کن.
            2. بر اساس دقیق‌ترین داده‌های جهانی (GSMArena, DxOMark, Notebookcheck, Geekbench 6, AnTuTu v10, 3DMark Wild Life Extreme)، مشخصات واقعی و نه صرفاً تبلیغاتی را ذکر کن:
               - تراشه، لیتوگرافی، بنچمارک‌ها، درصد پایداری حرارتی و نوع حافظه UFS/LPDDR
               - جزئیات ریز لنزها و سنسورهای دوربین، امتیاز DxOMark، عملکرد واقعی در شب و لگ شاتر
               - روشنایی واقعی HBM در مقابل Peak، فرکانس PWM نمایشگر برای چشم‌های حساس و محافظ شیشه
               - ظرفیت، سرعت شارژ واقعی ۰ تا ۱۰۰ درصد، امتیاز Active Use در GSMArena و وجود آداپتور در جعبه
               - وضعیت آنتن‌دهی 5G ایران، رجیستری همتا، بازار فروش دست‌دوم و قطعات در ایران
               - نقاط قوت کلیدی و نقاط ضعف پنهان و نکات ریزی که معمولاً در تبلیغات گفته نمی‌شود.
        """.trimIndent()

        val response = executeWithGroundingFallback(forensicModelGrounded, forensicModelPlain, prompt)
        val rawJson = response.text ?: throw IllegalStateException("پاسخی از مدل هوشمند دریافت نشد.")
        val json = JSONObject(rawJson)
        val sources = extractGroundedSources(response)
        val resolvedName = json.optString("modelName", phoneModel).ifBlank { phoneModel }

        val benchObj = json.optJSONObject("benchmarks") ?: JSONObject()
        val camObj = json.optJSONObject("camera") ?: JSONObject()
        val dispObj = json.optJSONObject("display") ?: JSONObject()
        val batObj = json.optJSONObject("battery") ?: JSONObject()
        val iranObj = json.optJSONObject("iranMarket") ?: JSONObject()

        return ForensicPhoneReview(
            modelName = resolvedName,
            brand = json.optString("brand", ""),
            releaseDate = json.optString("releaseDate", ""),
            overallScore = json.optInt("overallScore", 82).coerceIn(40, 100),
            verdictHeadline = json.optString("verdictHeadline", ""),
            executiveSummary = json.optString("executiveSummary", ""),
            approxPriceIran = json.optString("approxPriceIran", "استعلام لحظه‌ای"),
            scores = parseLabScores(json.optJSONObject("scores")),
            benchmarks = BenchmarkSpecs(
                chipset = benchObj.optString("chipset", "-"),
                processNode = benchObj.optString("processNode", "-"),
                cpuGpu = benchObj.optString("cpuGpu", "-"),
                antutuV10 = benchObj.optString("antutuV10", "-"),
                geekbench6 = benchObj.optString("geekbench6", "-"),
                thermalStability = benchObj.optString("thermalStability", "-"),
                ramStorageType = benchObj.optString("ramStorageType", "-")
            ),
            camera = CameraLabSpecs(
                mainSensor = camObj.optString("mainSensor", "-"),
                ultrawide = camObj.optString("ultrawide", "-"),
                telephoto = camObj.optString("telephoto", "-"),
                selfie = camObj.optString("selfie", "-"),
                videoCapabilities = camObj.optString("videoCapabilities", "-"),
                dxomarkScore = camObj.optString("dxomarkScore", "-"),
                lowLightVerdict = camObj.optString("lowLightVerdict", "-")
            ),
            display = DisplayLabSpecs(
                panelType = dispObj.optString("panelType", "-"),
                sizeResolution = dispObj.optString("sizeResolution", "-"),
                refreshRate = dispObj.optString("refreshRate", "-"),
                realBrightnessNits = dispObj.optString("realBrightnessNits", "-"),
                pwmEyeComfort = dispObj.optString("pwmEyeComfort", "-"),
                protectionGlass = dispObj.optString("protectionGlass", "-")
            ),
            battery = BatteryLabSpecs(
                capacityMah = batObj.optString("capacityMah", "-"),
                chargingSpeed = batObj.optString("chargingSpeed", "-"),
                realChargeTime = batObj.optString("realChargeTime", "-"),
                activeUseScore = batObj.optString("activeUseScore", "-"),
                chargerInBox = batObj.optString("chargerInBox", "-")
            ),
            iranMarket = IranMarketSpecs(
                fiveGStatus = iranObj.optString("fiveGStatus", "-"),
                registryCustomsNote = iranObj.optString("registryCustomsNote", "-"),
                resaleLiquidity = iranObj.optString("resaleLiquidity", "-"),
                softwareSupport = iranObj.optString("softwareSupport", "-"),
                buildAndIp = iranObj.optString("buildAndIp", "-")
            ),
            pros = parseStringList(json.optJSONArray("pros")),
            hiddenCons = parseStringList(json.optJSONArray("hiddenCons")),
            storeOffers = IranStoreLinks.enrichOffers(
                parseStoreOffers(json.optJSONArray("storeOffers")),
                resolvedName
            ),
            groundedSources = sources
        )
    }

    suspend fun comparePhones(phoneA: String, phoneB: String): PhoneComparisonResult {
        val prompt = """
            دو گوشی «$phoneA» (گوشی A) و «$phoneB» (گوشی B) را به صورت کاملاً موشکافانه، تخصصی و بی‌طرفانه با هم مقایسه کن.
            1. قیمت روز هر دو گوشی و لینک فروشگاه‌های معتبر ایرانی (دیجی‌کالا، ترب، تکنولایف، ایمالز) را جستجو کن.
            2. بر اساس دقیق‌ترین داده‌های آزمایشگاهی جهانی (GSMArena, DxOMark, Notebookcheck, Geekbench 6, AnTuTu v10, 3DMark)، این دو گوشی را در ۱۲ ردیف تخصصی مقایسه کن:
               - تراشه و قدرت پردازشی (AnTuTu & Geekbench)
               - پایداری حرارتی و گیمینگ طولانی
               - حافظه رم و سرعت ذخیره‌سازی (UFS / LPDDR)
               - نمایشگر، روشنایی واقعی HBM و فرکانس PWM
               - دوربین اصلی و عکاسی شب
               - لنز تله‌فوتو، اولتراواید و سلفی
               - فیلم‌برداری و لرزشگیر
               - شارژدهی واقعی (Active Use) و سرعت شارژ
               - کیفیت ساخت، وزن، ارگونومی و گواهی IP
               - پشتیبانی نرم‌افزاری و طول عمر آپدیت
               - وضعیت ۵G، رجیستری و بازار دست‌دوم ایران
               - ارزش خرید نسبت به قیمت در بازار ایران
            3. برای هر ردیف مشخص کن کدام برنده است ("A" یا "B" یا "TIE") و آیا این تفاوت در استفاده واقعی مهم و محسوس است (isMajorDifference) یا خیر.
        """.trimIndent()

        val response = executeWithGroundingFallback(compareModelGrounded, compareModelPlain, prompt)
        val rawJson = response.text ?: throw IllegalStateException("پاسخی از مدل هوشمند دریافت نشد.")
        val json = JSONObject(rawJson)
        val sources = extractGroundedSources(response)

        val resolvedA = json.optString("phoneAName", phoneA).ifBlank { phoneA }
        val resolvedB = json.optString("phoneBName", phoneB).ifBlank { phoneB }

        val winnersArray = json.optJSONArray("categoryWinners") ?: JSONArray()
        val categoryWinners = (0 until winnersArray.length()).map { i ->
            val obj = winnersArray.getJSONObject(i)
            CategoryWinner(
                category = obj.optString("category", ""),
                winnerName = obj.optString("winnerName", ""),
                reason = obj.optString("reason", "")
            )
        }

        val rowsArray = json.optJSONArray("specRows") ?: JSONArray()
        val specRows = (0 until rowsArray.length()).map { i ->
            val obj = rowsArray.getJSONObject(i)
            ComparisonSpecRow(
                category = obj.optString("category", ""),
                phoneAValue = obj.optString("phoneAValue", "-"),
                phoneBValue = obj.optString("phoneBValue", "-"),
                winner = obj.optString("winner", "TIE").uppercase(),
                technicalNote = obj.optString("technicalNote", ""),
                isMajorDifference = obj.optBoolean("isMajorDifference", true)
            )
        }

        return PhoneComparisonResult(
            phoneAName = resolvedA,
            phoneBName = resolvedB,
            phoneAPriceIran = json.optString("phoneAPriceIran", "استعلام لحظه‌ای"),
            phoneBPriceIran = json.optString("phoneBPriceIran", "استعلام لحظه‌ای"),
            overallWinner = json.optString("overallWinner", resolvedA),
            winnerSummary = json.optString("winnerSummary", ""),
            phoneAScores = parseLabScores(json.optJSONObject("phoneAScores")),
            phoneBScores = parseLabScores(json.optJSONObject("phoneBScores")),
            categoryWinners = categoryWinners,
            specRows = specRows,
            buyPhoneAIf = json.optString("buyPhoneAIf", ""),
            buyPhoneBIf = json.optString("buyPhoneBIf", ""),
            phoneAOffers = IranStoreLinks.enrichOffers(
                parseStoreOffers(json.optJSONArray("phoneAOffers")),
                resolvedA
            ),
            phoneBOffers = IranStoreLinks.enrichOffers(
                parseStoreOffers(json.optJSONArray("phoneBOffers")),
                resolvedB
            ),
            groundedSources = sources
        )
    }

    fun streamFollowUpQuestion(phoneModel: String, question: String): Flow<String> {
        val prompt = """
            کاربر درباره گوشی «$phoneModel» این سؤال دقیق فنی را پرسیده است:
            «$question»

            پاسخی دقیق، موشکافانه، مستند به داده‌های واقعی آزمایشگاهی و شرایط بازار ایران، به زبان فارسی روان و خلاصه (در ۲ تا ۴ پاراگراف یا بولت‌کوتاه بدون علامت‌های اضافه مارک‌داون) ارائه بده.
        """.trimIndent()
        return followUpModel.generateContentStream(prompt).map { chunk -> chunk.text.orEmpty() }
    }

    private fun parseLabScores(obj: JSONObject?): LabScores {
        if (obj == null) return LabScores(78, 78, 78, 78, 78, 78)
        return LabScores(
            performance = obj.optInt("performance", 78).coerceIn(20, 100),
            camera = obj.optInt("camera", 78).coerceIn(20, 100),
            display = obj.optInt("display", 78).coerceIn(20, 100),
            battery = obj.optInt("battery", 78).coerceIn(20, 100),
            build = obj.optInt("build", 78).coerceIn(20, 100),
            softwareValue = obj.optInt("softwareValue", 78).coerceIn(20, 100)
        )
    }

    private fun parseStoreOffers(array: JSONArray?): List<StoreOffer> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val obj = array.optJSONObject(i) ?: return@mapNotNull null
            val storeName = obj.optString("storeName", "").trim()
            if (storeName.isBlank()) return@mapNotNull null
            StoreOffer(
                storeName = storeName,
                variant = obj.optString("variant", "نسخه استاندارد"),
                priceToman = obj.optString("priceToman", "استعلام قیمت"),
                warrantyNote = obj.optString("warrantyNote", "رجیستر شده با گارانتی"),
                url = obj.optString("url", "")
            )
        }
    }

    private fun parseStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            array.optString(i, "").trim().takeIf { it.isNotBlank() }
        }
    }

    private fun extractGroundedSources(response: GenerateContentResponse): List<GroundedSource> {
        val chunks = response.candidates.firstOrNull()?.groundingMetadata?.groundingChunks.orEmpty()
        return chunks.mapNotNull { chunk ->
            val web = chunk.web ?: return@mapNotNull null
            val uri = web.uri?.trim().orEmpty()
            if (uri.isBlank()) return@mapNotNull null
            val title = web.title?.trim().takeUnless { it.isNullOrBlank() } ?: uri
            GroundedSource(title = title, url = uri)
        }.distinctBy { it.url }.take(6)
    }
}
