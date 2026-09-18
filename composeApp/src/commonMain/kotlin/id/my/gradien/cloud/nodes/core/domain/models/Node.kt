package id.my.gradien.cloud.nodes.core.domain.models

data class Node(
    val id: String,
    val nodeId: String,
    val nodeKey: String,
    val name: String,
    val type: String,
    val icon: String,
    val config: Map<String, NodeConfig>,
    val issues: List<NodeIssue> = emptyList(),
    val buttons: List<NodeButton> = emptyList()
)

data class NodeButton(
    val label: String,
    val command: String,
    val defaultValue: String? = null
)

data class NodeConfig(
    val icon: String,
    val scale: Scale,
    val title: String,
    val xaxis: String,
    val yaxis: String,
    val thresholds: List<Threshold>
)

data class Scale(
    val min: String,
    val max: String
)

data class Threshold(
    val from: String,
    val to: String,
    val icon: String,
    val color: String,
    val label: String
)
