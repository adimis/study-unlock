package com.example.studyunlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.math.max

class QuizActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var subjectText: TextView
    private lateinit var progressText: TextView
    private lateinit var stemText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var optionsBox: LinearLayout
    private var current: Question? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (prefs.isUnlocked() && intent.getBooleanExtra(EXTRA_MANUAL, false).not()) {
            finish()
            return
        }

        buildUi()
        askNotificationPermissionIfNeeded()
        nextQuestion()
    }

    override fun onResume() {
        super::onResume()
        if (::prefs.isInitialized && prefs.isUnlocked() && current != null) {
            // 解锁后在界面停留不强制关闭，等待用户点"完成"
        }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F7F9FC"))
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        subjectText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#2C7BE5"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        progressText = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.parseColor("#1F2937"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 20)
        }
        stemText = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.parseColor("#111827"))
            setPadding(4, 8, 4, 28)
            gravity = Gravity.CENTER
        }
        optionsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        feedbackText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(4, 24, 4, 8)
            gravity = Gravity.CENTER
        }

        root.addView(subjectText)
        root.addView(progressText)
        root.addView(stemText)
        root.addView(optionsBox)
        root.addView(feedbackText)

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }

    private fun nextQuestion() {
        val q = QuestionBank.randomQuestion()
        current = q
        subjectText.text = "学习解锁 · ${q.subject}题"
        progressText.text = "已答对 ${prefs.correctCount} / ${Prefs.REQUIRED_CORRECT} 题 · 答对5题解锁30分钟"
        stemText.text = q.stem
        feedbackText.text = ""

        optionsBox.removeAllViews()
        q.options.forEachIndexed { index, option ->
            val btn = Button(this).apply {
                text = "${'A' + index}. $option"
                textSize = 17f
                isAllCaps = false
                setTextColor(Color.parseColor("#1F2937"))
                setBackgroundResource(android.R.drawable.btn_default)
                setPadding(12, 18, 12, 18)
                setOnClickListener { onAnswer(index) }
            }
            optionsBox.addView(btn)
        }
    }

    private fun onAnswer(index: Int) {
        val q = current ?: return
        optionsBox.removeAllViews() // 锁住选项，防止连续点击
        prefs.totalAnswered += 1

        val correct = index == q.answer
        if (correct) {
            prefs.totalCorrect += 1
            prefs.correctCount += 1
        }

        feedbackText.text = if (correct) {
            "✅ 回答正确！${q.explanation}"
        } else {
            "❌ 回答错误，继续下一道。\n正确答案：${'A' + q.answer}。${q.explanation}"
        }
        feedbackText.setTextColor(
            Color.parseColor(if (correct) "#15803D" else "#B91C1C")
        )

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            if (prefs.correctCount >= Prefs.REQUIRED_CORRECT) {
                prefs.unlock()
                showUnlockSuccess()
            } else {
                nextQuestion()
            }
        }, 1200)
    }

    private fun showUnlockSuccess() {
        optionsBox.removeAllViews()
        subjectText.text = "🎉 解锁成功"
        progressText.text = "30 分钟内不再弹题"
        stemText.text = "已完成 ${Prefs.REQUIRED_CORRECT} 道正确答题。\n解锁至 ${android.text.format.DateFormat.getTimeFormat(this).format(prefs.unlockUntil)}"
        feedbackText.text = "本次共作答 ${prefs.totalAnswered} 题，答对 ${prefs.totalCorrect} 题。"

        val done = Button(this).apply {
            text = "完成"
            textSize = 18f
            setOnClickListener { finish() }
        }
        optionsBox.addView(done)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (prefs.isUnlocked()) {
            super.onBackPressed()
        } else {
            Toast.makeText(this, "答对 ${Prefs.REQUIRED_CORRECT} 道题才能解锁，请继续作答", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_MANUAL = "manual"
    }
}
