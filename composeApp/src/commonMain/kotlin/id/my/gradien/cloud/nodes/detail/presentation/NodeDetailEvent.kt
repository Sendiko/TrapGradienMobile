package id.my.gradien.cloud.nodes.detail.presentation

sealed interface NodeDetailEvent {
    data object OnRefresh : NodeDetailEvent
    data class OnTimeRangeSelected(val timeRange: TimeRange) : NodeDetailEvent
    data class OnChartRangeSelected(val chartRange: ChartRange) : NodeDetailEvent
    data class OnCustomRangeApplied(val start: String, val end: String) : NodeDetailEvent
    data class OnFieldSelected(val fieldKey: String) : NodeDetailEvent
    data class OnPurificationToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnIonizerToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnPowerToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnFanSpeedChanged(val speed: Int) : NodeDetailEvent
    data class OnSamplingTimeChanged(val seconds: Int) : NodeDetailEvent
}
