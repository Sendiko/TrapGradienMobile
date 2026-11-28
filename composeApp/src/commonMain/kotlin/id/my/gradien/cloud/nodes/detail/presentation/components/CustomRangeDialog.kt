package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.apply_button
import trapgradienmobile.composeapp.generated.resources.cancel_button
import trapgradienmobile.composeapp.generated.resources.custom_range_subtitle
import trapgradienmobile.composeapp.generated.resources.custom_range_title
import trapgradienmobile.composeapp.generated.resources.end_label
import trapgradienmobile.composeapp.generated.resources.invalid_range_error
import trapgradienmobile.composeapp.generated.resources.ok_button
import trapgradienmobile.composeapp.generated.resources.select_end_date
import trapgradienmobile.composeapp.generated.resources.select_end_time
import trapgradienmobile.composeapp.generated.resources.select_start_date
import trapgradienmobile.composeapp.generated.resources.select_start_time
import trapgradienmobile.composeapp.generated.resources.start_label

private enum class PickerTarget {
    START_DATE,
    START_TIME,
    END_DATE,
    END_TIME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRangeDialog(
    initialStart: String,
    initialEnd: String,
    latestUpdatedUtc: String?,
    onDismiss: () -> Unit,
    onApply: (String, String) -> Unit
) {
    val anchorWib = remember(latestUpdatedUtc) {
        latestUpdatedUtc?.let(::parseUtcToWibDateTime) ?: WibPickerDateTime(2026, 11, 28, 21, 0)
    }
    var startWib by remember(initialStart, anchorWib) {
        mutableStateOf(
            parseUtcToWibDateTime(initialStart) ?: anchorWib.shiftHours(-24)
        )
    }
    var endWib by remember(initialEnd, anchorWib) {
        mutableStateOf(
            parseUtcToWibDateTime(initialEnd) ?: anchorWib
        )
    }
    var activePicker by remember { mutableStateOf<PickerTarget?>(null) }

    val isValidRange = startWib <= endWib

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(Res.string.custom_range_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(Res.string.custom_range_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateTimeRangeRow(
                    label = stringResource(Res.string.start_label),
                    dateTime = startWib,
                    onDateClick = { activePicker = PickerTarget.START_DATE },
                    onTimeClick = { activePicker = PickerTarget.START_TIME }
                )

                DateTimeRangeRow(
                    label = stringResource(Res.string.end_label),
                    dateTime = endWib,
                    onDateClick = { activePicker = PickerTarget.END_DATE },
                    onTimeClick = { activePicker = PickerTarget.END_TIME }
                )

                if (!isValidRange) {
                    Text(
                        text = stringResource(Res.string.invalid_range_error),
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusCritical
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        startWib.toUtcTimestampString(seconds = 0),
                        endWib.toUtcTimestampString(seconds = 59)
                    )
                },
                enabled = isValidRange,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(stringResource(Res.string.apply_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.cancel_button),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )

    when (activePicker) {
        PickerTarget.START_DATE, PickerTarget.END_DATE -> {
            val isStart = activePicker == PickerTarget.START_DATE
            val current = if (isStart) startWib else endWib
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = current.toEpochMillisUtcMidnight()
            )
            DatePickerDialog(
                onDismissRequest = { activePicker = null },
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val (y, m, d) = epochMillisToYearMonthDay(millis)
                                if (isStart) {
                                    startWib = startWib.copy(year = y, month = m, day = d)
                                } else {
                                    endWib = endWib.copy(year = y, month = m, day = d)
                                }
                            }
                            activePicker = null
                        }
                    ) {
                        Text(stringResource(Res.string.ok_button))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) {
                        Text(stringResource(Res.string.cancel_button))
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    title = {
                        Text(
                            text = stringResource(
                                if (isStart) Res.string.select_start_date else Res.string.select_end_date
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                        )
                    },
                    colors = DatePickerDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                        todayDateBorderColor = MaterialTheme.colorScheme.primary,
                        todayContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
        PickerTarget.START_TIME, PickerTarget.END_TIME -> {
            val isStart = activePicker == PickerTarget.START_TIME
            val current = if (isStart) startWib else endWib
            val timePickerState = rememberTimePickerState(
                initialHour = current.hour,
                initialMinute = current.minute,
                is24Hour = true
            )
            AlertDialog(
                onDismissRequest = { activePicker = null },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = stringResource(
                            if (isStart) Res.string.select_start_time else Res.string.select_end_time
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                text = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TimePicker(
                            state = timePickerState,
                            colors = TimePickerDefaults.colors(
                                selectorColor = MaterialTheme.colorScheme.primary,
                                timeSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                timeSelectorSelectedContentColor = MaterialTheme.colorScheme.primary,
                                timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (isStart) {
                                startWib = startWib.copy(
                                    hour = timePickerState.hour,
                                    minute = timePickerState.minute
                                )
                            } else {
                                endWib = endWib.copy(
                                    hour = timePickerState.hour,
                                    minute = timePickerState.minute
                                )
                            }
                            activePicker = null
                        }
                    ) {
                        Text(stringResource(Res.string.ok_button))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) {
                        Text(stringResource(Res.string.cancel_button))
                    }
                }
            )
        }
        null -> Unit
    }
}

@Composable
private fun DateTimeRangeRow(
    label: String,
    dateTime: WibPickerDateTime,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1.35f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onDateClick),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dateTime.formatDisplayDate(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onTimeClick),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dateTime.formatDisplayTime(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private data class WibPickerDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int
) : Comparable<WibPickerDateTime> {
    override fun compareTo(other: WibPickerDateTime): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day }, { it.hour }, { it.minute })
    }

    fun shiftHours(deltaHours: Int): WibPickerDateTime {
        var y = year
        var m = month
        var d = day
        var h = hour + deltaHours
        while (h >= 24) {
            h -= 24
            d += 1
            if (d > daysInMonthCalendar(y, m)) {
                d = 1
                m += 1
                if (m > 12) {
                    m = 1
                    y += 1
                }
            }
        }
        while (h < 0) {
            h += 24
            d -= 1
            if (d < 1) {
                m -= 1
                if (m < 1) {
                    m = 12
                    y -= 1
                }
                d = daysInMonthCalendar(y, m)
            }
        }
        return copy(year = y, month = m, day = d, hour = h)
    }

    fun toUtcTimestampString(seconds: Int): String {
        val utc = shiftHours(-7)
        val yStr = utc.year.toString().padStart(4, '0')
        val mStr = utc.month.toString().padStart(2, '0')
        val dStr = utc.day.toString().padStart(2, '0')
        val hStr = utc.hour.toString().padStart(2, '0')
        val minStr = utc.minute.toString().padStart(2, '0')
        val sStr = seconds.toString().padStart(2, '0')
        return "$yStr-$mStr-$dStr $hStr:$minStr:$sStr"
    }

    fun toEpochMillisUtcMidnight(): Long {
        val yAdj = year - (if (month <= 2) 1 else 0)
        val era = (if (yAdj >= 0) yAdj else yAdj - 399) / 400
        val yoe = yAdj - era * 400
        val doy = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        val daysSinceEpoch = era * 146097L + doe - 719468L
        return daysSinceEpoch * 86_400_000L
    }

    fun formatDisplayDate(): String {
        val monthName = when (month) {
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
            else -> month.toString()
        }
        return "$day $monthName $year"
    }

    fun formatDisplayTime(): String {
        val hh = hour.toString().padStart(2, '0')
        val mm = minute.toString().padStart(2, '0')
        return "$hh:$mm"
    }
}

private fun parseUtcToWibDateTime(utcTimestamp: String): WibPickerDateTime? {
    val parts = utcTimestamp.trim().split(" ")
    if (parts.size < 2) return null
    val dateParts = parts[0].split("-").mapNotNull { it.toIntOrNull() }
    val timeParts = parts[1].split(":").mapNotNull { it.toIntOrNull() }
    if (dateParts.size < 3 || timeParts.size < 2) return null
    return WibPickerDateTime(
        year = dateParts[0],
        month = dateParts[1],
        day = dateParts[2],
        hour = timeParts[0],
        minute = timeParts[1]
    ).shiftHours(7)
}

private fun epochMillisToYearMonthDay(millis: Long): Triple<Int, Int, Int> {
    val z = millis / 86_400_000L + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + (if (mp < 10L) 3L else -9L)
    val finalY = y + (if (m <= 2L) 1L else 0L)
    return Triple(finalY.toInt(), m.toInt(), d.toInt())
}

private fun daysInMonthCalendar(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
    else -> 30
}
