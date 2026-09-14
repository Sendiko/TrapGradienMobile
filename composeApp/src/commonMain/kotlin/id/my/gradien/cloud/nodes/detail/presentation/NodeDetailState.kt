package id.my.gradien.cloud.nodes.detail.presentation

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
    val location: String = "",
    val isOnline: Boolean = true,
    val statusBadge: String = "",
    val currentPm25: Float = 0f,
    val selectedTimeRange: TimeRange = TimeRange.D1,
    val sensorHistory: List<Pair<String, Float>> = emptyList(),
    val isPowerOn: Boolean = true,
    val isIonizerOn: Boolean = true,
    val ionizerMode: String = "",
    val fanSpeed: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)
