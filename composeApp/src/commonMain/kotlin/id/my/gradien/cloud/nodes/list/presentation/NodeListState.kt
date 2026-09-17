package id.my.gradien.cloud.nodes.list.presentation

import id.my.gradien.cloud.nodes.list.presentation.models.NodeFilter
import id.my.gradien.cloud.nodes.list.presentation.models.NodeItemUi
import id.my.gradien.cloud.nodes.list.presentation.models.NodeStatusUi

data class NodeListState(
    val searchQuery: String = "",
    val selectedFilter: NodeFilter = NodeFilter.ALL,
    val nodes: List<NodeItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val filteredNodes: List<NodeItemUi>
        get() = nodes.filter { node ->
            val matchesSearch = node.name.contains(searchQuery, ignoreCase = true) ||
                    node.location.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                NodeFilter.ALL -> true
                NodeFilter.ONLINE -> node.status == NodeStatusUi.ONLINE
                NodeFilter.OFFLINE -> node.status == NodeStatusUi.OFFLINE
                NodeFilter.ALERTS -> node.status == NodeStatusUi.ALERT
            }

            matchesSearch && matchesFilter
        }
}
