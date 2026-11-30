package com.gmi.trivia

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.gmi.trivia.databinding.ActivityResultBinding
import com.gmi.trivia.databinding.ItemBreakdownBinding

/**
 * Screen 3 - Performance Analytics & Breakdown.
 * Calculates the percentage score, lists every question as correct / incorrect inside a
 * scrollable page and lets the user restart the assessment.
 */
class ResultActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ResultActivity"
    }

    private lateinit var binding: ActivityResultBinding

    // ---------------------------------------------------------------- lifecycle (all 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate()")

        binding = DataBindingUtil.setContentView(this, R.layout.activity_result)

        val name = intent.getStringExtra(MainActivity.KEY_NAME) ?: ""
        val studentId = intent.getStringExtra(MainActivity.KEY_ID) ?: ""
        val programme = intent.getStringExtra(MainActivity.KEY_PROGRAMME) ?: ""
        val difficulty = Difficulty.fromName(intent.getStringExtra(MainActivity.KEY_DIFFICULTY))
        val score = intent.getIntExtra(QuizActivity.KEY_SCORE, 0)
        val total = intent.getIntExtra(QuizActivity.KEY_TOTAL, 0)

        @Suppress("DEPRECATION", "UNCHECKED_CAST")
        val questions = (intent.getSerializableExtra(QuizActivity.KEY_QUESTIONS)
                as? ArrayList<Question>) ?: ArrayList()

        // Percentage calculation (guard against divide-by-zero)
        val percent = if (total == 0) 0.0 else score * 100.0 / total
        Log.d(TAG, "score=$score total=$total percent=$percent")

        binding.tvStudent.text = getString(
            R.string.result_header_format, name, studentId, programme, getString(difficulty.labelRes)
        )
        binding.tvPercent.text = getString(R.string.percent_format, percent)
        // Circular gauge: green when passing, red when low, pink otherwise
        binding.progressScore.setIndicatorColor(
            ContextCompat.getColor(
                this,
                when {
                    percent >= 80.0 -> R.color.correct_green
                    percent >= 50.0 -> R.color.primary
                    else -> R.color.wrong_red
                }
            )
        )
        binding.progressScore.setProgressCompat(percent.toInt(), true)
        binding.tvScoreDetail.text = getString(R.string.score_detail_format, score, total - score, total)
        binding.tvMessage.setText(
            when {
                percent >= 80.0 -> R.string.msg_excellent
                percent >= 50.0 -> R.string.msg_good
                else -> R.string.msg_keep_trying
            }
        )

        buildBreakdown(questions)

        // Restart: same student, brand-new set of questions
        binding.btnRestart.setOnClickListener {
            val restart = Intent(this, QuizActivity::class.java).apply {
                putExtra(MainActivity.KEY_NAME, name)
                putExtra(MainActivity.KEY_ID, studentId)
                putExtra(MainActivity.KEY_PROGRAMME, programme)
                putExtra(MainActivity.KEY_DIFFICULTY, difficulty.name)
            }
            startActivity(restart)
            finish()
        }

        binding.btnHome.setOnClickListener {
            val home = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(home)
            finish()
        }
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

    // ---------------------------------------------------------------- breakdown list
    private fun buildBreakdown(questions: List<Question>) {
        val inflater = LayoutInflater.from(this)
        questions.forEachIndexed { index, q ->
            val row = ItemBreakdownBinding.inflate(inflater, binding.breakdownContainer, false)

            row.tvQuestion.text = getString(R.string.breakdown_question, index + 1, q.text)
            row.tvYourAnswer.text = getString(R.string.your_answer, q.userAnswer ?: "-")

            if (q.isCorrect) {
                row.ivStatus.setImageResource(R.drawable.ic_correct)
                row.ivStatus.contentDescription = getString(R.string.cd_correct)
                row.tvCorrectAnswer.text = getString(R.string.status_correct)
                row.tvCorrectAnswer.setTextColor(ContextCompat.getColor(this, R.color.correct_green))
            } else {
                row.ivStatus.setImageResource(R.drawable.ic_wrong)
                row.ivStatus.contentDescription = getString(R.string.cd_wrong)
                row.tvCorrectAnswer.text = getString(R.string.correct_answer_was, q.correctAnswer)
                row.tvCorrectAnswer.setTextColor(ContextCompat.getColor(this, R.color.wrong_red))
            }
            binding.breakdownContainer.addView(row.root)
        }
    }
}
