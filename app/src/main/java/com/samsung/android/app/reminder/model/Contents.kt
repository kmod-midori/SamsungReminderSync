package com.samsung.android.app.reminder.model

data class Contents(
    val id: Long = 0,
    val reminderUuid: String,
    val contentsType: Int,
    val contentsTypeV2: Int = 0,
    val text: String? = null,
    val isChecked: Int,
    val graphUuid: String? = null,
    val isDeletedForGraph: Int = 0,
    val isGraphSynced: Int = 0,
    val isDirtyForGraph: Int = 0,
    val extraInfo: String? = null
)
