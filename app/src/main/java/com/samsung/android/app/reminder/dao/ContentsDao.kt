package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.Contents

class ContentsDao : BaseDao<Contents>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: Contents): Long = entity.id

    override fun toContentValues(entity: Contents): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("reminder_uuid", entity.reminderUuid)
            put("contentsType", entity.contentsType)
            put("contentsTypeV2", entity.contentsTypeV2)
            put("text", entity.text)
            put("isChecked", entity.isChecked)
            put("graph_uuid", entity.graphUuid)
            put("is_deleted_for_graph", entity.isDeletedForGraph)
            put("is_graph_synced", entity.isGraphSynced)
            put("is_dirty_for_graph", entity.isDirtyForGraph)
            put("extra_info", entity.extraInfo)
        }
    }

    override fun fromCursor(cursor: Cursor): Contents {
        return Contents(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            reminderUuid = cursor.getString(cursor.getColumnIndexOrThrow("reminder_uuid")),
            contentsType = cursor.getInt(cursor.getColumnIndexOrThrow("contentsType")),
            contentsTypeV2 = cursor.getInt(cursor.getColumnIndexOrThrow("contentsTypeV2")),
            text = cursor.getString(cursor.getColumnIndex("text")),
            isChecked = cursor.getInt(cursor.getColumnIndexOrThrow("isChecked")),
            graphUuid = cursor.getString(cursor.getColumnIndex("graph_uuid")),
            isDeletedForGraph = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_graph")),
            isGraphSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_graph_synced")),
            isDirtyForGraph = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_graph")),
            extraInfo = cursor.getString(cursor.getColumnIndex("extra_info"))
        )
    }

    // ==================== Contents-specific queries ====================

    /** Get all contents for a reminder */
    fun getByReminderUuid(reminderUuid: String): List<Contents> {
        return getByForeignKey("reminder_uuid", reminderUuid, "contentsType ASC")
    }

    /** Delete all contents for a reminder */
    fun deleteByReminderUuid(reminderUuid: String): Int {
        return deleteWhere("reminder_uuid = ?", arrayOf(reminderUuid))
    }

    /** Get contents by type */
    fun getByType(contentsType: Int): List<Contents> {
        return getWhere("contentsType = ?", arrayOf(contentsType.toString()))
    }

    /** Get checklist items (items that can be checked) */
    fun getChecklistItems(reminderUuid: String): List<Contents> {
        return getWhere(
            "reminder_uuid = ? AND contentsType IN (0, 1)",
            arrayOf(reminderUuid),
            "contentsType ASC"
        )
    }

    /** Get checked items */
    fun getCheckedItems(reminderUuid: String): List<Contents> {
        return getWhere(
            "reminder_uuid = ? AND isChecked = 1",
            arrayOf(reminderUuid)
        )
    }

    /** Get unchecked items */
    fun getUncheckedItems(reminderUuid: String): List<Contents> {
        return getWhere(
            "reminder_uuid = ? AND isChecked = 0",
            arrayOf(reminderUuid)
        )
    }

    /** Toggle checked state */
    fun toggleChecked(id: Long, isChecked: Int): Int {
        val values = ContentValues().apply {
            put("isChecked", isChecked)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    /** Get contents needing graph sync */
    fun getDirtyForGraph(): List<Contents> {
        return getWhere("is_dirty_for_graph = ?", arrayOf("1"))
    }

    companion object {
        const val TABLE_NAME = "contents"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/contents"
    }
}
