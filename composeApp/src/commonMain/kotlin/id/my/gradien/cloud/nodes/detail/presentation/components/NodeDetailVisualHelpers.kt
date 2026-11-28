package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Cyclone
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.core.ui.theme.StatusCriticalBg
import id.my.gradien.cloud.core.ui.theme.StatusGood
import id.my.gradien.cloud.core.ui.theme.StatusGoodBg
import id.my.gradien.cloud.core.ui.theme.StatusNormal
import id.my.gradien.cloud.core.ui.theme.StatusNormalBg
import id.my.gradien.cloud.core.ui.theme.StatusWarning
import id.my.gradien.cloud.core.ui.theme.StatusWarningBg
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import kotlin.math.abs
import kotlin.math.roundToLong

internal data class StatusColors(
    val bgColor: Color,
    val dotColor: Color,
    val textColor: Color,
    val label: String
)

internal fun resolveStatusColors(config: NodeConfig?, value: Float): StatusColors {
    val threshold = config?.thresholds?.find { threshold ->
        val from = threshold.from.toFloatOrNull() ?: Float.NEGATIVE_INFINITY
        val to = threshold.to.toFloatOrNull() ?: Float.POSITIVE_INFINITY
        value in from..to
    }
    val hex = threshold?.color?.lowercase().orEmpty()
    val label = threshold?.label.orEmpty()

    return when (hex) {
        "#2ecc71", "#1abc9c" -> StatusColors(StatusGoodBg, StatusGood, Color(0xFF145A32), label)
        "#f1c40f" -> StatusColors(StatusNormalBg, StatusNormal, Color(0xFF5D4B00), label)
        "#e67e22" -> StatusColors(StatusWarningBg, StatusWarning, Color(0xFF7E3B06), label)
        "#e74c3c" -> StatusColors(StatusCriticalBg, StatusCritical, Color(0xFF93000A), label)
        else -> {
            val parsed = parseColorSafe(hex)
            if (parsed != null) {
                StatusColors(parsed.copy(alpha = 0.14f), parsed, Color(0xFF1E2A38), label)
            } else {
                StatusColors(StatusGoodBg, StatusGood, Color(0xFF145A32), label)
            }
        }
    }
}

internal fun parseColorSafe(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    return runCatching {
        val colorInt = clean.toLong(16)
        Color(if (clean.length == 6) colorInt or 0xFF000000L else colorInt)
    }.getOrNull()
}

internal fun isAirGradienGpsField(key: String, config: NodeConfig): Boolean {
    if (key in setOf("field9", "field10", "field11", "field12")) return true
    val title = config.title.lowercase()
    return title.contains("longitude") ||
        title.contains("latitude") ||
        title.contains("altitude") ||
        title.contains("ground speed")
}

internal fun telemetryIconFor(config: NodeConfig): ImageVector {
    val title = config.title.lowercase()
    val icon = config.icon.lowercase()
    return when {
        title.contains("pm2.5") || icon == "wind" -> Icons.Outlined.Air
        title.contains("pm10") || icon == "leaf" -> Icons.Outlined.Eco
        title.contains("voc") || icon == "fan" || icon == "sync" -> Icons.Outlined.Cyclone
        title.contains("co2") || title.contains("co₂") -> Icons.Outlined.CloudQueue
        title.contains("temp") -> Icons.Outlined.Thermostat
        title.contains("humid") || title.contains("rh") -> Icons.Outlined.WaterDrop
        title.contains("battery") -> Icons.Outlined.BatteryStd
        else -> Icons.Outlined.Sensors
    }
}

internal fun formatFieldSubtitle(fieldNumber: String, config: NodeConfig): String {
    val title = config.title.trim()
    val unit = config.yaxis.trim()
    val suffix = when {
        title.contains("temp", ignoreCase = true) -> "Temp °C"
        title.contains("humid", ignoreCase = true) -> "RH %"
        title.equals("co2", ignoreCase = true) -> "CO₂ ppm"
        title.isBlank() -> "Aux Sensor"
        unit.isNotBlank() && !title.contains(unit, ignoreCase = true) && !unit.contains("level", ignoreCase = true) && unit.length <= 6 -> "$title $unit"
        else -> title
    }
    return "Field $fieldNumber • $suffix"
}

internal fun resolveChartMetricName(
    fieldKey: String,
    config: NodeConfig?,
    isAirGradien: Boolean
): String {
    if (!isAirGradien && fieldKey == "field1") {
        return config?.yaxis?.ifBlank { "Purification Level" } ?: "Purification Level"
    }
    return config?.title?.ifBlank { fieldKey } ?: fieldKey
}

internal fun formatReadingValue(raw: String?): String? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val num = trimmed.toDoubleOrNull() ?: return trimmed
    return if (num % 1.0 == 0.0) {
        num.roundToLong().toString()
    } else {
        formatDecimal(num, 1)
    }
}

internal fun formatDecimal(value: Double, decimals: Int): String {
    var factor = 1L
    repeat(decimals) { factor *= 10L }
    val scaled = (value * factor).roundToLong()
    val sign = if (scaled < 0) "-" else ""
    val absScaled = abs(scaled)
    val intPart = absScaled / factor
    val fracPart = (absScaled % factor).toString().padStart(decimals, '0')
    return "$sign$intPart.$fracPart"
}
