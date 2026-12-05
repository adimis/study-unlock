package com.example.studyunlock

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import android.text.InputType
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
    private lateinit var overlayStateText: TextView
    private lateinit var guardButton: Button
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

    override fun onResume() {
        super.onResume()
        updateUi()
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
            text = "学习时间守护"
            textSize = 26f
            setTextColor(Color.parseColor("#111827"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 8)
        }
        val subtitle = TextView(this).apply {
            text = "答对5题 或 家长超级密码，均可解锁"
            textSize = 14f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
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
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            setPadding(20, 0, 20, 16)
        }

        guardButton = Button(this).apply {
            textSize = 18f
            isAllCaps = false
            setOnClickListener { toggleGuard() }
        }
        val passwordButton = Button(this).apply {
            text = "修改超级密码"
            textSize = 15f
            isAllCaps = false
            setOnClickListener { changePassword() }
        }
        val settingsButton = Button(this).apply {
            text = "电池/自启动设置"
            textSize = 14f
            isAllCaps = false
            setOnClickListener { openBatterySettings() }
        }
        val overlayButton = Button(this).apply {
            text = "授予悬浮窗权限"
            textSize = 14f
            isAllCaps = false
            setOnClickListener { requestOverlay() }
        }

        overlayStateText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 8)
        }

        val notice = TextView(this).apply {
            text = "使用说明：开启守护后，必须先授予「悬浮窗权限」，锁层才能覆盖在所有应用之上，" +
                "孩子无法切走。答对 5 道数学/英语题，或家长输入超级密码，任一即可解锁 30 分钟。" +
                "默认密码 1234，请尽快修改并告知孩子不要泄露。"
            textSize = 13f
            setTextColor(Color.parseColor("#6B7280"))
            setPadding(16, 20, 16, 8)
        }

        val contact = TextView(this).apply {
            text = "作者微信：lg2119（点击复制）"
            textSize = 13f
            setTextColor(Color.parseColor("#2C7BE5"))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 16)
            setOnClickListener { copyWechat() }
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
            title, subtitle, card, guardButton, passwordButton,
            overlayStateText, settingsButton, overlayButton, notice, contact
        ).forEach { root.addView(it) }

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun toggleGuard() {
        val enable = !prefs.protected
        if (enable) {
            // 霸屏依赖悬浮窗权限，未授予则引导开启，否则锁不住
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "必须先授予「悬浮窗权限」才能锁住屏幕，请点下方按钮开启", Toast.LENGTH_LONG).show()
                requestOverlay()
                return
            }
            prefs.protected = true
            prefs.nextQuizAt = System.currentTimeMillis()
            QuizService.start(this)
            // 有悬浮窗权限时由服务直接铺全屏锁层，无需再拉 Activity
            Toast.makeText(this, "守护已开启，屏幕已锁定", Toast.LENGTH_SHORT).show()
        } else {
            // 关闭守护需要超级密码，防止孩子自行关闭
            promptPassword { verified ->
                if (verified) {
                    prefs.protected = false
                    QuizService.stop(this)
                    Toast.makeText(this, "守护已关闭", Toast.LENGTH_SHORT).show()
                    updateUi()
                }
            }
            return
        }
        updateUi()
    }

    private fun openLock() {
        try {
            startActivity(Intent(this, LockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
        } catch (e: Exception) {
            // 忽略
        }
    }

    private fun promptPassword(onResult: (Boolean) -> Unit) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "超级密码"
        }
        AlertDialog.Builder(this)
            .setTitle("请输入超级密码")
            .setMessage("此操作需要家长密码")
            .setView(input)
            .setPositiveButton("确认") { _, _ ->
                onResult(prefs.checkPassword(input.text.toString()))
                if (!prefs.checkPassword(input.text.toString())) {
                    Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun changePassword() {
        val oldInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "当前密码"
        }
        val newInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "新密码"
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 8)
            addView(oldInput)
            addView(newInput)
        }
        AlertDialog.Builder(this)
            .setTitle("修改超级密码")
            .setView(box)
            .setPositiveButton("保存") { _, _ ->
                if (!prefs.checkPassword(oldInput.text.toString())) {
                    Toast.makeText(this, "当前密码错误", Toast.LENGTH_SHORT).show()
                } else {
                    val newPwd = newInput.text.toString()
                    if (newPwd.length < 4) {
                        Toast.makeText(this, "密码至少 4 位", Toast.LENGTH_SHORT).show()
                    } else {
                        prefs.setPassword(newPwd)
                        Toast.makeText(this, "超级密码已修改", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun copyWechat() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("作者微信", "lg2119"))
        Toast.makeText(this, "微信号 lg2119 已复制", Toast.LENGTH_SHORT).show()
    }

    private fun openBatterySettings() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun requestOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            ))
        } else {
            Toast.makeText(this, "已具备悬浮窗权限", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2001
            )
        }
    }

    private fun updateUi() {
        guardButton.text = if (prefs.protected) "关闭守护（需密码）" else "开启守护"
        guardButton.setBackgroundColor(
            Color.parseColor(if (prefs.protected) "#DC2626" else "#2C7BE5")
        )
        guardButton.setTextColor(Color.WHITE)

        if (prefs.isUnlocked()) {
            val min = max(0L, (prefs.unlockUntil - System.currentTimeMillis()) / 60_000L + 1)
            statusText.text = "🔓 已解锁 · 剩余 ${min} 分钟"
            statusText.setTextColor(Color.parseColor("#15803D"))
            progressText.text = "解锁至 ${android.text.format.DateFormat.getTimeFormat(this).format(prefs.unlockUntil)}，到期自动重新锁定"
        } else {
            statusText.text = "🔒 守护锁定中"
            statusText.setTextColor(Color.parseColor("#B91C1C"))
            progressText.text = "已答对 ${prefs.correctCount}/${Prefs.REQUIRED_CORRECT} 题 · 未解锁前无法离开锁定界面"
        }
        statsText.text = "累计作答 ${prefs.totalAnswered} 题 · 答对 ${prefs.totalCorrect} 题"

        val hasOverlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)
        overlayStateText.text = if (hasOverlay) "✅ 悬浮窗权限：已授予（可霸屏）"
                                else "⚠️ 悬浮窗权限：未授予（锁不住，请点下方按钮）"
        overlayStateText.setTextColor(Color.parseColor(if (hasOverlay) "#15803D" else "#DC2626"))
    }
}
