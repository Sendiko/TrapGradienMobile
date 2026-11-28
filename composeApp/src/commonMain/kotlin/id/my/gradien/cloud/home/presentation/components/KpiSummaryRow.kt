package id.my.gradien.cloud.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.WarningAmber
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
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.active_alerts_kpi_label
import trapgradienmobile.composeapp.generated.resources.clusters_kpi_label
import trapgradienmobile.composeapp.generated.resources.nodes_kpi_label

@Composable
fun KpiSummaryRow(
    clustersCount: Int,
    nodesCount: Int,
    activeAlertsCount: Int,
    onClustersClick: () -> Unit,
    onNodesClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KpiCard(
            label = stringResource(Res.string.clusters_kpi_label),
            value = clustersCount.toString(),
            icon = Icons.Outlined.Hub,
            iconTint = MaterialTheme.colorScheme.primary,
            valueColor = MaterialTheme.colorScheme.onBackground,
            iconAtBottom = false,
            onClick = onClustersClick,
            modifier = Modifier.weight(1f)
        )

        KpiCard(
            label = stringResource(Res.string.nodes_kpi_label),
            value = nodesCount.toString(),
            icon = Icons.Outlined.Air,
            iconTint = MaterialTheme.colorScheme.primary,
            valueColor = MaterialTheme.colorScheme.onBackground,
            iconAtBottom = false,
            onClick = onNodesClick,
            modifier = Modifier.weight(1f)
        )

        val hasAlerts = activeAlertsCount > 0
        val alertColor = if (hasAlerts) Color(0xFFB3261E) else MaterialTheme.colorScheme.onBackground
        val alertIconColor = if (hasAlerts) Color(0xFFB3261E) else MaterialTheme.colorScheme.onSurfaceVariant

        KpiCard(
            label = stringResource(Res.string.active_alerts_kpi_label),
            value = activeAlertsCount.toString(),
            icon = Icons.Outlined.WarningAmber,
            iconTint = alertIconColor,
            valueColor = alertColor,
            iconAtBottom = true,
            onClick = onAlertsClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    valueColor: Color,
    iconAtBottom: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = MaterialTheme.shapes.large
    val shadowColor = MaterialTheme.colorScheme.onBackground

    Surface(
        modifier = modifier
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!iconAtBottom) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = valueColor
                )
                if (iconAtBottom) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
