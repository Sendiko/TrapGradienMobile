package id.my.gradien.cloud.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.Dimens
import id.my.gradien.cloud.core.ui.theme.StatusGoodBg
import id.my.gradien.cloud.home.presentation.components.AlertItem
import id.my.gradien.cloud.home.presentation.components.EmptySectionCard
import id.my.gradien.cloud.home.presentation.components.HomeClusterCard
import id.my.gradien.cloud.home.presentation.components.HomeGreetingHeader
import id.my.gradien.cloud.home.presentation.components.HomeNodeCard
import id.my.gradien.cloud.home.presentation.components.KpiSummaryRow
import id.my.gradien.cloud.home.presentation.components.SectionHeaderRow
import id.my.gradien.cloud.nodes.core.domain.models.NodeIssue
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.active_alerts_title
import trapgradienmobile.composeapp.generated.resources.all_systems_operational
import trapgradienmobile.composeapp.generated.resources.default_user_name
import trapgradienmobile.composeapp.generated.resources.my_clusters_title
import trapgradienmobile.composeapp.generated.resources.my_nodes_title
import trapgradienmobile.composeapp.generated.resources.no_clusters_message
import trapgradienmobile.composeapp.generated.resources.no_nodes_found
import trapgradienmobile.composeapp.generated.resources.nodes_count_of_total
import trapgradienmobile.composeapp.generated.resources.see_all

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllClusters: () -> Unit = {},
    onSeeAllNodes: () -> Unit = {},
    onNodeClick: (nodeId: String, nodeKey: String) -> Unit = { _, _ -> }
) {
    LaunchedEffect(Unit) {
        onEvent(HomeEvent.OnLoadData)
    }

    var showAlertsSheet by remember { mutableStateOf(false) }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(HomeEvent.OnRefresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = statusBarTop + 12.dp,
                    bottom = Dimens.GutterLg
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens.Section)
            ) {
                item {
                    HomeGreetingHeader(
                        userName = state.name?.takeIf { it.isNotBlank() }
                            ?: stringResource(Res.string.default_user_name),
                        activeAlertsCount = state.activeAlertsCount,
                        onNotificationClick = { showAlertsSheet = true },
                        modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                    )
                }

                item {
                    KpiSummaryRow(
                        clustersCount = state.totalClusters,
                        nodesCount = state.totalNodes,
                        activeAlertsCount = state.activeAlertsCount,
                        onClustersClick = onSeeAllClusters,
                        onNodesClick = onSeeAllNodes,
                        onAlertsClick = { showAlertsSheet = true },
                        modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeaderRow(
                            title = stringResource(Res.string.my_clusters_title),
                            actionLabel = stringResource(Res.string.see_all),
                            actionColor = MaterialTheme.colorScheme.primary,
                            onActionClick = onSeeAllClusters,
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )

                        if (state.isLoading && state.clusters.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(128.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else if (state.clusters.isEmpty()) {
                            EmptySectionCard(
                                message = stringResource(Res.string.no_clusters_message),
                                modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = Dimens.PageMargin),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = state.clusters,
                                    key = { it.clusterId }
                                ) { cluster ->
                                    HomeClusterCard(
                                        cluster = cluster,
                                        onClick = onSeeAllClusters
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val displayedCount = state.nodes.take(4).size
                    val totalCount = state.totalNodes.coerceAtLeast(state.nodes.size)
                    SectionHeaderRow(
                        title = stringResource(Res.string.my_nodes_title),
                        actionLabel = stringResource(
                            Res.string.nodes_count_of_total,
                            displayedCount,
                            totalCount
                        ),
                        actionColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        onActionClick = onSeeAllNodes,
                        modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                    )
                }

                if (state.isLoading && state.nodes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                } else if (state.nodes.isEmpty()) {
                    item {
                        EmptySectionCard(
                            message = stringResource(Res.string.no_nodes_found),
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }
                } else {
                    val visibleNodes = state.nodes.take(4)
                    items(
                        items = visibleNodes,
                        key = { it.nodeId.ifBlank { it.id } }
                    ) { node ->
                        HomeNodeCard(
                            node = node,
                            onClick = { onNodeClick(node.nodeId, node.nodeKey) },
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }
                }
            }
        }
    }

    if (showAlertsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAlertsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.PageMargin)
                    .padding(bottom = Dimens.GutterLg),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.active_alerts_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (state.alerts.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = StatusGoodBg
                    ) {
                        Text(
                            text = stringResource(Res.string.all_systems_operational),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    state.alerts.forEach { issue ->
                        AlertItem(
                            issue = issue,
                            onAcknowledge = { showAlertsSheet = false }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenFullPreview() {
    AppTheme(darkTheme = false) {
        val state = HomeState(
            name = "User",
            totalClusters = 3,
            totalNodes = 12,
            clusters = listOf(
                HomeClusterSummary(
                    clusterId = "ce004260",
                    name = "TrapGradien TelU",
                    type = "Stationary",
                    totalNodes = 6,
                    onlineNodes = 6
                ),
                HomeClusterSummary(
                    clusterId = "abe990a2",
                    name = "West Wing Lab",
                    type = "Stationary",
                    totalNodes = 4,
                    onlineNodes = 3
                )
            ),
            nodes = listOf(
                HomeNodeSummary(
                    id = "27",
                    nodeId = "b30c7928",
                    nodeKey = "fe2a6b06",
                    name = "Lab P320",
                    type = "TrapGradien",
                    statusLabel = "Normal Purification",
                    statusTone = HomeNodeStatusTone.NORMAL,
                    iconKey = "sync",
                    updatedAt = "2m ago"
                ),
                HomeNodeSummary(
                    id = "28",
                    nodeId = "b8221c84",
                    nodeKey = "aa11bb22",
                    name = "TelU Hall A1",
                    type = "TrapGradien",
                    statusLabel = "Optimal Air",
                    statusTone = HomeNodeStatusTone.GOOD,
                    iconKey = "leaf",
                    updatedAt = "4m ago"
                ),
                HomeNodeSummary(
                    id = "29",
                    nodeId = "c9102d11",
                    nodeKey = "cc33dd44",
                    name = "Pro-04 Filter Bay",
                    type = "TrapGradien",
                    statusLabel = "Filter Due",
                    statusTone = HomeNodeStatusTone.WARNING,
                    iconKey = "wind",
                    updatedAt = "12m ago"
                ),
                HomeNodeSummary(
                    id = "30",
                    nodeId = "d4401a99",
                    nodeKey = "ee55ff66",
                    name = "Atrium South B2",
                    type = "TrapGradien",
                    statusLabel = "Check Sensor",
                    statusTone = HomeNodeStatusTone.CRITICAL,
                    iconKey = "wind",
                    updatedAt = "18m ago"
                )
            ),
            alerts = listOf(
                NodeIssue(
                    time = "2025-12-02 23:12:58",
                    issue = "Filter Due",
                    status = "Unresolved"
                ),
                NodeIssue(
                    time = "2025-12-02 22:45:10",
                    issue = "Check Sensor",
                    status = "Unresolved"
                )
            )
        )
        HomeScreen(
            state = state,
            onEvent = {}
        )
    }
}
