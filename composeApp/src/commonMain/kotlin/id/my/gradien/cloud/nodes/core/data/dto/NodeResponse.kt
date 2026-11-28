package id.my.gradien.cloud.nodes.core.data.dto

import id.my.gradien.cloud.nodes.core.domain.models.Node
import id.my.gradien.cloud.nodes.core.domain.models.NodeButton
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import id.my.gradien.cloud.nodes.core.domain.models.Scale
import id.my.gradien.cloud.nodes.core.domain.models.Threshold
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject

private val nodeJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

object FlexibleStringSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("FlexibleString", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        val input = decoder as? JsonDecoder ?: return decoder.decodeString()
        val element = input.decodeJsonElement()
        return if (element is JsonPrimitive) {
            element.content
        } else {
            element.toString()
        }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}

@Serializable
data class NodeResponse(
    @SerialName("id")
    val id: String? = null,
    @SerialName("node_id")
    val nodeId: String? = null,
    @SerialName("node_key")
    val nodeKey: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("icon")
    val icon: String? = null,
    @SerialName("config")
    val config: String? = null,
    @SerialName("issues")
    val issues: String? = null,
    @SerialName("commands")
    val commands: String? = null,
    @SerialName("buttons")
    val buttons: String? = null,
    @SerialName("ERROR")
    val error: String? = null
) {
    fun toDomain(): Node {
        val parsedConfig = try {
            config?.let { raw ->
                val obj = nodeJson.parseToJsonElement(raw).jsonObject
                buildMap {
                    for ((key, value) in obj) {
                        if (value is JsonObject) {
                            runCatching {
                                nodeJson.decodeFromJsonElement<ConfigDto>(value)
                            }.getOrNull()?.let { dto ->
                                put(key, dto)
                            }
                        }
                    }
                }
            } ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }

        val parsedIssues = try {
            issues?.let { nodeJson.decodeFromString<List<IssueDto>>(it) } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val parsedButtons = try {
            buttons?.let { nodeJson.decodeFromString<List<ButtonDto>>(it) } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        return Node(
            id = id ?: "",
            nodeId = nodeId ?: "",
            nodeKey = nodeKey ?: "",
            name = name ?: "",
            type = type ?: "",
            icon = icon ?: "",
            config = parsedConfig.mapValues { it.value.toDomain() },
            issues = parsedIssues.map { it.toDomain() },
            buttons = parsedButtons.map { it.toDomain() }
        )
    }
}

@Serializable
data class ButtonDto(
    @SerialName("label")
    val label: String? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("value")
    val value: String? = null,
    @SerialName("color")
    val color: String? = null
) {
    fun toDomain() = NodeButton(
        label = label ?: "",
        command = if (type == "numeric") code ?: "" else value ?: "",
        defaultValue = if (type == "numeric") value else null
    )
}

@Serializable
data class ConfigDto(
    @SerialName("icon")
    val icon: String? = null,
    @SerialName("scale")
    val scale: ScaleDto? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("xaxis")
    val xaxis: String? = null,
    @SerialName("yaxis")
    val yaxis: String? = null,
    @SerialName("thresholds")
    val thresholds: List<ThresholdDto>? = null
) {
    fun toDomain() = NodeConfig(
        icon = icon ?: "",
        scale = scale?.toDomain() ?: Scale("0", "0"),
        title = title ?: "",
        xaxis = xaxis ?: "",
        yaxis = yaxis ?: "",
        thresholds = thresholds?.map { it.toDomain() } ?: emptyList()
    )
}

@Serializable
data class ScaleDto(
    @SerialName("min")
    @Serializable(with = FlexibleStringSerializer::class)
    val min: String? = null,
    @SerialName("max")
    @Serializable(with = FlexibleStringSerializer::class)
    val max: String? = null
) {
    fun toDomain() = Scale(min ?: "0", max ?: "0")
}

@Serializable
data class ThresholdDto(
    @SerialName("from")
    @Serializable(with = FlexibleStringSerializer::class)
    val from: String? = null,
    @SerialName("to")
    @Serializable(with = FlexibleStringSerializer::class)
    val to: String? = null,
    @SerialName("icon")
    val icon: String? = null,
    @SerialName("color")
    val color: String? = null,
    @SerialName("label")
    val label: String? = null
) {
    fun toDomain() = Threshold(
        from = from ?: "",
        to = to ?: "",
        icon = icon ?: "",
        color = color ?: "",
        label = label ?: ""
    )
}
