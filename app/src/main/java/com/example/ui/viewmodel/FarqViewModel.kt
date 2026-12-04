package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.FarqRepository
import com.example.model.AchievementBadge
import com.example.model.ComparisonItem
import com.example.model.MistakeDetail
import com.example.model.QuizCard
import com.example.model.QuizResult
import com.example.model.StudentStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val comparison: ComparisonItem? = null,
    val cards: List<QuizCard> = emptyList(),
    val assignments: Map<String, Int?> = emptyMap(),
    val selectedCardId: String? = null,
    val isHintVisible: Boolean = false,
)

class FarqViewModel(
    private val repository: FarqRepository,
) : ViewModel() {

    val comparisons: StateFlow<List<ComparisonItem>> = repository.comparisonsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val stats: StateFlow<StudentStats> = repository.statsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StudentStats(),
        )

    val badges: StateFlow<List<AchievementBadge>> = repository.badgesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val hasCompletedOnboarding: StateFlow<Boolean?> = repository.hasCompletedOnboardingFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    val studentName: StateFlow<String> = repository.studentNameFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "",
        )

    val isDarkTheme: StateFlow<Boolean?> = repository.isDarkThemeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _lastQuizResult = MutableStateFlow<QuizResult?>(null)
    val lastQuizResult: StateFlow<QuizResult?> = _lastQuizResult.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.markOnboardingCompleted()
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun saveStudentName(name: String) {
        viewModelScope.launch {
            repository.saveStudentName(name)
        }
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(!currentlyDark)
        }
    }

    fun getComparisonById(id: Long): ComparisonItem? {
        return comparisons.value.firstOrNull { it.id == id }
    }

    fun startQuiz(comparison: ComparisonItem) {
        val oneCards = comparison.conceptOneTraits.mapIndexed { index, trait ->
            QuizCard(id = "c1_$index", text = trait, correctConceptIndex = 1)
        }
        val twoCards = comparison.conceptTwoTraits.mapIndexed { index, trait ->
            QuizCard(id = "c2_$index", text = trait, correctConceptIndex = 2)
        }
        val shuffledCards = (oneCards + twoCards).shuffled()
        _quizSession.value = QuizSessionState(
            comparison = comparison,
            cards = shuffledCards,
            assignments = shuffledCards.associate { it.id to null },
            selectedCardId = null,
            isHintVisible = false,
        )
        _lastQuizResult.value = null
    }

    fun selectCard(cardId: String) {
        _quizSession.update { state ->
            val nextSelection = if (state.selectedCardId == cardId) null else cardId
            state.copy(selectedCardId = nextSelection)
        }
    }

    fun assignCardToBox(cardId: String, boxIndex: Int) {
        _quizSession.update { state ->
            val updated = state.assignments.toMutableMap()
            updated[cardId] = boxIndex
            state.copy(
                assignments = updated,
                selectedCardId = null,
            )
        }
    }

    fun assignSelectedCardToBox(boxIndex: Int) {
        val selectedId = _quizSession.value.selectedCardId ?: return
        assignCardToBox(selectedId, boxIndex)
    }

    fun unassignCard(cardId: String) {
        _quizSession.update { state ->
            val updated = state.assignments.toMutableMap()
            updated[cardId] = null
            state.copy(assignments = updated)
        }
    }

    fun toggleHint() {
        _quizSession.update { state ->
            state.copy(isHintVisible = !state.isHintVisible)
        }
    }

    fun verifyQuiz(): QuizResult? {
        val session = _quizSession.value
        val comparison = session.comparison ?: return null
        if (session.cards.isEmpty()) return null

        var correctCount = 0
        val mistakes = mutableListOf<MistakeDetail>()

        for (card in session.cards) {
            val chosen = session.assignments[card.id]
            if (chosen == card.correctConceptIndex) {
                correctCount++
            } else {
                val chosenName = when (chosen) {
                    1 -> comparison.conceptOneName
                    2 -> comparison.conceptTwoName
                    else -> "غير مصنّف"
                }
                val correctName = if (card.correctConceptIndex == 1) {
                    comparison.conceptOneName
                } else {
                    comparison.conceptTwoName
                }
                val explanation = "تنتمي هذه الخاصية إلى «$correctName» لأنها تعبّر عن سماته الأساسية. تذكّر الفارق الجوهري: ${comparison.essentialDifference}"
                mistakes.add(
                    MistakeDetail(
                        cardText = card.text,
                        chosenConceptName = chosenName,
                        correctConceptName = correctName,
                        explanation = explanation,
                    ),
                )
            }
        }

        val totalCards = session.cards.size
        val isFullMastery = correctCount == totalCards
        val basePoints = correctCount * 3
        val masteryBonus = if (isFullMastery) 5 else 0
        val totalEarned = basePoints + masteryBonus

        val result = QuizResult(
            comparisonId = comparison.id,
            comparisonTitle = comparison.title,
            conceptOneName = comparison.conceptOneName,
            conceptTwoName = comparison.conceptTwoName,
            essentialDifference = comparison.essentialDifference,
            totalCards = totalCards,
            correctCount = correctCount,
            basePoints = basePoints,
            masteryBonus = masteryBonus,
            totalEarnedPoints = totalEarned,
            isFullMastery = isFullMastery,
            mistakes = mistakes,
        )

        _lastQuizResult.value = result
        viewModelScope.launch {
            repository.recordQuizOutcome(
                comparisonId = comparison.id,
                correctCount = correctCount,
                totalCards = totalCards,
                earnedPoints = totalEarned,
                isFullMastery = isFullMastery,
            )
        }
        return result
    }

    fun addCustomComparison(
        title: String? = null,
        category: String = "مناخ",
        conceptOneName: String,
        conceptOneTraits: List<String>,
        conceptTwoName: String,
        conceptTwoTraits: List<String>,
        essentialDifference: String,
    ) {
        viewModelScope.launch {
            repository.addCustomComparison(
                title = title,
                category = category,
                conceptOneName = conceptOneName,
                conceptOneTraits = conceptOneTraits,
                conceptTwoName = conceptTwoName,
                conceptTwoTraits = conceptTwoTraits,
                essentialDifference = essentialDifference,
            )
        }
    }

    fun deleteComparison(id: Long) {
        viewModelScope.launch {
            repository.deleteComparison(id)
        }
    }

    fun deleteCustomComparison(id: Long) {
        viewModelScope.launch {
            repository.deleteComparison(id)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }

    class Factory(private val repository: FarqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FarqViewModel::class.java)) {
                return FarqViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
