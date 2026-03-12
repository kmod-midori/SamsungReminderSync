package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.Reminder

class ReminderDao : BaseDao<Reminder>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: Reminder): Long = entity.id

    override fun toContentValues(entity: Reminder): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("uuid", entity.uuid)
            put("cloud_uuid", entity.cloudUuid)
            put("calendar_uuid", entity.calendarUuid)
            put("graph_uuid", entity.graphUuid)
            put("event_type", entity.eventType)
            put("item_status", entity.itemStatus)
            put("item_color", entity.itemColor)
            put("title", entity.title)
            put("icon", entity.icon)
            put("time_created", entity.timeCreated)
            put("last_modified_time", entity.lastModifiedTime)
            put("main_image_name", entity.mainImageName)
            put("main_image_type", entity.mainImageType)
            put("is_deleted_for_gear", entity.isDeletedForGear)
            put("is_gear_synced", entity.isGearSynced)
            put("is_dirty_for_gear", entity.isDirtyForGear)
            put("is_deleted_for_cloud", entity.isDeletedForCloud)
            put("is_cloud_synced", entity.isCloudSynced)
            put("is_dirty_for_cloud", entity.isDirtyForCloud)
            put("is_deleted_for_graph", entity.isDeletedForGraph)
            put("is_graph_synced", entity.isGraphSynced)
            put("is_dirty_for_graph", entity.isDirtyForGraph)
            put("cloud_synced_account", entity.cloudSyncedAccount)
            put("group_id", entity.groupId)
            put("is_dirty_for_group_share", entity.isDirtyForGroupShare)
            put("is_deleted_for_group_share", entity.isDeletedForGroupShare)
            put("space_id", entity.spaceId)
            put("group_type", entity.groupType)
            put("completed_time", entity.completedTime)
            put("favorite", entity.favorite)
            put("weight", entity.weight)
            put("search_title", entity.searchTitle)
            put("type", entity.type)
        }
    }

    override fun fromCursor(cursor: Cursor): Reminder {
        return Reminder(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            uuid = cursor.getString(cursor.getColumnIndexOrThrow("uuid")),
            cloudUuid = cursor.getString(cursor.getColumnIndexOrThrow("cloud_uuid")),
            calendarUuid = cursor.getString(cursor.getColumnIndex("calendar_uuid")),
            graphUuid = cursor.getString(cursor.getColumnIndex("graph_uuid")),
            eventType = cursor.getInt(cursor.getColumnIndexOrThrow("event_type")),
            itemStatus = cursor.getInt(cursor.getColumnIndexOrThrow("item_status")),
            itemColor = cursor.getInt(cursor.getColumnIndexOrThrow("item_color")),
            title = cursor.getString(cursor.getColumnIndex("title")),
            icon = cursor.getBlob(cursor.getColumnIndex("icon")),
            timeCreated = cursor.getLong(cursor.getColumnIndexOrThrow("time_created")),
            lastModifiedTime = cursor.getLong(cursor.getColumnIndexOrThrow("last_modified_time")),
            mainImageName = cursor.getString(cursor.getColumnIndex("main_image_name")),
            mainImageType = cursor.getInt(cursor.getColumnIndexOrThrow("main_image_type")),
            isDeletedForGear = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_gear")),
            isGearSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_gear_synced")),
            isDirtyForGear = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_gear")),
            isDeletedForCloud = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_cloud")),
            isCloudSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_cloud_synced")),
            isDirtyForCloud = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_cloud")),
            isDeletedForGraph = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_graph")),
            isGraphSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_graph_synced")),
            isDirtyForGraph = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_graph")),
            cloudSyncedAccount = cursor.getString(cursor.getColumnIndex("cloud_synced_account")),
            groupId = cursor.getString(cursor.getColumnIndex("group_id")),
            isDirtyForGroupShare = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_group_share")),
            isDeletedForGroupShare = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_group_share")),
            spaceId = cursor.getString(cursor.getColumnIndex("space_id")),
            groupType = cursor.getInt(cursor.getColumnIndexOrThrow("group_type")),
            completedTime = cursor.getLong(cursor.getColumnIndexOrThrow("completed_time")),
            favorite = cursor.getInt(cursor.getColumnIndexOrThrow("favorite")),
            weight = cursor.getInt(cursor.getColumnIndexOrThrow("weight")),
            searchTitle = cursor.getString(cursor.getColumnIndex("search_title")),
            type = cursor.getInt(cursor.getColumnIndexOrThrow("type"))
        )
    }

    // ==================== Reminder-specific queries ====================

    /** Get reminder by UUID */
    fun getByUuid(uuid: String): Reminder? {
        return getWhere("uuid = ?", arrayOf(uuid)).firstOrNull()
    }

    /** Delete reminder by UUID */
    fun deleteByUuid(uuid: String): Int {
        return deleteWhere("uuid = ?", arrayOf(uuid))
    }

    /** Get all reminders with a specific item status */
    fun getByStatus(status: Int): List<Reminder> {
        return getWhere("item_status = ?", arrayOf(status.toString()))
    }

    /** Get all favorite reminders */
    fun getFavorites(): List<Reminder> {
        return getWhere("favorite = ?", arrayOf("1"), "weight DESC")
    }

    /** Get reminders by space ID */
    fun getBySpaceId(spaceId: String): List<Reminder> {
        return getWhere("space_id = ?", arrayOf(spaceId))
    }

    /** Get reminders needing cloud sync */
    fun getDirtyForCloud(): List<Reminder> {
        return getWhere("is_dirty_for_cloud = ?", arrayOf("1"))
    }

    /** Get reminders needing gear sync */
    fun getDirtyForGear(): List<Reminder> {
        return getWhere("is_dirty_for_gear = ?", arrayOf("1"))
    }

    /** Get reminders needing graph sync */
    fun getDirtyForGraph(): List<Reminder> {
        return getWhere("is_dirty_for_graph = ?", arrayOf("1"))
    }

    /** Mark reminder as synced to cloud */
    fun markCloudSynced(id: Long): Int {
        val values = ContentValues().apply {
            put("is_cloud_synced", 1)
            put("is_dirty_for_cloud", 0)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    /** Mark reminder as synced to gear */
    fun markGearSynced(id: Long): Int {
        val values = ContentValues().apply {
            put("is_gear_synced", 1)
            put("is_dirty_for_gear", 0)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    /** Mark reminder as synced to graph */
    fun markGraphSynced(id: Long): Int {
        val values = ContentValues().apply {
            put("is_graph_synced", 1)
            put("is_dirty_for_graph", 0)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    companion object {
        const val TABLE_NAME = "reminder"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/reminder"
    }
}
