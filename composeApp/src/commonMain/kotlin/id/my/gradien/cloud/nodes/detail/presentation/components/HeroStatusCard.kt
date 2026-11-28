package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.core.ui.theme.StatusGood
import id.my.gradien.cloud.core.ui.theme.StatusNormal
import id.my.gradien.cloud.core.ui.theme.StatusWarning
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.aqi_of_max
import trapgradienmobile.composeapp.generated.resources.level_of_max
import trapgradienmobile.composeapp.generated.resources.max_scale_label
import kotlin.math.roundToInt

@Composable
fun HeroStatusCard(
    isAirGradien: Boolean,
    config: NodeConfig?,
    value: Float,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    val shadowColor = MaterialTheme.colorScheme.onBackground

    val minInt = config?.scale?.min?.toFloatOrNull()?.roundToInt() ?: 0
    val maxInt = config?.scale?.max?.toFloatOrNull()?.roundToInt() ?: if (isAirGradien) 500 else 4
    val intVal = value.roundToInt().coerceIn(minInt, maxInt.coerceAtLeast(minInt + 1))

    val colors = resolveStatusColors(config, value)
    val statusLabel = colors.label.ifBlank {
        if (isAirGradien) "Good" else "Optimal Air"
    }

    val minLabel = config?.thresholds
        ?.minByOrNull { it.from.toFloatOrNull() ?: Float.MAX_VALUE }
        ?.label
        ?.ifBlank { null }
        ?: if (isAirGradien) "Good" else "No Purification"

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAirGradien) Icons.Outlined.Eco else Icons.Outlined.Air,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config?.title?.ifBlank { null }
                            ?: if (isAirGradien) "Air Quality Index" else "Purification Status",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAirGradien) {
                            stringResource(Res.string.aqi_of_max, intVal, maxInt)
                        } else {
                            stringResource(Res.string.level_of_max, intVal, maxInt)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = colors.bgColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.dotColor)
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isAirGradien && maxInt in 1..10) {
                val stepColors = listOf(
                    StatusGood,
                    MaterialTheme.colorScheme.primaryContainer,
                    StatusNormal,
                    StatusWarning,
                    StatusCritical
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    for (step in minInt..maxInt) {
                        val isActive = step == intVal
                        val thresholdColor = config?.thresholds
                            ?.find {
                                val from = it.from.toFloatOrNull() ?: -1f
                                val to = it.to.toFloatOrNull() ?: -1f
                                step.toFloat() in from..to
                            }
                            ?.let { parseColorSafe(it.color) }
                            ?: stepColors.getOrElse(step.coerceAtLeast(0)) { StatusGood }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (isActive) 9.dp else 7.dp)
                                    .height(if (isActive) 20.dp else 15.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) thresholdColor else thresholdColor.copy(alpha = 0.35f)
                                    )
                            )
                            Text(
                                text = step.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            } else {
                val fraction = ((value - minInt) / (maxInt - minInt).coerceAtLeast(1).toFloat())
                    .coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        StatusGood,
                                        StatusNormal,
                                        StatusWarning,
                                        StatusCritical
                                    )
                                )
                            )
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        if (fraction > 0.02f) {
                            Spacer(modifier = Modifier.weight(fraction.coerceAtMost(0.96f)))
                        }
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(colors.dotColor)
                        )
                        if (fraction < 0.96f) {
                            Spacer(modifier = Modifier.weight((1f - fraction).coerceAtLeast(0.02f)))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$minInt $minLabel",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(Res.string.max_scale_label, maxInt.toString()),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
