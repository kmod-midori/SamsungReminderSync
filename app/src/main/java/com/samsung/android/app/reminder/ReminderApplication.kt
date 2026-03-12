package com.samsung.android.app.reminder

import android.app.Application

class ReminderApplication: Application() {
    val dbHelper by lazy { ReminderDBHelper(this) }

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
    }

    companion object {
        private lateinit var INSTANCE: ReminderApplication
        fun getInstance() = INSTANCE
    }
}