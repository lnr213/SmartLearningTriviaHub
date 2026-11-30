package com.gmi.trivia

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.android.volley.NoConnectionError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.gmi.trivia.databinding.ActivityQuizBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import org.json.JSONException
import org.json.JSONObject

/**
 * Screen 2 - Web-Connected Trivia Quiz Hub.
 * Downloads questions from the Open Trivia DB REST API with Volley, keeps the security-related
 * ones and tops the quiz up to 10 questions from the built-in CyberBank. Each question is
 * rendered with Data Binding; answers are validated / scored, the feedback ImageView is updated
 * and Toast / Snackbar popups are shown. The quiz state survives screen rotation.
 */
class QuizActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "QuizActivity"
        private const val REQUEST_TAG = "trivia_request"

        // category=18 is "Science: Computers"; 50 is the maximum the API allows per request.
        // We keep only the security-related questions (max API_COUNT) and fill up from CyberBank.
        private const val API_BASE = "https://opentdb.com/api.php?amount=50&category=18&type=multiple"
        private const val API_COUNT = 5
        private const val TOTAL_QUESTIONS = 10

        // The API allows 1 request per 5 seconds per IP (HTTP 429 otherwise)
        private const val RATE_LIMIT_DELAY_MS = 5500L

        private const val STATE_QUESTIONS = "state_questions"
        private const val STATE_INDEX = "state_index"
        private const val STATE_SCORE = "state_score"

        const val KEY_SCORE = "score"
        const val KEY_TOTAL = "total"
        const val KEY_QUESTIONS = "questions"
    }

    private lateinit var binding: ActivityQuizBinding
    private lateinit var requestQueue: RequestQueue
    private lateinit var optionButtons: List<MaterialButton>
    private val handler = Handler(Looper.getMainLooper())

    private var difficulty = Difficulty.MIXED
    private var autoRetried = false

    private val questions = ArrayList<Question>()
    private var currentIndex = 0
    private var score = 0

    // ---------------------------------------------------------------- lifecycle (all 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate()")

        // Quiz setting chosen on the registration screen
        difficulty = Difficulty.fromName(intent.getStringExtra(MainActivity.KEY_DIFFICULTY))
        Log.d(TAG, "difficulty=$difficulty")

        binding = DataBindingUtil.setContentView(this, R.layout.activity_quiz)
        requestQueue = Volley.newRequestQueue(this)

        optionButtons = listOf(
            binding.btnOption0, binding.btnOption1, binding.btnOption2, binding.btnOption3
        )
        optionButtons.forEachIndexed { index, button ->
            button.setOnClickListener { onOptionChosen(index) }
        }
        binding.btnNext.setOnClickListener { onNextClicked() }

        if (!restoreState(savedInstanceState)) {
            fetchQuestions()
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
        handler.removeCallbacksAndMessages(null)
        requestQueue.cancelAll(REQUEST_TAG)
    }

    // ---------------------------------------------------------------- rotation: save / restore
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (questions.isNotEmpty()) {
            outState.putSerializable(STATE_QUESTIONS, questions)
            outState.putInt(STATE_INDEX, currentIndex)
            outState.putInt(STATE_SCORE, score)
        }
    }

    /** Returns true when a previous quiz was restored (e.g. after rotating the device). */
    private fun restoreState(saved: Bundle?): Boolean {
        if (saved == null) return false
        @Suppress("DEPRECATION", "UNCHECKED_CAST")
        val savedQuestions = saved.getSerializable(STATE_QUESTIONS) as? ArrayList<Question>
        if (savedQuestions.isNullOrEmpty()) return false

        questions.clear()
        questions.addAll(savedQuestions)
        currentIndex = saved.getInt(STATE_INDEX, 0)
        score = saved.getInt(STATE_SCORE, 0)
        Log.d(TAG, "Restored quiz after rotation: index=$currentIndex score=$score")
        showLoading(false)
        showQuestion()
        return true
    }

    // ---------------------------------------------------------------- Volley API call
    private fun fetchQuestions(relaxDifficulty: Boolean = false) {
        val url = buildUrl(relaxDifficulty)
        Log.d(TAG, "fetchQuestions() GET $url")
        currentIndex = 0
        score = 0
        showLoading(true)

        val request = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                try {
                    if (response.optInt("response_code") == 1 && !relaxDifficulty &&
                        difficulty.apiValue != null
                    ) {
                        // API has too few questions at this difficulty: retry with mixed difficulty
                        Toast.makeText(this, R.string.toast_relaxed, Toast.LENGTH_LONG).show()
                        fetchQuestions(true)
                    } else {
                        parseQuestions(response)
                        showLoading(false)
                        showQuestion()
                    }
                } catch (e: JSONException) {
                    Log.d(TAG, "JSON parse error: ${e.message}")
                    showError(R.string.error_parse)
                }
            },
            { error -> onVolleyError(error, relaxDifficulty) }
        )
        request.tag = REQUEST_TAG
        requestQueue.add(request)
    }

    private fun onVolleyError(error: VolleyError, relaxDifficulty: Boolean) {
        val status = error.networkResponse?.statusCode
        Log.d(TAG, "Volley error: status=$status type=${error.javaClass.simpleName} msg=${error.message}")
        when {
            status == 429 && !autoRetried -> {
                // Rate limited: wait a few seconds and try once more automatically
                autoRetried = true
                Toast.makeText(this, R.string.toast_waiting, Toast.LENGTH_SHORT).show()
                handler.postDelayed({ fetchQuestions(relaxDifficulty) }, RATE_LIMIT_DELAY_MS)
            }
            status == 429 -> showError(R.string.error_busy)
            error is NoConnectionError || error is TimeoutError -> showError(R.string.error_network)
            else -> showError(R.string.error_server)
        }
    }

    /** Builds the Open Trivia DB request, adding the difficulty filter when one was chosen. */
    private fun buildUrl(relaxDifficulty: Boolean): String {
        var url = API_BASE
        if (!relaxDifficulty) {
            difficulty.apiValue?.let { url += "&difficulty=$it" }
        }
        return url
    }

    /** Parses the JSONObject payload; "results" is a JSONArray of question objects. */
    private fun parseQuestions(response: JSONObject) {
        val code = response.getInt("response_code")
        if (code != 0) throw JSONException("API response_code = $code")

        val liveLabel = getString(R.string.source_live)
        val results = response.getJSONArray("results")
        questions.clear()
        for (i in 0 until results.length()) {
            if (questions.size >= API_COUNT) break
            val item = results.getJSONObject(i)
            val questionText = decode(item.getString("question"))
            // Skip downloaded questions that are not about security
            if (!CyberBank.isSecurityRelated(questionText)) continue

            val correct = decode(item.getString("correct_answer"))
            val options = ArrayList<String>()
            val wrong = item.getJSONArray("incorrect_answers")
            for (j in 0 until wrong.length()) {
                options.add(decode(wrong.getString(j)))
            }
            options.add(correct)
            options.shuffle()
            questions.add(Question(questionText, correct, options, liveLabel))
        }
        val liveCount = questions.size

        // Fill up to 10 questions with built-in cybersecurity questions
        questions.addAll(
            CyberBank.pick(TOTAL_QUESTIONS - questions.size, difficulty, getString(R.string.source_builtin))
        )
        questions.shuffle()
        Log.d(TAG, "Loaded ${questions.size} questions ($liveCount from the API)")
    }

    /** The API returns HTML entities such as &quot; - convert them to plain text. */
    @Suppress("DEPRECATION")
    private fun decode(raw: String): String =
        Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()

    // ---------------------------------------------------------------- UI state
    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.tvLoading.visibility = if (loading) View.VISIBLE else View.GONE
        binding.quizGroup.visibility = if (loading) View.GONE else View.VISIBLE
    }

    /**
     * Network or JSON problem: fall back to 10 built-in cybersecurity questions so the
     * student can still play, and offer a Retry that tries the web request again.
     */
    private fun showError(messageRes: Int) {
        Log.d(TAG, "Falling back to the built-in cybersecurity bank")
        questions.clear()
        questions.addAll(CyberBank.pick(TOTAL_QUESTIONS, difficulty, getString(R.string.source_builtin)))
        currentIndex = 0
        score = 0
        showLoading(false)
        showQuestion()
        Snackbar.make(binding.root, messageRes, Snackbar.LENGTH_LONG)
            .setAction(R.string.retry) {
                autoRetried = false
                fetchQuestions()
            }
            .show()
    }

    private fun showQuestion() {
        val q = questions[currentIndex]

        // Data Binding: the layout reads question.text, question.category and question.options[i]
        binding.question = q
        binding.executePendingBindings()

        binding.tvProgress.text =
            getString(R.string.progress_format, currentIndex + 1, questions.size)
        binding.tvScore.text = getString(R.string.score_format, score)
        binding.ivFeedback.setImageResource(R.drawable.ic_question)
        binding.ivFeedback.contentDescription = getString(R.string.cd_waiting)

        // Progress bar fills as the user moves through the quiz
        binding.progressQuiz.max = questions.size
        binding.progressQuiz.setProgressCompat(currentIndex + 1, true)

        // Reset the answer buttons to their neutral look
        optionButtons.forEach {
            it.isEnabled = true
            it.setStrokeColorResource(R.color.stroke)
            it.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        }
        binding.btnNext.setText(
            if (currentIndex == questions.size - 1) R.string.finish else R.string.next
        )

        // After a rotation the current question may already be answered: redraw its feedback
        if (q.isAnswered) showAnswerFeedback(q)
    }

    // ---------------------------------------------------------------- events
    private fun onOptionChosen(index: Int) {
        val q = questions[currentIndex]
        if (q.isAnswered) return

        q.userAnswer = q.options[index]
        showAnswerFeedback(q)

        if (q.isCorrect) {
            score++
            Toast.makeText(this, R.string.toast_correct, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this, getString(R.string.toast_wrong, q.correctAnswer), Toast.LENGTH_LONG
            ).show()
        }
        binding.tvScore.text = getString(R.string.score_format, score)
        Log.d(TAG, "Q${currentIndex + 1} answered, correct=${q.isCorrect}, score=$score")
    }

    /**
     * Highlights the right answer in green and a wrong pick in red, and updates the feedback
     * ImageView. Buttons stay enabled so the colours remain visible; extra taps are ignored.
     */
    private fun showAnswerFeedback(q: Question) {
        val correctIndex = q.options.indexOf(q.correctAnswer)
        colourOption(optionButtons[correctIndex], R.color.correct_green)
        if (q.isCorrect) {
            binding.ivFeedback.setImageResource(R.drawable.ic_correct)
            binding.ivFeedback.contentDescription = getString(R.string.cd_correct)
        } else {
            colourOption(optionButtons[q.options.indexOf(q.userAnswer)], R.color.wrong_red)
            binding.ivFeedback.setImageResource(R.drawable.ic_wrong)
            binding.ivFeedback.contentDescription = getString(R.string.cd_wrong)
        }
    }

    private fun colourOption(button: MaterialButton, colorRes: Int) {
        button.setStrokeColorResource(colorRes)
        button.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun onNextClicked() {
        // Validation: the user must choose an answer before moving on
        if (!questions[currentIndex].isAnswered) {
            Snackbar.make(binding.root, R.string.select_answer_first, Snackbar.LENGTH_SHORT).show()
            return
        }

        if (currentIndex < questions.size - 1) {
            currentIndex++
            showQuestion()
        } else {
            openResult()
        }
    }

    private fun openResult() {
        // Forward the registration details plus the quiz data in a Bundle
        val bundle = Bundle().apply {
            putString(MainActivity.KEY_NAME, intent.getStringExtra(MainActivity.KEY_NAME))
            putString(MainActivity.KEY_ID, intent.getStringExtra(MainActivity.KEY_ID))
            putString(MainActivity.KEY_PROGRAMME, intent.getStringExtra(MainActivity.KEY_PROGRAMME))
            putString(MainActivity.KEY_DIFFICULTY, difficulty.name)
            putInt(KEY_SCORE, score)
            putInt(KEY_TOTAL, questions.size)
            putSerializable(KEY_QUESTIONS, questions)
        }
        startActivity(Intent(this, ResultActivity::class.java).apply { putExtras(bundle) })
        finish()
    }
}
