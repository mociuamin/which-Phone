package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.screens.AdvisorScreen
import com.example.ui.screens.AnalyzerScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.theme.GoushiSanjTheme
import com.example.viewmodel.MainTab
import com.example.viewmodel.PhoneLabViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: PhoneLabViewModel = viewModel()
            val darkPref by viewModel.darkThemePreference.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = darkPref ?: systemDark

            GoushiSanjTheme(darkTheme = isDark) {
                GoushiSanjApp(
                    viewModel = viewModel,
                    isDarkTheme = isDark,
                    onToggleTheme = { viewModel.toggleDarkTheme(isDark) }
                )
            }
        }
    }
}

private data class NavTabMeta(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val appNavTabs = listOf(
    NavTabMeta(
        tab = MainTab.ADVISOR,
        labelRes = R.string.tab_advisor,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        tag = "nav_advisor"
    ),
    NavTabMeta(
        tab = MainTab.ANALYZER,
        labelRes = R.string.tab_analyzer,
        selectedIcon = Icons.Rounded.Science,
        unselectedIcon = Icons.Outlined.Science,
        tag = "nav_analyzer"
    ),
    NavTabMeta(
        tab = MainTab.COMPARE,
        labelRes = R.string.tab_compare,
        selectedIcon = Icons.Rounded.CompareArrows,
        unselectedIcon = Icons.Outlined.CompareArrows,
        tag = "nav_compare"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoushiSanjApp(
    viewModel: PhoneLabViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentQueries by viewModel.recentQueries.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.tabHistory.isNotEmpty()) {
        viewModel.navigateBack()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "آزمایشگاه خرید موبایل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_btn")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.cd_toggle_theme),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        appNavTabs.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val showBadge = item.tab == MainTab.COMPARE && uiState.pinnedComparePhones.isNotEmpty()
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (showBadge) {
                                                Badge {
                                                    Text("${uiState.pinnedComparePhones.size}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        appNavTabs.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val showBadge = item.tab == MainTab.COMPARE && uiState.pinnedComparePhones.isNotEmpty()
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (showBadge) {
                                                Badge { Text("${uiState.pinnedComparePhones.size}") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.activeTab) {
                        MainTab.ADVISOR -> {
                            AdvisorScreen(
                                uiState = uiState,
                                recentQueries = recentQueries,
                                onExpectationsChange = viewModel::updateExpectations,
                                onBudgetSelect = viewModel::selectBudgetTier,
                                onCustomMinChange = viewModel::updateCustomMin,
                                onCustomMaxChange = viewModel::updateCustomMax,
                                onTogglePriority = viewModel::togglePriority,
                                onToggleBrand = viewModel::toggleBrand,
                                onApplyRecent = viewModel::applyRecentQuery,
                                onSearchClick = viewModel::searchPhonesByExpectations,
                                onOpenDeepDive = viewModel::openDeepDiveForPhone,
                                onToggleCompare = viewModel::togglePinForCompare
                            )
                        }

                        MainTab.ANALYZER -> {
                            AnalyzerScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateAnalyzerQuery,
                                onAnalyzeClick = { viewModel.analyzePhone() },
                                onSelectTrending = { model -> viewModel.analyzePhone(model) },
                                onToggleCompare = viewModel::togglePinForCompare,
                                onFollowUpInputChange = viewModel::updateFollowUpInput,
                                onSendFollowUp = viewModel::askFollowUpQuestion
                            )
                        }

                        MainTab.COMPARE -> {
                            CompareScreen(
                                uiState = uiState,
                                onPhoneAChange = viewModel::updateComparePhoneA,
                                onPhoneBChange = viewModel::updateComparePhoneB,
                                onSwapPhones = viewModel::swapComparePhones,
                                onCompareClick = { viewModel.runComparison() },
                                onSelectShowdown = { a, b -> viewModel.runComparison(a, b) },
                                onToggleOnlyDiffs = viewModel::toggleShowOnlyDifferences
                            )
                        }
                    }

                    // Floating Quick-Compare Tray when pinned phones exist and not already on Compare tab
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.activeTab != MainTab.COMPARE && uiState.pinnedComparePhones.isNotEmpty(),
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        CompareFloatingTray(
                            pinnedPhones = uiState.pinnedComparePhones,
                            onCompareNow = viewModel::launchCompareFromTray
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareFloatingTray(
    pinnedPhones: List<String>,
    onCompareNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (pinnedPhones.size == 2) "آماده مقایسه موشکافانه" else "۱ گوشی برای مقایسه انتخاب شد",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = pinnedPhones.joinToString("  VS  "),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onCompareNow,
                enabled = pinnedPhones.size >= 2,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.testTag("floating_compare_now_btn")
            ) {
                Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (pinnedPhones.size >= 2) "مقایسه کن" else "۱ مدل دیگر",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
