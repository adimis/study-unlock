package com.example.studyunlock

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
import android.util.Log
import androidx.core.app.NotificationCompat

/**
 * 守护前台服务：未解锁时高频检测，确保 LockActivity 常驻前台；
 * 一旦被切走立即拉回，直到答对5题或家长密码解锁、或解锁到期。
 */
class QuizService : Service() {

    private lateinit var prefs: Prefs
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
        return START_STICKY
    }

    private fun checkState() {
        if (!prefs.protected) return

        if (prefs.isUnlocked()) {
            // 解锁中：到期后立即重新锁定
            if (prefs.nextQuizAt != prefs.unlockUntil) {
                prefs.nextQuizAt = prefs.unlockUntil
            }
            return
        }

        // 未解锁：锁定界面不在前台则拉回，常驻霸屏
        if (!LockActivity.isVisible) {
            launchLock()
        }
    }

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
            text = "答对 ${prefs.correctCount}/${Prefs.REQUIRED_CORRECT} 题 或 家长超级密码可解锁"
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
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "QuizService"
        private const val CHANNEL_ID = "study_unlock_channel"
        private const val NOTIFY_ID = 1001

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
