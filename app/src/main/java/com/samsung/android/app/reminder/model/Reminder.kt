package com.samsung.android.app.reminder.model

data class Reminder(
    val id: Long = 0,
    val uuid: String,
    val cloudUuid: String,
    val calendarUuid: String? = null,
    val graphUuid: String? = null,
    val eventType: Int,
    val itemStatus: Int,
    val itemColor: Int,
    val title: String? = null,
    val icon: ByteArray? = null,
    val timeCreated: Long,
    val lastModifiedTime: Long,
    val mainImageName: String? = null,
    val mainImageType: Int,
    val isDeletedForGear: Int,
    val isGearSynced: Int,
    val isDirtyForGear: Int,
    val isDeletedForCloud: Int,
    val isCloudSynced: Int,
    val isDirtyForCloud: Int,
    val isDeletedForGraph: Int = 0,
    val isGraphSynced: Int,
    val isDirtyForGraph: Int,
    val cloudSyncedAccount: String? = null,
    val groupId: String? = null,
    val isDirtyForGroupShare: Int,
    val isDeletedForGroupShare: Int,
    val spaceId: String? = null,
    val groupType: Int,
    val completedTime: Long,
    val favorite: Int,
    val weight: Int,
    val searchTitle: String? = null,
    val type: Int = 0
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Reminder

        if (id != other.id) return false
        if (eventType != other.eventType) return false
        if (itemStatus != other.itemStatus) return false
        if (itemColor != other.itemColor) return false
        if (timeCreated != other.timeCreated) return false
        if (lastModifiedTime != other.lastModifiedTime) return false
        if (mainImageType != other.mainImageType) return false
        if (isDeletedForGear != other.isDeletedForGear) return false
        if (isGearSynced != other.isGearSynced) return false
        if (isDirtyForGear != other.isDirtyForGear) return false
        if (isDeletedForCloud != other.isDeletedForCloud) return false
        if (isCloudSynced != other.isCloudSynced) return false
        if (isDirtyForCloud != other.isDirtyForCloud) return false
        if (isDeletedForGraph != other.isDeletedForGraph) return false
        if (isGraphSynced != other.isGraphSynced) return false
        if (isDirtyForGraph != other.isDirtyForGraph) return false
        if (isDirtyForGroupShare != other.isDirtyForGroupShare) return false
        if (isDeletedForGroupShare != other.isDeletedForGroupShare) return false
        if (groupType != other.groupType) return false
        if (completedTime != other.completedTime) return false
        if (favorite != other.favorite) return false
        if (weight != other.weight) return false
        if (type != other.type) return false
        if (uuid != other.uuid) return false
        if (cloudUuid != other.cloudUuid) return false
        if (calendarUuid != other.calendarUuid) return false
        if (graphUuid != other.graphUuid) return false
        if (title != other.title) return false
        if (!icon.contentEquals(other.icon)) return false
        if (mainImageName != other.mainImageName) return false
        if (cloudSyncedAccount != other.cloudSyncedAccount) return false
        if (groupId != other.groupId) return false
        if (spaceId != other.spaceId) return false
        if (searchTitle != other.searchTitle) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + eventType
        result = 31 * result + itemStatus
        result = 31 * result + itemColor
        result = 31 * result + timeCreated.hashCode()
        result = 31 * result + lastModifiedTime.hashCode()
        result = 31 * result + mainImageType
        result = 31 * result + isDeletedForGear
        result = 31 * result + isGearSynced
        result = 31 * result + isDirtyForGear
        result = 31 * result + isDeletedForCloud
        result = 31 * result + isCloudSynced
        result = 31 * result + isDirtyForCloud
        result = 31 * result + isDeletedForGraph
        result = 31 * result + isGraphSynced
        result = 31 * result + isDirtyForGraph
        result = 31 * result + isDirtyForGroupShare
        result = 31 * result + isDeletedForGroupShare
        result = 31 * result + groupType
        result = 31 * result + completedTime.hashCode()
        result = 31 * result + favorite
        result = 31 * result + weight
        result = 31 * result + type
        result = 31 * result + uuid.hashCode()
        result = 31 * result + cloudUuid.hashCode()
        result = 31 * result + (calendarUuid?.hashCode() ?: 0)
        result = 31 * result + (graphUuid?.hashCode() ?: 0)
        result = 31 * result + (title?.hashCode() ?: 0)
        result = 31 * result + (icon?.contentHashCode() ?: 0)
        result = 31 * result + (mainImageName?.hashCode() ?: 0)
        result = 31 * result + (cloudSyncedAccount?.hashCode() ?: 0)
        result = 31 * result + (groupId?.hashCode() ?: 0)
        result = 31 * result + (spaceId?.hashCode() ?: 0)
        result = 31 * result + (searchTitle?.hashCode() ?: 0)
        return result
    }
}
