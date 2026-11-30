package com.gmi.trivia

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.gmi.trivia.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Screen 1 - User Registration & Entrance.
 * Collects and validates the student details, logs every lifecycle callback,
 * then starts the quiz session by sending the details to QuizActivity in an Intent Bundle.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        const val KEY_NAME = "student_name"
        const val KEY_ID = "student_id"
        const val KEY_PROGRAMME = "student_programme"
        const val KEY_DIFFICULTY = "quiz_difficulty"
    }

    private lateinit var binding: ActivityMainBinding

    // ---------------------------------------------------------------- lifecycle (all 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate()")

        // Data Binding replaces findViewById()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)

        binding.btnStart.setOnClickListener { validateAndStart() }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart()")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume()")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause()")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop()")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart()")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy()")
    }

    // ---------------------------------------------------------------- difficulty chips
    private fun selectedDifficulty(): Difficulty = when (binding.chipGroupDifficulty.checkedChipId) {
        R.id.chipEasy -> Difficulty.EASY
        R.id.chipMedium -> Difficulty.MEDIUM
        R.id.chipHard -> Difficulty.HARD
        else -> Difficulty.MIXED
    }

    // ---------------------------------------------------------------- validation + navigation
    private fun validateAndStart() {
        val name = binding.etName.text.toString().trim()
        val studentId = binding.etStudentId.text.toString().trim()
        val programme = binding.etProgramme.text.toString().trim()

        binding.tilName.error = null
        binding.tilStudentId.error = null
        binding.tilProgramme.error = null

        var valid = true

        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.error_name_empty)
            valid = false
        } else if (!name.matches(Regex("^[A-Za-z .'@/-]{3,}$"))) {
            binding.tilName.error = getString(R.string.error_name_invalid)
            valid = false
        }

        if (studentId.isEmpty()) {
            binding.tilStudentId.error = getString(R.string.error_id_empty)
            valid = false
        } else if (!studentId.matches(Regex("^[A-Za-z0-9]{5,15}$"))) {
            binding.tilStudentId.error = getString(R.string.error_id_invalid)
            valid = false
        }

        if (programme.isEmpty()) {
            binding.tilProgramme.error = getString(R.string.error_programme_empty)
            valid = false
        }

        if (!valid) {
            Log.d(TAG, "Validation failed")
            Snackbar.make(binding.root, R.string.error_fix_fields, Snackbar.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Validation passed for $studentId - starting quiz")

        // Explicit Intent + Bundle payload
        val bundle = Bundle().apply {
            putString(KEY_NAME, name)
            putString(KEY_ID, studentId)
            putString(KEY_PROGRAMME, programme)
            putString(KEY_DIFFICULTY, selectedDifficulty().name)
        }
        val intent = Intent(this, QuizActivity::class.java).apply { putExtras(bundle) }
        startActivity(intent)
    }
}
