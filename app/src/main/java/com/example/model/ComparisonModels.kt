package com.example.model

data class ComparisonItem(
    val id: Long,
    val title: String,
    val category: String,
    val conceptOneName: String,
    val conceptOneTraits: List<String>,
    val conceptTwoName: String,
    val conceptTwoTraits: List<String>,
    val essentialDifference: String,
    val isCustom: Boolean,
    val isMastered: Boolean,
    val bestScore: Int,
    val attemptsCount: Int,
)

data class QuizCard(
    val id: String,
    val text: String,
    val correctConceptIndex: Int, // 1 for conceptOne, 2 for conceptTwo
)

data class MistakeDetail(
    val cardText: String,
    val chosenConceptName: String,
    val correctConceptName: String,
    val explanation: String,
)

data class QuizResult(
    val comparisonId: Long,
    val comparisonTitle: String,
    val conceptOneName: String,
    val conceptTwoName: String,
    val essentialDifference: String,
    val totalCards: Int,
    val correctCount: Int,
    val basePoints: Int,
    val masteryBonus: Int,
    val totalEarnedPoints: Int,
    val isFullMastery: Boolean,
    val mistakes: List<MistakeDetail>,
)

enum class BadgeTier(val requiredMastered: Int) {
    BRONZE(1),
    SILVER(3),
    GOLD(5),
}

data class AchievementBadge(
    val tier: BadgeTier,
    val title: String,
    val subtitle: String,
    val requirementText: String,
    val isUnlocked: Boolean,
    val currentProgress: Int,
    val targetProgress: Int,
)

data class StudentStats(
    val totalPoints: Int = 0,
    val masteredCount: Int = 0,
    val totalComparisonsCount: Int = 5,
    val masteryAccuracyPercent: Int = 0,
    val totalAttempts: Int = 0,
)
