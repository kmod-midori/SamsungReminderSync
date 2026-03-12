package com.samsung.android.app.reminder.dao

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.samsung.android.app.reminder.model.ConditionPreset

class ConditionPresetDao : BaseDao<ConditionPreset>() {

    override val tableName: String = TABLE_NAME
    override val path: String = PATH
    override val contentUri: Uri = Uri.parse("content://$AUTHORITY$PATH")

    override fun getId(entity: ConditionPreset): Long = entity.id

    override fun toContentValues(entity: ConditionPreset): ContentValues {
        return ContentValues().apply {
            put("_id", entity.id.takeIf { it > 0 })
            put("preset_type", entity.presetType)
            put("order_index", entity.orderIndex)
            put("time", entity.time)
            put("transition_type", entity.transitionType)
            put("latitude", entity.latitude)
            put("longitude", entity.longitude)
            put("address", entity.address)
            put("locality", entity.locality)
            put("place_of_interest", entity.placeOfInterest)
            put("during_option_start_time", entity.duringOptionStartTime)
            put("during_option_end_time", entity.duringOptionEndTime)
            put("radius", entity.radius)
            put("place_key", entity.placeKey)
            put("place_category", entity.placeCategory)
            put("checked", entity.checked)
        }
    }

    override fun fromCursor(cursor: Cursor): ConditionPreset {
        return ConditionPreset(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
            presetType = cursor.getInt(cursor.getColumnIndexOrThrow("preset_type")),
            orderIndex = cursor.getInt(cursor.getColumnIndexOrThrow("order_index")),
            time = cursor.getString(cursor.getColumnIndex("time")),
            transitionType = cursor.getInt(cursor.getColumnIndexOrThrow("transition_type")),
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")),
            address = cursor.getString(cursor.getColumnIndex("address")),
            locality = cursor.getString(cursor.getColumnIndex("locality")),
            placeOfInterest = cursor.getString(cursor.getColumnIndex("place_of_interest")),
            duringOptionStartTime = cursor.getLong(cursor.getColumnIndexOrThrow("during_option_start_time")),
            duringOptionEndTime = cursor.getLong(cursor.getColumnIndexOrThrow("during_option_end_time")),
            radius = cursor.getDouble(cursor.getColumnIndexOrThrow("radius")),
            placeKey = cursor.getString(cursor.getColumnIndex("place_key")),
            placeCategory = cursor.getInt(cursor.getColumnIndexOrThrow("place_category")),
            checked = cursor.getInt(cursor.getColumnIndexOrThrow("checked"))
        )
    }

    // ==================== ConditionPreset-specific queries ====================

    /** Get presets by type */
    fun getByType(presetType: Int): List<ConditionPreset> {
        return getWhere("preset_type = ?", arrayOf(presetType.toString()), "order_index ASC")
    }

    /** Get all presets ordered by index */
    fun getAllOrdered(): List<ConditionPreset> {
        return getWhere(selection = "1", selectionArgs = arrayOf(), sortOrder = "order_index ASC")
    }

    /** Get checked presets */
    fun getChecked(): List<ConditionPreset> {
        return getWhere("checked = ?", arrayOf("1"), "order_index ASC")
    }

    /** Get presets by transition type (e.g., enter/exit) */
    fun getByTransitionType(transitionType: Int): List<ConditionPreset> {
        return getWhere("transition_type = ?", arrayOf(transitionType.toString()), "order_index ASC")
    }

    /** Get location-based presets */
    fun getLocationPresets(): List<ConditionPreset> {
        return getWhere(
            "latitude != 0 OR longitude != 0",
            arrayOf(),
            "order_index ASC"
        )
    }

    /** Get time-based presets */
    fun getTimePresets(): List<ConditionPreset> {
        return getWhere("time IS NOT NULL AND time != ''", arrayOf(), "order_index ASC")
    }

    /** Find presets near a location */
    fun getNearLocation(latitude: Double, longitude: Double, radiusMeters: Double): List<ConditionPreset> {
        // Simple bounding box query; for more accurate results, use Haversine formula
        val latRange = radiusMeters / 111320.0 // ~111.32 km per degree latitude
        val lonRange = radiusMeters / (111320.0 * kotlin.math.cos(Math.toRadians(latitude)))

        return getWhere(
            "latitude BETWEEN ? AND ? AND longitude BETWEEN ? AND ?",
            arrayOf(
                (latitude - latRange).toString(),
                (latitude + latRange).toString(),
                (longitude - lonRange).toString(),
                (longitude + lonRange).toString()
            ),
            "order_index ASC"
        )
    }

    /** Update checked state */
    fun updateChecked(id: Long, checked: Int): Int {
        val values = ContentValues().apply {
            put("checked", checked)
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

    /** Get max order index */
    fun getMaxOrderIndex(): Int {
        val cursor = rawQuery("SELECT MAX(order_index) FROM $tableName")
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    companion object {
        const val TABLE_NAME = "condition_preset"
        const val AUTHORITY = "com.samsung.android.app.reminder"
        const val PATH = "/open/condition_preset"
    }
}
