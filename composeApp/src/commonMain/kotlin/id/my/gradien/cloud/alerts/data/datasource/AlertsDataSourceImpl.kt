package id.my.gradien.cloud.alerts.data.datasource

import id.my.gradien.cloud.alerts.data.dto.LogsResponseDto
import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result
import id.my.gradien.cloud.core.network.utils.safeCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AlertsDataSourceImpl(
    private val client: HttpClient
) : AlertsDataSource {
    override suspend fun getNodeLogs(nodeTableId: String): Result<LogsResponseDto, DataError.Remote> {
        if (nodeTableId.isBlank()) {
            return Result.Error(DataError.Remote.NOT_FOUND)
        }
        return safeCall {
            client.get("logs") {
                parameter("id", nodeTableId)
            }
        }
    }
}
