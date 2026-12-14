package com.example.domoticzwall.domain.model

data class SmartDevice(
    val idx: String,
    val name: String,
    val type: String,
    val subType: String,
    val switchType: String?,
    val status: String,
    val data: String,
    val temperature: Double?,
    val humidity: Int?,
    val level: Int,
    val isDimmerOrBlind: Boolean,
    val isBlind: Boolean,
    val isSwitchable: Boolean,
    val isOn: Boolean
)
