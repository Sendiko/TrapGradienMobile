package id.my.gradien.cloud.alerts.domain.models

data class AlertIssue(
    val id: String,
    val nodeTableId: String,
    val nodeName: String,
    val rawTimeUtc: String,
    val formattedTimeWib: String,
    val issue: String,
    val status: String
) {
    val isResolved: Boolean
        get() = status.equals("Resolved", ignoreCase = true)
}

data class PendingCommand(
    val id: String,
    val nodeTableId: String,
    val nodeName: String,
    val rawCommand: String,
    val displayTitle: String,
    val timeWib: String,
    val status: String
)

data class AlertNodeLog(
    val nodeTableId: String,
    val nodeName: String,
    val issues: List<AlertIssue>,
    val commands: List<PendingCommand>
)
