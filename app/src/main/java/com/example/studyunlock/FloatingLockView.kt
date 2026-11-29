package com.example.studyunlock

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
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

/**
 * 全屏悬浮窗锁机层：以 SYSTEM_ALERT_WINDOW 覆盖在所有普通应用之上。
 * 未解锁时铺满屏幕、吃掉所有触摸事件，孩子无法操作底层应用。
 * 解锁条件二选一：答对 5 题，或家长输入超级密码。
 *
 * 注意：密码输入直接内嵌在悬浮窗内，绝不能用 AlertDialog —— Service context
 * 没有窗口 token，弹 Dialog 会 BadTokenException 导致进程反复闪退。
 */
class FloatingLockView(
    private val context: Context,
    private val prefs: Prefs,
    private val onUnlock: () -> Unit
) {
    private val wm: WindowManager = context.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var rootView: View? = null
    private var showing = false

    private lateinit var subjectText: TextView
    private lateinit var progressText: TextView
    private lateinit var stemText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var optionsBox: LinearLayout
    private lateinit var parentBtn: Button
    private var current: Question? = null

    fun isShowing(): Boolean = showing

    fun canDraw(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun show() {
        if (showing || !canDraw()) return
        buildView()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
        try {
            wm.addView(rootView, lp)
            showing = true
            nextQuestion()
        } catch (e: Exception) {
            showing = false
            rootView = null
        }
    }

    fun hide() {
        handler.removeCallbacksAndMessages(null)
        if (showing && rootView != null) {
            try {
                wm.removeView(rootView)
            } catch (e: Exception) {
                // 已移除
            }
        }
        showing = false
        rootView = null
    }

    private fun buildView() {
        val density = context.resources.displayMetrics.density
        val pad = (24 * density).toInt()
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F7F9FC"))
            setPadding(pad, pad, pad, pad)
        }

        subjectText = TextView(context).apply {
            text = "🔒 学习时间守护中"
            textSize = 16f
            setTextColor(Color.parseColor("#B91C1C"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 8)
        }
        progressText = TextView(context).apply {
            textSize = 18f
            setTextColor(Color.parseColor("#1F2937"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 6)
        }
        val hint = TextView(context).apply {
            text = "答对 ${Prefs.REQUIRED_CORRECT} 题，或家长输入超级密码，即可解锁"
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        stemText = TextView(context).apply {
            textSize = 20f
            setTextColor(Color.parseColor("#111827"))
            setPadding(4, 10, 4, 26)
            gravity = Gravity.CENTER
        }
        optionsBox = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        feedbackText = TextView(context).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(4, 24, 4, 10)
            gravity = Gravity.CENTER
        }
        parentBtn = Button(context).apply {
            text = "🔑 家长解锁（输入超级密码）"
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.parseColor("#1D4ED8"))
            setPadding(12, 16, 12, 16)
            setOnClickListener { showPasswordInput() }
        }

        root.addView(subjectText)
        root.addView(progressText)
        root.addView(hint)
        root.addView(stemText)
        root.addView(optionsBox)
        root.addView(feedbackText)
        root.addView(parentBtn)
        rootView = ScrollView(context).apply { addView(root) }
    }

    private fun nextQuestion() {
        if (!showing) return
        parentBtn.visibility = View.VISIBLE
        val q = QuestionBank.randomQuestion()
        current = q
        subjectText.text = "🔒 学习时间守护中 · ${q.subject}题"
        progressText.text = "已答对 ${prefs.correctCount} / ${Prefs.REQUIRED_CORRECT} 题"
        stemText.text = q.stem
        feedbackText.text = ""

        optionsBox.removeAllViews()
        q.options.forEachIndexed { index, option ->
            val btn = Button(context).apply {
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
            if (!showing) return@postDelayed
            if (prefs.correctCount >= Prefs.REQUIRED_CORRECT) {
                doUnlock("答对 ${Prefs.REQUIRED_CORRECT} 题")
            } else {
                nextQuestion()
            }
        }, 1000)
    }

    private fun doUnlock(reason: String) {
        prefs.unlock()
        Toast.makeText(context, "✅ $reason，解锁 ${Prefs.UNLOCK_MINUTES} 分钟", Toast.LENGTH_SHORT).show()
        hide()
        onUnlock()
    }

    /**
     * 家长解锁：直接在悬浮窗内嵌输入框，一按按钮立即显示，家长有充足时间输入。
     * 不再用 AlertDialog（Service context 无 token 会闪退），也不再有倒计时冷静期。
     */
    private fun showPasswordInput() {
        handler.removeCallbacksAndMessages(null)
        parentBtn.visibility = View.GONE
        subjectText.text = "🔐 家长解锁"
        progressText.text = "请输入超级密码"
        stemText.text = "请输入家长设置的超级密码\n（默认 1234，解锁 30 分钟）"
        feedbackText.text = ""

        optionsBox.removeAllViews()
        val input = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "超级密码"
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.WHITE)
        }
        val submit = Button(context).apply {
            text = "解锁并退出"
            textSize = 18f
            isAllCaps = false
            setOnClickListener {
                val value = input.text.toString()
                if (prefs.checkPassword(value)) {
                    doUnlock("家长解锁成功")
                } else {
                    feedbackText.text = "❌ 密码错误，请重新输入（有充足时间，别着急）"
                    feedbackText.setTextColor(Color.parseColor("#B91C1C"))
                    input.text.clear()
                }
            }
        }
        val back = Button(context).apply {
            text = "返回答题"
            textSize = 14f
            isAllCaps = false
            setOnClickListener { nextQuestion() }
        }
        optionsBox.addView(input)
        optionsBox.addView(submit)
        optionsBox.addView(back)
    }
}
