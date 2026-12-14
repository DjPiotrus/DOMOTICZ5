package com.example.domoticzwall.data.repository

import com.example.domoticzwall.data.remote.DomoticzApi
import com.example.domoticzwall.data.remote.dto.HistoryPointDto
import com.example.domoticzwall.domain.model.SmartDevice
import com.example.domoticzwall.domain.repository.DomoticzRepository

class DomoticzRepositoryImpl(
    private val api: DomoticzApi
) : DomoticzRepository {

    override suspend fun getDevices(): List<SmartDevice> {
        val response = api.getDevices()
        return response.result?.map { it.toDomain() }.orEmpty()
    }

    override suspend fun toggleDevice(idx: String, turnOn: Boolean) {
        api.switchLight(
            idx = idx,
            switchCmd = if (turnOn) "On" else "Off"
        )
    }

    override suspend fun setDeviceLevel(idx: String, level: Int) {
        api.switchLight(
            idx = idx,
            switchCmd = "Set Level",
            level = level.coerceIn(0, 100)
        )
    }

    override suspend fun getDeviceHistory(device: SmartDevice, range: String): List<HistoryPointDto> {
        val sensorType = when {
            device.temperature != null || device.humidity != null -> "temp"
            device.type.contains("Usage", true) || device.type.contains("General", true) -> "counter"
            else -> "temp"
        }
        return api.getDeviceHistory(
            sensor = sensorType,
            idx = device.idx,
            range = range
        ).result.orEmpty()
    }
}
