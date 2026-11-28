package id.my.gradien.cloud.clusters.presentation

import id.my.gradien.cloud.clusters.presentation.models.ClusterUiModel

data class ClustersState(
    val clusters: List<ClusterUiModel> = emptyList(),
    val selectedClusterId: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val selectedCluster: ClusterUiModel?
        get() = clusters.find { it.cluster.clusterId == selectedClusterId } ?: clusters.firstOrNull()
}
