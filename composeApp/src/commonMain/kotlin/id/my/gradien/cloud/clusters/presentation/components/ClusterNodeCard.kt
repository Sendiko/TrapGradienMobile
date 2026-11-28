package id.my.gradien.cloud.clusters.presentation.components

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
import id.my.gradien.cloud.clusters.presentation.models.NodeItemUiModel
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.core.ui.theme.StatusCriticalBg
import id.my.gradien.cloud.core.ui.theme.StatusGood
import id.my.gradien.cloud.core.ui.theme.StatusGoodBg
import id.my.gradien.cloud.core.ui.theme.StatusNormal
import id.my.gradien.cloud.core.ui.theme.StatusNormalBg
import id.my.gradien.cloud.core.ui.theme.StatusWarning
import id.my.gradien.cloud.core.ui.theme.StatusWarningBg

private enum class ClusterNodeTone {
    GOOD,
    NORMAL,
    WARNING,
    CRITICAL
}

@Composable
fun ClusterNodeCard(
    nodeItem: NodeItemUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val node = nodeItem.node
    val latestData = nodeItem.latestData
    val unresolvedIssue = node.issues.firstOrNull {
        it.status.equals("Unresolved", ignoreCase = true)
    }
    val field1Config = node.config["field1"]
    val field1Value = latestData?.fields?.get("field1")?.toFloatOrNull()
    val matchedThreshold = if (field1Value != null) {
        field1Config?.thresholds?.find { threshold ->
            val from = threshold.from.toFloatOrNull() ?: 0f
            val to = threshold.to.toFloatOrNull() ?: 0f
            field1Value >= from && field1Value <= to
        }
    } else {
        null
    }

    val (statusLabel, tone, iconKey) = when {
        unresolvedIssue != null -> {
            val isFilterWarning = unresolvedIssue.issue.contains("filter", ignoreCase = true)
            Triple(
                unresolvedIssue.issue,
                if (isFilterWarning) ClusterNodeTone.WARNING else ClusterNodeTone.CRITICAL,
                "wind"
            )
        }
        latestData == null -> {
            Triple("Offline", ClusterNodeTone.CRITICAL, "wind")
        }
        matchedThreshold != null -> {
            val resolvedTone = when (matchedThreshold.color.lowercase()) {
                "#2ecc71", "#1abc9c" -> ClusterNodeTone.GOOD
                "#f1c40f" -> ClusterNodeTone.NORMAL
                "#e67e22" -> ClusterNodeTone.WARNING
                "#e74c3c" -> ClusterNodeTone.CRITICAL
                else -> ClusterNodeTone.GOOD
            }
            val label = matchedThreshold.label.ifBlank { "Optimal Air" }
            Triple(label, resolvedTone, matchedThreshold.icon.ifBlank { field1Config?.icon ?: "wind" })
        }
        else -> {
            Triple("Optimal Air", ClusterNodeTone.GOOD, field1Config?.icon ?: "leaf")
        }
    }

    val (pillBg, pillDot, pillText) = when (tone) {
        ClusterNodeTone.GOOD -> Triple(StatusGoodBg, StatusGood, Color(0xFF145A32))
        ClusterNodeTone.NORMAL -> Triple(StatusNormalBg, StatusNormal, Color(0xFF5D4B00))
        ClusterNodeTone.WARNING -> Triple(StatusWarningBg, StatusWarning, Color(0xFF7E3B06))
        ClusterNodeTone.CRITICAL -> Triple(StatusCriticalBg, StatusCritical, Color(0xFF93000A))
    }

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
        Row(
            modifier = Modifier.padding(16.dp),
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
                    imageVector = clusterNodeIconFor(iconKey, tone),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = node.type.ifBlank { "TrapGradien" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = CircleShape,
                    color = pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(pillDot)
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = pillText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun clusterNodeIconFor(iconKey: String, tone: ClusterNodeTone): ImageVector {
    return when (iconKey.lowercase()) {
        "fan", "sync", "spinner" -> Icons.Outlined.Cyclone
        "leaf", "check-circle" -> Icons.Outlined.Eco
        else -> if (tone == ClusterNodeTone.NORMAL) Icons.Outlined.Cyclone else Icons.Outlined.Air
    }
}
