package com.samsung.android.app.reminder.model

data class SyncDirtyField(
    val id: Long = 0,
    val itemStatus: Int,
    val itemColor: Int,
    val alarm: Int,
    val contentsTitle: Int,
    val contentsText: Int,
    val webCard: Int,
    val appCard: Int,
    val attachedFile: Int,
    val dueDate: Int = 0,
    val favorite: Int = 0,
    val weight: Int = 0,
    val reminderUuid: String
)
