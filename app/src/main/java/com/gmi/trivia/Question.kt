package com.gmi.trivia

import java.io.Serializable

/**
 * Model for one trivia question. Serializable so the whole list can travel
 * from QuizActivity to ResultActivity inside a Bundle.
 * The generated getters are used directly by the Data Binding expressions in activity_quiz.xml.
 */
class Question(
    val text: String,
    val correctAnswer: String,
    val options: ArrayList<String>,      // 4 shuffled options (correct one included)
    val category: String = "",           // shown as a chip on the quiz screen
    var userAnswer: String? = null       // null until the user answers
) : Serializable {

    val isAnswered: Boolean
        get() = userAnswer != null

    val isCorrect: Boolean
        get() = userAnswer != null && userAnswer == correctAnswer
}
