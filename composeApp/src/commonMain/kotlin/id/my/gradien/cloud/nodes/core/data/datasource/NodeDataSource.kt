package id.my.gradien.cloud.nodes.core.data.datasource

import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result
import id.my.gradien.cloud.nodes.core.data.dto.NodeRequest
import id.my.gradien.cloud.nodes.core.data.dto.NodeResponse
import kotlinx.serialization.json.JsonObject

interface NodeDataSource {
    suspend fun getNodeDetails(
        request: NodeRequest
    ): Result<NodeResponse, DataError.Remote>

    suspend fun getSensorData(
        id: String,
        key: String,
        limit: Int? = null,
        start: String? = null,
        end: String? = null
    ): Result<List<JsonObject>, DataError.Remote>

    suspend fun sendCommand(
        email: String,
        password: String,
        nodeId: String,
        command: String
    ): Result<Unit, DataError.Remote>
}
