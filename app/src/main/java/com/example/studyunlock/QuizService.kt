package com.example.studyunlock

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat

/**
 * 守护前台服务：未解锁时以全屏悬浮窗霸屏（覆盖所有普通应用）；
 * 无悬浮窗权限时降级为 LockActivity 反复拉起。
 * 解锁条件二选一：答对5题 或 家长超级密码；解锁到期自动重新锁定。
 */
class QuizService : Service() {

    private lateinit var prefs: Prefs
    private var floatingLock: FloatingLockView? = null
    private var lastUnlocked = false
    private var parentUnlockOpen = false
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            try {
                checkState()
                updateNotification()
            } catch (e: Exception) {
                Log.e(TAG, "ticker error", e)
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        createChannel()
        startForeground(NOTIFY_ID, buildNotification())
        handler.post(ticker)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (prefs.nextQuizAt == 0L) {
            prefs.nextQuizAt = System.currentTimeMillis()
        }
        if (intent?.action == ACTION_RECHECK) {
            // 家长解锁页关闭：恢复守护，避免锁层卡死或重复弹出
            parentUnlockOpen = false
            checkState()
        }
        return START_STICKY
    }

    private fun checkState() {
        if (!prefs.protected) {
            hideLock()
            lastUnlocked = false
            parentUnlockOpen = false
            return
        }
        // 家长正在输入密码：暂停轮询铺窗，否则输入界面会被题目界面反复覆盖
        if (parentUnlockOpen || ParentUnlockActivity.isOpen) return

        if (prefs.isUnlocked()) {
            // 解锁中：收起悬浮窗，首次进入解锁态时安排到期闹钟
            hideLock()
            if (!lastUnlocked) {
                lastUnlocked = true
                prefs.nextQuizAt = prefs.unlockUntil
                scheduleExpiryAlarm(prefs.unlockUntil)
            }
            return
        }

        // 刚刚从解锁态转入锁定态：主动弹出提醒
        if (lastUnlocked) {
            lastUnlocked = false
            cancelExpiryAlarm()
            Toast.makeText(this, "⏰ 解锁时间到，请继续答题", Toast.LENGTH_LONG).show()
            // 主动拉起锁机界面（有悬浮窗权限时悬浮窗为主）
            if (!canDrawOverlay()) launchLock()
        }

        // 未解锁：优先悬浮窗霸屏
        if (canDrawOverlay()) {
            if (floatingLock == null) {
                floatingLock = FloatingLockView(
                    this,
                    prefs,
                    onUnlock = { updateNotification() },
                    onParentUnlock = { openParentUnlock() }
                )
            }
            if (!floatingLock!!.isShowing()) {
                floatingLock!!.show()
            }
            return
        }

        // 降级：无悬浮窗权限，靠 Activity 拉回
        if (!LockActivity.isVisible) launchLock()
    }

    /** 由悬浮窗"家长解锁"按钮调用：先收起锁层，再打开独立密码页 */
    fun openParentUnlock() {
        if (parentUnlockOpen) return
        parentUnlockOpen = true
        hideLock()
        try {
            val intent = Intent(this, ParentUnlockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        } catch (e: Exception) {
            parentUnlockOpen = false
            Log.e(TAG, "open parent unlock failed", e)
        }
    }

    /** 解锁到期精确闹钟：即使服务被冻结也能唤醒锁机 */
    private fun scheduleExpiryAlarm(timeMillis: Long) {
        if (timeMillis <= System.currentTimeMillis()) return
        try {
            val intent = Intent(this, QuizAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                this, 77, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val am = getSystemService(AlarmManager::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMillis, pi)
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, timeMillis, pi)
            }
            Log.d(TAG, "expiry alarm set at $timeMillis")
        } catch (e: Exception) {
            Log.e(TAG, "schedule alarm failed", e)
        }
    }

    private fun cancelExpiryAlarm() {
        try {
            val pi = PendingIntent.getBroadcast(
                this, 77, Intent(this, QuizAlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            getSystemService(AlarmManager::class.java).cancel(pi)
        } catch (e: Exception) {
            Log.e(TAG, "cancel alarm failed", e)
        }
    }

    private fun hideLock() {
        floatingLock?.hide()
    }

    private fun canDrawOverlay(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)

    private fun launchLock() {
        try {
            val intent = Intent(this, LockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "launch lock failed", e)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "学习时间守护",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "守护状态与解锁提醒" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title: String
        val text: String
        if (!prefs.protected) {
            title = "守护未开启"
            text = "打开主界面开启学习时间守护"
        } else if (prefs.isUnlocked()) {
            val min = (prefs.unlockUntil - System.currentTimeMillis()) / 60_000L + 1
            title = "已解锁 · 剩余 ${maxOf(0, min)} 分钟"
            text = "到期后自动重新锁定"
        } else {
            title = "🔒 守护锁定中"
            text = if (canDrawOverlay())
                "答对 ${prefs.correctCount}/${Prefs.REQUIRED_CORRECT} 题 或 家长超级密码可解锁"
            else
                "未授予悬浮窗权限，请到主界面开启"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification() {
        try {
            getSystemService(NotificationManager::class.java).notify(NOTIFY_ID, buildNotification())
        } catch (e: Exception) {
            Log.e(TAG, "update notification failed", e)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        parentUnlockOpen = false
        hideLock()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "QuizService"
        private const val CHANNEL_ID = "study_unlock_channel"
        private const val NOTIFY_ID = 1001
        const val ACTION_RECHECK = "com.example.studyunlock.RECHECK"

        /** 家长解锁页关闭后调用：让守护服务立刻恢复锁层，避免状态卡住 */
        fun resumeGuard(context: Context) {
            try {
                if (!Prefs(context).protected) return
                val intent = Intent(context, QuizService::class.java).setAction(ACTION_RECHECK)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "resume guard failed", e)
            }
        }

        fun start(context: Context) {
            val intent = Intent(context, QuizService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, QuizService::class.java))
        }
    }
}
