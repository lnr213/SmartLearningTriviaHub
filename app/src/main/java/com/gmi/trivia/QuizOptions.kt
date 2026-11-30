package com.gmi.trivia

import androidx.annotation.StringRes

/**
 * Difficulty levels shown as chips on the registration screen.
 * [apiValue] is the value Open Trivia DB expects (null = mixed / no filter).
 */
enum class Difficulty(@StringRes val labelRes: Int, val apiValue: String?) {
    MIXED(R.string.diff_mixed, null),
    EASY(R.string.diff_easy, "easy"),
    MEDIUM(R.string.diff_medium, "medium"),
    HARD(R.string.diff_hard, "hard");

    companion object {
        fun fromName(name: String?): Difficulty = values().firstOrNull { it.name == name } ?: MIXED
    }
}
