package com.example.studyunlock

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * 家长解锁专用页面。
 *
 * 独立 Activity 而不是在悬浮窗/Service 里弹框，原因：
 * 1. Service context 弹 Dialog 会 BadTokenException；
 * 2. 悬浮窗每 1 秒被守护服务检查，输入界面可能被题目界面覆盖；
 * 3. Activity 有正确的窗口 token，软键盘、焦点稳定，不会出现反复弹窗/闪退。
 *
 * 解锁条件：密码正确即解锁 30 分钟；密码错误留在本页重新输入，不会自动跳走。
 */
class ParentUnlockActivity : Activity() {

    private lateinit var prefs: Prefs
    private var finishedByUs = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOpen = true
        prefs = Prefs(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        buildUi()
    }

    private fun buildUi() {
        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F7F9FC"))
            setPadding(pad, pad, pad, pad)
        }

        val title = TextView(this).apply {
            text = "🔐 家长解锁"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#1D4ED8"))
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 10)
        }
        val hint = TextView(this).apply {
            text = "请输入超级密码，解锁 ${Prefs.UNLOCK_MINUTES} 分钟\n（默认密码 1234）\n密码错误可继续输入，不会反复弹窗"
            textSize = 14f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 28)
        }
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "超级密码"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(16, 18, 16, 18)
            setBackgroundColor(Color.WHITE)
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
        }
        val feedback = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#B91C1C"))
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 8)
        }
        val submit = Button(this).apply {
            text = "解锁并退出"
            textSize = 18f
            isAllCaps = false
            setPadding(12, 18, 12, 18)
            setOnClickListener {
                if (finishedByUs) return@setOnClickListener
                if (prefs.checkPassword(input.text.toString())) {
                    prefs.unlock()
                    Toast.makeText(this@ParentUnlockActivity, "✅ 家长解锁成功，${Prefs.UNLOCK_MINUTES} 分钟", Toast.LENGTH_SHORT).show()
                    finishWith(RESULT_OK)
                } else {
                    feedback.text = "❌ 密码错误，请重新输入"
                    input.text.clear()
                    input.requestFocus()
                }
            }
        }
        val back = Button(this).apply {
            text = "返回答题"
            textSize = 15f
            isAllCaps = false
            setOnClickListener { finishWith(RESULT_CANCELED) }
        }

        root.addView(title)
        root.addView(hint)
        root.addView(input)
        root.addView(feedback)
        root.addView(submit)
        root.addView(back)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun finishWith(result: Int) {
        if (finishedByUs) return
        finishedByUs = true
        setResult(result)
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // 未解锁时不允许靠返回键退出守护，只能"返回答题"或正确解锁
        finishWith(RESULT_CANCELED)
    }

    override fun onDestroy() {
        isOpen = false
        super.onDestroy()
        // 无论成功/取消/被系统回收，都让守护服务恢复锁层，避免锁机状态卡死
        QuizService.resumeGuard(this)
    }

    companion object {
        /** 全局标记：家长密码页展示期间，守护服务/锁机页不得再铺锁层 */
        @Volatile
        var isOpen: Boolean = false
    }
}
