package id.my.gradien.cloud.nodes.list.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun SparklineGraph(
    data: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    fillColor: Color = color.copy(alpha = 0.2f)
) {
    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val width = size.width
        val height = size.height
        
        val rawMax = data.maxOrNull() ?: 0f
        val rawMin = data.minOrNull() ?: 0f
        
        // Add some breathing room to the graph
        val maxVal = if (rawMax == rawMin) rawMax + 10f else rawMax + (rawMax - rawMin) * 0.1f
        val minVal = if (rawMax == rawMin) rawMax - 10f else rawMin - (rawMax - rawMin) * 0.1f
        
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val points = data.mapIndexed { index, value ->
            val x = (index.toFloat() / (data.size - 1)) * width
            val y = height - ((value - minVal) / range) * height
            x to y
        }

        val fillPath = Path().apply {
            moveTo(0f, height)
            points.forEach { (x, y) -> lineTo(x, y) }
            lineTo(width, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillColor, Color.Transparent)
            )
        )

        val linePath = Path().apply {
            points.forEachIndexed { index, (x, y) ->
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }

        drawPath(
            path = linePath,
            color = color,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Preview
@Composable
private fun SparklineGraphPreview() {
    Box(modifier = Modifier.padding(16.dp).fillMaxWidth().height(100.dp)) {
        SparklineGraph(
            data = listOf(10f, 20f, 15f, 30f, 25f, 40f, 35f, 50f),
            color = Color(0xFF526442)
        )
    }
}
