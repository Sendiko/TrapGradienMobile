package id.my.gradien.cloud.clusters.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.location_not_set
import kotlin.math.abs
import kotlin.math.roundToLong

@Composable
fun ClusterMapCard(
    latitude: String,
    longitude: String,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    val shadowColor = MaterialTheme.colorScheme.onBackground

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = shadowColor.copy(alpha = 0.06f),
                spotColor = shadowColor.copy(alpha = 0.08f)
            ),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Box(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEDF3FA))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minorStroke = 2.dp.toPx()
                val majorStroke = 5.dp.toPx()
                val roadColor = Color.White.copy(alpha = 0.92f)

                listOf(0.24f, 0.56f, 0.84f).forEach { yFrac ->
                    drawLine(
                        color = roadColor,
                        start = Offset(0f, size.height * yFrac),
                        end = Offset(size.width, size.height * (yFrac - 0.04f)),
                        strokeWidth = minorStroke
                    )
                }

                listOf(0.22f, 0.52f, 0.78f).forEach { xFrac ->
                    drawLine(
                        color = roadColor,
                        start = Offset(size.width * xFrac, 0f),
                        end = Offset(size.width * (xFrac + 0.02f), size.height),
                        strokeWidth = minorStroke
                    )
                }

                drawLine(
                    color = Color.White,
                    start = Offset(size.width * 0.36f, 0f),
                    end = Offset(size.width * 0.44f, size.height),
                    strokeWidth = majorStroke
                )
                drawLine(
                    color = Color.White,
                    start = Offset(0f, size.height * 0.62f),
                    end = Offset(size.width, size.height * 0.48f),
                    strokeWidth = majorStroke
                )
            }

            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f))
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            val formattedCoords = formatCoordinates(latitude, longitude)
                ?: stringResource(Res.string.location_not_set)

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = shadowColor.copy(alpha = 0.08f),
                        spotColor = shadowColor.copy(alpha = 0.10f)
                    ),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formattedCoords,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

private fun formatCoordinates(latitude: String, longitude: String): String? {
    val lat = latitude.trim().toDoubleOrNull() ?: return null
    val lng = longitude.trim().toDoubleOrNull() ?: return null
    if (lat == 0.0 && lng == 0.0) return null
    return "${formatFourDecimals(lat)}, ${formatFourDecimals(lng)}"
}

private fun formatFourDecimals(value: Double): String {
    val scaled = (value * 10000.0).roundToLong()
    val sign = if (scaled < 0) "-" else ""
    val absScaled = abs(scaled)
    val intPart = absScaled / 10000
    val fracPart = (absScaled % 10000).toString().padStart(4, '0')
    return "$sign$intPart.$fracPart"
}
