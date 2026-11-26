package id.my.gradien.cloud.nodes.core.data.datasource

import id.my.gradien.cloud.core.network.utils.DataError
import id.my.gradien.cloud.core.network.utils.Result
import id.my.gradien.cloud.core.network.utils.safeCall
import id.my.gradien.cloud.nodes.core.data.dto.NodeRequest
import id.my.gradien.cloud.nodes.core.data.dto.NodeResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

class NodeDataSourceImpl(
    private val client: HttpClient
) : NodeDataSource {
    override suspend fun getNodeDetails(
        request: NodeRequest
    ): Result<NodeResponse, DataError.Remote> {
        return safeCall {
            client.post("node") {
                setBody(
                    FormDataContent(
                        Parameters.build {
                            append("email", request.email)
                            append("password", request.password)
                            append("id", request.id)
                        }
                    )
                )
            }
        }
    }

    override suspend fun getSensorData(
        id: String,
        key: String,
        limit: Int?,
        start: String?,
        end: String?
    ): Result<List<JsonObject>, DataError.Remote> {
        if (id.isBlank() || key.isBlank()) {
            return Result.Error(DataError.Remote.NOT_FOUND)
        }
        val response = safeCall<JsonElement> {
            client.get("read") {
                parameter("id", id)
                parameter("key", key)
                limit?.let { parameter("limit", it) }
                start?.let { parameter("start", it) }
                end?.let { parameter("end", it) }
            }
        }
        return when (response) {
            is Result.Success -> {
                if (response.data is JsonArray) {
                    Result.Success(response.data.jsonArray.map { it.jsonObject })
                } else {
                    Result.Error(DataError.Remote.NOT_FOUND)
                }
            }
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun sendCommand(
        email: String,
        password: String,
        nodeId: String,
        command: String
    ): Result<Unit, DataError.Remote> {
        return safeCall {
            client.post("command") {
                setBody(
                    FormDataContent(
                        Parameters.build {
                            append("email", email)
                            append("password", password)
                            append("id", nodeId)
                            append("command", command)
                        }
                    )
                )
            }
        }
    }
}
