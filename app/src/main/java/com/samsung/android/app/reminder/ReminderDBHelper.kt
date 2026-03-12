package com.samsung.android.app.reminder

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ReminderDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `reminder` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `uuid` TEXT NOT NULL,
                `cloud_uuid` TEXT NOT NULL,
                `calendar_uuid` TEXT,
                `graph_uuid` TEXT,
                `event_type` INTEGER NOT NULL,
                `item_status` INTEGER NOT NULL,
                `item_color` INTEGER NOT NULL,
                `title` TEXT,
                `icon` BLOB,
                `time_created` INTEGER NOT NULL,
                `last_modified_time` INTEGER NOT NULL,
                `main_image_name` TEXT,
                `main_image_type` INTEGER NOT NULL,
                `is_deleted_for_gear` INTEGER NOT NULL,
                `is_gear_synced` INTEGER NOT NULL,
                `is_dirty_for_gear` INTEGER NOT NULL,
                `is_deleted_for_cloud` INTEGER NOT NULL,
                `is_cloud_synced` INTEGER NOT NULL,
                `is_dirty_for_cloud` INTEGER NOT NULL,
                `is_deleted_for_graph` INTEGER NOT NULL DEFAULT 0,
                `is_graph_synced` INTEGER NOT NULL,
                `is_dirty_for_graph` INTEGER NOT NULL,
                `cloud_synced_account` TEXT,
                `group_id` TEXT,
                `is_dirty_for_group_share` INTEGER NOT NULL,
                `is_deleted_for_group_share` INTEGER NOT NULL,
                `space_id` TEXT,
                `group_type` INTEGER NOT NULL,
                `completed_time` INTEGER NOT NULL,
                `favorite` INTEGER NOT NULL,
                `weight` INTEGER NOT NULL,
                `search_title` TEXT,
                `type` INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS `index_reminder_uuid`
            ON `reminder` (`uuid`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `alarm_event` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `reminder_uuid` TEXT NOT NULL,
                `alert_time` INTEGER NOT NULL,
                `remind_time` INTEGER NOT NULL,
                `repeat_weekdays` INTEGER NOT NULL,
                `tpo_type` INTEGER NOT NULL,
                `rrule` TEXT,
                `event_status` INTEGER NOT NULL,
                `repeat_type` INTEGER NOT NULL,
                `snooze_time` INTEGER NOT NULL,
                `time_dismissed` INTEGER NOT NULL,
                `notification_time` INTEGER NOT NULL,
                `sound_type` INTEGER NOT NULL,
                `alert_type` INTEGER NOT NULL,
                `notify_type` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (`reminder_uuid`)
                    REFERENCES `reminder` (`uuid`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_alarm_event_reminder_uuid`
            ON `alarm_event` (`reminder_uuid`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `contents` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `reminder_uuid` TEXT NOT NULL,
                `contentsType` INTEGER NOT NULL,
                `contentsTypeV2` INTEGER NOT NULL DEFAULT 0,
                `text` TEXT,
                `isChecked` INTEGER NOT NULL,
                `graph_uuid` TEXT,
                `is_deleted_for_graph` INTEGER NOT NULL DEFAULT 0,
                `is_graph_synced` INTEGER NOT NULL DEFAULT 0,
                `is_dirty_for_graph` INTEGER NOT NULL DEFAULT 0,
                `extra_info` TEXT,
                FOREIGN KEY (`reminder_uuid`)
                    REFERENCES `reminder` (`uuid`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_contents_reminder_uuid`
            ON `contents` (`reminder_uuid`)
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_contents_contentsType`
            ON `contents` (`contentsType`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `space_category` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `space_id` TEXT,
                `group_id` TEXT,
                `type` INTEGER NOT NULL,
                `name` TEXT,
                `color` INTEGER NOT NULL,
                `visible` INTEGER NOT NULL,
                `contents_update_time` INTEGER NOT NULL,
                `is_owned_by_me` INTEGER NOT NULL,
                `membersCount` INTEGER NOT NULL,
                `status` INTEGER NOT NULL,
                `extra_info` TEXT,
                `mod_timestamp` INTEGER NOT NULL,
                `order_index` INTEGER NOT NULL,
                `category_color` INTEGER NOT NULL,
                `icon_index` INTEGER NOT NULL,
                `pin` INTEGER NOT NULL,
                `is_deleted_for_cloud` INTEGER NOT NULL,
                `is_cloud_synced` INTEGER NOT NULL,
                `is_dirty_for_cloud` INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS `index_space_category_space_id`
            ON `space_category` (`space_id`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `dates` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `reminder_uuid` TEXT NOT NULL,
                `start_time` INTEGER NOT NULL,
                `end_time` INTEGER NOT NULL,
                `all_day` INTEGER NOT NULL,
                `next_start_time` INTEGER NOT NULL,
                `next_end_time` INTEGER NOT NULL,
                `rrule` TEXT,
                `snooze_time` INTEGER NOT NULL,
                `time_dismissed` INTEGER NOT NULL,
                `notification_time` INTEGER NOT NULL,
                `event_status` INTEGER NOT NULL,
                `notify_type` INTEGER NOT NULL,
                FOREIGN KEY (`reminder_uuid`)
                    REFERENCES `reminder` (`uuid`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_dates_reminder_uuid`
            ON `dates` (`reminder_uuid`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `condition_preset` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `preset_type` INTEGER NOT NULL,
                `order_index` INTEGER NOT NULL,
                `time` TEXT,
                `transition_type` INTEGER NOT NULL,
                `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL,
                `address` TEXT,
                `locality` TEXT,
                `place_of_interest` TEXT,
                `during_option_start_time` INTEGER NOT NULL,
                `during_option_end_time` INTEGER NOT NULL,
                `radius` REAL NOT NULL,
                `place_key` TEXT,
                `place_category` INTEGER NOT NULL,
                `checked` INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_condition_preset_order_index`
            ON `condition_preset` (`order_index`)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `sync_dirty_field` (
                `_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `item_status` INTEGER NOT NULL,
                `item_color` INTEGER NOT NULL,
                `alarm` INTEGER NOT NULL,
                `contents_title` INTEGER NOT NULL,
                `contents_text` INTEGER NOT NULL,
                `web_card` INTEGER NOT NULL,
                `app_card` INTEGER NOT NULL,
                `attached_file` INTEGER NOT NULL,
                `due_date` INTEGER NOT NULL DEFAULT 0,
                `favorite` INTEGER NOT NULL DEFAULT 0,
                `weight` INTEGER NOT NULL DEFAULT 0,
                `reminder_uuid` TEXT NOT NULL,
                FOREIGN KEY (`reminder_uuid`)
                    REFERENCES `reminder` (`uuid`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_sync_dirty_field_reminder_uuid`
            ON `sync_dirty_field` (`reminder_uuid`)
        """.trimIndent())
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        onCreate(db)
    }

    companion object {
        const val DATABASE_VERSION = 8
        const val DATABASE_NAME = "Reminder.db"
    }
}
