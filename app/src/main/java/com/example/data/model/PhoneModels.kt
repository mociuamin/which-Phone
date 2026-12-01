package com.example.data.model

enum class BudgetTier(val labelFa: String, val rangeDescription: String) {
    ALL("همه بازه‌ها", "بدون محدودیت بودجه"),
    BUDGET("زیر ۱۵ میلیون", "تا ۱۵ میلیون تومان"),
    MIDRANGE("۱۵ تا ۳۰ میلیون", "بین ۱۵ تا ۳۰ میلیون تومان"),
    UPPER_MID("۳۰ تا ۵۵ میلیون", "بین ۳۰ تا ۵۵ میلیون تومان"),
    FLAGSHIP("بالای ۵۵ میلیون", "بالای ۵۵ میلیون تومان")
}

enum class PriorityFocus(val labelFa: String, val promptHint: String) {
    CAMERA("دوربین حرفه‌ای", "کیفیت عکاسی در شب، سنسور بزرگ، لرزشگیر اپتیکال OIS و فیلم‌برداری باکیفیت"),
    GAMING("گیمینگ و پردازنده", "پردازنده قدرتمند، نرخ فریم پایدار و پایداری حرارتی بالا"),
    BATTERY("باتری و شارژ سریع", "شارژدهی طولانی در تست‌های واقعی و سرعت شارژ بالا"),
    DISPLAY("نمایشگر و سلامت چشم", "پنل باکیفیت AMOLED/LTPO، روشنایی واقعی بالا و فرکانس PWM مناسب چشم"),
    COMPACT("خوش‌دست و سبک", "ابعاد جمع‌وجور، وزن متعادل و ارگونومی عالی"),
    WATERPROOF("مقاومت آب IP68", "گواهی مقاومت در برابر آب و گردوغبار IP67/IP68 و کیفیت ساخت بالا"),
    UPDATES("پشتیبانی طولانی", "آپدیت‌های اندروید/iOS طولانی‌مدت و پایداری نرم‌افزاری"),
    VALUE("ارزش خرید بالا", "بهترین نسبت کارایی به قیمت در بازار ایران")
}

data class StoreOffer(
    val storeName: String,
    val variant: String,
    val priceToman: String,
    val warrantyNote: String,
    val url: String
)

data class GroundedSource(
    val title: String,
    val url: String
)

data class LabScores(
    val performance: Int,
    val camera: Int,
    val display: Int,
    val battery: Int,
    val build: Int,
    val softwareValue: Int
) {
    val average: Int
        get() = ((performance + camera + display + battery + build + softwareValue) / 6f).toInt()
}

data class RecommendedPhone(
    val modelName: String,
    val brand: String,
    val releaseYear: String,
    val matchPercent: Int,
    val badge: String,
    val approxPriceIran: String,
    val whyItFits: String,
    val chipset: String,
    val displaySummary: String,
    val cameraSummary: String,
    val batterySummary: String,
    val keyHighlight: String,
    val mainCaveat: String,
    val scores: LabScores,
    val storeOffers: List<StoreOffer>
)

data class AdvisorResult(
    val marketSummary: String,
    val recommendations: List<RecommendedPhone>,
    val groundedSources: List<GroundedSource>
)

data class BenchmarkSpecs(
    val chipset: String,
    val processNode: String,
    val cpuGpu: String,
    val antutuV10: String,
    val geekbench6: String,
    val thermalStability: String,
    val ramStorageType: String
)

data class CameraLabSpecs(
    val mainSensor: String,
    val ultrawide: String,
    val telephoto: String,
    val selfie: String,
    val videoCapabilities: String,
    val dxomarkScore: String,
    val lowLightVerdict: String
)

data class DisplayLabSpecs(
    val panelType: String,
    val sizeResolution: String,
    val refreshRate: String,
    val realBrightnessNits: String,
    val pwmEyeComfort: String,
    val protectionGlass: String
)

data class BatteryLabSpecs(
    val capacityMah: String,
    val chargingSpeed: String,
    val realChargeTime: String,
    val activeUseScore: String,
    val chargerInBox: String
)

data class IranMarketSpecs(
    val fiveGStatus: String,
    val registryCustomsNote: String,
    val resaleLiquidity: String,
    val softwareSupport: String,
    val buildAndIp: String
)

data class ForensicPhoneReview(
    val modelName: String,
    val brand: String,
    val releaseDate: String,
    val overallScore: Int,
    val verdictHeadline: String,
    val executiveSummary: String,
    val approxPriceIran: String,
    val scores: LabScores,
    val benchmarks: BenchmarkSpecs,
    val camera: CameraLabSpecs,
    val display: DisplayLabSpecs,
    val battery: BatteryLabSpecs,
    val iranMarket: IranMarketSpecs,
    val pros: List<String>,
    val hiddenCons: List<String>,
    val storeOffers: List<StoreOffer>,
    val groundedSources: List<GroundedSource>
)

data class ComparisonSpecRow(
    val category: String,
    val phoneAValue: String,
    val phoneBValue: String,
    val winner: String, // "A", "B", or "TIE"
    val technicalNote: String,
    val isMajorDifference: Boolean
)

data class CategoryWinner(
    val category: String,
    val winnerName: String,
    val reason: String
)

data class PhoneComparisonResult(
    val phoneAName: String,
    val phoneBName: String,
    val phoneAPriceIran: String,
    val phoneBPriceIran: String,
    val overallWinner: String,
    val winnerSummary: String,
    val phoneAScores: LabScores,
    val phoneBScores: LabScores,
    val categoryWinners: List<CategoryWinner>,
    val specRows: List<ComparisonSpecRow>,
    val buyPhoneAIf: String,
    val buyPhoneBIf: String,
    val phoneAOffers: List<StoreOffer>,
    val phoneBOffers: List<StoreOffer>,
    val groundedSources: List<GroundedSource>
)

sealed interface LoadState<out T> {
    data object Idle : LoadState<Nothing>
    data object Loading : LoadState<Nothing>
    data class Success<T>(val data: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}

sealed interface FollowUpState {
    data object Idle : FollowUpState
    data object Loading : FollowUpState
    data class Streaming(val text: String) : FollowUpState
    data class Success(val text: String) : FollowUpState
    data class Error(val message: String) : FollowUpState
}
