package com.puzzlex.mindchallenge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleLogicTest {
    @Test fun ropeDirectionSequenceIsValidated() {
        assertTrue(PuzzleLogic.ropeCorrect(0, "UP"))
        assertTrue(PuzzleLogic.ropeCorrect(4, "RIGHT"))
        assertFalse(PuzzleLogic.ropeCorrect(1, "DOWN"))
        assertFalse(PuzzleLogic.ropeCorrect(8, "UP"))
    }

    @Test fun pictureQuizAnswersAreValidated() {
        assertTrue(PuzzleLogic.pictureCorrect(0, "Apple"))
        assertTrue(PuzzleLogic.pictureCorrect(2, "Elephant"))
        assertFalse(PuzzleLogic.pictureCorrect(1, "Cloud"))
    }

    @Test fun numberChallengeComputesExpectedSums() {
        assertEquals(12, PuzzleLogic.numberAnswer(0))
        assertEquals(20, PuzzleLogic.numberAnswer(3))
        assertEquals(null, PuzzleLogic.numberAnswer(99))
    }

    @Test fun dailyPatternsHaveExpectedMissingNumbers() {
        assertEquals(8, PuzzleLogic.dailyAnswer(0))
        assertEquals(12, PuzzleLogic.dailyAnswer(1))
        assertEquals(20, PuzzleLogic.dailyAnswer(2))
        assertEquals(null, PuzzleLogic.dailyAnswer(-1))
    }

    @Test fun memoryCardsMatchOnlyWhenSymbolsAreEqual() {
        assertTrue(PuzzleLogic.memoryMatch("🐼", "🐼"))
        assertFalse(PuzzleLogic.memoryMatch("🐼", "🚀"))
    }
}
