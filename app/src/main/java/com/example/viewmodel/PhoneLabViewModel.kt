package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.PhoneAiRepository
import com.example.data.PreferencesRepository
import com.example.data.model.AdvisorResult
import com.example.data.model.BudgetTier
import com.example.data.model.FollowUpState
import com.example.data.model.ForensicPhoneReview
import com.example.data.model.LoadState
import com.example.data.model.PhoneComparisonResult
import com.example.data.model.PriorityFocus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "PhoneLabViewModel"

enum class MainTab {
    ADVISOR,
    ANALYZER,
    COMPARE
}

data class PhoneLabUiState(
    val activeTab: MainTab = MainTab.ADVISOR,
    val tabHistory: List<MainTab> = emptyList(),
    // Tab 1: Advisor
    val expectationsText: String = "",
    val selectedBudget: BudgetTier = BudgetTier.UPPER_MID,
    val customMinMillion: String = "",
    val customMaxMillion: String = "",
    val selectedPriorities: Set<PriorityFocus> = setOf(PriorityFocus.CAMERA, PriorityFocus.VALUE),
    val selectedBrands: Set<String> = emptySet(),
    val advisorState: LoadState<AdvisorResult> = LoadState.Idle,
    // Tab 2: Analyzer
    val analyzerQuery: String = "",
    val forensicState: LoadState<ForensicPhoneReview> = LoadState.Idle,
    val followUpInput: String = "",
    val lastFollowUpQuestion: String = "",
    val followUpState: FollowUpState = FollowUpState.Idle,
    // Tab 3: Compare
    val comparePhoneA: String = "",
    val comparePhoneB: String = "",
    val pinnedComparePhones: List<String> = emptyList(),
    val showOnlyDifferences: Boolean = false,
    val comparisonState: LoadState<PhoneComparisonResult> = LoadState.Idle
)

class PhoneLabViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = PhoneAiRepository()
    private val prefsRepository = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PhoneLabUiState())
    val uiState: StateFlow<PhoneLabUiState> = _uiState.asStateFlow()

    val recentQueries: StateFlow<List<String>> = prefsRepository.recentQueries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val darkThemePreference: StateFlow<Boolean?> = prefsRepository.darkThemePreference
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    private var advisorJob: Job? = null
    private var analyzerJob: Job? = null
    private var compareJob: Job? = null
    private var followUpJob: Job? = null

    fun selectTab(tab: MainTab) {
        _uiState.update { current ->
            if (current.activeTab == tab) current
            else current.copy(
                activeTab = tab,
                tabHistory = (current.tabHistory + current.activeTab).takeLast(5)
            )
        }
    }

    fun navigateBack(): Boolean {
        val history = _uiState.value.tabHistory
        if (history.isEmpty()) return false
        val previous = history.last()
        _uiState.update {
            it.copy(
                activeTab = previous,
                tabHistory = history.dropLast(1)
            )
        }
        return true
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkTheme(!currentlyDark)
        }
    }

    // --- Advisor Controls ---

    fun updateExpectations(text: String) {
        _uiState.update { it.copy(expectationsText = text) }
    }

    fun selectBudgetTier(tier: BudgetTier) {
        _uiState.update { it.copy(selectedBudget = tier) }
    }

    fun updateCustomMin(value: String) {
        val digits = value.filter { it.isDigit() }.take(3)
        _uiState.update { it.copy(customMinMillion = digits) }
    }

    fun updateCustomMax(value: String) {
        val digits = value.filter { it.isDigit() }.take(3)
        _uiState.update { it.copy(customMaxMillion = digits) }
    }

    fun togglePriority(focus: PriorityFocus) {
        _uiState.update { state ->
            val updated = if (focus in state.selectedPriorities) {
                state.selectedPriorities - focus
            } else {
                state.selectedPriorities + focus
            }
            state.copy(selectedPriorities = updated)
        }
    }

    fun toggleBrand(brand: String) {
        _uiState.update { state ->
            val updated = if (brand in state.selectedBrands) {
                state.selectedBrands - brand
            } else {
                state.selectedBrands + brand
            }
            state.copy(selectedBrands = updated)
        }
    }

    fun applyRecentQuery(query: String) {
        _uiState.update { it.copy(expectationsText = query) }
        searchPhonesByExpectations()
    }

    fun searchPhonesByExpectations() {
        val snapshot = _uiState.value
        advisorJob?.cancel()
        advisorJob = viewModelScope.launch {
            _uiState.update { it.copy(advisorState = LoadState.Loading) }
            if (snapshot.expectationsText.isNotBlank()) {
                prefsRepository.saveRecentQuery(snapshot.expectationsText)
            }
            try {
                val result = aiRepository.findBestPhones(
                    expectations = snapshot.expectationsText,
                    budgetTier = snapshot.selectedBudget,
                    customMinMillion = snapshot.customMinMillion,
                    customMaxMillion = snapshot.customMaxMillion,
                    priorities = snapshot.selectedPriorities,
                    preferredBrands = snapshot.selectedBrands
                )
                if (result.recommendations.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            advisorState = LoadState.Error("مدلی با این مشخصات یافت نشد. لطفاً بودجه یا فیلترها را کمی منعطف‌تر کنید.")
                        )
                    }
                } else {
                    _uiState.update { it.copy(advisorState = LoadState.Success(result)) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Advisor search timed out", e)
                _uiState.update {
                    it.copy(
                        advisorState = LoadState.Error("زمان جستجو به پایان رسید (۶۰ ثانیه). لطفاً دوباره تلاش کنید.")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Advisor search failed", e)
                _uiState.update {
                    it.copy(
                        advisorState = LoadState.Error(
                            e.localizedMessage ?: "خطا در ارتباط با موتور تحلیل هوشمند."
                        )
                    )
                }
            }
        }
    }

    // --- Forensic Analyzer Controls ---

    fun updateAnalyzerQuery(query: String) {
        _uiState.update { it.copy(analyzerQuery = query) }
    }

    fun openDeepDiveForPhone(modelName: String) {
        _uiState.update { current ->
            current.copy(
                activeTab = MainTab.ANALYZER,
                tabHistory = if (current.activeTab != MainTab.ANALYZER) {
                    (current.tabHistory + current.activeTab).takeLast(5)
                } else current.tabHistory,
                analyzerQuery = modelName,
                followUpInput = "",
                lastFollowUpQuestion = "",
                followUpState = FollowUpState.Idle
            )
        }
        analyzePhone(modelName)
    }

    fun analyzePhone(modelNameOverride: String? = null) {
        val targetModel = (modelNameOverride ?: _uiState.value.analyzerQuery).trim()
        if (targetModel.isBlank()) return

        analyzerJob?.cancel()
        followUpJob?.cancel()
        analyzerJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    analyzerQuery = targetModel,
                    forensicState = LoadState.Loading,
                    followUpState = FollowUpState.Idle,
                    lastFollowUpQuestion = ""
                )
            }
            try {
                val review = aiRepository.analyzePhoneForensically(targetModel)
                _uiState.update { it.copy(forensicState = LoadState.Success(review)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Forensic analysis timed out", e)
                _uiState.update {
                    it.copy(
                        forensicState = LoadState.Error("بررسی موشکافانه بیش از ۶۰ ثانیه طول کشید. لطفاً دوباره امتحان کنید.")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Forensic analysis failed", e)
                _uiState.update {
                    it.copy(
                        forensicState = LoadState.Error(
                            e.localizedMessage ?: "خطا در دریافت داده‌های بررسی موشکافانه."
                        )
                    )
                }
            }
        }
    }

    fun updateFollowUpInput(text: String) {
        _uiState.update { it.copy(followUpInput = text) }
    }

    fun askFollowUpQuestion(presetQuestion: String? = null) {
        val currentState = _uiState.value
        val activeReview = (currentState.forensicState as? LoadState.Success)?.data ?: return
        val question = (presetQuestion ?: currentState.followUpInput).trim()
        if (question.isBlank()) return

        followUpJob?.cancel()
        followUpJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    followUpInput = "",
                    lastFollowUpQuestion = question,
                    followUpState = FollowUpState.Loading
                )
            }
            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiRepository.streamFollowUpQuestion(activeReview.modelName, question).collect { chunk ->
                        accumulated.append(chunk)
                        _uiState.update {
                            it.copy(followUpState = FollowUpState.Streaming(accumulated.toString()))
                        }
                    }
                }
                if (accumulated.isNotBlank()) {
                    _uiState.update {
                        it.copy(followUpState = FollowUpState.Success(accumulated.toString()))
                    }
                } else {
                    _uiState.update {
                        it.copy(followUpState = FollowUpState.Error("پاسخی دریافت نشد."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Follow-up streaming timed out", e)
                _uiState.update {
                    it.copy(followUpState = FollowUpState.Error("زمان پاسخ‌گویی به پایان رسید."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Follow-up streaming failed", e)
                _uiState.update {
                    it.copy(
                        followUpState = FollowUpState.Error(
                            e.localizedMessage ?: "خطا در پاسخ به سؤال فنی."
                        )
                    )
                }
            }
        }
    }

    // --- Head-to-Head Compare Controls ---

    fun togglePinForCompare(modelName: String) {
        _uiState.update { state ->
            val current = state.pinnedComparePhones
            val updated = when {
                modelName in current -> current - modelName
                current.size >= 2 -> listOf(current.last(), modelName)
                else -> current + modelName
            }
            val phoneA = updated.getOrNull(0) ?: state.comparePhoneA
            val phoneB = updated.getOrNull(1) ?: state.comparePhoneB
            state.copy(
                pinnedComparePhones = updated,
                comparePhoneA = phoneA,
                comparePhoneB = phoneB
            )
        }
    }

    fun launchCompareFromTray() {
        val pinned = _uiState.value.pinnedComparePhones
        if (pinned.size < 2) return
        _uiState.update { current ->
            current.copy(
                activeTab = MainTab.COMPARE,
                tabHistory = if (current.activeTab != MainTab.COMPARE) {
                    (current.tabHistory + current.activeTab).takeLast(5)
                } else current.tabHistory,
                comparePhoneA = pinned[0],
                comparePhoneB = pinned[1]
            )
        }
        runComparison(pinned[0], pinned[1])
    }

    fun updateComparePhoneA(value: String) {
        _uiState.update { it.copy(comparePhoneA = value) }
    }

    fun updateComparePhoneB(value: String) {
        _uiState.update { it.copy(comparePhoneB = value) }
    }

    fun swapComparePhones() {
        _uiState.update {
            it.copy(
                comparePhoneA = it.comparePhoneB,
                comparePhoneB = it.comparePhoneA
            )
        }
    }

    fun toggleShowOnlyDifferences(onlyDiffs: Boolean) {
        _uiState.update { it.copy(showOnlyDifferences = onlyDiffs) }
    }

    fun runComparison(phoneAOverride: String? = null, phoneBOverride: String? = null) {
        val a = (phoneAOverride ?: _uiState.value.comparePhoneA).trim()
        val b = (phoneBOverride ?: _uiState.value.comparePhoneB).trim()
        if (a.isBlank() || b.isBlank()) return

        compareJob?.cancel()
        compareJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    comparePhoneA = a,
                    comparePhoneB = b,
                    comparisonState = LoadState.Loading
                )
            }
            try {
                val result = aiRepository.comparePhones(a, b)
                _uiState.update { it.copy(comparisonState = LoadState.Success(result)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Comparison timed out", e)
                _uiState.update {
                    it.copy(
                        comparisonState = LoadState.Error("مقایسه بیش از ۶۰ ثانیه طول کشید. لطفاً دوباره تلاش کنید.")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Comparison failed", e)
                _uiState.update {
                    it.copy(
                        comparisonState = LoadState.Error(
                            e.localizedMessage ?: "خطا در انجام مقایسه موشکافانه."
                        )
                    )
                }
            }
        }
    }
}
