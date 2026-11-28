package com.example.studyunlock

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("study_lock", Context.MODE_PRIVATE)

    var protected: Boolean
        get() = sp.getBoolean(KEY_PROTECTED, false)
        set(value) = sp.edit().putBoolean(KEY_PROTECTED, value).apply()

    var intervalMin: Int
        get() = sp.getInt(KEY_INTERVAL, 30)
        set(value) = sp.edit().putInt(KEY_INTERVAL, value.coerceIn(1, 240)).apply()

    var correctCount: Int
        get() = sp.getInt(KEY_CORRECT, 0)
        set(value) = sp.edit().putInt(KEY_CORRECT, value).apply()

    var unlockUntil: Long
        get() = sp.getLong(KEY_UNLOCK_UNTIL, 0L)
        set(value) = sp.edit().putLong(KEY_UNLOCK_UNTIL, value).apply()

    var nextQuizAt: Long
        get() = sp.getLong(KEY_NEXT_QUIZ, 0L)
        set(value) = sp.edit().putLong(KEY_NEXT_QUIZ, value).apply()

    var totalAnswered: Int
        get() = sp.getInt(KEY_TOTAL_ANSWERED, 0)
        set(value) = sp.edit().putInt(KEY_TOTAL_ANSWERED, value).apply()

    var totalCorrect: Int
        get() = sp.getInt(KEY_TOTAL_CORRECT, 0)
        set(value) = sp.edit().putInt(KEY_TOTAL_CORRECT, value).apply()

    fun isUnlocked(now: Long = System.currentTimeMillis()): Boolean = unlockUntil > now

    fun unlock(now: Long = System.currentTimeMillis(), minutes: Int = UNLOCK_MINUTES) {
        unlockUntil = now + minutes * 60_000L
        correctCount = 0
        nextQuizAt = unlockUntil
    }

    fun resetProgress() {
        correctCount = 0
        unlockUntil = 0L
        nextQuizAt = System.currentTimeMillis()
    }

    companion object {
        private const val KEY_PROTECTED = "protected"
        private const val KEY_INTERVAL = "interval_min"
        private const val KEY_CORRECT = "correct_count"
        private const val KEY_UNLOCK_UNTIL = "unlock_until"
        private const val KEY_NEXT_QUIZ = "next_quiz_at"
        private const val KEY_TOTAL_ANSWERED = "total_answered"
        private const val KEY_TOTAL_CORRECT = "total_correct"

        const val UNLOCK_MINUTES = 30
        const val REQUIRED_CORRECT = 5
    }
}
