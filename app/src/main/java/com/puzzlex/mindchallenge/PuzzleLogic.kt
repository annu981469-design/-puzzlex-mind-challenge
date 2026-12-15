package com.puzzlex.mindchallenge

import kotlin.random.Random

data class QuizQuestion(val prompt: String, val options: List<String>, val answer: String, val explanation: String = "")
data class PictureQuestion(val emoji: String, val prompt: String, val options: List<String>, val answer: String)
data class NumberQuestion(val prompt: String, val options: List<Int>, val answer: Int)
data class DailyQuestion(val prompt: String, val options: List<Int>, val answer: Int)

object PuzzleLogic {
    private val pictures = listOf(
        Triple("🍎", "Which one is a fruit?", listOf("Apple", "Car", "Clock")) to "Apple",
        Triple("🚲", "Which is used for transport?", listOf("Cloud", "Bicycle", "Cup")) to "Bicycle",
        Triple("🐘", "Which animal has a trunk?", listOf("Tiger", "Rabbit", "Elephant")) to "Elephant",
        Triple("🌻", "Which is a flower?", listOf("Sunflower", "Mountain", "Spoon")) to "Sunflower",
        Triple("✈️", "Which one flies in the sky?", listOf("Airplane", "Chair", "Shoe")) to "Airplane",
        Triple("🍉", "Which is a juicy fruit?", listOf("Book", "Watermelon", "Bus")) to "Watermelon",
        Triple("🐧", "Which bird cannot fly?", listOf("Eagle", "Penguin", "Parrot")) to "Penguin",
        Triple("🚒", "Which vehicle helps put out fires?", listOf("Fire truck", "Bicycle", "Tractor")) to "Fire truck",
        Triple("🐝", "Which insect makes honey?", listOf("Ant", "Bee", "Fly")) to "Bee",
        Triple("🌙", "What shines in the night sky?", listOf("Moon", "Stone", "Leaf")) to "Moon"
    )
    private val generalKnowledge = listOf(
        QuizQuestion("Which planet is known as the Red Planet?", listOf("Venus","Mars","Jupiter","Mercury"), "Mars", "Mars looks reddish because of iron oxide on its surface."),
        QuizQuestion("What is the capital of India?", listOf("Mumbai","New Delhi","Kolkata","Chennai"), "New Delhi"),
        QuizQuestion("How many days are there in a leap year?", listOf("364","365","366","367"), "366"),
        QuizQuestion("Which is the largest ocean on Earth?", listOf("Atlantic","Indian","Arctic","Pacific"), "Pacific"),
        QuizQuestion("What is the national animal of India?", listOf("Lion","Tiger","Elephant","Leopard"), "Tiger"),
        QuizQuestion("Which gas do plants absorb from the air?", listOf("Oxygen","Nitrogen","Carbon dioxide","Hydrogen"), "Carbon dioxide"),
        QuizQuestion("How many sides does a hexagon have?", listOf("5","6","7","8"), "6"),
        QuizQuestion("Which is the fastest land animal?", listOf("Cheetah","Horse","Lion","Deer"), "Cheetah"),
        QuizQuestion("Who wrote the Indian national anthem?", listOf("M. K. Gandhi","Rabindranath Tagore","Subhas Bose","Sarojini Naidu"), "Rabindranath Tagore"),
        QuizQuestion("Which organ pumps blood around the body?", listOf("Lungs","Brain","Heart","Kidney"), "Heart"),
        QuizQuestion("What is the currency of Japan?", listOf("Yuan","Yen","Won","Rupee"), "Yen"),
        QuizQuestion("Which continent is the Sahara Desert in?", listOf("Asia","Africa","Europe","Australia"), "Africa"),
        QuizQuestion("At what temperature does water freeze in Celsius?", listOf("0°","10°","32°","100°"), "0°"),
        QuizQuestion("Which is the closest star to Earth?", listOf("Sirius","The Sun","Polaris","Vega"), "The Sun"),
        QuizQuestion("How many players are on the field for one football team?", listOf("9","10","11","12"), "11"),
        QuizQuestion("Which metal is liquid at room temperature?", listOf("Iron","Mercury","Copper","Aluminium"), "Mercury"),
        QuizQuestion("Which language is primarily spoken in Brazil?", listOf("Spanish","Portuguese","French","English"), "Portuguese"),
        QuizQuestion("What is the largest mammal?", listOf("Elephant","Blue whale","Giraffe","Shark"), "Blue whale"),
        QuizQuestion("Which instrument measures temperature?", listOf("Barometer","Thermometer","Compass","Ruler"), "Thermometer"),
        QuizQuestion("How many colours are traditionally named in a rainbow?", listOf("5","6","7","8"), "7")
    )

    // Session-seeded generators create a very large stream of arithmetic and pattern rounds.
    fun numberQuestion(level: Int, seed: Long): NumberQuestion {
        val r = Random(seed + level * 7919L)
        val a = r.nextInt(8, 80 + (level.coerceAtMost(100) * 3))
        val b = r.nextInt(2, 50 + (level.coerceAtMost(100) * 2))
        val answer = when (level % 4) { 0 -> a + b; 1 -> a * (b % 9 + 2); 2 -> (a * 2) - b; else -> a + b * 2 }
        val prompt = when (level % 4) {
            0 -> "$a + $b = ?"
            1 -> "$a × ${b % 9 + 2} = ?"
            2 -> "$a × 2 − $b = ?"
            else -> "$a + ($b × 2) = ?"
        }
        return NumberQuestion(prompt, (listOf(answer, answer + r.nextInt(1, 9), answer - r.nextInt(1, 8), answer + r.nextInt(10, 18))).distinct().shuffled(r), answer)
    }

    fun dailyQuestion(level: Int, seed: Long): DailyQuestion {
        val r = Random(seed + level * 3571L)
        val start = r.nextInt(1, 30 + level.coerceAtMost(100))
        val step = r.nextInt(2, 12 + level.coerceAtMost(30))
        val answer = start + step * 4
        return DailyQuestion("$start • ${start+step} • ${start+step*2} • ${start+step*3} • ?", listOf(answer, answer + step, answer - step, answer + step * 2).distinct().shuffled(r), answer)
    }

    fun pictureQuestion(level: Int, seed: Long): PictureQuestion {
        val item = pictures[(level - 1) % pictures.size]
        val t = item.first
        return PictureQuestion(t.first, t.second, t.third.shuffled(Random(seed + level)), item.second)
    }

    fun generalQuestion(level: Int, seed: Long): QuizQuestion {
        val base = generalKnowledge[(level - 1) % generalKnowledge.size]
        // Cycle the curated fact bank in shuffled order; deterministic option order per level.
        return base.copy(options = base.options.shuffled(Random(seed + level * 101L)))
    }

    fun arrowDirections(level: Int, seed: Long): List<String> {
        // Each arrow points toward its nearest board edge. This guarantees
        // that at least one exposed arrow can always be removed per move.
        val r = Random(seed + level * 997L)
        return List(16) { index ->
            val row = index / 4
            val col = index % 4
            val distances = listOf(row, 3 - col, 3 - row, col)
            val minDistance = distances.minOrNull() ?: 0
            val candidates = distances.indices.filter { distances[it] == minDistance }
            listOf("UP", "RIGHT", "DOWN", "LEFT")[candidates[r.nextInt(candidates.size)]]
        }
    }
    fun arrowCanExit(index: Int, directions: List<String>, size: Int = 4): Boolean {
        val row = index / size
        val col = index % size
        val (dr, dc) = when (directions[index]) { "UP" -> -1 to 0; "DOWN" -> 1 to 0; "LEFT" -> 0 to -1; else -> 0 to 1 }
        var y = row + dr; var x = col + dc
        while (y in 0 until size && x in 0 until size) {
            if (directions[y * size + x].isNotEmpty()) return false
            y += dr; x += dc
        }
        return true
    }
    fun ropeCorrect(level: Int, answer: String) = arrowCanExit(level, listOf(answer), 1)
    fun pictureCorrect(round: Int, answer: String) = pictures.getOrNull(round % pictures.size)?.second == answer
    fun numberAnswer(round: Int) = numberQuestion(round + 1, 42L).answer
    fun dailyAnswer(round: Int) = dailyQuestion(round + 1, 42L).answer
    fun memoryMatch(first: String, second: String) = first == second
}
