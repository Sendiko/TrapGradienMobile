package id.my.gradien.cloud.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.clusters.domain.ClusterRepository
import id.my.gradien.cloud.clusters.domain.models.Cluster
import id.my.gradien.cloud.core.network.utils.getOrNull
import id.my.gradien.cloud.core.network.utils.onError
import id.my.gradien.cloud.core.network.utils.onSuccess
import id.my.gradien.cloud.core.session.SessionManager
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.utils.asUiText
import id.my.gradien.cloud.nodes.core.domain.NodeRepository
import id.my.gradien.cloud.nodes.core.domain.models.Node
import id.my.gradien.cloud.nodes.core.domain.models.NodeIssue
import id.my.gradien.cloud.nodes.core.domain.models.SensorData
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class HomeViewModel(
    private val sessionManager: SessionManager,
    private val clusterRepository: ClusterRepository,
    private val nodeRepository: NodeRepository
) : ViewModel() {

    private val _clusters = MutableStateFlow<List<HomeClusterSummary>>(emptyList())
    private val _nodes = MutableStateFlow<List<HomeNodeSummary>>(emptyList())
    private val _alerts = MutableStateFlow<List<NodeIssue>>(emptyList())
    private val _totalClusters = MutableStateFlow(0)
    private val _totalNodes = MutableStateFlow(0)
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)

    private var pollingJob: Job? = null
    private var hasLoadedOnce = false

    private val userProfileFlow = combine(
        sessionManager.name,
        sessionManager.email
    ) { name, email -> name to email }

    private val countsFlow = combine(
        _totalClusters,
        _totalNodes,
        _isLoading,
        _isRefreshing
    ) { totalClusters, totalNodes, isLoading, isRefreshing ->
        CountsSnapshot(totalClusters, totalNodes, isLoading, isRefreshing)
    }

    val state: StateFlow<HomeState> = combine(
        userProfileFlow,
        countsFlow,
        _clusters,
        _nodes,
        _alerts
    ) { profile, counts, clusters, nodes, alerts ->
        HomeState(
            name = profile.first,
            email = profile.second,
            totalClusters = counts.totalClusters,
            totalNodes = counts.totalNodes,
            clusters = clusters,
            nodes = nodes,
            alerts = alerts,
            isLoading = counts.isLoading,
            isRefreshing = counts.isRefreshing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState()
    )

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OnLoadData -> if (!hasLoadedOnce) fetchData()
            HomeEvent.OnRefresh -> refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            val clusterIds = sessionManager.clusterIds.first()
            val nodeIds = sessionManager.nodeIds.first()
            val email = sessionManager.email.first()
            val password = sessionManager.password.first()

            if (email != null && password != null && (clusterIds.isNotEmpty() || nodeIds.isNotEmpty())) {
                _isRefreshing.value = true
                loadDashboard(clusterIds, nodeIds, email, password)
                _isRefreshing.value = false
            }
        }
    }

    private fun fetchData() {
        hasLoadedOnce = true
        viewModelScope.launch {
            combine(
                sessionManager.clusterIds,
                sessionManager.nodeIds,
                sessionManager.email,
                sessionManager.password
            ) { clusterIds, nodeIds, email, password ->
                SessionSnapshot(clusterIds, nodeIds, email, password)
            }.collectLatest { snapshot ->
                val email = snapshot.email
                val password = snapshot.password
                if (email != null && password != null && (snapshot.clusterIds.isNotEmpty() || snapshot.nodeIds.isNotEmpty())) {
                    _totalClusters.value = snapshot.clusterIds.size
                    _totalNodes.value = snapshot.nodeIds.size
                    _isLoading.value = _clusters.value.isEmpty() && _nodes.value.isEmpty()

                    loadDashboard(snapshot.clusterIds, snapshot.nodeIds, email, password)
                    _isLoading.value = false

                    startTelemetryPolling(snapshot.clusterIds, snapshot.nodeIds, email, password)
                }
            }
        }
    }

    private fun startTelemetryPolling(
        clusterIds: List<String>,
        nodeIds: List<String>,
        email: String,
        password: String
    ) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(15.seconds)
                loadDashboard(clusterIds, nodeIds, email, password)
            }
        }
    }

    private suspend fun loadDashboard(
        clusterIds: List<String>,
        sessionNodeIds: List<String>,
        email: String,
        password: String
    ) = coroutineScope {
        val loadedClusters = clusterIds.map { id ->
            async {
                var cluster: Cluster? = null
                clusterRepository.getClusterDetails(email, password, id)
                    .onSuccess { cluster = it }
                    .onError { error ->
                        viewModelScope.launch {
                            SnackbarManager.showSnackbar(error.asUiText().asString())
                        }
                    }
                cluster
            }
        }.awaitAll().filterNotNull()

        val allNodeIds = (sessionNodeIds + loadedClusters.flatMap { it.nodes }).distinct()

        val nodeWithLatestList = allNodeIds.map { nodeId ->
            async {
                val node = nodeRepository.getNodeDetails(email, password, nodeId).getOrNull()
                if (node != null) {
                    val latestData = nodeRepository.getSensorData(
                        id = node.nodeId,
                        key = node.nodeKey,
                        limit = 1
                    ).getOrNull()?.firstOrNull()
                    node to latestData
                } else {
                    null
                }
            }
        }.awaitAll().filterNotNull()

        val nodeById = nodeWithLatestList.associateBy { it.first.nodeId }

        val clusterSummaries = loadedClusters.map { cluster ->
            val onlineCount = cluster.nodes.count { nodeId ->
                val entry = nodeById[nodeId]
                entry != null && entry.second != null && entry.first.issues.none {
                    it.status.equals("Unresolved", ignoreCase = true)
                }
            }
            HomeClusterSummary(
                clusterId = cluster.clusterId,
                name = cluster.name,
                type = cluster.type.ifBlank { "Stationary" },
                totalNodes = cluster.nodes.size,
                onlineNodes = onlineCount
            )
        }

        val nodeSummaries = nodeWithLatestList.map { (node, latestData) ->
            mapToNodeSummary(node, latestData)
        }

        val allAlerts = nodeWithLatestList
            .flatMap { it.first.issues }
            .sortedByDescending { it.time }

        _totalClusters.value = clusterSummaries.size.coerceAtLeast(clusterIds.size)
        _totalNodes.value = nodeSummaries.size.coerceAtLeast(allNodeIds.size)
        _clusters.value = clusterSummaries
        _nodes.value = nodeSummaries
        _alerts.value = allAlerts
    }

    private fun mapToNodeSummary(node: Node, latestData: SensorData?): HomeNodeSummary {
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

        val (statusLabel, statusTone, iconKey) = when {
            unresolvedIssue != null -> {
                val isFilterWarning = unresolvedIssue.issue.contains("filter", ignoreCase = true)
                Triple(
                    unresolvedIssue.issue,
                    if (isFilterWarning) HomeNodeStatusTone.WARNING else HomeNodeStatusTone.CRITICAL,
                    "wind"
                )
            }
            latestData == null -> {
                Triple("Offline", HomeNodeStatusTone.CRITICAL, "wind")
            }
            matchedThreshold != null -> {
                val tone = when (matchedThreshold.color.lowercase()) {
                    "#2ecc71", "#1abc9c" -> HomeNodeStatusTone.GOOD
                    "#f1c40f" -> HomeNodeStatusTone.NORMAL
                    "#e67e22" -> HomeNodeStatusTone.WARNING
                    "#e74c3c" -> HomeNodeStatusTone.CRITICAL
                    else -> HomeNodeStatusTone.GOOD
                }
                val label = matchedThreshold.label.ifBlank { "Optimal Air" }
                Triple(label, tone, matchedThreshold.icon.ifBlank { field1Config?.icon ?: "wind" })
            }
            else -> {
                Triple("Optimal Air", HomeNodeStatusTone.GOOD, field1Config?.icon ?: "leaf")
            }
        }

        return HomeNodeSummary(
            id = node.id,
            nodeId = node.nodeId,
            nodeKey = node.nodeKey,
            name = node.name,
            type = node.type.ifBlank { "TrapGradien" },
            statusLabel = statusLabel,
            statusTone = statusTone,
            iconKey = iconKey,
            updatedAt = formatTimestamp(latestData?.createdAt)
        )
    }

    private fun formatTimestamp(createdAt: String?): String? {
        if (createdAt.isNullOrBlank()) return null
        return if (createdAt.length >= 16 && createdAt[10] == ' ') {
            createdAt.substring(11, 16)
        } else {
            createdAt
        }
    }

    private data class SessionSnapshot(
        val clusterIds: List<String>,
        val nodeIds: List<String>,
        val email: String?,
        val password: String?
    )

    private data class CountsSnapshot(
        val totalClusters: Int,
        val totalNodes: Int,
        val isLoading: Boolean,
        val isRefreshing: Boolean
    )
}
