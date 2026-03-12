package com.samsung.android.app.reminder.model

data class AlarmEvent(
    val id: Long = 0,
    val reminderUuid: String,
    val alertTime: Long,
    val remindTime: Long,
    val repeatWeekdays: Int,
    val tpoType: Int,
    val rrule: String? = null,
    val eventStatus: Int,
    val repeatType: Int,
    val snoozeTime: Long,
    val timeDismissed: Long,
    val notificationTime: Long,
    val soundType: Int,
    val alertType: Int,
    val notifyType: Int = 0
)
