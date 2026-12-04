package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.UserProgressStore
import com.example.data.repository.FarqRepository
import com.example.ui.viewmodel.FarqViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: FarqRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FarqRepository(database.comparisonDao(), UserProgressStore(context))
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `read string from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("ميزو", appName)
    }

    @Test
    fun `seeds five default geography comparisons with six traits each`() = runTest {
        repository.ensureSeeded()
        val items = repository.comparisonsFlow.first()
        assertEquals(5, items.size)
        items.forEach { item ->
            assertEquals(3, item.conceptOneTraits.size)
            assertEquals(3, item.conceptTwoTraits.size)
            assertTrue(item.essentialDifference.isNotBlank())
        }
    }

    @Test
    fun `quiz scoring awards 3 points per correct card plus 5 bonus on full mastery`() = runTest {
        val viewModel = FarqViewModel(repository)
        advanceUntilIdle()
        val first = repository.comparisonsFlow.first().first()

        // Partial score: 4 correct, 2 wrong -> 4 * 3 = 12 points, no bonus
        viewModel.startQuiz(first)
        val cards = viewModel.quizSession.value.cards
        cards.forEachIndexed { index, card ->
            val assigned = if (index < 2) {
                if (card.correctConceptIndex == 1) 2 else 1
            } else {
                card.correctConceptIndex
            }
            viewModel.assignCardToBox(card.id, assigned)
        }
        val partialResult = viewModel.verifyQuiz()
        advanceUntilIdle()
        assertNotNull(partialResult)
        assertEquals(4, partialResult!!.correctCount)
        assertEquals(12, partialResult.totalEarnedPoints)
        assertFalse(partialResult.isFullMastery)
        assertEquals(2, partialResult.mistakes.size)

        // Full mastery: 6 correct -> 6 * 3 + 5 = 23 points
        viewModel.startQuiz(first)
        viewModel.quizSession.value.cards.forEach { card ->
            viewModel.assignCardToBox(card.id, card.correctConceptIndex)
        }
        val masteryResult = viewModel.verifyQuiz()
        advanceUntilIdle()
        assertNotNull(masteryResult)
        assertEquals(6, masteryResult!!.correctCount)
        assertEquals(18, masteryResult.basePoints)
        assertEquals(5, masteryResult.masteryBonus)
        assertEquals(23, masteryResult.totalEarnedPoints)
        assertTrue(masteryResult.isFullMastery)
        assertTrue(masteryResult.mistakes.isEmpty())
    }

    @Test
    fun `badges unlock progressively at 1, 3, and 5 mastered comparisons and reset clears progress`() = runTest {
        repository.ensureSeeded()
        val items = repository.comparisonsFlow.first()

        // Master 1 -> Bronze unlocked
        repository.recordQuizOutcome(items[0].id, 6, 6, 23, true)
        var badges = repository.badgesFlow.first()
        assertTrue(badges[0].isUnlocked)
        assertFalse(badges[1].isUnlocked)
        assertFalse(badges[2].isUnlocked)

        // Master 3 -> Silver unlocked
        repository.recordQuizOutcome(items[1].id, 6, 6, 23, true)
        repository.recordQuizOutcome(items[2].id, 6, 6, 23, true)
        badges = repository.badgesFlow.first()
        assertTrue(badges[0].isUnlocked)
        assertTrue(badges[1].isUnlocked)
        assertFalse(badges[2].isUnlocked)

        // Master 5 -> Gold unlocked
        repository.recordQuizOutcome(items[3].id, 6, 6, 23, true)
        repository.recordQuizOutcome(items[4].id, 6, 6, 23, true)
        badges = repository.badgesFlow.first()
        assertTrue(badges.all { it.isUnlocked })

        // Add custom comparison, then reset everything
        repository.addCustomComparison(
            conceptOneName = "أ",
            conceptOneTraits = listOf("١", "٢", "٣"),
            conceptTwoName = "ب",
            conceptTwoTraits = listOf("٤", "٥", "٦"),
            essentialDifference = "فرق",
        )
        assertEquals(6, repository.comparisonsFlow.first().size)

        repository.resetAllData()
        val afterResetComparisons = repository.comparisonsFlow.first()
        val afterResetStats = repository.statsFlow.first()
        assertEquals(5, afterResetComparisons.size)
        assertEquals(0, afterResetStats.totalPoints)
        assertEquals(0, afterResetStats.masteredCount)
        assertEquals(0, afterResetStats.totalAttempts)
    }
}
