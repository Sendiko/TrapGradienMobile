package id.my.gradien.cloud.alerts.domain

import id.my.gradien.cloud.alerts.domain.models.AlertNodeLog
import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result

interface AlertsRepository {
    suspend fun getNodeLogs(
        nodeTableId: String,
        nodeName: String
    ): Result<AlertNodeLog, DataError.Remote>
}
