package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.SpaceCategory

class SpaceCategoryDao : BaseDao<SpaceCategory>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: SpaceCategory): Long = entity.id

    override fun toContentValues(entity: SpaceCategory): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("space_id", entity.spaceId)
            put("group_id", entity.groupId)
            put("type", entity.type)
            put("name", entity.name)
            put("color", entity.color)
            put("visible", entity.visible)
            put("contents_update_time", entity.contentsUpdateTime)
            put("is_owned_by_me", entity.isOwnedByMe)
            put("membersCount", entity.membersCount)
            put("status", entity.status)
            put("extra_info", entity.extraInfo)
            put("mod_timestamp", entity.modTimestamp)
            put("order_index", entity.orderIndex)
            put("category_color", entity.categoryColor)
            put("icon_index", entity.iconIndex)
            put("pin", entity.pin)
            put("is_deleted_for_cloud", entity.isDeletedForCloud)
            put("is_cloud_synced", entity.isCloudSynced)
            put("is_dirty_for_cloud", entity.isDirtyForCloud)
        }
    }

    override fun fromCursor(cursor: Cursor): SpaceCategory {
        return SpaceCategory(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            spaceId = cursor.getString(cursor.getColumnIndex("space_id")),
            groupId = cursor.getString(cursor.getColumnIndex("group_id")),
            type = cursor.getInt(cursor.getColumnIndexOrThrow("type")),
            name = cursor.getString(cursor.getColumnIndex("name")),
            color = cursor.getInt(cursor.getColumnIndexOrThrow("color")),
            visible = cursor.getInt(cursor.getColumnIndexOrThrow("visible")),
            contentsUpdateTime = cursor.getLong(cursor.getColumnIndexOrThrow("contents_update_time")),
            isOwnedByMe = cursor.getInt(cursor.getColumnIndexOrThrow("is_owned_by_me")),
            membersCount = cursor.getInt(cursor.getColumnIndexOrThrow("membersCount")),
            status = cursor.getInt(cursor.getColumnIndexOrThrow("status")),
            extraInfo = cursor.getString(cursor.getColumnIndex("extra_info")),
            modTimestamp = cursor.getLong(cursor.getColumnIndexOrThrow("mod_timestamp")),
            orderIndex = cursor.getInt(cursor.getColumnIndexOrThrow("order_index")),
            categoryColor = cursor.getInt(cursor.getColumnIndexOrThrow("category_color")),
            iconIndex = cursor.getInt(cursor.getColumnIndexOrThrow("icon_index")),
            pin = cursor.getInt(cursor.getColumnIndexOrThrow("pin")),
            isDeletedForCloud = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted_for_cloud")),
            isCloudSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_cloud_synced")),
            isDirtyForCloud = cursor.getInt(cursor.getColumnIndexOrThrow("is_dirty_for_cloud"))
        )
    }

    // ==================== SpaceCategory-specific queries ====================

    /** Get category by space ID */
    fun getBySpaceId(spaceId: String): SpaceCategory? {
        return getWhere("space_id = ?", arrayOf(spaceId)).firstOrNull()
    }

    /** Get categories by group ID */
    fun getByGroupId(groupId: String): List<SpaceCategory> {
        return getWhere("group_id = ?", arrayOf(groupId))
    }

    /** Get all visible categories */
    fun getVisible(): List<SpaceCategory> {
        return getWhere("visible = ?", arrayOf("1"), "order_index ASC")
    }

    /** Get pinned categories */
    fun getPinned(): List<SpaceCategory> {
        return getWhere("pin = ?", arrayOf("1"), "order_index ASC")
    }

    /** Get owned categories */
    fun getOwned(): List<SpaceCategory> {
        return getWhere("is_owned_by_me = ?", arrayOf("1"))
    }

    /** Get categories needing cloud sync */
    fun getDirtyForCloud(): List<SpaceCategory> {
        return getWhere("is_dirty_for_cloud = ?", arrayOf("1"))
    }

    /** Update visibility */
    fun updateVisibility(id: Long, visible: Int): Int {
        val values = ContentValues().apply {
            put("visible", visible)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    /** Update order index */
    fun updateOrder(id: Long, orderIndex: Int): Int {
        val values = ContentValues().apply {
            put("order_index", orderIndex)
        }
        return updateWhere(values, "_id = ?", arrayOf(id.toString()))
    }

    companion object {
        const val TABLE_NAME = "space_category"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/space_category"
    }
}
