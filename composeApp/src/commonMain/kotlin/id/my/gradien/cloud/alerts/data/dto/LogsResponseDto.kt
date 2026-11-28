package id.my.gradien.cloud.alerts.data.dto

import id.my.gradien.cloud.alerts.domain.models.AlertIssue
import id.my.gradien.cloud.alerts.domain.models.AlertNodeLog
import id.my.gradien.cloud.alerts.domain.models.PendingCommand
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class LogsResponseDto(
    @SerialName("issues")
    val issues: List<LogIssueDto>? = null,
    @SerialName("commands")
    val commands: List<JsonElement>? = null
) {
    fun toDomain(nodeTableId: String, nodeName: String): AlertNodeLog {
        val domainIssues = issues.orEmpty().mapIndexed { index, dto ->
            val rawTime = dto.time.orEmpty()
            AlertIssue(
                id = "${nodeTableId}_${index}_${rawTime}_${dto.issue.orEmpty()}",
                nodeTableId = nodeTableId,
                nodeName = nodeName,
                rawTimeUtc = rawTime,
                formattedTimeWib = formatUtcToWibFull(rawTime),
                issue = dto.issue.orEmpty(),
                status = dto.status.orEmpty().ifBlank { "Unresolved" }
            )
        }

        val domainCommands = commands.orEmpty().mapIndexedNotNull { index, element ->
            when (element) {
                is JsonPrimitive -> {
                    val cmd = element.contentOrNull.orEmpty()
                    if (cmd.isBlank()) null
                    else PendingCommand(
                        id = "${nodeTableId}_cmd_${index}_$cmd",
                        nodeTableId = nodeTableId,
                        nodeName = nodeName,
                        rawCommand = cmd,
                        displayTitle = formatCommandTitle(cmd),
                        timeWib = "",
                        status = "Queued"
                    )
                }
                is JsonObject -> {
                    val cmd = element["command"]?.jsonPrimitive?.contentOrNull
                        ?: element["cmd"]?.jsonPrimitive?.contentOrNull
                        ?: element["value"]?.jsonPrimitive?.contentOrNull
                        ?: ""
                    val rawTime = element["time"]?.jsonPrimitive?.contentOrNull
                        ?: element["created_at"]?.jsonPrimitive?.contentOrNull
                        ?: ""
                    val status = element["status"]?.jsonPrimitive?.contentOrNull ?: "Queued"
                    if (cmd.isBlank()) null
                    else PendingCommand(
                        id = "${nodeTableId}_cmd_${index}_$cmd",
                        nodeTableId = nodeTableId,
                        nodeName = nodeName,
                        rawCommand = cmd,
                        displayTitle = formatCommandTitle(cmd),
                        timeWib = formatUtcToWibShortTime(rawTime),
                        status = status
                    )
                }
                else -> null
            }
        }

        return AlertNodeLog(
            nodeTableId = nodeTableId,
            nodeName = nodeName,
            issues = domainIssues,
            commands = domainCommands
        )
    }
}

@Serializable
data class LogIssueDto(
    @SerialName("time")
    val time: String? = null,
    @SerialName("issue")
    val issue: String? = null,
    @SerialName("status")
    val status: String? = null
)

private fun formatCommandTitle(raw: String): String {
    val trimmed = raw.trim()
    return when {
        trimmed.equals("PURI_ON", ignoreCase = true) -> "Start Purification"
        trimmed.equals("PURI_OFF", ignoreCase = true) -> "Stop Purification"
        trimmed.equals("ION_ON", ignoreCase = true) -> "Activate Ionizer"
        trimmed.equals("ION_OFF", ignoreCase = true) -> "Deactivate Ionizer"
        trimmed.equals("POWER_ON", ignoreCase = true) -> "Main Power • On"
        trimmed.equals("POWER_OFF", ignoreCase = true) -> "Main Power • Off"
        trimmed.startsWith("FAN_SPEED=", ignoreCase = true) -> {
            "Set Fan Speed • ${trimmed.substringAfter("=")}"
        }
        trimmed.startsWith("SAMP_TIME=", ignoreCase = true) -> {
            "Set Sampling Interval • ${trimmed.substringAfter("=")}s"
        }
        else -> trimmed
    }
}

private fun formatUtcToWibFull(utcTimestamp: String): String {
    val wib = shiftUtcPlusSeven(utcTimestamp) ?: return utcTimestamp
    val monthName = when (wib.month) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "May"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Aug"
        9 -> "Sep"
        10 -> "Oct"
        11 -> "Nov"
        12 -> "Dec"
        else -> wib.month.toString()
    }
    val hh = wib.hour.toString().padStart(2, '0')
    val mm = wib.minute.toString().padStart(2, '0')
    return "${wib.day} $monthName ${wib.year}, $hh:$mm WIB"
}

private fun formatUtcToWibShortTime(utcTimestamp: String): String {
    if (utcTimestamp.isBlank()) return ""
    val wib = shiftUtcPlusSeven(utcTimestamp) ?: return utcTimestamp
    val hh = wib.hour.toString().padStart(2, '0')
    val mm = wib.minute.toString().padStart(2, '0')
    return "$hh:$mm WIB"
}

private data class WibDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int
)

private fun shiftUtcPlusSeven(utcTimestamp: String): WibDateTime? {
    val parts = utcTimestamp.trim().split(" ")
    if (parts.size < 2) return null
    val dateParts = parts[0].split("-").mapNotNull { it.toIntOrNull() }
    val timeParts = parts[1].split(":").mapNotNull { it.toIntOrNull() }
    if (dateParts.size < 3 || timeParts.size < 2) return null

    var year = dateParts[0]
    var month = dateParts[1]
    var day = dateParts[2]
    var hour = timeParts[0] + 7
    val minute = timeParts[1]

    if (hour >= 24) {
        hour -= 24
        day += 1
        val maxDay = daysInMonth(year, month)
        if (day > maxDay) {
            day = 1
            month += 1
            if (month > 12) {
                month = 1
                year += 1
            }
        }
    }

    return WibDateTime(year, month, day, hour, minute)
}

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
    else -> 30
}
