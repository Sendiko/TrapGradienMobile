package id.my.gradien.cloud.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Cyclone
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.core.ui.theme.StatusCriticalBg
import id.my.gradien.cloud.core.ui.theme.StatusGood
import id.my.gradien.cloud.core.ui.theme.StatusGoodBg
import id.my.gradien.cloud.core.ui.theme.StatusNormal
import id.my.gradien.cloud.core.ui.theme.StatusNormalBg
import id.my.gradien.cloud.core.ui.theme.StatusWarning
import id.my.gradien.cloud.core.ui.theme.StatusWarningBg
import id.my.gradien.cloud.home.presentation.HomeNodeStatusTone
import id.my.gradien.cloud.home.presentation.HomeNodeSummary
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.status_not_available
import trapgradienmobile.composeapp.generated.resources.updated_prefix

@Composable
fun HomeNodeCard(
    node: HomeNodeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = MaterialTheme.shapes.large
    val shadowColor = MaterialTheme.colorScheme.onBackground

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = shadowColor.copy(alpha = 0.06f),
                spotColor = shadowColor.copy(alpha = 0.08f)
            )
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = nodeIconFor(node.iconKey, node.statusTone),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = node.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = node.type,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NodeStatusPill(
                    label = node.statusLabel,
                    tone = node.statusTone
                )

                Spacer(modifier = Modifier.width(8.dp))

                val updatedText = if (node.updatedAt != null) {
                    stringResource(Res.string.updated_prefix, node.updatedAt)
                } else {
                    stringResource(Res.string.status_not_available)
                }
                Text(
                    text = updatedText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NodeStatusPill(
    label: String,
    tone: HomeNodeStatusTone,
    modifier: Modifier = Modifier
) {
    val (bgColor, dotColor, textColor) = when (tone) {
        HomeNodeStatusTone.GOOD -> Triple(StatusGoodBg, StatusGood, Color(0xFF145A32))
        HomeNodeStatusTone.NORMAL -> Triple(StatusNormalBg, StatusNormal, Color(0xFF5D4B00))
        HomeNodeStatusTone.WARNING -> Triple(StatusWarningBg, StatusWarning, Color(0xFF7E3B06))
        HomeNodeStatusTone.CRITICAL -> Triple(StatusCriticalBg, StatusCritical, Color(0xFF93000A))
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun nodeIconFor(iconKey: String, tone: HomeNodeStatusTone): ImageVector {
    return when (iconKey.lowercase()) {
        "fan", "sync", "spinner" -> Icons.Outlined.Cyclone
        "leaf", "check-circle" -> Icons.Outlined.Eco
        else -> if (tone == HomeNodeStatusTone.NORMAL) Icons.Outlined.Cyclone else Icons.Outlined.Air
    }
}
