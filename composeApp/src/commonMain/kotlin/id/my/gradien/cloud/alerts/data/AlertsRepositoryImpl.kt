package id.my.gradien.cloud.alerts.data

import id.my.gradien.cloud.alerts.data.datasource.AlertsDataSource
import id.my.gradien.cloud.alerts.domain.AlertsRepository
import id.my.gradien.cloud.alerts.domain.models.AlertNodeLog
import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result

class AlertsRepositoryImpl(
    private val dataSource: AlertsDataSource
) : AlertsRepository {
    override suspend fun getNodeLogs(
        nodeTableId: String,
        nodeName: String
    ): Result<AlertNodeLog, DataError.Remote> {
        return when (val result = dataSource.getNodeLogs(nodeTableId)) {
            is Result.Success -> Result.Success(result.data.toDomain(nodeTableId, nodeName))
            is Result.Error -> Result.Error(result.error)
        }
    }
}
