package id.my.gradien.cloud.alerts.presentation

import id.my.gradien.cloud.alerts.domain.models.AlertIssue
import id.my.gradien.cloud.alerts.domain.models.PendingCommand

enum class AlertFilter {
    ALL,
    UNRESOLVED,
    RESOLVED
}

data class AlertNodeOption(
    val nodeTableId: String,
    val nodeName: String
)

data class AlertsState(
    val nodeOptions: List<AlertNodeOption> = emptyList(),
    val selectedNodeTableId: String? = null,
    val selectedFilter: AlertFilter = AlertFilter.ALL,
    val issues: List<AlertIssue> = emptyList(),
    val commands: List<PendingCommand> = emptyList(),
    val previewEmpty: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    private val scopedIssues: List<AlertIssue>
        get() = if (previewEmpty) {
            emptyList()
        } else if (selectedNodeTableId != null) {
            issues.filter { it.nodeTableId == selectedNodeTableId }
        } else {
            issues
        }

    val scopedCommands: List<PendingCommand>
        get() = if (previewEmpty) {
            emptyList()
        } else if (selectedNodeTableId != null) {
            commands.filter { it.nodeTableId == selectedNodeTableId }
        } else {
            commands
        }

    val filteredIssues: List<AlertIssue>
        get() = when (selectedFilter) {
            AlertFilter.ALL -> scopedIssues
            AlertFilter.UNRESOLVED -> scopedIssues.filter { !it.isResolved }
            AlertFilter.RESOLVED -> scopedIssues.filter { it.isResolved }
        }

    val allCount: Int get() = scopedIssues.size
    val unresolvedCount: Int get() = scopedIssues.count { !it.isResolved }
    val totalUnresolvedCount: Int get() = issues.count { !it.isResolved }
    val resolvedCount: Int get() = scopedIssues.count { it.isResolved }
    val queuedCount: Int get() = scopedCommands.size

    val selectedNodeLabel: String?
        get() = when {
            selectedNodeTableId != null -> nodeOptions.find { it.nodeTableId == selectedNodeTableId }?.nodeName
            nodeOptions.size == 1 -> nodeOptions.first().nodeName
            else -> null
        }
}
