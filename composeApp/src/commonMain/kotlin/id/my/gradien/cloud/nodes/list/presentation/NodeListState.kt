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
)
