package com.newton.notifix.domain.model

data class UserSettings(
    val isServiceEnabled: Boolean,
    val notificationCount: Int,
    val filteringEnabled: Boolean
)

