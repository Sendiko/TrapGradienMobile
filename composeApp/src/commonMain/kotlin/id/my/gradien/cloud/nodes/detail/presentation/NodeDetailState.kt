package id.my.gradien.cloud.nodes.detail.presentation

import id.my.gradien.cloud.nodes.core.domain.models.NodeButton
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import org.jetbrains.compose.resources.StringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.custom_range
import trapgradienmobile.composeapp.generated.resources.last_100
import trapgradienmobile.composeapp.generated.resources.last_24h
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

enum class ChartRange(val label: StringResource) {
    LAST_100(Res.string.last_100),
    LAST_24H(Res.string.last_24h),
    CUSTOM(Res.string.custom_range)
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
    val selectedFieldKey: String = "field1",
    val fieldsConfig: Map<String, NodeConfig> = emptyMap(),
    val buttons: List<NodeButton> = emptyList(),
    val latestFields: Map<String, String> = emptyMap(),
    val selectedTimeRange: TimeRange = TimeRange.D1,
    val selectedChartRange: ChartRange = ChartRange.LAST_100,
    val customStartTime: String = "",
    val customEndTime: String = "",
    val sensorHistories: Map<String, List<Pair<String, Float>>> = emptyMap(),
    val lastUpdatedTimeWib: String? = null,
    val lastUpdatedUtc: String? = null,
    val isPurificationOn: Boolean = false,
    val isIonizerOn: Boolean = false,
    val isPowerOn: Boolean = false,
    val fanSpeed: Int = 1,
    val samplingTime: Int = 10,
    val battery: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitude: Double? = null,
    val groundSpeed: Double? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    val isAirGradien: Boolean
        get() = nodeType.equals("AirGradien", ignoreCase = true) ||
            (buttons.isEmpty() && fieldsConfig.keys.any {
                it in setOf("field9", "field10", "field11", "field12")
            })
}
