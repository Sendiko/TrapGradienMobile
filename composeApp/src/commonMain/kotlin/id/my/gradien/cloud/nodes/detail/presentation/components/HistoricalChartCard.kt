package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig

@Composable
fun HistoricalChartCard(
    currentValue: Float,
    fieldConfig: NodeConfig,
    sensorHistory: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val fixedColor = Color(0xFFA4D397)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Top Row Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = fieldConfig.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = primaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = currentValue.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = fieldConfig.yaxis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Canvas Chart Rendering
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    if (sensorHistory.isNotEmpty()) {
                        val maxVal = (sensorHistory.maxOfOrNull { it.second } ?: 50f).coerceAtLeast(1f)
                        val minVal = sensorHistory.minOfOrNull { it.second } ?: 0f
                        val range = (maxVal - minVal).coerceAtLeast(1f)

                        val points = sensorHistory.mapIndexed { index, pair ->
                            val x = (index.toFloat() / (sensorHistory.size - 1).coerceAtLeast(1)) * width
                            val y = height - ((pair.second - minVal) / range) * height
                            x to y
                        }

                        // Build Gradient Path
                        val fillPath = Path().apply {
                            moveTo(0f, height)
                            points.forEach { (x, y) -> lineTo(x, y) }
                            lineTo(width, height)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(fixedColor.copy(alpha = 0.5f), fixedColor.copy(alpha = 0.0f))
                            )
                        )

                        // Build Line Path
                        val linePath = Path().apply {
                            points.forEachIndexed { i, (x, y) ->
                                if (i == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }

                        drawPath(
                            path = linePath,
                            color = primaryColor,
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Draw End Point Dot
                        points.lastOrNull()?.let { (x, y) ->
                            drawCircle(
                                color = primaryColor,
                                radius = 6.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = fixedColor.copy(alpha = 0.5f),
                                radius = 12.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Timestamps Row
            val labelCount = sensorHistory.size
            val displayIndices = when {
                labelCount <= 4 -> sensorHistory.indices.toList()
                else -> listOf(0, labelCount / 3, (labelCount * 2) / 3, labelCount - 1)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                sensorHistory.forEachIndexed { index, (label, _) ->
                    if (index in displayIndices) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
