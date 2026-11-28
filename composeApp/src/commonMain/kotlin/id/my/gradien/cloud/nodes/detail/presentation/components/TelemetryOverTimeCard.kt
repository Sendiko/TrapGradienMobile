package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.gradien.cloud.nodes.detail.presentation.ChartRange
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.time_axis_label
import kotlin.math.roundToInt

@Composable
fun TelemetryOverTimeCard(
    title: String,
    yAxisLabel: String,
    minScale: Float,
    maxScale: Float,
    isDiscreteSteps: Boolean,
    selectedRange: ChartRange,
    history: List<Pair<String, Float>>,
    endDotColor: Color,
    onRangeSelect: (ChartRange) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    val shadowColor = MaterialTheme.colorScheme.onBackground
    val lineColor = MaterialTheme.colorScheme.primaryContainer
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    val effectiveMin = if (isDiscreteSteps) 0f else minOf(
        minScale,
        history.minOfOrNull { it.second } ?: minScale
    )
    val effectiveMax = if (isDiscreteSteps) {
        maxScale.coerceAtLeast(4f)
    } else {
        maxOf(maxScale, history.maxOfOrNull { it.second } ?: maxScale)
            .coerceAtLeast(effectiveMin + 1f)
    }

    val yTicks = if (isDiscreteSteps) {
        val top = effectiveMax.roundToInt().coerceIn(2, 6)
        (top downTo 0).map { it.toString() }
    } else {
        (4 downTo 0).map { idx ->
            val v = effectiveMin + ((effectiveMax - effectiveMin) * idx / 4f)
            if (v >= 100f || v % 1f == 0f) v.roundToInt().toString() else formatDecimal(v.toDouble(), 1)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = cardShape,
                ambientColor = shadowColor.copy(alpha = 0.06f),
                spotColor = shadowColor.copy(alpha = 0.08f)
            ),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ChartRange.entries.forEach { range ->
                        val isSelected = range == selectedRange
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { onRangeSelect(range) },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            } else {
                                Color.Transparent
                            },
                            shadowElevation = if (isSelected) 2.dp else 0.dp
                        ) {
                            Text(
                                text = stringResource(range.label),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = yAxisLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .rotateVertically()
                            .rotate(-90f)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { tick ->
                        Text(
                            text = tick,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        val gridLinesCount = yTicks.size
                        for (i in 0 until gridLinesCount) {
                            val y = (i.toFloat() / (gridLinesCount - 1).coerceAtLeast(1)) * h
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash
                            )
                        }

                        if (history.isNotEmpty()) {
                            val range = (effectiveMax - effectiveMin).coerceAtLeast(0.01f)
                            val pts = history.mapIndexed { idx, (_, v) ->
                                val x = if (history.size == 1) {
                                    w
                                } else {
                                    (idx.toFloat() / (history.size - 1)) * w
                                }
                                val norm = ((v - effectiveMin) / range).coerceIn(0f, 1f)
                                val y = h - norm * h
                                Offset(x, y)
                            }

                            if (pts.size >= 2) {
                                val fillPath = Path().apply {
                                    moveTo(pts.first().x, h)
                                    pts.forEach { lineTo(it.x, it.y) }
                                    lineTo(pts.last().x, h)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            lineColor.copy(alpha = 0.25f),
                                            Color.Transparent
                                        )
                                    )
                                )

                                val strokePath = Path().apply {
                                    pts.forEachIndexed { i, p ->
                                        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                                    }
                                }
                                drawPath(
                                    path = strokePath,
                                    color = lineColor,
                                    style = Stroke(
                                        width = 2.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                )
                            }

                            pts.lastOrNull()?.let { end ->
                                drawCircle(
                                    color = Color.White,
                                    radius = 5.5.dp.toPx(),
                                    center = end
                                )
                                drawCircle(
                                    color = endDotColor,
                                    radius = 3.5.dp.toPx(),
                                    center = end
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val timeLabels = when {
                history.isEmpty() -> listOf("--:--", "--:--", "--:--")
                history.size == 1 -> listOf(history.first().first)
                history.size == 2 -> listOf(history.first().first, history.last().first)
                else -> listOf(
                    history.first().first,
                    history[history.size / 2].first,
                    history.last().first
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                timeLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(Res.string.time_axis_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 42.dp)
            )
        }
    }
}

private fun Modifier.rotateVertically(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.height, placeable.width) {
        placeable.place(
            x = -(placeable.width / 2 - placeable.height / 2),
            y = -(placeable.height / 2 - placeable.width / 2)
        )
    }
}
