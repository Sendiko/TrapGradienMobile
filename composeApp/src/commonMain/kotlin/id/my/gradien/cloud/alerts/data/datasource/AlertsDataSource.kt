package id.my.gradien.cloud.alerts.data.datasource

import id.my.gradien.cloud.alerts.data.dto.LogsResponseDto
import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result

interface AlertsDataSource {
    suspend fun getNodeLogs(nodeTableId: String): Result<LogsResponseDto, DataError.Remote>
}
