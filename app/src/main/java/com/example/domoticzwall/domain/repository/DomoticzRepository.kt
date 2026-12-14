package com.example.domoticzwall.domain.repository

import com.example.domoticzwall.data.remote.dto.HistoryPointDto
import com.example.domoticzwall.domain.model.SmartDevice

interface DomoticzRepository {
    suspend fun getDevices(): List<SmartDevice>
    suspend fun toggleDevice(idx: String, turnOn: Boolean)
    suspend fun setDeviceLevel(idx: String, level: Int)
    suspend fun getDeviceHistory(device: SmartDevice, range: String = "day"): List<HistoryPointDto>
}
