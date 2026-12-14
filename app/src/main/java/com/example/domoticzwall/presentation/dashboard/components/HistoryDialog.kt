package com.example.domoticzwall.presentation.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domoticzwall.data.remote.dto.HistoryPointDto
import com.example.domoticzwall.domain.model.SmartDevice

@Composable
fun HistoryDialog(
    device: SmartDevice,
    points: List<HistoryPointDto>,
    isLoading: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E2229),
        title = {
            Text(
                text = "Historia (24h): ${device.name}",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> CircularProgressIndicator(color = Color(0xFF4FD1C5))
                    points.isEmpty() -> Text("Brak danych historycznych", color = Color.Gray)
                    else -> {
                        val tempValues = points.mapNotNull { it.temp }
                        val humValues = points.mapNotNull { it.humidity?.toDouble() }
                        val genericValues = points.mapNotNull { it.value }

                        when {
                            tempValues.size >= 2 && humValues.size >= 2 -> {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        SimpleSparklineChart(
                                            title = "Temperatura (°C)",
                                            values = tempValues,
                                            lineColor = Color(0xFFFF8A65),
                                            firstTime = points.first().timestamp,
                                            lastTime = points.last().timestamp
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        SimpleSparklineChart(
                                            title = "Wilgotność (%)",
                                            values = humValues,
                                            lineColor = Color(0xFF4FD1C5),
                                            firstTime = points.first().timestamp,
                                            lastTime = points.last().timestamp
                                        )
                                    }
                                }
                            }
                            tempValues.size >= 2 -> {
                                SimpleSparklineChart(
                                    title = "Temperatura (°C)",
                                    values = tempValues,
                                    lineColor = Color(0xFFFF8A65),
                                    firstTime = points.first().timestamp,
                                    lastTime = points.last().timestamp
                                )
                            }
                            humValues.size >= 2 -> {
                                SimpleSparklineChart(
                                    title = "Wilgotność (%)",
                                    values = humValues,
                                    lineColor = Color(0xFF4FD1C5),
                                    firstTime = points.first().timestamp,
                                    lastTime = points.last().timestamp
                                )
                            }
                            genericValues.size >= 2 -> {
                                SimpleSparklineChart(
                                    title = "Wartość",
                                    values = genericValues,
                                    lineColor = Color(0xFF90CDF4),
                                    firstTime = points.first().timestamp,
                                    lastTime = points.last().timestamp
                                )
                            }
                            else -> Text("Zbyt mało punktów pomiarowych", color = Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Zamknij", fontSize = 18.sp, color = Color(0xFF90CDF4))
            }
        }
    )
}

@Composable
fun SimpleSparklineChart(
    title: String,
    values: List<Double>,
    lineColor: Color,
    firstTime: String,
    lastTime: String
) {
    val minVal = values.minOrNull() ?: 0.0
    val maxVal = values.maxOrNull() ?: 1.0
    val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Max: %.1f".format(maxVal), color = lineColor, fontSize = 13.sp)
            Text("Min: %.1f".format(minVal), color = Color(0xFFA0AEC0), fontSize = 13.sp)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
        ) {
            val stepX = size.width / (values.size - 1)
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = index * stepX
                val normalizedY = ((value - minVal) / range).toFloat()
                val y = size.height - (normalizedY * size.height)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4f)
            )
            drawLine(
                color = Color.DarkGray,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(firstTime.takeLast(5), color = Color.Gray, fontSize = 11.sp)
            Text(lastTime.takeLast(5), color = Color.Gray, fontSize = 11.sp)
        }
    }
}
