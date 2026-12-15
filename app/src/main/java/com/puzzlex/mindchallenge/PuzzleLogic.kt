package com.puzzlex.mindchallenge

object PuzzleLogic {
    val ropeAnswers = listOf("UP", "RIGHT", "DOWN", "LEFT", "RIGHT")
    val pictureAnswers = listOf("Apple", "Bicycle", "Elephant")
    val numberProblems = listOf(7 to 5, 9 to 6, 8 to 4, 13 to 7, 6 to 6)
    val dailyRounds = listOf(
        Triple("2 • 4 • 6 • ?", 8, listOf(7, 8, 10)),
        Triple("3 • 6 • 9 • ?", 12, listOf(10, 12, 15)),
        Triple("5 • 10 • 15 • ?", 20, listOf(18, 20, 25))
    )

    fun ropeCorrect(level: Int, answer: String) = ropeAnswers.getOrNull(level) == answer
    fun pictureCorrect(round: Int, answer: String) = pictureAnswers.getOrNull(round) == answer
    fun numberAnswer(round: Int) = numberProblems.getOrNull(round)?.let { it.first + it.second }
    fun dailyAnswer(round: Int) = dailyRounds.getOrNull(round)?.second
    fun memoryMatch(first: String, second: String) = first == second
}
