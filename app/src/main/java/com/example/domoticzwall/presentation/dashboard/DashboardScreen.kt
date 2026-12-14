package com.example.domoticzwall.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domoticzwall.presentation.dashboard.components.DeviceTile
import com.example.domoticzwall.presentation.dashboard.components.HistoryDialog
import com.example.domoticzwall.presentation.settings.SettingsDialog

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF121417)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Domoticz Panel",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Dotknij aby przełączyć • Przytrzymaj dla wykresu historii",
                        color = Color(0xFF8E95A2),
                        fontSize = 14.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.fetchDevices() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Odśwież",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.openSettings() }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Ustawienia",
                            tint = Color(0xFF4FD1C5),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = Color(0xFFFF6B6B),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (state.isLoading && state.devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF4FD1C5))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 230.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.devices, key = { it.idx }) { device ->
                        DeviceTile(
                            device = device,
                            onClick = { viewModel.toggleDevice(device) },
                            onLongClick = { viewModel.loadHistory(device) },
                            onLevelChange = { level -> viewModel.setDeviceLevel(device, level) }
                        )
                    }
                }
            }
        }

        state.selectedDeviceForHistory?.let { device ->
            HistoryDialog(
                device = device,
                points = state.historyPoints,
                isLoading = state.isHistoryLoading,
                onDismiss = { viewModel.closeHistory() }
            )
        }

        if (state.isSettingsOpen) {
            SettingsDialog(
                initialConfig = state.config,
                onSave = { viewModel.saveSettings(it) },
                onDismiss = {
                    if (state.config.isConfigured) {
                        viewModel.closeSettings()
                    }
                }
            )
        }
    }
}
