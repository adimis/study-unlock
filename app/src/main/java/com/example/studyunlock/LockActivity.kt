package com.example.studyunlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * 全屏锁定答题界面：未解锁时常驻前台，切走会自动拉回。
 * 两种解锁方式（满足其一即可）：答对 5 道题，或家长输入超级密码。
 */
class LockActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var subjectText: TextView
    private lateinit var progressText: TextView
    private lateinit var stemText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var optionsBox: LinearLayout
    private lateinit var parentBtn: Button
    private var current: Question? = null
    private val handler = Handler(Looper.getMainLooper())

    private val relaunch = Runnable {
        if (!prefs.isUnlocked() && !isFinishing && !isDestroyed) {
            bringToFront()
        }
    }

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

        buildUi()
        askNotificationPermissionIfNeeded()
        nextQuestion()
    }

    override fun onResume() {
        super.onResume()
        isVisible = true
        handler.removeCallbacks(relaunch)
    }

    override fun onPause() {
        super.onPause()
        isVisible = false
        // 未解锁时试图切走 -> 立即拉回
        if (!prefs.isUnlocked() && !isFinishing) {
            handler.postDelayed(relaunch, 400L)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!prefs.isUnlocked() && !isFinishing) {
            bringToFront()
        }
    }

    private fun bringToFront() {
        try {
            val intent = Intent(this, LockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            startActivity(intent)
        } catch (e: Exception) {
            // 某些系统限制后台启动时忽略
        }
    }

    private fun buildUi() {
        val pad = (22 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F7F9FC"))
            setPadding(pad, pad, pad, pad)
        }

        subjectText = TextView(this).apply {
            text = "🔒 学习时间守护中"
            textSize = 15f
            setTextColor(Color.parseColor("#B91C1C"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 6)
        }
        progressText = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.parseColor("#1F2937"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 6)
        }
        val hint = TextView(this).apply {
            text = "答对 ${Prefs.REQUIRED_CORRECT} 题，或家长输入超级密码，即可解锁"
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        }
        stemText = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.parseColor("#111827"))
            setPadding(4, 8, 4, 26)
            gravity = Gravity.CENTER
        }
        optionsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        feedbackText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(4, 22, 4, 8)
            gravity = Gravity.CENTER
        }
        parentBtn = Button(this).apply {
            text = "🔑 家长解锁（输入超级密码）"
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.parseColor("#1D4ED8"))
            setPadding(12, 14, 12, 14)
            setOnClickListener { showParentUnlock() }
        }

        root.addView(subjectText)
        root.addView(progressText)
        root.addView(hint)
        root.addView(stemText)
        root.addView(optionsBox)
        root.addView(feedbackText)
        root.addView(parentBtn)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001
            )
        }
    }

    private fun nextQuestion() {
        parentBtn.visibility = View.VISIBLE
        val q = QuestionBank.randomQuestion()
        current = q
        subjectText.text = "🔒 学习时间守护中 · ${q.subject}题"
        progressText.text = "已答对 ${prefs.correctCount} / ${Prefs.REQUIRED_CORRECT} 题"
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
        optionsBox.removeAllViews()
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
        feedbackText.setTextColor(Color.parseColor(if (correct) "#15803D" else "#B91C1C"))

        handler.postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            if (prefs.correctCount >= Prefs.REQUIRED_CORRECT) {
                doUnlock("答对 ${Prefs.REQUIRED_CORRECT} 题")
            } else {
                nextQuestion()
            }
        }, 1000)
    }

    /** 满足任一解锁条件：答对5题 或 家长密码正确 */
    private fun doUnlock(reason: String) {
        prefs.unlock()
        Toast.makeText(this, "✅ $reason，解锁 ${Prefs.UNLOCK_MINUTES} 分钟", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showParentUnlock() {
        subjectText.text = "🔐 家长解锁"
        progressText.text = "输入超级密码直接解锁"
        stemText.text = "家长输入超级密码\n（默认密码 1234，请及时修改）"
        feedbackText.text = ""
        parentBtn.visibility = View.GONE

        optionsBox.removeAllViews()
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.WHITE)
            hint = "超级密码"
        }
        val submit = Button(this).apply {
            text = "解锁并退出"
            textSize = 18f
            setOnClickListener {
                if (prefs.checkPassword(input.text.toString())) {
                    doUnlock("家长解锁成功")
                } else {
                    feedbackText.text = "❌ 密码错误，请重新输入"
                    feedbackText.setTextColor(Color.parseColor("#B91C1C"))
                    input.text.clear()
                }
            }
        }
        val back = Button(this).apply {
            text = "返回答题"
            textSize = 14f
            setOnClickListener { nextQuestion() }
        }
        optionsBox.addView(input)
        optionsBox.addView(submit)
        optionsBox.addView(back)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        Toast.makeText(this, "答对 ${Prefs.REQUIRED_CORRECT} 题或输入家长超级密码后才能退出", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        handler.removeCallbacks(relaunch)
        isVisible = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isVisible: Boolean = false
    }
}
