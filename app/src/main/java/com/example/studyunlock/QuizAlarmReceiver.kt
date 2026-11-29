package com.example.studyunlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 解锁到期闹钟：到点后主动唤醒守护，铺悬浮窗并拉起锁机界面，要求继续答题。
 */
class QuizAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        if (!prefs.protected || prefs.isUnlocked()) return

        // 启动守护服务，服务会立即铺全屏悬浮窗
        QuizService.start(context)

        // 家长正在输入密码时不要抢前台，避免反复弹窗
        if (ParentUnlockActivity.isOpen) return

        // 同时拉起锁机界面，确保主动弹出
        try {
            val lock = Intent(context, LockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(lock)
        } catch (e: Exception) {
            // 后台启动受限时忽略，悬浮窗仍会生效
        }
    }
}
