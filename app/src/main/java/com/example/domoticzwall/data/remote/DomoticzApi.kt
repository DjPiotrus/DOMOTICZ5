package com.example.domoticzwall.data.remote

import com.example.domoticzwall.data.remote.dto.DevicesResponseDto
import com.example.domoticzwall.data.remote.dto.HistoryResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface DomoticzApi {

    @GET("json.htm")
    suspend fun getDevices(
        @Query("type") type: String = "command",
        @Query("param") param: String = "getdevices",
        @Query("filter") filter: String = "all",
        @Query("used") used: Boolean = true
    ): DevicesResponseDto

    @GET("json.htm")
    suspend fun switchLight(
        @Query("type") type: String = "command",
        @Query("param") param: String = "switchlight",
        @Query("idx") idx: String,
        @Query("switchcmd") switchCmd: String,
        @Query("level") level: Int? = null
    )

    @GET("json.htm")
    suspend fun getDeviceHistory(
        @Query("type") type: String = "command",
        @Query("param") param: String = "graph",
        @Query("sensor") sensor: String,
        @Query("idx") idx: String,
        @Query("range") range: String = "day"
    ): HistoryResponseDto
}
