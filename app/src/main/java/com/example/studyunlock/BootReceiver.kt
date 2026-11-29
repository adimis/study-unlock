package com.example.studyunlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        if (!prefs.protected) return

        QuizService.start(context)
        if (!prefs.isUnlocked()) {
            try {
                val lock = Intent(context, LockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                context.startActivity(lock)
            } catch (e: Exception) {
                // 开机阶段系统可能限制后台启动，服务会随后拉起
            }
        }
    }
}
