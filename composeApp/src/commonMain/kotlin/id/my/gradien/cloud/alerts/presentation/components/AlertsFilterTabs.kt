package id.my.gradien.cloud.alerts.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.alerts.presentation.AlertFilter
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.filter_all_count
import trapgradienmobile.composeapp.generated.resources.filter_resolved_count
import trapgradienmobile.composeapp.generated.resources.filter_unresolved_count

@Composable
fun AlertsFilterTabs(
    selectedFilter: AlertFilter,
    allCount: Int,
    unresolvedCount: Int,
    resolvedCount: Int,
    onFilterSelect: (AlertFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterTabItem(
                label = stringResource(Res.string.filter_all_count, allCount),
                selected = selectedFilter == AlertFilter.ALL,
                onClick = { onFilterSelect(AlertFilter.ALL) },
                modifier = Modifier.weight(1f)
            )
            FilterTabItem(
                label = stringResource(Res.string.filter_unresolved_count, unresolvedCount),
                selected = selectedFilter == AlertFilter.UNRESOLVED,
                onClick = { onFilterSelect(AlertFilter.UNRESOLVED) },
                modifier = Modifier.weight(1f)
            )
            FilterTabItem(
                label = stringResource(Res.string.filter_resolved_count, resolvedCount),
                selected = selectedFilter == AlertFilter.RESOLVED,
                onClick = { onFilterSelect(AlertFilter.RESOLVED) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FilterTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            Color.Transparent
        },
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
        }
    }
}
