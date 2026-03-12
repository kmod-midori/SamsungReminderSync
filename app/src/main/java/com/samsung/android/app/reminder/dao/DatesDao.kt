package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.Dates

class DatesDao : BaseDao<Dates>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: Dates): Long = entity.id

    override fun toContentValues(entity: Dates): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("reminder_uuid", entity.reminderUuid)
            put("start_time", entity.startTime)
            put("end_time", entity.endTime)
            put("all_day", entity.allDay)
            put("next_start_time", entity.nextStartTime)
            put("next_end_time", entity.nextEndTime)
            put("rrule", entity.rrule)
            put("snooze_time", entity.snoozeTime)
            put("time_dismissed", entity.timeDismissed)
            put("notification_time", entity.notificationTime)
            put("event_status", entity.eventStatus)
            put("notify_type", entity.notifyType)
        }
    }

    override fun fromCursor(cursor: Cursor): Dates {
        return Dates(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            reminderUuid = cursor.getString(cursor.getColumnIndexOrThrow("reminder_uuid")),
            startTime = cursor.getLong(cursor.getColumnIndexOrThrow("start_time")),
            endTime = cursor.getLong(cursor.getColumnIndexOrThrow("end_time")),
            allDay = cursor.getInt(cursor.getColumnIndexOrThrow("all_day")),
            nextStartTime = cursor.getLong(cursor.getColumnIndexOrThrow("next_start_time")),
            nextEndTime = cursor.getLong(cursor.getColumnIndexOrThrow("next_end_time")),
            rrule = cursor.getString(cursor.getColumnIndex("rrule")),
            snoozeTime = cursor.getLong(cursor.getColumnIndexOrThrow("snooze_time")),
            timeDismissed = cursor.getLong(cursor.getColumnIndexOrThrow("time_dismissed")),
            notificationTime = cursor.getLong(cursor.getColumnIndexOrThrow("notification_time")),
            eventStatus = cursor.getInt(cursor.getColumnIndexOrThrow("event_status")),
            notifyType = cursor.getInt(cursor.getColumnIndexOrThrow("notify_type"))
        )
    }

    // ==================== Dates-specific queries ====================

    /** Get all dates for a reminder */
    fun getByReminderUuid(reminderUuid: String): List<Dates> {
        return getByForeignKey("reminder_uuid", reminderUuid)
    }

    /** Delete all dates for a reminder */
    fun deleteByReminderUuid(reminderUuid: String): Int {
        return deleteWhere("reminder_uuid = ?", arrayOf(reminderUuid))
    }

    /** Get all-day events */
    fun getAllDayEvents(): List<Dates> {
        return getWhere("all_day = ?", arrayOf("1"))
    }

    /** Get timed events (not all-day) */
    fun getTimedEvents(): List<Dates> {
        return getWhere("all_day = ?", arrayOf("0"))
    }

    /** Get recurring events */
    fun getRecurring(): List<Dates> {
        return getWhere("rrule IS NOT NULL AND rrule != ''", arrayOf())
    }

    /** Get dates in a time range */
    fun getInRange(startTime: Long, endTime: Long): List<Dates> {
        return getWhere(
            "start_time >= ? AND end_time <= ?",
            arrayOf(startTime.toString(), endTime.toString()),
            "start_time ASC"
        )
    }

    /** Get dates starting after a given time */
    fun getStartingAfter(time: Long): List<Dates> {
        return getWhere(
            "start_time >= ?",
            arrayOf(time.toString()),
            "start_time ASC"
        )
    }

    /** Get upcoming events (not dismissed) */
    fun getUpcoming(currentTime: Long): List<Dates> {
        return getWhere(
            "start_time >= ? AND time_dismissed = 0",
            arrayOf(currentTime.toString()),
            "start_time ASC"
        )
    }

    /** Get snoozed events */
    fun getSnoozed(): List<Dates> {
        return getWhere("snooze_time > 0", arrayOf())
    }

    /** Get dismissed events */
    fun getDismissed(): List<Dates> {
        return getWhere("time_dismissed > 0", arrayOf())
    }

    /** Mark as dismissed */
    fun markDismissed(id: Long, dismissedTime: Long): Int {
        val values = ContentValues().apply {
            put("time_dismissed", dismissedTime)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    /** Set snooze time */
    fun setSnooze(id: Long, snoozeTime: Long): Int {
        val values = ContentValues().apply {
            put("snooze_time", snoozeTime)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    companion object {
        const val TABLE_NAME = "dates"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/dates"
    }
}
