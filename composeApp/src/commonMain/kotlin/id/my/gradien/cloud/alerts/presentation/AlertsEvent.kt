package id.my.gradien.cloud.alerts.presentation

sealed interface AlertsEvent {
    data object OnLoadLogs : AlertsEvent
    data object OnRefresh : AlertsEvent
    data class OnFilterSelected(val filter: AlertFilter) : AlertsEvent
    data class OnNodeFilterSelected(val nodeTableId: String?) : AlertsEvent
    data object OnTogglePreviewEmpty : AlertsEvent
}
