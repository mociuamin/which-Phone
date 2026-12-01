package com.example.ai

import com.google.firebase.ai.type.Schema

object PhoneAiSchemas {

    private val labScoresSchema = Schema.obj(
        properties = mapOf(
            "performance" to Schema.integer("Performance and thermal stability score 0-100"),
            "camera" to Schema.integer("Camera photo and video lab score 0-100"),
            "display" to Schema.integer("Display quality, peak nits, PWM eye comfort score 0-100"),
            "battery" to Schema.integer("Battery active endurance and charging score 0-100"),
            "build" to Schema.integer("Build materials, IP rating, ergonomics score 0-100"),
            "softwareValue" to Schema.integer("Software updates, UI polish and Iran value score 0-100")
        )
    )

    private val storeOfferSchema = Schema.obj(
        properties = mapOf(
            "storeName" to Schema.string("Iranian store name in Persian, e.g. دیجی‌کالا، ترب، تکنولایف، ایمالز"),
            "variant" to Schema.string("RAM/Storage variant e.g. 256GB / 8GB RAM"),
            "priceToman" to Schema.string("Price in Persian Toman e.g. ۳۴,۵۰۰,۰۰۰ تومان"),
            "warrantyNote" to Schema.string("Short warranty/registry note in Persian"),
            "url" to Schema.string("Direct https URL to the Iranian store product or search page")
        )
    )

    val advisorResponseSchema: Schema = Schema.obj(
        properties = mapOf(
            "marketSummary" to Schema.string("Short analytical overview in Persian of the best choices for the user's requirements in Iran's market"),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "modelName" to Schema.string("Exact official English model name e.g. Samsung Galaxy S24 FE"),
                        "brand" to Schema.string("Brand name"),
                        "releaseYear" to Schema.string("Release year e.g. 2024 or 2025"),
                        "matchPercent" to Schema.integer("Match percentage to user expectations 60-99"),
                        "badge" to Schema.string("Short Persian highlight badge e.g. بهترین دوربین در این بودجه"),
                        "approxPriceIran" to Schema.string("Approximate Iran market price range in Toman"),
                        "whyItFits" to Schema.string("Detailed Persian explanation of why this phone matches the user's specific needs"),
                        "chipset" to Schema.string("Exact chipset model"),
                        "displaySummary" to Schema.string("Compact technical display summary"),
                        "cameraSummary" to Schema.string("Compact technical camera summary"),
                        "batterySummary" to Schema.string("Battery capacity and wattage summary"),
                        "keyHighlight" to Schema.string("Single standout advantage in Persian"),
                        "mainCaveat" to Schema.string("Honest trade-off or caveat in Persian"),
                        "scores" to labScoresSchema,
                        "storeOffers" to Schema.array(
                            items = storeOfferSchema,
                            description = "2 to 4 real Iranian store listings with prices in Toman and links"
                        )
                    )
                ),
                description = "Top 4 smartphone recommendations ranked by match"
            )
        )
    )

    val forensicReviewSchema: Schema = Schema.obj(
        properties = mapOf(
            "modelName" to Schema.string("Official English model name"),
            "brand" to Schema.string("Brand name"),
            "releaseDate" to Schema.string("Release month and year"),
            "overallScore" to Schema.integer("Overall global lab score 0-100"),
            "verdictHeadline" to Schema.string("Punchy editorial Persian verdict headline"),
            "executiveSummary" to Schema.string("Comprehensive 3-4 sentence Persian forensic summary based on global lab data"),
            "approxPriceIran" to Schema.string("Current approximate price range in Iran in Toman"),
            "scores" to labScoresSchema,
            "benchmarks" to Schema.obj(
                properties = mapOf(
                    "chipset" to Schema.string("Exact SoC name"),
                    "processNode" to Schema.string("Fabrication node e.g. TSMC 4nm"),
                    "cpuGpu" to Schema.string("CPU core layout and GPU name"),
                    "antutuV10" to Schema.string("Approximate AnTuTu v10 score"),
                    "geekbench6" to Schema.string("Geekbench 6 Single / Multi score"),
                    "thermalStability" to Schema.string("3DMark Wild Life Extreme stability % and throttling behavior in Persian"),
                    "ramStorageType" to Schema.string("RAM LPDDR and UFS storage standard")
                )
            ),
            "camera" to Schema.obj(
                properties = mapOf(
                    "mainSensor" to Schema.string("Main sensor resolution, sensor model/size, aperture, OIS"),
                    "ultrawide" to Schema.string("Ultrawide specs and autofocus"),
                    "telephoto" to Schema.string("Telephoto zoom specs or absence"),
                    "selfie" to Schema.string("Front camera specs and video"),
                    "videoCapabilities" to Schema.string("Max resolution, fps, HDR, Log, stabilization"),
                    "dxomarkScore" to Schema.string("DxOMark camera score if tested, or lab tier assessment in Persian"),
                    "lowLightVerdict" to Schema.string("Forensic low-light, HDR, and shutter lag assessment in Persian")
                )
            ),
            "display" to Schema.obj(
                properties = mapOf(
                    "panelType" to Schema.string("Panel tech e.g. LTPO Dynamic AMOLED 2X"),
                    "sizeResolution" to Schema.string("Diagonal inches, resolution, PPI"),
                    "refreshRate" to Schema.string("Refresh rate range and adaptive behavior"),
                    "realBrightnessNits" to Schema.string("Real HBM measured nits vs peak nits (GSMArena/Notebookcheck)"),
                    "pwmEyeComfort" to Schema.string("PWM dimming frequency in Hz and eye sensitivity verdict in Persian"),
                    "protectionGlass" to Schema.string("Glass protection e.g. Gorilla Glass Victus 2")
                )
            ),
            "battery" to Schema.obj(
                properties = mapOf(
                    "capacityMah" to Schema.string("Battery capacity and chemistry e.g. 5000 mAh Si/C"),
                    "chargingSpeed" to Schema.string("Wired, wireless, and reverse charging wattages"),
                    "realChargeTime" to Schema.string("Measured 0-100% and 30-min charge time"),
                    "activeUseScore" to Schema.string("GSMArena Active Use Score hours"),
                    "chargerInBox" to Schema.string("Whether charger adapter is included in box in Persian")
                )
            ),
            "iranMarket" to Schema.obj(
                properties = mapOf(
                    "fiveGStatus" to Schema.string("5G bands n77/n78 and VoLTE compatibility on Hamrah-e-Aval / Irancell in Persian"),
                    "registryCustomsNote" to Schema.string("Hamta registration & customs status in Iran in Persian"),
                    "resaleLiquidity" to Schema.string("Spare parts availability and second-hand market demand in Iran in Persian"),
                    "softwareSupport" to Schema.string("OS version and guaranteed years of Android/iOS & security updates in Persian"),
                    "buildAndIp" to Schema.string("Frame/back materials, weight, thickness, and IP rating in Persian")
                )
            ),
            "pros" to Schema.array(Schema.string("Specific technical advantage in Persian")),
            "hiddenCons" to Schema.array(Schema.string("Hidden engineering drawback or caveat in Persian")),
            "storeOffers" to Schema.array(storeOfferSchema, "2 to 4 Iranian store prices and links")
        )
    )

    val comparisonResponseSchema: Schema = Schema.obj(
        properties = mapOf(
            "phoneAName" to Schema.string("Official English name of Phone A"),
            "phoneBName" to Schema.string("Official English name of Phone B"),
            "phoneAPriceIran" to Schema.string("Approximate Iran market price of Phone A in Toman"),
            "phoneBPriceIran" to Schema.string("Approximate Iran market price of Phone B in Toman"),
            "overallWinner" to Schema.string("Official name of overall winner or مساوی"),
            "winnerSummary" to Schema.string("Clear 2-3 sentence Persian analytical verdict"),
            "phoneAScores" to labScoresSchema,
            "phoneBScores" to labScoresSchema,
            "categoryWinners" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "category" to Schema.string("Category in Persian e.g. عکاسی، گیمینگ، نمایشگر، باتری، ارزش خرید"),
                        "winnerName" to Schema.string("Winning phone name"),
                        "reason" to Schema.string("Concise technical reason in Persian")
                    )
                )
            ),
            "specRows" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "category" to Schema.string("Spec row name in Persian"),
                        "phoneAValue" to Schema.string("Phone A exact technical spec"),
                        "phoneBValue" to Schema.string("Phone B exact technical spec"),
                        "winner" to Schema.enumeration(listOf("A", "B", "TIE"), "Which phone wins this spec row"),
                        "technicalNote" to Schema.string("Short forensic explanation of why this difference matters in real life in Persian"),
                        "isMajorDifference" to Schema.boolean("True if there is a meaningful real-world gap")
                    )
                ),
                description = "10 to 14 detailed technical comparison rows"
            ),
            "buyPhoneAIf" to Schema.string("Detailed Persian advice on who should pick Phone A"),
            "buyPhoneBIf" to Schema.string("Detailed Persian advice on who should pick Phone B"),
            "phoneAOffers" to Schema.array(storeOfferSchema, "2 to 3 Iranian store offers for Phone A"),
            "phoneBOffers" to Schema.array(storeOfferSchema, "2 to 3 Iranian store offers for Phone B")
        )
    )
}
