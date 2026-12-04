package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "farq_user_progress",
)

data class StoredProgress(
    val hasCompletedOnboarding: Boolean = false,
    val totalPoints: Int = 0,
    val totalAttempts: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val perfectAttempts: Int = 0,
    val studentName: String = "",
    val isDarkTheme: Boolean? = null,
)

class UserProgressStore(private val context: Context) {
    private object Keys {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val TOTAL_POINTS = intPreferencesKey("total_points")
        val TOTAL_ATTEMPTS = intPreferencesKey("total_attempts")
        val TOTAL_CORRECT_ANSWERS = intPreferencesKey("total_correct_answers")
        val TOTAL_QUESTIONS_ANSWERED = intPreferencesKey("total_questions_answered")
        val PERFECT_ATTEMPTS = intPreferencesKey("perfect_attempts")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
    }

    val progressFlow: Flow<StoredProgress> = context.userProgressDataStore.data.map { prefs ->
        StoredProgress(
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            totalPoints = prefs[Keys.TOTAL_POINTS] ?: 0,
            totalAttempts = prefs[Keys.TOTAL_ATTEMPTS] ?: 0,
            totalCorrectAnswers = prefs[Keys.TOTAL_CORRECT_ANSWERS] ?: 0,
            totalQuestionsAnswered = prefs[Keys.TOTAL_QUESTIONS_ANSWERED] ?: 0,
            perfectAttempts = prefs[Keys.PERFECT_ATTEMPTS] ?: 0,
            studentName = prefs[Keys.STUDENT_NAME] ?: "",
            isDarkTheme = prefs[Keys.IS_DARK_THEME],
        )
    }

    suspend fun setOnboardingCompleted() {
        context.userProgressDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = true
        }
    }

    suspend fun saveStudentName(name: String) {
        context.userProgressDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim().take(20)
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.userProgressDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun recordQuizAttempt(
        earnedPoints: Int,
        correctCount: Int,
        totalQuestions: Int,
        isPerfect: Boolean,
    ) {
        context.userProgressDataStore.edit { prefs ->
            prefs[Keys.TOTAL_POINTS] = (prefs[Keys.TOTAL_POINTS] ?: 0) + earnedPoints
            prefs[Keys.TOTAL_ATTEMPTS] = (prefs[Keys.TOTAL_ATTEMPTS] ?: 0) + 1
            prefs[Keys.TOTAL_CORRECT_ANSWERS] = (prefs[Keys.TOTAL_CORRECT_ANSWERS] ?: 0) + correctCount
            prefs[Keys.TOTAL_QUESTIONS_ANSWERED] = (prefs[Keys.TOTAL_QUESTIONS_ANSWERED] ?: 0) + totalQuestions
            if (isPerfect) {
                prefs[Keys.PERFECT_ATTEMPTS] = (prefs[Keys.PERFECT_ATTEMPTS] ?: 0) + 1
            }
        }
    }

    suspend fun resetProgress() {
        context.userProgressDataStore.edit { prefs ->
            prefs[Keys.TOTAL_POINTS] = 0
            prefs[Keys.TOTAL_ATTEMPTS] = 0
            prefs[Keys.TOTAL_CORRECT_ANSWERS] = 0
            prefs[Keys.TOTAL_QUESTIONS_ANSWERED] = 0
            prefs[Keys.PERFECT_ATTEMPTS] = 0
        }
    }
}
