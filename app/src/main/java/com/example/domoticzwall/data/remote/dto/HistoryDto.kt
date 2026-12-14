package com.example.domoticzwall.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HistoryResponseDto(
    @SerializedName("status") val status: String,
    @SerializedName("result") val result: List<HistoryPointDto>?
)

data class HistoryPointDto(
    @SerializedName("d") val timestamp: String,
    @SerializedName("te") val temp: Double?,
    @SerializedName("hu") val humidity: Int?,
    @SerializedName("v") val value: Double?
)
