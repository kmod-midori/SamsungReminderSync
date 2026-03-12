package com.samsung.android.app.reminder.model

data class SpaceCategory(
    val id: Long = 0,
    val spaceId: String? = null,
    val groupId: String? = null,
    val type: Int,
    val name: String? = null,
    val color: Int,
    val visible: Int,
    val contentsUpdateTime: Long,
    val isOwnedByMe: Int,
    val membersCount: Int,
    val status: Int,
    val extraInfo: String? = null,
    val modTimestamp: Long,
    val orderIndex: Int,
    val categoryColor: Int,
    val iconIndex: Int,
    val pin: Int,
    val isDeletedForCloud: Int,
    val isCloudSynced: Int,
    val isDirtyForCloud: Int
)
