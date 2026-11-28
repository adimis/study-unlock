package com.example.studyunlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.math.max

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var statusText: TextView
    private lateinit var progressText: TextView
    private lateinit var statsText: TextView
    private lateinit var guardButton: Button
    private lateinit var intervalEdit: EditText
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            updateUi()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        buildUi()
        requestPermissionsIfNeeded()
        updateUi()
        handler.post(refresh)
    }

    override fun onDestroy() {
        handler.removeCallbacks(refresh)
        super.onDestroy()
    }

    private fun buildUi() {
        val pad = (22 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F7F9FC"))
            setPadding(pad, pad, pad, pad)
        }

        val title = TextView(this).apply {
            text = "学习解锁守护"
            textSize = 26f
            setTextColor(Color.parseColor("#111827"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 8)
        }
        val subtitle = TextView(this).apply {
            text = "定时弹题 · 答对5题解锁30分钟"
            textSize = 14f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 28)
        }

        statusText = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.parseColor("#1F2937"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(20, 20, 20, 8)
        }
        progressText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(20, 0, 20, 20)
        }
        statsText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#6B7280"))
            setPadding(20, 0, 20, 16)
        }

        intervalEdit = EditText(this).apply {
            setText(prefs.intervalMin.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            textSize = 16f
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.WHITE)
        }
        val intervalRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 4, 16, 16)
            addView(TextView(context).apply {
                text = "弹题间隔（分钟）"
                textSize = 15f
                setTextColor(Color.parseColor("#374151"))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(intervalEdit, LinearLayout.LayoutParams(160, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        guardButton = Button(this).apply {
            textSize = 18f
            isAllCaps = false
            setOnClickListener { toggleGuard() }
        }
        val saveButton = Button(this).apply {
            text = "保存间隔"
            textSize = 16f
            isAllCaps = false
            setOnClickListener {
                val value = intervalEdit.text.toString().toIntOrNull()
                if (value == null || value < 1 || value > 240) {
                    Toast.makeText(this@MainActivity, "请输入 1-240 之间的分钟数", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.intervalMin = value
                    prefs.nextQuizAt = System.currentTimeMillis() + value * 60_000L
                    Toast.makeText(this@MainActivity, "已保存：$value 分钟", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val quizButton = Button(this).apply {
            text = "立即答一组题"
            textSize = 16f
            isAllCaps = false
            setOnClickListener { openQuiz(manual = true) }
        }
        val resetButton = Button(this).apply {
            text = "重置进度"
            textSize = 16f
            isAllCaps = false
            setOnClickListener {
                prefs.resetProgress()
                Toast.makeText(this@MainActivity, "进度已重置", Toast.LENGTH_SHORT).show()
                updateUi()
            }
        }
        val settingsButton = Button(this).apply {
            text = "电池/自启动设置"
            textSize = 14f
            isAllCaps = false
            setOnClickListener { openBatterySettings() }
        }
        val overlayButton = Button(this).apply {
            text = "授予悬浮窗权限（可选）"
            textSize = 14f
            isAllCaps = false
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    ))
                } else {
                    Toast.makeText(this@MainActivity, "已具备悬浮窗权限", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val buttonRow1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(quizButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(saveButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val buttonRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(resetButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(settingsButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(0, 0, 0, 8)
        }
        card.addView(statusText)
        card.addView(progressText)
        card.addView(statsText)

        listOf(
            title, subtitle, card, intervalRow, guardButton,
            buttonRow1, buttonRow2, overlayButton
        ).forEach { root.addView(it) }

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun toggleGuard() {
        val enable = !prefs.protected
        prefs.protected = enable
        if (enable) {
            prefs.nextQuizAt = System.currentTimeMillis() + prefs.intervalMin * 60_000L
            QuizService.start(this)
            Toast.makeText(this, "守护已开启", Toast.LENGTH_SHORT).show()
        } else {
            QuizService.stop(this)
            Toast.makeText(this, "守护已关闭", Toast.LENGTH_SHORT).show()
        }
        updateUi()
    }

    private fun openQuiz(manual: Boolean) {
        startActivity(Intent(this, QuizActivity::class.java).apply {
            putExtra(QuizActivity.EXTRA_MANUAL, manual)
        })
    }

    private fun openBatterySettings() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                2001
            )
        }
    }

    private fun updateUi() {
        guardButton.text = if (prefs.protected) "关闭守护" else "开启守护"
        guardButton.setBackgroundColor(
            Color.parseColor(if (prefs.protected) "#DC2626" else "#2C7BE5")
        )
        guardButton.setTextColor(Color.WHITE)

        if (prefs.isUnlocked()) {
            val min = max(0L, (prefs.unlockUntil - System.currentTimeMillis()) / 60_000L + 1)
            statusText.text = "🔓 已解锁 · 剩余 ${min} 分钟"
            statusText.setTextColor(Color.parseColor("#15803D"))
            progressText.text = "解锁至 ${android.text.format.DateFormat.getTimeFormat(this).format(prefs.unlockUntil)}，到期立即弹题"
        } else {
            statusText.text = "🔒 守护中（未解锁）"
            statusText.setTextColor(Color.parseColor("#B91C1C"))
            progressText.text = "已答对 ${prefs.correctCount}/${Prefs.REQUIRED_CORRECT} 题 · 每 ${prefs.intervalMin} 分钟弹题"
        }
        statsText.text = "累计作答 ${prefs.totalAnswered} 题 · 答对 ${prefs.totalCorrect} 题"
    }
}
