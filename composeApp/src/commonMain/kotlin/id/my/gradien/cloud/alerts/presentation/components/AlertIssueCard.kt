package id.my.gradien.cloud.alerts.presentation.components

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
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Cyclone
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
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
import id.my.gradien.cloud.alerts.domain.models.AlertIssue
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.core.ui.theme.StatusCriticalBg
import id.my.gradien.cloud.core.ui.theme.StatusGood
import id.my.gradien.cloud.core.ui.theme.StatusGoodBg
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.status_resolved
import trapgradienmobile.composeapp.generated.resources.status_unresolved

@Composable
fun AlertIssueCard(
    issue: AlertIssue,
    modifier: Modifier = Modifier
) {
    val cardShape = MaterialTheme.shapes.large
    val shadowColor = MaterialTheme.colorScheme.onBackground
    val isResolved = issue.isResolved

    val iconBg = if (isResolved) StatusGoodBg else StatusCriticalBg
    val iconTint = if (isResolved) MaterialTheme.colorScheme.primary else Color(0xFFB3261E)
    val pillBg = if (isResolved) StatusGoodBg else StatusCriticalBg
    val pillDot = if (isResolved) StatusGood else StatusCritical
    val pillTextColor = if (isResolved) Color(0xFF145A32) else Color(0xFF93000A)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = shadowColor.copy(alpha = 0.05f),
                spotColor = shadowColor.copy(alpha = 0.08f)
            ),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = issueIconFor(issue.issue, isResolved),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = issue.issue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = issue.formattedTimeWib,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = pillBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(pillDot)
                    )
                    Text(
                        text = if (isResolved) {
                            stringResource(Res.string.status_resolved)
                        } else {
                            stringResource(Res.string.status_unresolved)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = pillTextColor
                    )
                }
            }
        }
    }
}

private fun issueIconFor(issueTitle: String, isResolved: Boolean): ImageVector {
    val lower = issueTitle.lowercase()
    return when {
        lower.contains("battery") -> Icons.Outlined.BatteryAlert
        lower.contains("filter") || lower.contains("airflow") -> Icons.Outlined.Air
        lower.contains("pm2.5") || lower.contains("pm10") -> Icons.Outlined.Eco
        lower.contains("fan") -> Icons.Outlined.Cyclone
        lower.contains("co2") || lower.contains("co₂") -> Icons.Outlined.CloudQueue
        lower.contains("sync") || lower.contains("timeout") -> Icons.Outlined.SyncProblem
        lower.contains("ion") -> Icons.Outlined.Bolt
        lower.contains("humidity") -> Icons.Outlined.WaterDrop
        lower.contains("heartbeat") -> Icons.Outlined.CheckCircle
        else -> if (isResolved) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber
    }
}
