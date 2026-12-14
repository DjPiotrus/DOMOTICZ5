package com.example.domoticzwall.data.remote.dto

import com.example.domoticzwall.domain.model.SmartDevice
import com.google.gson.annotations.SerializedName

data class DevicesResponseDto(
    @SerializedName("status") val status: String,
    @SerializedName("result") val result: List<DeviceDto>?
)

data class DeviceDto(
    @SerializedName("idx") val idx: String,
    @SerializedName("Name") val name: String,
    @SerializedName("Type") val type: String,
    @SerializedName("SubType") val subType: String,
    @SerializedName("SwitchType") val switchType: String?,
    @SerializedName("Status") val status: String?,
    @SerializedName("Data") val data: String,
    @SerializedName("Temp") val temp: Double?,
    @SerializedName("Humidity") val humidity: Int?,
    @SerializedName("Level") val level: Int?,
    @SerializedName("MaxDimLevel") val maxDimLevel: Int?
) {
    fun toDomain(): SmartDevice {
        val resolvedHumidity = humidity ?: Regex("""(\d+)\s*%""")
            .find(data)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()

        val isBlindDevice = switchType?.contains("Blind", ignoreCase = true) == true
        val isDimmerDevice = switchType?.equals("Dimmer", ignoreCase = true) == true || isBlindDevice

        val rawLevel = level ?: 0
        val maxLevel = (maxDimLevel ?: 100).takeIf { it > 0 } ?: 100
        val normalizedLevel = ((rawLevel.toFloat() / maxLevel) * 100).toInt().coerceIn(0, 100)

        val activeStates = listOf("On", "Open", "Unlocked", "Set Level")
        val isDeviceOn = activeStates.any { status?.startsWith(it, ignoreCase = true) == true } ||
            (isDimmerDevice && normalizedLevel > 0)
        val canSwitch = !switchType.isNullOrBlank() || type.contains("Light", ignoreCase = true)

        return SmartDevice(
            idx = idx,
            name = name,
            type = type,
            subType = subType,
            switchType = switchType,
            status = status ?: data,
            data = data,
            temperature = temp,
            humidity = resolvedHumidity,
            level = normalizedLevel,
            isDimmerOrBlind = isDimmerDevice,
            isBlind = isBlindDevice,
            isSwitchable = canSwitch,
            isOn = isDeviceOn
        )
    }
}
