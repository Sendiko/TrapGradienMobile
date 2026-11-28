package id.my.gradien.cloud.clusters.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.clusters.domain.models.Cluster
import id.my.gradien.cloud.clusters.presentation.components.ClusterMapCard
import id.my.gradien.cloud.clusters.presentation.components.ClusterNodeCard
import id.my.gradien.cloud.clusters.presentation.models.ClusterUiModel
import id.my.gradien.cloud.clusters.presentation.models.NodeItemUiModel
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.Dimens
import id.my.gradien.cloud.nodes.core.domain.models.Node
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import id.my.gradien.cloud.nodes.core.domain.models.NodeIssue
import id.my.gradien.cloud.nodes.core.domain.models.Scale
import id.my.gradien.cloud.nodes.core.domain.models.SensorData
import id.my.gradien.cloud.nodes.core.domain.models.Threshold
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.cluster_detail_title
import trapgradienmobile.composeapp.generated.resources.no_clusters_message
import trapgradienmobile.composeapp.generated.resources.no_nodes_found
import trapgradienmobile.composeapp.generated.resources.nodes_in_cluster_title
import trapgradienmobile.composeapp.generated.resources.units_count

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClustersScreen(
    state: ClustersState,
    onEvent: (ClustersEvent) -> Unit,
    onNodeClick: (String, String) -> Unit
) {
    LaunchedEffect(Unit) {
        if (state.clusters.isEmpty()) {
            onEvent(ClustersEvent.OnLoadData)
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val selectedCluster = state.selectedCluster

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { onEvent(ClustersEvent.OnRefresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = statusBarTop + 12.dp,
                    bottom = Dimens.GutterLg
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = stringResource(Res.string.cluster_detail_title),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                    )
                }

                if (state.clusters.size > 1) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.PageMargin),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = state.clusters,
                                key = { it.cluster.clusterId }
                            ) { clusterUi ->
                                val isSelected =
                                    clusterUi.cluster.clusterId == selectedCluster?.cluster?.clusterId
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            onEvent(ClustersEvent.OnClusterSelected(clusterUi.cluster.clusterId))
                                        },
                                    shape = CircleShape,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                ) {
                                    Text(
                                        text = clusterUi.cluster.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 8.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.isLoading && state.clusters.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (selectedCluster == null) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.PageMargin),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            Text(
                                text = stringResource(Res.string.no_clusters_message),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    item {
                        ClusterMapCard(
                            latitude = selectedCluster.cluster.latitude,
                            longitude = selectedCluster.cluster.longitude,
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.PageMargin)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCluster.cluster.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Text(
                                        text = selectedCluster.cluster.type.ifBlank { "Stationary" },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 5.dp
                                        )
                                    )
                                }
                            }

                            if (selectedCluster.cluster.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = selectedCluster.cluster.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.PageMargin)
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.nodes_in_cluster_title),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(
                                    Res.string.units_count,
                                    selectedCluster.nodeDetails.size
                                ),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (selectedCluster.nodeDetails.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.PageMargin),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                Text(
                                    text = stringResource(Res.string.no_nodes_found),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            items = selectedCluster.nodeDetails,
                            key = { it.node.nodeId.ifBlank { it.node.id } }
                        ) { nodeItem ->
                            ClusterNodeCard(
                                nodeItem = nodeItem,
                                onClick = { onNodeClick(nodeItem.node.nodeId, nodeItem.node.nodeKey) },
                                modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ClustersScreenPreview() {
    AppTheme(darkTheme = false) {
        val sampleConfig = mapOf(
            "field1" to NodeConfig(
                icon = "wind",
                scale = Scale("0", "4"),
                title = "Purification Status",
                xaxis = "Time",
                yaxis = "Level",
                thresholds = listOf(
                    Threshold("0", "0", "check-circle", "#2ecc71", "Optimal Air"),
                    Threshold("1", "1", "leaf", "#1abc9c", "Optimal Air"),
                    Threshold("2", "2", "sync", "#f1c40f", "Normal Purification"),
                    Threshold("3", "3", "spinner", "#e67e22", "Filter Due"),
                    Threshold("4", "4", "fan", "#e74c3c", "Check Sensor")
                )
            )
        )

        ClustersScreen(
            state = ClustersState(
                clusters = listOf(
                    ClusterUiModel(
                        cluster = Cluster(
                            id = "8",
                            clusterId = "ce004260",
                            clusterKey = "b732cc9c",
                            name = "TrapGradien TelU",
                            type = "Stationary",
                            longitude = "107.6305",
                            latitude = "-6.9730",
                            description = "Kumpulan TrapGradien di TelU",
                            icon = "stationary.jpg",
                            nodes = listOf("b30c7928", "n2", "n3", "n4"),
                            createdAt = "",
                            updatedAt = ""
                        ),
                        nodeDetails = listOf(
                            NodeItemUiModel(
                                node = Node("1", "n1", "k1", "Lab P320", "TrapGradien", "", sampleConfig),
                                latestData = SensorData("1", "", mapOf("field1" to "2"))
                            ),
                            NodeItemUiModel(
                                node = Node("2", "n2", "k2", "TelU Hall A1", "TrapGradien", "", sampleConfig),
                                latestData = SensorData("2", "", mapOf("field1" to "1"))
                            ),
                            NodeItemUiModel(
                                node = Node("3", "n3", "k3", "TelU Library F2", "TrapGradien", "", sampleConfig),
                                latestData = SensorData("3", "", mapOf("field1" to "0"))
                            ),
                            NodeItemUiModel(
                                node = Node(
                                    id = "4",
                                    nodeId = "n4",
                                    nodeKey = "k4",
                                    name = "TelU Dormitory D1",
                                    type = "TrapGradien",
                                    icon = "",
                                    config = sampleConfig,
                                    issues = listOf(NodeIssue("", "Filter Due", "Unresolved"))
                                ),
                                latestData = SensorData("4", "", mapOf("field1" to "3"))
                            )
                        )
                    )
                )
            ),
            onEvent = {},
            onNodeClick = { _, _ -> }
        )
    }
}
