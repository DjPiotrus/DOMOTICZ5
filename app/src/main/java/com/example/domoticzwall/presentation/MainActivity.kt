package com.example.domoticzwall.presentation

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.domoticzwall.data.local.SettingsRepository
import com.example.domoticzwall.data.remote.DomoticzApi
import com.example.domoticzwall.data.remote.DynamicConfigInterceptor
import com.example.domoticzwall.data.repository.DomoticzRepositoryImpl
import com.example.domoticzwall.presentation.dashboard.DashboardScreen
import com.example.domoticzwall.presentation.dashboard.DashboardViewModel
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val settingsRepo = SettingsRepository(applicationContext)
        val dynamicInterceptor = DynamicConfigInterceptor()

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(dynamicInterceptor)
            .build()

        val api = Retrofit.Builder()
            .baseUrl("http://localhost/")
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DomoticzApi::class.java)

        val repository = DomoticzRepositoryImpl(api)
        val viewModel = DashboardViewModel(repository, settingsRepo, dynamicInterceptor)

        setContent {
            DashboardScreen(viewModel = viewModel)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
