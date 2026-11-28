package id.my.gradien.cloud.home.presentation

import id.my.gradien.cloud.nodes.core.domain.models.NodeIssue

data class HomeClusterSummary(
    val clusterId: String,
    val name: String,
    val type: String,
    val totalNodes: Int,
    val onlineNodes: Int
)

enum class HomeNodeStatusTone {
    GOOD,
    NORMAL,
    WARNING,
    CRITICAL
}

data class HomeNodeSummary(
    val id: String,
    val nodeId: String,
    val nodeKey: String,
    val name: String,
    val type: String,
    val statusLabel: String,
    val statusTone: HomeNodeStatusTone,
    val iconKey: String,
    val updatedAt: String?
)

data class HomeState(
    val name: String? = null,
    val email: String? = null,
    val totalClusters: Int = 0,
    val totalNodes: Int = 0,
    val clusters: List<HomeClusterSummary> = emptyList(),
    val nodes: List<HomeNodeSummary> = emptyList(),
    val alerts: List<NodeIssue> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false
) {
    val activeAlertsCount: Int
        get() = alerts.count { !it.status.equals("Resolved", ignoreCase = true) }
}
