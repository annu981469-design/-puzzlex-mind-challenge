package com.puzzlex.mindchallenge

import org.junit.Assert.*
import org.junit.Test

class PuzzleLogicTest {
    @Test fun arrowOnlyEscapesWhenItsRayIsClear() {
        val blocked = listOf("RIGHT","UP","","","")
        assertFalse(PuzzleLogic.arrowCanExit(0, blocked, 5))
        assertTrue(PuzzleLogic.arrowCanExit(1, blocked, 5))
    }
    @Test fun generatedMathQuestionsHaveFourChoicesAndCorrectAnswer() {
        val first = PuzzleLogic.numberQuestion(1, 1234L)
        val second = PuzzleLogic.numberQuestion(2, 1234L)
        assertTrue(first.options.contains(first.answer))
        assertTrue(second.options.contains(second.answer))
        assertEquals(4, first.options.size)
        assertNotEquals(first.prompt, second.prompt)
    }
    @Test fun generatedPatternsContainTheirAnswer() {
        val q = PuzzleLogic.dailyQuestion(9, 77L)
        assertTrue(q.options.contains(q.answer))
        assertEquals(4, q.options.size)
    }
    @Test fun pictureQuizProvidesValidAnswer() {
        val q = PuzzleLogic.pictureQuestion(3, 5L)
        assertTrue(q.options.contains(q.answer))
        assertEquals(3, q.options.size)
    }
    @Test fun generalKnowledgeHasFourChoicesAndCorrectAnswer() {
        val q = PuzzleLogic.generalQuestion(1, 99L)
        assertEquals(4, q.options.size)
        assertTrue(q.options.contains(q.answer))
        assertNotEquals("", q.prompt)
    }
    @Test fun memoryCardsMatchOnlyWhenSymbolsAreEqual() {
        assertTrue(PuzzleLogic.memoryMatch("🐼", "🐼"))
        assertFalse(PuzzleLogic.memoryMatch("🐼", "🚀"))
    }
}
