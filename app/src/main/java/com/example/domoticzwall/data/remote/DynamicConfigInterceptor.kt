package com.example.domoticzwall.data.remote

import com.example.domoticzwall.data.local.DomoticzConfig
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response

class DynamicConfigInterceptor : Interceptor {
    @Volatile
    var currentConfig: DomoticzConfig = DomoticzConfig()

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val cfg = currentConfig

        val cleanHost = cfg.host.removePrefix("http://").removePrefix("https://").trimEnd('/')
        val portNum = cfg.port.toIntOrNull() ?: 8080

        val newUrl = original.url.newBuilder()
            .scheme("http")
            .host(cleanHost.ifBlank { "127.0.0.1" })
            .port(portNum)
            .build()

        val requestBuilder = original.newBuilder().url(newUrl)

        if (cfg.username.isNotBlank() || cfg.password.isNotBlank()) {
            requestBuilder.header("Authorization", Credentials.basic(cfg.username, cfg.password))
        }

        return chain.proceed(requestBuilder.build())
    }
}
