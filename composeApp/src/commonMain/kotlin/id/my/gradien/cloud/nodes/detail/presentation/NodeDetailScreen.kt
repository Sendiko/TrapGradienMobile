package id.my.gradien.cloud.nodes.detail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.Dimens
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import id.my.gradien.cloud.nodes.core.domain.models.Scale
import id.my.gradien.cloud.nodes.core.domain.models.Threshold
import id.my.gradien.cloud.nodes.detail.presentation.components.AirGradienMobilityCard
import id.my.gradien.cloud.nodes.detail.presentation.components.CustomRangeDialog
import id.my.gradien.cloud.nodes.detail.presentation.components.HeroStatusCard
import id.my.gradien.cloud.nodes.detail.presentation.components.NodeDetailTopBar
import id.my.gradien.cloud.nodes.detail.presentation.components.TelemetryMetricCard
import id.my.gradien.cloud.nodes.detail.presentation.components.TelemetryOverTimeCard
import id.my.gradien.cloud.nodes.detail.presentation.components.TrapGradienControlsSection
import id.my.gradien.cloud.nodes.detail.presentation.components.isAirGradienGpsField
import id.my.gradien.cloud.nodes.detail.presentation.components.resolveChartMetricName
import id.my.gradien.cloud.nodes.detail.presentation.components.resolveStatusColors
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.last_updated_wib
import trapgradienmobile.composeapp.generated.resources.metric_over_time
import trapgradienmobile.composeapp.generated.resources.sensor_telemetry_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeDetailScreen(
    state: NodeDetailState,
    onEvent: (NodeDetailEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomRangeDialog by remember { mutableStateOf(false) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(NodeDetailEvent.OnRefresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.isLoading && state.fieldsConfig.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    NodeDetailTopBar(
                        title = state.nodeName.ifBlank { "Node Detail" },
                        subtitle = if (state.nodeType.isNotBlank()) {
                            "${state.nodeType} • ${state.location}"
                        } else {
                            ""
                        },
                        onBackClick = onNavigateBack,
                        onRefreshClick = { onEvent(NodeDetailEvent.OnRefresh) },
                        modifier = Modifier
                            .padding(top = statusBarTop + 12.dp)
                            .padding(horizontal = Dimens.PageMargin)
                    )
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                val primaryFieldKey = if (state.fieldsConfig.containsKey("field1")) {
                    "field1"
                } else {
                    state.fieldsConfig.keys.firstOrNull() ?: "field1"
                }
                val primaryConfig = state.fieldsConfig[primaryFieldKey]
                val primaryValue = state.latestFields[primaryFieldKey]?.toFloatOrNull() ?: 0f

                val telemetryEntries = remember(state.fieldsConfig, state.isAirGradien) {
                    state.fieldsConfig.entries.filter { (key, config) ->
                        if (key == primaryFieldKey) return@filter false
                        if (state.isAirGradien && isAirGradienGpsField(key, config)) {
                            return@filter false
                        }
                        true
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = statusBarTop + 12.dp,
                        bottom = Dimens.GutterLg
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        NodeDetailTopBar(
                            title = state.nodeName.ifBlank { "Node Detail" },
                            subtitle = buildString {
                                append(state.nodeType.ifBlank { "TrapGradien" })
                                if (state.location.isNotBlank()) {
                                    append(" • ")
                                    append(state.location)
                                }
                            },
                            onBackClick = onNavigateBack,
                            onRefreshClick = { onEvent(NodeDetailEvent.OnRefresh) },
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }

                    item {
                        HeroStatusCard(
                            isAirGradien = state.isAirGradien,
                            config = primaryConfig,
                            value = primaryValue,
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }

                    if (telemetryEntries.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.PageMargin),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.sensor_telemetry_title),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                telemetryEntries.chunked(2).forEach { pair ->
                                    if (pair.size == 2) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            pair.forEach { (fieldKey, config) ->
                                                TelemetryMetricCard(
                                                    fieldKey = fieldKey,
                                                    config = config,
                                                    rawValue = state.latestFields[fieldKey],
                                                    isSelected = state.selectedFieldKey == fieldKey,
                                                    fullWidth = false,
                                                    onClick = {
                                                        val target = if (state.selectedFieldKey == fieldKey) {
                                                            primaryFieldKey
                                                        } else {
                                                            fieldKey
                                                        }
                                                        onEvent(NodeDetailEvent.OnFieldSelected(target))
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    } else {
                                        val (fieldKey, config) = pair.first()
                                        TelemetryMetricCard(
                                            fieldKey = fieldKey,
                                            config = config,
                                            rawValue = state.latestFields[fieldKey],
                                            isSelected = state.selectedFieldKey == fieldKey,
                                            fullWidth = true,
                                            onClick = {
                                                val target = if (state.selectedFieldKey == fieldKey) {
                                                    primaryFieldKey
                                                } else {
                                                    fieldKey
                                                }
                                                onEvent(NodeDetailEvent.OnFieldSelected(target))
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.isAirGradien && (state.latitude != null || state.longitude != null || state.altitude != null || state.groundSpeed != null)) {
                        item {
                            AirGradienMobilityCard(
                                latitude = state.latitude,
                                longitude = state.longitude,
                                altitude = state.altitude,
                                groundSpeed = state.groundSpeed,
                                modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                            )
                        }
                    }

                    item {
                        val chartFieldKey = if (state.fieldsConfig.containsKey(state.selectedFieldKey)) {
                            state.selectedFieldKey
                        } else {
                            primaryFieldKey
                        }
                        val chartConfig = state.fieldsConfig[chartFieldKey]
                        val chartHistory = state.sensorHistories[chartFieldKey].orEmpty()
                        val chartMetricName = resolveChartMetricName(
                            fieldKey = chartFieldKey,
                            config = chartConfig,
                            isAirGradien = state.isAirGradien
                        )
                        val activeDotColor = resolveStatusColors(
                            config = chartConfig,
                            value = state.latestFields[chartFieldKey]?.toFloatOrNull() ?: primaryValue
                        ).dotColor

                        TelemetryOverTimeCard(
                            title = stringResource(Res.string.metric_over_time, chartMetricName),
                            yAxisLabel = chartConfig?.yaxis?.ifBlank { chartMetricName } ?: chartMetricName,
                            minScale = chartConfig?.scale?.min?.toFloatOrNull() ?: 0f,
                            maxScale = chartConfig?.scale?.max?.toFloatOrNull()
                                ?: (chartHistory.maxOfOrNull { it.second } ?: 4f),
                            isDiscreteSteps = !state.isAirGradien && chartFieldKey == "field1",
                            selectedRange = state.selectedChartRange,
                            history = chartHistory,
                            endDotColor = activeDotColor,
                            onRangeSelect = { range ->
                                if (range == ChartRange.CUSTOM) {
                                    showCustomRangeDialog = true
                                } else {
                                    onEvent(NodeDetailEvent.OnChartRangeSelected(range))
                                }
                            },
                            modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                        )
                    }

                    if (!state.isAirGradien && state.buttons.isNotEmpty()) {
                        item {
                            TrapGradienControlsSection(
                                state = state,
                                onEvent = onEvent,
                                modifier = Modifier.padding(horizontal = Dimens.PageMargin)
                            )
                        }
                    }

                    state.lastUpdatedTimeWib?.let { wibTime ->
                        item {
                            Text(
                                text = stringResource(Res.string.last_updated_wib, wibTime),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.PageMargin)
                                    .padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomRangeDialog) {
        CustomRangeDialog(
            initialStart = state.customStartTime,
            initialEnd = state.customEndTime,
            latestUpdatedUtc = state.lastUpdatedUtc,
            onDismiss = { showCustomRangeDialog = false },
            onApply = { start, end ->
                showCustomRangeDialog = false
                onEvent(NodeDetailEvent.OnCustomRangeApplied(start, end))
            }
        )
    }
}

@Preview
@Composable
private fun NodeDetailScreenPreview() {
    AppTheme(darkTheme = false) {
        val trapConfig = mapOf(
            "field1" to NodeConfig(
                icon = "wind",
                scale = Scale("0", "4"),
                title = "Purification Status",
                xaxis = "Time",
                yaxis = "Purification Level",
                thresholds = listOf(
                    Threshold("0", "0", "check-circle", "#2ecc71", "No Purification"),
                    Threshold("1", "1", "leaf", "#1abc9c", "Ion Added"),
                    Threshold("2", "2", "sync", "#f1c40f", "Normal Purification"),
                    Threshold("3", "3", "spinner", "#e67e22", "Significant Purification"),
                    Threshold("4", "4", "fan", "#e74c3c", "Maximum Purification")
                )
            ),
            "field2" to NodeConfig("wind", Scale("0", "500"), "PM2.5", "Time", "µg/m³", emptyList()),
            "field3" to NodeConfig("leaf", Scale("0", "600"), "PM10", "Time", "µg/m³", emptyList()),
            "field4" to NodeConfig("fan", Scale("0", "5000"), "VOC", "Time", "µg/m³", emptyList()),
            "field5" to NodeConfig("cloud", Scale("0", "10000"), "CO2", "Time", "ppm", emptyList()),
            "field6" to NodeConfig("temp", Scale("-20", "50"), "Temperature", "Time", "°C", emptyList()),
            "field7" to NodeConfig("drop", Scale("0", "100"), "Humidity", "Time", "%", emptyList()),
            "field8" to NodeConfig("battery", Scale("0", "100"), "Aux Sensor", "Time", "", emptyList())
        )

        NodeDetailScreen(
            state = NodeDetailState(
                nodeId = "b30c7928",
                nodeKey = "fe2a6b06",
                nodeName = "Lab P320",
                nodeType = "TrapGradien",
                location = "TelU Cluster",
                selectedFieldKey = "field1",
                fieldsConfig = trapConfig,
                latestFields = mapOf(
                    "field1" to "2",
                    "field2" to "15",
                    "field3" to "11",
                    "field4" to "5",
                    "field5" to "700",
                    "field6" to "20",
                    "field7" to "50"
                ),
                sensorHistories = mapOf(
                    "field1" to listOf(
                        "10:00" to 1f,
                        "10:30" to 1f,
                        "11:15" to 2f,
                        "12:00" to 2f,
                        "12:45" to 3f,
                        "13:20" to 2f,
                        "14:06" to 2f
                    )
                ),
                lastUpdatedTimeWib = "14:06"
            ),
            onEvent = {},
            onNavigateBack = {}
        )
    }
}
