package com.samsung.android.app.reminder

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.samsung.android.app.reminder.dao.*

class ReminderProvider : ContentProvider() {

    private val daos by lazy {
        listOf(
            ReminderDao(),
            AlarmEventDao(),
            ContentsDao(),
            SpaceCategoryDao(),
            DatesDao(),
            ConditionPresetDao(),
            SyncDirtyFieldDao()
        )
    }

    private val daoMap by lazy {
        daos.associateBy { it.path }
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        Log.i(TAG, "Got delete with uri = $uri, selection = '$selection', selectionArgs = ${selectionArgs?.toList()}")

        val dao = daoMap[uri.path] ?: return 0

        val count = dao.deleteDirect(selection, selectionArgs)

        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }

        Log.i(TAG, "Deleted $count rows from ${dao.tableName}")
        return count
    }

    override fun getType(uri: Uri): String? {
        return null
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        Log.i(TAG, "Got insert with uri = $uri, values = $values")

        if (values == null) {
            Log.e(TAG, "Insert called with null values")
            return null
        }

        val dao = daoMap[uri.path] ?: return null

        val rowId = dao.insertDirect(values)

        if (rowId == -1L) {
            Log.e(TAG, "Failed to insert into ${dao.tableName}")
            return null
        }

        val resultUri = ContentUris.withAppendedId(uri, rowId)
        context?.contentResolver?.notifyChange(uri, null)

        Log.i(TAG, "Inserted row $rowId into ${dao.tableName}, resultUri = $resultUri")
        return resultUri
    }

    override fun onCreate(): Boolean {
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? {
        Log.i(TAG, "Got query with uri = $uri, projection = $projection, selection = '$selection', selectionArgs = ${selectionArgs?.toList()}")

        val dao = daoMap[uri.path] ?: return null

        val cursor = dao.queryDirect(
            projection = projection,
            selection = selection,
            selectionArgs = selectionArgs,
            sortOrder = sortOrder
        )

        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        Log.i(TAG, "Got update with uri = $uri, values = $values, selection = '$selection', selectionArgs = ${selectionArgs?.toList()}")

        if (values == null) {
            Log.e(TAG, "Update called with null values")
            return 0
        }

        val dao = daoMap[uri.path] ?: return 0

        val count = dao.updateDirect(values, selection, selectionArgs)

        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }

        Log.i(TAG, "Updated $count rows in ${dao.tableName}")
        return count
    }

    companion object {
        const val TAG = "ReminderProvider"
    }
}
