package id.my.gradien.cloud.nodes.detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.components.TrapGradienTopBar
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.nodes.detail.presentation.components.FanSpeedCard
import id.my.gradien.cloud.nodes.detail.presentation.components.HistoricalChartCard
import id.my.gradien.cloud.nodes.detail.presentation.components.IonizerControlCard
import id.my.gradien.cloud.nodes.detail.presentation.components.MobileTelemetryCard
import id.my.gradien.cloud.nodes.detail.presentation.components.NodeHeader
import id.my.gradien.cloud.nodes.detail.presentation.components.PowerControlCard
import id.my.gradien.cloud.nodes.detail.presentation.components.PurificationControlCard
import id.my.gradien.cloud.nodes.detail.presentation.components.SamplingTimeCard
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.device_controls_title
import trapgradienmobile.composeapp.generated.resources.status_offline
import trapgradienmobile.composeapp.generated.resources.status_online

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeDetailScreen(
    state: NodeDetailState,
    onEvent: (NodeDetailEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TrapGradienTopBar(
                onAlertClick = { /* TODO */ }
            )
        }
    ) {
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { /* TODO: Refresh */ },
            modifier = modifier.fillMaxSize()
        ) {
            Surface(
                modifier = modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = it.calculateTopPadding() + 16.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            NodeHeader(
                                title = state.nodeName,
                                subtitle = "${state.location} • ${if (state.isOnline) stringResource(Res.string.status_online) else stringResource(Res.string.status_offline)}",
                                badgeText = state.statusBadge,
                                onBackClick = {
                                    onNavigateBack()
                                }
                            )
                        }

                        // AirGradien specific telemetry
                        if (state.nodeType == "AirGradien") {
                            item {
                                MobileTelemetryCard(
                                    battery = state.battery,
                                    latitude = state.latitude,
                                    longitude = state.longitude,
                                    altitude = state.altitude
                                )
                            }
                        }

                        // Historical Chart Cards for each field
                        state.fieldsConfig.forEach { (fieldKey, config) ->
                            item(key = fieldKey) {
                                val currentValue = state.latestFields[fieldKey]?.toFloatOrNull() ?: 0f
                                val history = state.sensorHistories[fieldKey] ?: emptyList()

                                HistoricalChartCard(
                                    currentValue = currentValue,
                                    fieldConfig = config,
                                    sensorHistory = history,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }

                        // Section Header: Device Controls (only if buttons exist)
                        if (state.buttons.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(Res.string.device_controls_title),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            // Identify available controls
                            val hasPower = state.buttons.any { it.command == "POWER_ON" }
                            val hasPuri = state.buttons.any { it.command == "PURI_ON" }
                            val hasIon = state.buttons.any { it.command == "ION_ON" }
                            val fanButton = state.buttons.find { it.command == "FAN_SPEED" }
                            val sampButton = state.buttons.find { it.command == "SAMP_TIME" }

                            // Group toggles (Power, Puri, Ion)
                            val toggles = mutableListOf<@Composable (Modifier) -> Unit>()
                            if (hasPower) {
                                toggles.add { modifier ->
                                    PowerControlCard(
                                        isPowerOn = state.isPowerOn,
                                        onPowerToggle = { onEvent(NodeDetailEvent.OnPowerToggled(it)) },
                                        modifier = modifier
                                    )
                                }
                            }
                            if (hasPuri) {
                                toggles.add { modifier ->
                                    PurificationControlCard(
                                        isPurificationOn = state.isPurificationOn,
                                        statusLevel = state.latestFields["field1"]?.toIntOrNull() ?: 0,
                                        onPurificationToggle = { onEvent(NodeDetailEvent.OnPurificationToggled(it)) },
                                        modifier = modifier
                                    )
                                }
                            }
                            if (hasIon) {
                                toggles.add { modifier ->
                                    IonizerControlCard(
                                        isIonizerOn = state.isIonizerOn,
                                        onIonizerToggle = { onEvent(NodeDetailEvent.OnIonizerToggled(it)) },
                                        modifier = modifier
                                    )
                                }
                            }

                            // Render toggles in pairs (Rows)
                            toggles.chunked(2).forEach { pair ->
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        pair.forEach { toggle ->
                                            toggle(Modifier.weight(1f))
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            // Fan Speed Control
                            if (fanButton != null) {
                                item {
                                    FanSpeedCard(
                                        currentSpeed = state.fanSpeed,
                                        onSpeedChange = { onEvent(NodeDetailEvent.OnFanSpeedChanged(it)) }
                                    )
                                }
                            }

                            // Sampling Time Control
                            if (sampButton != null) {
                                item {
                                    SamplingTimeCard(
                                        currentSeconds = state.samplingTime,
                                        onSecondsChange = { onEvent(NodeDetailEvent.OnSamplingTimeChanged(it)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun NodeDetailScreenPreview() {
    AppTheme {
        NodeDetailScreen(
            state = NodeDetailState(),
            onEvent = {},
            onNavigateBack = {}
        )
    }
}
