package id.my.gradien.cloud.nodes.detail.presentation

sealed interface NodeDetailEvent {
    data class OnTimeRangeSelected(val timeRange: TimeRange) : NodeDetailEvent
    data class OnFieldSelected(val fieldKey: String) : NodeDetailEvent
    data class OnPurificationToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnIonizerToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnPowerToggled(val isOn: Boolean) : NodeDetailEvent
    data class OnFanSpeedChanged(val speed: Int) : NodeDetailEvent
    data class OnSamplingTimeChanged(val seconds: Int) : NodeDetailEvent
}
