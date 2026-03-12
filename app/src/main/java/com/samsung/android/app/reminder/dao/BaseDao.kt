package com.samsung.android.app.reminder.dao

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteQueryBuilder
import android.net.Uri
import com.samsung.android.app.reminder.ReminderApplication

/**
 * Base DAO providing common CRUD operations for both direct database access
 * and content provider access.
 *
 * @param T The entity type this DAO manages
 */
abstract class BaseDao<T> {

    protected val dbHelper by lazy { ReminderApplication.getInstance().dbHelper }
    protected val contentResolver: ContentResolver by lazy {
        ReminderApplication.getInstance().contentResolver
    }

    /** Database table name */
    abstract val tableName: String

    /** Content provider path (e.g., "/open/reminder") */
    abstract val path: String

    /** Base content URI for this table */
    protected abstract val contentUri: Uri

    /** Map entity to ContentValues for insert/update */
    protected abstract fun toContentValues(entity: T): ContentValues

    /** Map Cursor to entity */
    protected abstract fun fromCursor(cursor: Cursor): T

    /** Column name for primary key */
    protected open val idColumn: String = "_id"

    /** Get the ID from an entity */
    protected abstract fun getId(entity: T): Long

    // ==================== Direct Database Access (for ContentProvider use) ====================

    /**
     * Query directly from database. Used by ContentProvider.
     */
    fun queryDirect(
        projection: Array<String>? = null,
        selection: String? = null,
        selectionArgs: Array<String>? = null,
        sortOrder: String? = null
    ): Cursor {
        val queryBuilder = SQLiteQueryBuilder()
        queryBuilder.tables = tableName

        return queryBuilder.query(
            dbHelper.readableDatabase,
            projection,
            selection,
            selectionArgs,
            null,
            null,
            sortOrder
        )
    }

    /**
     * Insert ContentValues directly into database. Used by ContentProvider.
     * @return The row ID of the inserted row, or -1 if insert failed
     */
    fun insertDirect(values: ContentValues): Long {
        return dbHelper.writableDatabase.insert(tableName, null, values)
    }

    /**
     * Update directly in database. Used by ContentProvider.
     * @return The number of rows affected
     */
    fun updateDirect(
        values: ContentValues,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        return dbHelper.writableDatabase.update(tableName, values, selection, selectionArgs)
    }

    /**
     * Delete directly from database. Used by ContentProvider.
     * @return The number of rows deleted
     */
    fun deleteDirect(selection: String?, selectionArgs: Array<String>?): Int {
        return dbHelper.writableDatabase.delete(tableName, selection, selectionArgs)
    }

    // ==================== Content Provider Access (for external use) ====================

    /**
     * Query all records with optional selection and sort order.
     * Uses ContentProvider for access.
     */
    fun query(
        projection: Array<String>? = null,
        selection: String? = null,
        selectionArgs: Array<String>? = null,
        sortOrder: String? = null
    ): Cursor? {
        return contentResolver.query(contentUri, projection, selection, selectionArgs, sortOrder)
    }

    /**
     * Query by ID using ContentProvider.
     */
    fun queryById(id: Long): Cursor? {
        val uri = ContentUris.withAppendedId(contentUri, id)
        return contentResolver.query(uri, null, null, null, null)
    }

    /**
     * Get entity by ID.
     */
    fun getById(id: Long): T? {
        val cursor = queryById(id)
        return cursor?.use {
            if (it.moveToFirst()) fromCursor(it) else null
        }
    }

    /**
     * Get all entities.
     */
    fun getAll(): List<T> {
        val cursor = queryDirect() // Use direct to avoid circular calls
        return cursor.use {
            val list = mutableListOf<T>()
            while (it.moveToNext()) {
                list.add(fromCursor(it))
            }
            list
        }
    }

    /**
     * Get entities matching a selection.
     */
    fun getWhere(
        selection: String,
        selectionArgs: Array<String>,
        sortOrder: String? = null
    ): List<T> {
        val cursor = queryDirect(selection = selection, selectionArgs = selectionArgs, sortOrder = sortOrder)
        return cursor.use {
            val list = mutableListOf<T>()
            while (it.moveToNext()) {
                list.add(fromCursor(it))
            }
            list
        }
    }

    /**
     * Get entities by a foreign key column (e.g., reminder_uuid).
     */
    fun getByForeignKey(column: String, value: String, sortOrder: String? = null): List<T> {
        return getWhere("$column = ?", arrayOf(value), sortOrder)
    }

    // ==================== Insert Operations ====================

    /**
     * Insert an entity using ContentProvider.
     * @return The URI of the inserted row, or null if insert failed
     */
    fun insert(entity: T): Uri? {
        val values = toContentValues(entity)
        return contentResolver.insert(contentUri, values)
    }

    /**
     * Insert an entity and return the new ID.
     * @return The row ID of the inserted row, or -1 if insert failed
     */
    fun insertAndGetId(entity: T): Long {
        val uri = insert(entity) ?: return -1
        return ContentUris.parseId(uri)
    }

    /**
     * Insert multiple entities in a batch.
     */
    fun insertBatch(entities: Collection<T>): Int {
        var count = 0
        inTransaction {
            for (entity in entities) {
                if (insertDirect(toContentValues(entity)) != -1L) {
                    count++
                }
            }
        }
        return count
    }

    // ==================== Update Operations ====================

    /**
     * Update an entity using ContentProvider.
     * @return The number of rows affected
     */
    fun update(entity: T): Int {
        val id = getId(entity)
        if (id <= 0) return 0

        val uri = ContentUris.withAppendedId(contentUri, id)
        val values = toContentValues(entity)
        // Remove ID from values to avoid updating it
        values.remove(idColumn)

        return contentResolver.update(uri, values, null, null)
    }

    /**
     * Update with selection using ContentProvider.
     * @return The number of rows affected
     */
    fun updateWhere(
        values: ContentValues,
        selection: String,
        selectionArgs: Array<String>
    ): Int {
        return contentResolver.update(contentUri, values, selection, selectionArgs)
    }

    // ==================== Delete Operations ====================

    /**
     * Delete by ID using ContentProvider.
     * @return The number of rows deleted
     */
    fun deleteById(id: Long): Int {
        val uri = ContentUris.withAppendedId(contentUri, id)
        return contentResolver.delete(uri, null, null)
    }

    /**
     * Delete an entity using ContentProvider.
     * @return The number of rows deleted
     */
    fun delete(entity: T): Int {
        return deleteById(getId(entity))
    }

    /**
     * Delete with selection using ContentProvider.
     * @return The number of rows deleted
     */
    fun deleteWhere(selection: String, selectionArgs: Array<String>): Int {
        return contentResolver.delete(contentUri, selection, selectionArgs)
    }

    /**
     * Delete all records in this table.
     */
    fun deleteAll(): Int {
        return contentResolver.delete(contentUri, null, null)
    }

    // ==================== Raw Database Access ====================

    /**
     * Get raw cursor from database directly (bypasses ContentProvider).
     * Use this for complex queries or joins.
     */
    fun rawQuery(sql: String, selectionArgs: Array<String>? = null): Cursor {
        return dbHelper.readableDatabase.rawQuery(sql, selectionArgs)
    }

    /**
     * Execute raw SQL directly on the database.
     */
    fun execSQL(sql: String) {
        dbHelper.writableDatabase.execSQL(sql)
    }

    /**
     * Begin a database transaction.
     */
    fun beginTransaction() {
        dbHelper.writableDatabase.beginTransaction()
    }

    /**
     * Mark the current transaction as successful.
     */
    fun setTransactionSuccessful() {
        dbHelper.writableDatabase.setTransactionSuccessful()
    }

    /**
     * End the current database transaction.
     */
    fun endTransaction() {
        dbHelper.writableDatabase.endTransaction()
    }

    /**
     * Execute a block within a database transaction.
     */
    inline fun <R> inTransaction(block: () -> R): R {
        beginTransaction()
        try {
            val result = block()
            setTransactionSuccessful()
            return result
        } finally {
            endTransaction()
        }
    }

    // ==================== Utility Methods ====================

    /**
     * Count all records in the table.
     */
    fun count(): Int {
        val cursor = rawQuery("SELECT COUNT(*) FROM $tableName")
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    /**
     * Count records matching a selection.
     */
    fun countWhere(selection: String, selectionArgs: Array<String>): Int {
        val cursor = rawQuery("SELECT COUNT(*) FROM $tableName WHERE $selection", selectionArgs)
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    /**
     * Check if a record exists by ID.
     */
    fun exists(id: Long): Boolean {
        val cursor = rawQuery("SELECT 1 FROM $tableName WHERE $idColumn = ? LIMIT 1", arrayOf(id.toString()))
        return cursor.use { it.moveToFirst() }
    }
}
