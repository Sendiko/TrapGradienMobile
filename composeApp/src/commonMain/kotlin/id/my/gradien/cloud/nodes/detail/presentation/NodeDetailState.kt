package id.my.gradien.cloud.nodes.detail.presentation

import id.my.gradien.cloud.nodes.core.domain.models.NodeButton
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import org.jetbrains.compose.resources.StringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.time_range_1d
import trapgradienmobile.composeapp.generated.resources.time_range_1h
import trapgradienmobile.composeapp.generated.resources.time_range_1w
import trapgradienmobile.composeapp.generated.resources.time_range_6h

enum class TimeRange(val label: StringResource) {
    H1(Res.string.time_range_1h),
    H6(Res.string.time_range_6h),
    D1(Res.string.time_range_1d),
    W1(Res.string.time_range_1w)
}

data class NodeDetailState(
    val nodeId: String = "",
    val nodeKey: String = "",
    val nodeName: String = "",
    val nodeType: String = "",
    val location: String = "",
    val isOnline: Boolean = true,
    val statusBadge: String = "",
    val currentPm25: Float = 0f,
    val selectedFieldKey: String = "field3", // Default to PM2.5 as requested
    val fieldsConfig: Map<String, NodeConfig> = emptyMap(),
    val buttons: List<NodeButton> = emptyList(),
    val latestFields: Map<String, String> = emptyMap(),
    val selectedTimeRange: TimeRange = TimeRange.D1,
    val sensorHistories: Map<String, List<Pair<String, Float>>> = emptyMap(),
    val isPurificationOn: Boolean = false,
    val isIonizerOn: Boolean = false,
    val isPowerOn: Boolean = false,
    val fanSpeed: Int = 1,
    val samplingTime: Int = 10,
    val battery: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitude: Double? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
