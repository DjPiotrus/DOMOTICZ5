package com.example.domoticzwall.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domoticzwall.data.local.DomoticzConfig
import com.example.domoticzwall.data.local.SettingsRepository
import com.example.domoticzwall.data.remote.DynamicConfigInterceptor
import com.example.domoticzwall.data.remote.dto.HistoryPointDto
import com.example.domoticzwall.domain.model.SmartDevice
import com.example.domoticzwall.domain.repository.DomoticzRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DashboardUiState(
    val devices: List<SmartDevice> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val config: DomoticzConfig = DomoticzConfig(),
    val isSettingsOpen: Boolean = false,
    val selectedDeviceForHistory: SmartDevice? = null,
    val historyPoints: List<HistoryPointDto> = emptyList(),
    val isHistoryLoading: Boolean = false
)

class DashboardViewModel(
    private val repository: DomoticzRepository,
    private val settingsRepository: SettingsRepository,
    private val dynamicInterceptor: DynamicConfigInterceptor
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.configFlow.collect { cfg ->
                dynamicInterceptor.currentConfig = cfg
                _uiState.value = _uiState.value.copy(config = cfg)
                if (cfg.isConfigured) {
                    fetchDevices()
                } else {
                    _uiState.value = _uiState.value.copy(isSettingsOpen = true, isLoading = false)
                }
            }
        }
        startPollingDevices()
    }

    private fun startPollingDevices() {
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.config.isConfigured) {
                    fetchDevices()
                }
                delay(5_000L)
            }
        }
    }

    fun fetchDevices() {
        viewModelScope.launch {
            try {
                val mapped = repository.getDevices()
                _uiState.value = _uiState.value.copy(
                    devices = mapped,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd połączenia z Domoticz: ${e.localizedMessage ?: "Sprawdź adres IP"}"
                )
            }
        }
    }

    fun toggleDevice(device: SmartDevice) {
        if (!device.isSwitchable) {
            loadHistory(device)
            return
        }
        viewModelScope.launch {
            try {
                repository.toggleDevice(device.idx, !device.isOn)
                fetchDevices()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Nie udało się przełączyć: ${device.name}")
            }
        }
    }

    fun setDeviceLevel(device: SmartDevice, level: Int) {
        viewModelScope.launch {
            try {
                repository.setDeviceLevel(device.idx, level)
                fetchDevices()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Błąd ustawiania poziomu: ${device.name}")
            }
        }
    }

    fun loadHistory(device: SmartDevice, range: String = "day") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedDeviceForHistory = device,
                isHistoryLoading = true,
                historyPoints = emptyList()
            )
            try {
                val points = repository.getDeviceHistory(device, range)
                _uiState.value = _uiState.value.copy(
                    historyPoints = points,
                    isHistoryLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isHistoryLoading = false)
            }
        }
    }

    fun closeHistory() {
        _uiState.value = _uiState.value.copy(selectedDeviceForHistory = null)
    }

    fun openSettings() {
        _uiState.value = _uiState.value.copy(isSettingsOpen = true)
    }

    fun closeSettings() {
        _uiState.value = _uiState.value.copy(isSettingsOpen = false)
    }

    fun saveSettings(newConfig: DomoticzConfig) {
        viewModelScope.launch {
            settingsRepository.saveConfig(newConfig)
            _uiState.value = _uiState.value.copy(isSettingsOpen = false, isLoading = true)
        }
    }
}
