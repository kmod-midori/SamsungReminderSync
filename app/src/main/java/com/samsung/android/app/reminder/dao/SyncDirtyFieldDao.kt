package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.SyncDirtyField

class SyncDirtyFieldDao : BaseDao<SyncDirtyField>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: SyncDirtyField): Long = entity.id

    override fun toContentValues(entity: SyncDirtyField): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("item_status", entity.itemStatus)
            put("item_color", entity.itemColor)
            put("alarm", entity.alarm)
            put("contents_title", entity.contentsTitle)
            put("contents_text", entity.contentsText)
            put("web_card", entity.webCard)
            put("app_card", entity.appCard)
            put("attached_file", entity.attachedFile)
            put("due_date", entity.dueDate)
            put("favorite", entity.favorite)
            put("weight", entity.weight)
            put("reminder_uuid", entity.reminderUuid)
        }
    }

    override fun fromCursor(cursor: Cursor): SyncDirtyField {
        return SyncDirtyField(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            itemStatus = cursor.getInt(cursor.getColumnIndexOrThrow("item_status")),
            itemColor = cursor.getInt(cursor.getColumnIndexOrThrow("item_color")),
            alarm = cursor.getInt(cursor.getColumnIndexOrThrow("alarm")),
            contentsTitle = cursor.getInt(cursor.getColumnIndexOrThrow("contents_title")),
            contentsText = cursor.getInt(cursor.getColumnIndexOrThrow("contents_text")),
            webCard = cursor.getInt(cursor.getColumnIndexOrThrow("web_card")),
            appCard = cursor.getInt(cursor.getColumnIndexOrThrow("app_card")),
            attachedFile = cursor.getInt(cursor.getColumnIndexOrThrow("attached_file")),
            dueDate = cursor.getInt(cursor.getColumnIndexOrThrow("due_date")),
            favorite = cursor.getInt(cursor.getColumnIndexOrThrow("favorite")),
            weight = cursor.getInt(cursor.getColumnIndexOrThrow("weight")),
            reminderUuid = cursor.getString(cursor.getColumnIndexOrThrow("reminder_uuid"))
        )
    }

    // ==================== SyncDirtyField-specific queries ====================

    /** Get dirty fields for a reminder */
    fun getByReminderUuid(reminderUuid: String): SyncDirtyField? {
        return getWhere("reminder_uuid = ?", arrayOf(reminderUuid)).firstOrNull()
    }

    /** Delete dirty fields for a reminder */
    fun deleteByReminderUuid(reminderUuid: String): Int {
        return deleteWhere("reminder_uuid = ?", arrayOf(reminderUuid))
    }

    /** Get reminders with dirty item status */
    fun getDirtyItemStatus(): List<SyncDirtyField> {
        return getWhere("item_status = 1", arrayOf())
    }

    /** Get reminders with dirty item color */
    fun getDirtyItemColor(): List<SyncDirtyField> {
        return getWhere("item_color = 1", arrayOf())
    }

    /** Get reminders with dirty alarm */
    fun getDirtyAlarm(): List<SyncDirtyField> {
        return getWhere("alarm = 1", arrayOf())
    }

    /** Get reminders with dirty contents title */
    fun getDirtyContentsTitle(): List<SyncDirtyField> {
        return getWhere("contents_title = 1", arrayOf())
    }

    /** Get reminders with dirty contents text */
    fun getDirtyContentsText(): List<SyncDirtyField> {
        return getWhere("contents_text = 1", arrayOf())
    }

    /** Get reminders with dirty web card */
    fun getDirtyWebCard(): List<SyncDirtyField> {
        return getWhere("web_card = 1", arrayOf())
    }

    /** Get reminders with dirty app card */
    fun getDirtyAppCard(): List<SyncDirtyField> {
        return getWhere("app_card = 1", arrayOf())
    }

    /** Get reminders with dirty attached file */
    fun getDirtyAttachedFile(): List<SyncDirtyField> {
        return getWhere("attached_file = 1", arrayOf())
    }

    /** Get reminders with dirty due date */
    fun getDirtyDueDate(): List<SyncDirtyField> {
        return getWhere("due_date = 1", arrayOf())
    }

    /** Get reminders with dirty favorite */
    fun getDirtyFavorite(): List<SyncDirtyField> {
        return getWhere("favorite = 1", arrayOf())
    }

    /** Get reminders with dirty weight */
    fun getDirtyWeight(): List<SyncDirtyField> {
        return getWhere("weight = 1", arrayOf())
    }

    /** Get all dirty fields (any field is dirty) */
    fun getAllDirty(): List<SyncDirtyField> {
        return getWhere(
            "item_status = 1 OR item_color = 1 OR alarm = 1 OR contents_title = 1 OR " +
                    "contents_text = 1 OR web_card = 1 OR app_card = 1 OR attached_file = 1 OR " +
                    "due_date = 1 OR favorite = 1 OR weight = 1",
            arrayOf()
        )
    }

    /** Mark a specific field as dirty */
    fun markFieldDirty(reminderUuid: String, field: String): Int {
        val existing = getByReminderUuid(reminderUuid)
        return if (existing != null) {
            val values = ContentValues().apply {
                put(field, 1)
            }
            updateWhere(values, "reminder_uuid = ?", arrayOf(reminderUuid))
        } else {
            // Create new entry with all fields set to 0 except the dirty one
            val values = ContentValues().apply {
                put("reminder_uuid", reminderUuid)
                put("item_status", if (field == "item_status") 1 else 0)
                put("item_color", if (field == "item_color") 1 else 0)
                put("alarm", if (field == "alarm") 1 else 0)
                put("contents_title", if (field == "contents_title") 1 else 0)
                put("contents_text", if (field == "contents_text") 1 else 0)
                put("web_card", if (field == "web_card") 1 else 0)
                put("app_card", if (field == "app_card") 1 else 0)
                put("attached_file", if (field == "attached_file") 1 else 0)
                put("due_date", if (field == "due_date") 1 else 0)
                put("favorite", if (field == "favorite") 1 else 0)
                put("weight", if (field == "weight") 1 else 0)
            }
            val uri = contentResolver.insert(contentUri, values)
            if (uri != null) 1 else 0
        }
    }

    /** Clear all dirty flags for a reminder */
    fun clearDirtyFlags(reminderUuid: String): Int {
        val values = ContentValues().apply {
            put("item_status", 0)
            put("item_color", 0)
            put("alarm", 0)
            put("contents_title", 0)
            put("contents_text", 0)
            put("web_card", 0)
            put("app_card", 0)
            put("attached_file", 0)
            put("due_date", 0)
            put("favorite", 0)
            put("weight", 0)
        }
        return updateWhere(values, "reminder_uuid = ?", arrayOf(reminderUuid))
    }

    companion object {
        const val TABLE_NAME = "sync_dirty_field"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/sync_dirty_field"
    }
}
