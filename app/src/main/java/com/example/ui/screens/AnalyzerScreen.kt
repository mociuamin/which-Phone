package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FollowUpState
import com.example.data.model.ForensicPhoneReview
import com.example.data.model.LoadState
import com.example.ui.components.IranStoreOfferItem
import com.example.ui.components.LabErrorCard
import com.example.ui.components.LabLoadingCard
import com.example.ui.components.LabRadarChart
import com.example.ui.components.LiveSourcesStrip
import com.example.ui.components.QuickIranStoresStrip
import com.example.ui.components.ScoreBarRow
import com.example.ui.components.ScoreGaugeRing
import com.example.ui.theme.LabAmber
import com.example.ui.theme.LabCoral
import com.example.ui.theme.LabEmerald
import com.example.viewmodel.PhoneLabUiState

private val trendingIranModels = listOf(
    "Samsung Galaxy S24 Ultra",
    "Xiaomi 14T Pro",
    "Samsung Galaxy S24 FE",
    "iPhone 16 Pro",
    "POCO F6 Pro",
    "Samsung Galaxy A55 5G"
)

private val quickFollowUpQuestions = listOf(
    "توی بازی سنگین مثل پابجی و گنشین داغ می‌کنه یا افت فریم داره؟",
    "کیفیت دوربین در شب و پرتره نسبت به رقبای هم‌قیمت چطوره؟",
    "آنتن‌دهی ۵G، رجیستری و بازار فروش دست‌دومش در ایران چطوره؟"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyzerScreen(
    uiState: PhoneLabUiState,
    onQueryChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onSelectTrending: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onFollowUpInputChange: (String) -> Unit,
    onSendFollowUp: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search & Model Selector Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.analyzer_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.analyzer_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.analyzerQuery,
                            onValueChange = onQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.analyzer_input_placeholder),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onAnalyzeClick() }),
                            trailingIcon = {
                                if (uiState.analyzerQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.testTag("clear_analyzer_btn")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_input)
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analyzer_model_input")
                        )

                        Button(
                            onClick = onAnalyzeClick,
                            enabled = uiState.analyzerQuery.isNotBlank() && uiState.forensicState !is LoadState.Loading,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analyzer_submit_button")
                        ) {
                            Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.analyzer_cta),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Text(
                            text = "مدل‌های پرجستجو در بازار ایران:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            trendingIranModels.forEach { model ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectTrending(model) }
                                        .testTag("trending_$model"),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = model,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (val state = uiState.forensicState) {
                LoadState.Idle -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "آماده کالبدشکافی تخصصی",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "نام هر گوشی را بالا وارد کن یا یکی از مدل‌های پرطرفدار را انتخاب کن تا داده‌های واقعی بنچمارک، PWM، DxOMark و قیمت روز فروشگاه‌های ایران را ببینی.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                LoadState.Loading -> {
                    item {
                        LabLoadingCard(
                            title = stringResource(R.string.analyzer_loading),
                            subtitle = "استخراج بنچمارک‌های Geekbench 6، AnTuTu، تست نور HBM/PWM، سنسورهای دوربین و استعلام قیمت بازار ایران..."
                        )
                    }
                }

                is LoadState.Error -> {
                    item {
                        LabErrorCard(
                            message = state.message,
                            onRetry = onAnalyzeClick
                        )
                    }
                }

                is LoadState.Success -> {
                    val review = state.data
                    item {
                        ForensicHeaderCard(
                            review = review,
                            isPinned = review.modelName in uiState.pinnedComparePhones,
                            onToggleCompare = { onToggleCompare(review.modelName) }
                        )
                    }

                    // Iran Store Prices & Links
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.section_iran_stores),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                review.storeOffers.forEach { offer ->
                                    IranStoreOfferItem(offer = offer)
                                }
                                Spacer(Modifier.height(2.dp))
                                QuickIranStoresStrip(modelName = review.modelName)
                            }
                        }
                    }

                    // 6-Axis Radar & Lab Scores
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.section_global_scores),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                LabRadarChart(primaryScores = review.scores)
                                ScoreBarRow("تراشه و پایداری حرارتی", review.scores.performance)
                                ScoreBarRow("دوربین و فیلم‌برداری", review.scores.camera)
                                ScoreBarRow("نمایشگر، روشنایی و PWM", review.scores.display)
                                ScoreBarRow("باتری و شارژدهی واقعی", review.scores.battery)
                                ScoreBarRow("کیفیت ساخت و ارگونومی", review.scores.build)
                                ScoreBarRow("نرم‌افزار، آپدیت و ارزش خرید", review.scores.softwareValue)
                            }
                        }
                    }

                    // Microscopic Engineering Sections
                    item {
                        ExpandableSpecCard(
                            title = "تراشه، بنچمارک‌ها و پایداری حرارتی",
                            icon = Icons.Rounded.Memory,
                            initiallyExpanded = true,
                            rows = listOf(
                                "تراشه (SoC)" to review.benchmarks.chipset,
                                "لیتوگرافی ساخت" to review.benchmarks.processNode,
                                "معماری CPU و GPU" to review.benchmarks.cpuGpu,
                                "امتیاز AnTuTu v10" to review.benchmarks.antutuV10,
                                "امتیاز Geekbench 6" to review.benchmarks.geekbench6,
                                "پایداری حرارتی (3DMark)" to review.benchmarks.thermalStability,
                                "استاندارد RAM و حافظه" to review.benchmarks.ramStorageType
                            )
                        )
                    }

                    item {
                        ExpandableSpecCard(
                            title = "سیستم دوربین و تحلیل سنسورها",
                            icon = Icons.Rounded.CameraAlt,
                            initiallyExpanded = true,
                            rows = listOf(
                                "سنسور اصلی" to review.camera.mainSensor,
                                "اولتراواید" to review.camera.ultrawide,
                                "تله‌فوتو و زوم" to review.camera.telephoto,
                                "دوربین سلفی" to review.camera.selfie,
                                "قابلیت فیلم‌برداری" to review.camera.videoCapabilities,
                                "امتیاز DxOMark / رده آزمایشگاهی" to review.camera.dxomarkScore,
                                "عکاسی شب و شاتر" to review.camera.lowLightVerdict
                            )
                        )
                    }

                    item {
                        ExpandableSpecCard(
                            title = "نمایشگر، روشنایی واقعی و سلامت چشم",
                            icon = Icons.Rounded.Smartphone,
                            initiallyExpanded = false,
                            rows = listOf(
                                "نوع پنل" to review.display.panelType,
                                "ابعاد و تراکم پیکسلی" to review.display.sizeResolution,
                                "نرخ نوسازی (Hz)" to review.display.refreshRate,
                                "روشنایی واقعی HBM / Peak" to review.display.realBrightnessNits,
                                "فرکانس PWM و پرش نور" to review.display.pwmEyeComfort,
                                "محافظ شیشه" to review.display.protectionGlass
                            )
                        )
                    }

                    item {
                        ExpandableSpecCard(
                            title = "باتری و شارژدهی آزمایشگاهی",
                            icon = Icons.Rounded.BatteryChargingFull,
                            initiallyExpanded = false,
                            rows = listOf(
                                "ظرفیت و فناوری" to review.battery.capacityMah,
                                "توان شارژ سیمی / بی‌سیم" to review.battery.chargingSpeed,
                                "زمان واقعی شارژ ۰ تا ۱۰۰٪" to review.battery.realChargeTime,
                                "تست Active Use (GSMArena)" to review.battery.activeUseScore,
                                "آداپتور داخل جعبه" to review.battery.chargerInBox
                            )
                        )
                    }

                    item {
                        ExpandableSpecCard(
                            title = stringResource(R.string.section_iran_market),
                            icon = Icons.Rounded.SignalCellularAlt,
                            initiallyExpanded = true,
                            rows = listOf(
                                "وضعیت ۵G و VoLTE در ایران" to review.iranMarket.fiveGStatus,
                                "رجیستری و گمرک" to review.iranMarket.registryCustomsNote,
                                "فروش مجدد و قطعات در ایران" to review.iranMarket.resaleLiquidity,
                                "پشتیبانی نرم‌افزاری" to review.iranMarket.softwareSupport,
                                "کیفیت ساخت، وزن و گواهی IP" to review.iranMarket.buildAndIp
                            )
                        )
                    }

                    // Pros & Hidden Cons
                    item {
                        ProsAndConsCard(pros = review.pros, hiddenCons = review.hiddenCons)
                    }

                    // Live Streaming Technical Follow-up Q&A
                    item {
                        FollowUpQaCard(
                            phoneModel = review.modelName,
                            input = uiState.followUpInput,
                            lastQuestion = uiState.lastFollowUpQuestion,
                            followUpState = uiState.followUpState,
                            onInputChange = onFollowUpInputChange,
                            onSend = onSendFollowUp
                        )
                    }

                    if (review.groundedSources.isNotEmpty()) {
                        item {
                            LiveSourcesStrip(sources = review.groundedSources)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun ForensicHeaderCard(
    review: ForensicPhoneReview,
    isPinned: Boolean,
    onToggleCompare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${review.brand} • ${review.releaseDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = review.modelName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "قیمت بازار ایران: ${review.approxPriceIran}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.width(12.dp))
                ScoreGaugeRing(
                    score = review.overallScore,
                    label = "امتیاز کل",
                    size = 86.dp
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = review.verdictHeadline,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = review.executiveSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleCompare,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analyzer_pin_compare_btn")
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.Check else Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPinned) "در لیست مقایسه قرار دارد" else "افزودن به مقایسه رو در رو"
                )
            }
        }
    }
}

@Composable
private fun ExpandableSpecCard(
    title: String,
    icon: ImageVector,
    initiallyExpanded: Boolean,
    rows: List<Pair<String, String>>
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    rows.forEachIndexed { index, (label, value) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (index < rows.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProsAndConsCard(
    pros: List<String>,
    hiddenCons: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (pros.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LabEmerald.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, LabEmerald.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = LabEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.section_pros),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    pros.forEach { pro ->
                        Text(
                            text = "• $pro",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (hiddenCons.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LabCoral.copy(alpha = 0.09f)),
                border = BorderStroke(1.dp, LabCoral.copy(alpha = 0.32f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = LabAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.section_cons),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    hiddenCons.forEach { con ->
                        Text(
                            text = "• $con",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FollowUpQaCard(
    phoneModel: String,
    input: String,
    lastQuestion: String,
    followUpState: FollowUpState,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.QuestionAnswer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${stringResource(R.string.analyzer_followup_label)} ($phoneModel)",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickFollowUpQuestions.forEach { preset ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSend(preset) },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            stringResource(R.string.analyzer_followup_placeholder),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("followup_question_input")
                )
                FilledIconButton(
                    onClick = { onSend(null) },
                    enabled = input.isNotBlank() && followUpState !is FollowUpState.Loading,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("followup_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_question)
                    )
                }
            }

            if (lastQuestion.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "پرسش: $lastQuestion",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        when (followUpState) {
                            FollowUpState.Idle -> Unit
                            FollowUpState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "در حال استخراج پاسخ فنی...",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            is FollowUpState.Streaming -> {
                                Text(
                                    text = followUpState.text,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            is FollowUpState.Success -> {
                                Text(
                                    text = followUpState.text,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            is FollowUpState.Error -> {
                                Text(
                                    text = followUpState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
