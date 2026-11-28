package com.example.studyunlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class QuizAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        if (!prefs.protected || prefs.isUnlocked()) return

        val quiz = Intent(context, QuizActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(QuizActivity.EXTRA_MANUAL, false)
        }
        context.startActivity(quiz)
    }
}
