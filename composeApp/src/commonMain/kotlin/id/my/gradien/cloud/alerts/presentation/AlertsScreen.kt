package id.my.gradien.cloud.alerts.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.alerts.domain.models.AlertIssue
import id.my.gradien.cloud.alerts.domain.models.PendingCommand
import id.my.gradien.cloud.alerts.presentation.components.AlertIssueCard
import id.my.gradien.cloud.alerts.presentation.components.AlertsEmptyCard
import id.my.gradien.cloud.alerts.presentation.components.AlertsFilterTabs
import id.my.gradien.cloud.alerts.presentation.components.AlertsHeader
import id.my.gradien.cloud.alerts.presentation.components.NodeSelectorChip
import id.my.gradien.cloud.alerts.presentation.components.PendingCommandCard
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.alerts_subtitle_format
import trapgradienmobile.composeapp.generated.resources.all_nodes_label
import trapgradienmobile.composeapp.generated.resources.no_pending_commands
import trapgradienmobile.composeapp.generated.resources.pending_commands_title
import trapgradienmobile.composeapp.generated.resources.queued_count

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    state: AlertsState,
    onEvent: (AlertsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        onEvent(AlertsEvent.OnLoadLogs)
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(AlertsEvent.OnRefresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = statusBarTop + 12.dp,
                    bottom = Dimens.GutterLg
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val nodeLabel = state.selectedNodeLabel
                        ?: stringResource(Res.string.all_nodes_label)
                    AlertsHeader(
                        subtitle = stringResource(
                            Res.string.alerts_subtitle_format,
                            nodeLabel,
                            state.allCount
                        ),
                        previewEmpty = state.previewEmpty,
                        onTogglePreviewEmpty = { onEvent(AlertsEvent.OnTogglePreviewEmpty) },
                        modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                    )
                }

                if (state.nodeOptions.size > 1) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.PageMargin),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                NodeSelectorChip(
                                    label = stringResource(Res.string.all_nodes_label),
                                    selected = state.selectedNodeTableId == null,
                                    onClick = { onEvent(AlertsEvent.OnNodeFilterSelected(null)) }
                                )
                            }
                            items(
                                items = state.nodeOptions,
                                key = { it.nodeTableId }
                            ) { option ->
                                NodeSelectorChip(
                                    label = option.nodeName,
                                    selected = state.selectedNodeTableId == option.nodeTableId,
                                    onClick = {
                                        onEvent(AlertsEvent.OnNodeFilterSelected(option.nodeTableId))
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    AlertsFilterTabs(
                        selectedFilter = state.selectedFilter,
                        allCount = state.allCount,
                        unresolvedCount = state.unresolvedCount,
                        resolvedCount = state.resolvedCount,
                        onFilterSelect = { onEvent(AlertsEvent.OnFilterSelected(it)) },
                        modifier = Modifier
                            .padding(horizontal = Dimens.PageMargin)
                            .padding(bottom = 4.dp)
                    )
                }

                if (state.isLoading && state.issues.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (state.filteredIssues.isEmpty()) {
                    item {
                        AlertsEmptyCard(
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }
                } else {
                    items(
                        items = state.filteredIssues,
                        key = { it.id }
                    ) { issue ->
                        AlertIssueCard(
                            issue = issue,
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.PageMargin)
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.pending_commands_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(Res.string.queued_count, state.queuedCount),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.scopedCommands.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.PageMargin),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            Text(
                                text = stringResource(Res.string.no_pending_commands),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(
                        items = state.scopedCommands,
                        key = { it.id }
                    ) { command ->
                        PendingCommandCard(
                            command = command,
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AlertsScreenPreview() {
    AppTheme(darkTheme = false) {
        AlertsScreen(
            state = AlertsState(
                nodeOptions = listOf(AlertNodeOption("27", "Lab P320")),
                selectedNodeTableId = "27",
                issues = listOf(
                    AlertIssue("1", "27", "Lab P320", "2025-12-01 23:12:00", "2 Dec 2025, 06:12 WIB", "Low Battery", "Unresolved"),
                    AlertIssue("2", "27", "Lab P320", "2025-12-01 22:40:00", "2 Dec 2025, 05:40 WIB", "HEPA Filter Due", "Unresolved"),
                    AlertIssue("3", "27", "Lab P320", "2025-12-01 15:15:00", "1 Dec 2025, 22:15 WIB", "PM2.5 Spike", "Resolved"),
                    AlertIssue("4", "27", "Lab P320", "2025-12-01 12:04:00", "1 Dec 2025, 19:04 WIB", "Fan Speed Drift", "Resolved")
                ),
                commands = listOf(
                    PendingCommand("c1", "27", "Lab P320", "FAN_SPEED=Auto", "Set Fan Speed • Auto", "06:14 WIB", "Request"),
                    PendingCommand("c2", "27", "Lab P320", "CALIBRATE_PM25", "Calibrate PM2.5 Sensor", "06:13 WIB", "Request")
                )
            ),
            onEvent = {}
        )
    }
}
