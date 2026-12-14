package com.example.domoticzwall.presentation.dashboard.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domoticzwall.domain.model.SmartDevice

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeviceTile(
    device: SmartDevice,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onLevelChange: (Int) -> Unit
) {
    var sliderPosition by remember(device.level) { mutableFloatStateOf(device.level.toFloat()) }

    val backgroundColor = when {
        device.isSwitchable && device.isOn -> Color(0xFF2B6CB0)
        device.isSwitchable && !device.isOn -> Color(0xFF1E2229)
        else -> Color(0xFF1A2421)
    }

    val icon = when {
        device.isBlind -> Icons.Rounded.Blinds
        device.isDimmerOrBlind -> Icons.Rounded.BrightnessMedium
        device.humidity != null && device.temperature == null -> Icons.Rounded.WaterDrop
        device.temperature != null -> Icons.Rounded.Thermostat
        device.isOn -> Icons.Rounded.Lightbulb
        else -> Icons.Rounded.PowerSettingsNew
    }

    Box(
        modifier = Modifier
            .height(175.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = device.name,
                    tint = if (device.isOn) Color(0xFFFFD166) else Color(0xFF90CDF4),
                    modifier = Modifier.size(36.dp)
                )

                device.humidity?.let { hum ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = "Wilgotność",
                            tint = Color(0xFF4FD1C5),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "$hum%",
                            color = Color(0xFF4FD1C5),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Column {
                Text(
                    text = device.name,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (device.isDimmerOrBlind) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Slider(
                            value = sliderPosition,
                            onValueChange = { sliderPosition = it },
                            onValueChangeFinished = { onLevelChange(sliderPosition.toInt()) },
                            valueRange = 0f..100f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFD166),
                                activeTrackColor = Color(0xFFFFD166),
                                inactiveTrackColor = Color(0xFF4A5568)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${sliderPosition.toInt()}%",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(44.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            device.temperature != null -> "${device.temperature} °C"
                            device.humidity != null -> "Wilgotność: ${device.humidity}%"
                            else -> device.status
                        },
                        color = Color(0xFFCBD5E0),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
