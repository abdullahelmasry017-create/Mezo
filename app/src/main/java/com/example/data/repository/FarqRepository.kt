package com.example.data.repository

import com.example.data.local.ComparisonDao
import com.example.data.local.ComparisonEntity
import com.example.data.local.DefaultComparisons
import com.example.data.local.UserProgressStore
import com.example.data.local.encodeTraits
import com.example.data.local.toDomain
import com.example.model.AchievementBadge
import com.example.model.BadgeTier
import com.example.model.ComparisonItem
import com.example.model.StudentStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FarqRepository(
    private val comparisonDao: ComparisonDao,
    private val progressStore: UserProgressStore,
) {
    val comparisonsFlow: Flow<List<ComparisonItem>> =
        comparisonDao.observeAllComparisons().map { list -> list.map { it.toDomain() } }

    val hasCompletedOnboardingFlow: Flow<Boolean> =
        progressStore.progressFlow.map { it.hasCompletedOnboarding }

    val studentNameFlow: Flow<String> =
        progressStore.progressFlow.map { it.studentName }

    val isDarkThemeFlow: Flow<Boolean?> =
        progressStore.progressFlow.map { it.isDarkTheme }

    val statsFlow: Flow<StudentStats> = combine(
        comparisonsFlow,
        progressStore.progressFlow,
    ) { comparisons, progress ->
        val masteredCount = comparisons.count { it.isMastered }
        val accuracy = if (progress.totalAttempts > 0) {
            ((progress.perfectAttempts.toFloat() / progress.totalAttempts.toFloat()) * 100f)
                .toInt()
                .coerceIn(0, 100)
        } else {
            0
        }
        StudentStats(
            totalPoints = progress.totalPoints,
            masteredCount = masteredCount,
            totalComparisonsCount = comparisons.size,
            masteryAccuracyPercent = accuracy,
            totalAttempts = progress.totalAttempts,
        )
    }

    val badgesFlow: Flow<List<AchievementBadge>> = comparisonsFlow.map { comparisons ->
        val masteredCount = comparisons.count { it.isMastered }
        listOf(
            AchievementBadge(
                tier = BadgeTier.BRONZE,
                title = "مميّز مبتدئ",
                subtitle = "مستكشف المفاهيم",
                requirementText = "يُفتح عند إتقان مقارنة واحدة",
                isUnlocked = masteredCount >= BadgeTier.BRONZE.requiredMastered,
                currentProgress = masteredCount.coerceAtMost(BadgeTier.BRONZE.requiredMastered),
                targetProgress = BadgeTier.BRONZE.requiredMastered,
            ),
            AchievementBadge(
                tier = BadgeTier.SILVER,
                title = "مستكشف الخرائط",
                subtitle = "خبير المقارنات",
                requirementText = "يُفتح عند إتقان 3 مقارنات",
                isUnlocked = masteredCount >= BadgeTier.SILVER.requiredMastered,
                currentProgress = masteredCount.coerceAtMost(BadgeTier.SILVER.requiredMastered),
                targetProgress = BadgeTier.SILVER.requiredMastered,
            ),
            AchievementBadge(
                tier = BadgeTier.GOLD,
                title = "خبير التمييز",
                subtitle = "بطل الجغرافيا",
                requirementText = "يُفتح عند إتقان 5 مقارنات",
                isUnlocked = masteredCount >= BadgeTier.GOLD.requiredMastered,
                currentProgress = masteredCount.coerceAtMost(BadgeTier.GOLD.requiredMastered),
                targetProgress = BadgeTier.GOLD.requiredMastered,
            ),
        )
    }

    suspend fun ensureSeeded() {
        if (comparisonDao.count() == 0) {
            comparisonDao.insertAll(DefaultComparisons.createInitialEntities())
        }
    }

    suspend fun markOnboardingCompleted() {
        progressStore.setOnboardingCompleted()
    }

    suspend fun saveStudentName(name: String) {
        progressStore.saveStudentName(name)
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        progressStore.setDarkTheme(isDark)
    }

    fun observeComparison(id: Long): Flow<ComparisonItem?> =
        comparisonDao.observeComparisonById(id).map { it?.toDomain() }

    suspend fun addCustomComparison(
        title: String? = null,
        category: String = "مناخ",
        conceptOneName: String,
        conceptOneTraits: List<String>,
        conceptTwoName: String,
        conceptTwoTraits: List<String>,
        essentialDifference: String,
    ): Long {
        val cleanOne = conceptOneName.trim()
        val cleanTwo = conceptTwoName.trim()
        val resolvedTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: "$cleanOne و$cleanTwo"
        val entity = ComparisonEntity(
            title = resolvedTitle,
            category = category.trim().ifEmpty { "مناخ" },
            conceptOneName = cleanOne,
            conceptOneTraits = conceptOneTraits.encodeTraits(),
            conceptTwoName = cleanTwo,
            conceptTwoTraits = conceptTwoTraits.encodeTraits(),
            essentialDifference = essentialDifference.trim(),
            isCustom = true,
        )
        return comparisonDao.insert(entity)
    }

    suspend fun deleteComparison(id: Long) {
        comparisonDao.deleteById(id)
    }

    suspend fun deleteCustomComparison(id: Long) {
        comparisonDao.deleteById(id)
    }

    suspend fun recordQuizOutcome(
        comparisonId: Long,
        correctCount: Int,
        totalCards: Int,
        earnedPoints: Int,
        isFullMastery: Boolean,
    ) {
        progressStore.recordQuizAttempt(
            earnedPoints = earnedPoints,
            correctCount = correctCount,
            totalQuestions = totalCards,
            isPerfect = isFullMastery,
        )
        val existing = comparisonDao.getComparisonById(comparisonId) ?: return
        comparisonDao.update(
            existing.copy(
                isMastered = existing.isMastered || isFullMastery,
                bestScore = maxOf(existing.bestScore, correctCount),
                attemptsCount = existing.attemptsCount + 1,
            ),
        )
    }

    suspend fun resetAllData() {
        progressStore.resetProgress()
        comparisonDao.deleteAll()
        comparisonDao.insertAll(DefaultComparisons.createInitialEntities())
    }
}
