package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.AlarmEvent

class AlarmEventDao : BaseDao<AlarmEvent>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: AlarmEvent): Long = entity.id

    override fun toContentValues(entity: AlarmEvent): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("reminder_uuid", entity.reminderUuid)
            put("alert_time", entity.alertTime)
            put("remind_time", entity.remindTime)
            put("repeat_weekdays", entity.repeatWeekdays)
            put("tpo_type", entity.tpoType)
            put("rrule", entity.rrule)
            put("event_status", entity.eventStatus)
            put("repeat_type", entity.repeatType)
            put("snooze_time", entity.snoozeTime)
            put("time_dismissed", entity.timeDismissed)
            put("notification_time", entity.notificationTime)
            put("sound_type", entity.soundType)
            put("alert_type", entity.alertType)
            put("notify_type", entity.notifyType)
        }
    }

    override fun fromCursor(cursor: Cursor): AlarmEvent {
        return AlarmEvent(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            reminderUuid = cursor.getString(cursor.getColumnIndexOrThrow("reminder_uuid")),
            alertTime = cursor.getLong(cursor.getColumnIndexOrThrow("alert_time")),
            remindTime = cursor.getLong(cursor.getColumnIndexOrThrow("remind_time")),
            repeatWeekdays = cursor.getInt(cursor.getColumnIndexOrThrow("repeat_weekdays")),
            tpoType = cursor.getInt(cursor.getColumnIndexOrThrow("tpo_type")),
            rrule = cursor.getString(cursor.getColumnIndex("rrule")),
            eventStatus = cursor.getInt(cursor.getColumnIndexOrThrow("event_status")),
            repeatType = cursor.getInt(cursor.getColumnIndexOrThrow("repeat_type")),
            snoozeTime = cursor.getLong(cursor.getColumnIndexOrThrow("snooze_time")),
            timeDismissed = cursor.getLong(cursor.getColumnIndexOrThrow("time_dismissed")),
            notificationTime = cursor.getLong(cursor.getColumnIndexOrThrow("notification_time")),
            soundType = cursor.getInt(cursor.getColumnIndexOrThrow("sound_type")),
            alertType = cursor.getInt(cursor.getColumnIndexOrThrow("alert_type")),
            notifyType = cursor.getInt(cursor.getColumnIndexOrThrow("notify_type"))
        )
    }

    // ==================== AlarmEvent-specific queries ====================

    /** Get all alarm events for a reminder */
    fun getByReminderUuid(reminderUuid: String): List<AlarmEvent> {
        return getByForeignKey("reminder_uuid", reminderUuid)
    }

    /** Delete all alarm events for a reminder */
    fun deleteByReminderUuid(reminderUuid: String): Int {
        return deleteWhere("reminder_uuid = ?", arrayOf(reminderUuid))
    }

    /** Get alarm events by event status */
    fun getByEventStatus(status: Int): List<AlarmEvent> {
        return getWhere("event_status = ?", arrayOf(status.toString()))
    }

    /** Get upcoming alarms (alert_time >= current time) */
    fun getUpcoming(currentTime: Long): List<AlarmEvent> {
        return getWhere("alert_time >= ?", arrayOf(currentTime.toString()), "alert_time ASC")
    }

    /** Get dismissed alarms */
    fun getDismissed(): List<AlarmEvent> {
        return getWhere("time_dismissed > 0", arrayOf())
    }

    companion object {
        const val TABLE_NAME = "alarm_event"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/alarm_event"
    }
}
