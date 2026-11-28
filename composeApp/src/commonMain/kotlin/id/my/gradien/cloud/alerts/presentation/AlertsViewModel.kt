package id.my.gradien.cloud.alerts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.alerts.domain.AlertsRepository
import id.my.gradien.cloud.clusters.domain.ClusterRepository
import id.my.gradien.cloud.core.network.utils.getOrNull
import id.my.gradien.cloud.core.network.utils.onError
import id.my.gradien.cloud.core.network.utils.onSuccess
import id.my.gradien.cloud.core.session.SessionManager
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.utils.asUiText
import id.my.gradien.cloud.nodes.core.domain.NodeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AlertsViewModel(
    private val sessionManager: SessionManager,
    private val clusterRepository: ClusterRepository,
    private val nodeRepository: NodeRepository,
    private val alertsRepository: AlertsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AlertsState())
    val state: StateFlow<AlertsState> = _state.asStateFlow()

    private var hasLoadedOnce = false

    fun onEvent(event: AlertsEvent) {
        when (event) {
            AlertsEvent.OnLoadLogs -> if (!hasLoadedOnce) observeSessionAndLoad()
            AlertsEvent.OnRefresh -> refresh()
            is AlertsEvent.OnFilterSelected -> {
                _state.update { it.copy(selectedFilter = event.filter) }
            }
            is AlertsEvent.OnNodeFilterSelected -> {
                _state.update { it.copy(selectedNodeTableId = event.nodeTableId) }
            }
            AlertsEvent.OnTogglePreviewEmpty -> {
                _state.update { it.copy(previewEmpty = !it.previewEmpty) }
            }
        }
    }

    private fun observeSessionAndLoad() {
        hasLoadedOnce = true
        viewModelScope.launch {
            combine(
                sessionManager.clusterIds,
                sessionManager.nodeIds,
                sessionManager.email,
                sessionManager.password
            ) { clusterIds, nodeIds, email, password ->
                SessionInputs(clusterIds, nodeIds, email, password)
            }.collectLatest { inputs ->
                val email = inputs.email
                val password = inputs.password
                if (email == null || password == null) {
                    _state.value = AlertsState()
                } else if (inputs.clusterIds.isNotEmpty() || inputs.nodeIds.isNotEmpty()) {
                    _state.update { it.copy(isLoading = _state.value.issues.isEmpty()) }
                    fetchAllNodeLogs(inputs.clusterIds, inputs.nodeIds, email, password)
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            val clusterIds = sessionManager.clusterIds.first()
            val nodeIds = sessionManager.nodeIds.first()
            val email = sessionManager.email.first()
            val password = sessionManager.password.first()

            if (email != null && password != null && (clusterIds.isNotEmpty() || nodeIds.isNotEmpty())) {
                _state.update { it.copy(isRefreshing = true) }
                fetchAllNodeLogs(clusterIds, nodeIds, email, password)
                _state.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private suspend fun fetchAllNodeLogs(
        clusterIds: List<String>,
        sessionNodeIds: List<String>,
        email: String,
        password: String
    ) = coroutineScope {
        val clusterNodeIds = clusterIds.map { id ->
            async {
                clusterRepository.getClusterDetails(email, password, id).getOrNull()?.nodes.orEmpty()
            }
        }.awaitAll().flatten()

        val allNodeIds = (sessionNodeIds + clusterNodeIds).distinct()

        val nodes = allNodeIds.map { nodeId ->
            async {
                nodeRepository.getNodeDetails(email, password, nodeId).getOrNull()
            }
        }.awaitAll().filterNotNull()

        val nodeOptions = nodes.map { node ->
            AlertNodeOption(
                nodeTableId = node.id,
                nodeName = node.name
            )
        }

        val logsList = nodes.map { node ->
            async {
                var resultLog = null as id.my.gradien.cloud.alerts.domain.models.AlertNodeLog?
                alertsRepository.getNodeLogs(
                    nodeTableId = node.id,
                    nodeName = node.name
                )
                    .onSuccess { resultLog = it }
                    .onError { error ->
                        viewModelScope.launch {
                            SnackbarManager.showSnackbar(error.asUiText().asString())
                        }
                    }
                resultLog
            }
        }.awaitAll().filterNotNull()

        val allIssues = logsList
            .flatMap { it.issues }
            .sortedByDescending { it.rawTimeUtc }

        val allCommands = logsList.flatMap { it.commands }

        val currentSelection = _state.value.selectedNodeTableId
        val defaultSelectedNodeId = when {
            currentSelection != null && nodeOptions.any { it.nodeTableId == currentSelection } -> currentSelection
            nodeOptions.size == 1 -> nodeOptions.first().nodeTableId
            else -> null
        }

        _state.update {
            it.copy(
                nodeOptions = nodeOptions,
                selectedNodeTableId = defaultSelectedNodeId,
                issues = allIssues,
                commands = allCommands,
                error = null
            )
        }
    }

    private data class SessionInputs(
        val clusterIds: List<String>,
        val nodeIds: List<String>,
        val email: String?,
        val password: String?
    )
}
