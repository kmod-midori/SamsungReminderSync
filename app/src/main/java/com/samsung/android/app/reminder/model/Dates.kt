package com.samsung.android.app.reminder.model

data class Dates(
    val id: Long = 0,
    val reminderUuid: String,
    val startTime: Long,
    val endTime: Long,
    val allDay: Int,
    val nextStartTime: Long,
    val nextEndTime: Long,
    val rrule: String? = null,
    val snoozeTime: Long,
    val timeDismissed: Long,
    val notificationTime: Long,
    val eventStatus: Int,
    val notifyType: Int
)
