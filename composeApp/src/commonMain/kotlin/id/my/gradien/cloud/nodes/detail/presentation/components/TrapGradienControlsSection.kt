package id.my.gradien.cloud.nodes.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.nodes.detail.presentation.NodeDetailEvent
import id.my.gradien.cloud.nodes.detail.presentation.NodeDetailState
import org.jetbrains.compose.resources.stringResource
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.device_controls_title

@Composable
fun TrapGradienControlsSection(
    state: NodeDetailState,
    onEvent: (NodeDetailEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.device_controls_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        val hasPower = state.buttons.any { it.command == "POWER_ON" }
        val hasPuri = state.buttons.any { it.command == "PURI_ON" }
        val hasIon = state.buttons.any { it.command == "ION_ON" }
        val fanButton = state.buttons.find { it.command == "FAN_SPEED" }
        val sampButton = state.buttons.find { it.command == "SAMP_TIME" }

        val toggles = buildList<@Composable (Modifier) -> Unit> {
            if (hasPower) {
                add { mod ->
                    PowerControlCard(
                        isPowerOn = state.isPowerOn,
                        onPowerToggle = { onEvent(NodeDetailEvent.OnPowerToggled(it)) },
                        modifier = mod
                    )
                }
            }
            if (hasPuri) {
                add { mod ->
                    PurificationControlCard(
                        isPurificationOn = state.isPurificationOn,
                        statusLevel = state.latestFields["field1"]?.toIntOrNull() ?: 0,
                        onPurificationToggle = { onEvent(NodeDetailEvent.OnPurificationToggled(it)) },
                        modifier = mod
                    )
                }
            }
            if (hasIon) {
                add { mod ->
                    IonizerControlCard(
                        isIonizerOn = state.isIonizerOn,
                        onIonizerToggle = { onEvent(NodeDetailEvent.OnIonizerToggled(it)) },
                        modifier = mod
                    )
                }
            }
        }

        toggles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { toggle -> toggle(Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        if (fanButton != null) {
            FanSpeedCard(
                currentSpeed = state.fanSpeed,
                onSpeedChange = { onEvent(NodeDetailEvent.OnFanSpeedChanged(it)) }
            )
        }

        if (sampButton != null) {
            SamplingTimeCard(
                currentSeconds = state.samplingTime,
                onSecondsChange = { onEvent(NodeDetailEvent.OnSamplingTimeChanged(it)) }
            )
        }
    }
}
