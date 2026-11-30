package com.gmi.trivia

import java.io.Serializable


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
