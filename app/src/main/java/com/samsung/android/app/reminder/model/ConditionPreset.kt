package com.samsung.android.app.reminder.model

data class ConditionPreset(
    val id: Long = 0,
    val presetType: Int,
    val orderIndex: Int,
    val time: String? = null,
    val transitionType: Int,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val locality: String? = null,
    val placeOfInterest: String? = null,
    val duringOptionStartTime: Long,
    val duringOptionEndTime: Long,
    val radius: Double,
    val placeKey: String? = null,
    val placeCategory: Int,
    val checked: Int
)
