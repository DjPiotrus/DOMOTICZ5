package com.example.domoticzwall.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domoticzwall.data.local.DomoticzConfig

@Composable
fun SettingsDialog(
    initialConfig: DomoticzConfig,
    onSave: (DomoticzConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var host by remember { mutableStateOf(initialConfig.host) }
    var port by remember { mutableStateOf(initialConfig.port) }
    var username by remember { mutableStateOf(initialConfig.username) }
    var password by remember { mutableStateOf(initialConfig.password) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E2229),
        title = {
            Text(
                text = "Konfiguracja połączenia Domoticz",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("Adres IP / Host (np. 192.168.1)") },
                        singleLine = true,
                        modifier = Modifier.weight(2f),
                        colors = textFieldColors()
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it },
                        label = { Text("Port") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Użytkownik (opcjonalnie)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Hasło (opcjonalnie)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(DomoticzConfig(host, port, username, password))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B6CB0))
            ) {
                Text("Zapisz i połącz", fontSize = 16.sp, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj", fontSize = 16.sp, color = Color(0xFFA0AEC0))
            }
        }
    )
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color(0xFF4FD1C5),
    unfocusedBorderColor = Color(0xFF4A5568),
    focusedLabelColor = Color(0xFF4FD1C5),
    unfocusedLabelColor = Color(0xFFA0AEC0)
)
