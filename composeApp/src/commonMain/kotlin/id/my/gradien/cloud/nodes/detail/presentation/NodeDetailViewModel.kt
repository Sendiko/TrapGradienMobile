package id.my.gradien.cloud.nodes.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.core.network.utils.onError
import id.my.gradien.cloud.core.network.utils.onSuccess
import id.my.gradien.cloud.core.session.SessionManager
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.utils.asUiText
import id.my.gradien.cloud.nodes.core.domain.NodeRepository
import id.my.gradien.cloud.nodes.core.domain.models.SensorData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NodeDetailViewModel(
    private val sessionManager: SessionManager,
    private val nodeRepository: NodeRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NodeDetailState())
    val state: StateFlow<NodeDetailState> = _state.asStateFlow()

    fun initNode(id: String, key: String) {
        _state.update { it.copy(nodeId = id, nodeKey = key) }
        loadNodeDetail(id, key)
    }

    fun onEvent(event: NodeDetailEvent) {
        when (event) {
            is NodeDetailEvent.OnTimeRangeSelected -> _state.update { it.copy(selectedTimeRange = event.timeRange) }
            is NodeDetailEvent.OnFieldSelected -> {
                _state.update { it.copy(selectedFieldKey = event.fieldKey) }
            }
            is NodeDetailEvent.OnPurificationToggled -> {
                _state.update { it.copy(isPurificationOn = event.isOn) }
                sendCommand(if (event.isOn) "PURI_ON" else "PURI_OFF")
            }
            is NodeDetailEvent.OnIonizerToggled -> {
                _state.update { it.copy(isIonizerOn = event.isOn) }
                sendCommand(if (event.isOn) "ION_ON" else "ION_OFF")
            }
            is NodeDetailEvent.OnPowerToggled -> {
                _state.update { it.copy(isPowerOn = event.isOn) }
                sendCommand(if (event.isOn) "POWER_ON" else "POWER_OFF")
            }
            is NodeDetailEvent.OnFanSpeedChanged -> {
                _state.update { it.copy(fanSpeed = event.speed) }
                sendCommand("FAN_SPEED=${event.speed}")
            }
            is NodeDetailEvent.OnSamplingTimeChanged -> {
                _state.update { it.copy(samplingTime = event.seconds) }
                sendCommand("SAMP_TIME=${event.seconds}")
            }
        }
    }

    private fun sendCommand(command: String) {
        viewModelScope.launch {
            val email = sessionManager.email.first()
            val password = sessionManager.password.first()
            val nodeId = _state.value.nodeId
            
            if (email != null && password != null && nodeId.isNotEmpty()) {
                nodeRepository.sendCommand(email, password, nodeId, command)
                    .onSuccess {
                        SnackbarManager.showSnackbar("Command sent: $command")
                    }
                    .onError { error ->
                        SnackbarManager.showSnackbar("Failed to send command: ${error.asUiText().asString()}")
                    }
            }
        }
    }

    private var lastSensorDataList: List<SensorData> = emptyList()

    private fun refreshSensorHistory() {
        val histories = _state.value.fieldsConfig.keys.associateWith { fieldKey ->
            lastSensorDataList.map { data ->
                data.createdAt.takeLast(8) to (data.fields[fieldKey]?.toFloatOrNull() ?: 0f)
            }.reversed()
        }
        _state.update { it.copy(sensorHistories = histories) }
    }

    private fun loadNodeDetail(id: String, key: String) {
        viewModelScope.launch {
            combine(
                sessionManager.email,
                sessionManager.password
            ) { email, password ->
                email to password
            }.collectLatest { (email, password) ->
                if (email != null && password != null) {
                    _state.update { it.copy(isLoading = true) }
                    nodeRepository.getNodeDetails(email, password, id)
                        .onSuccess { node ->
                            node.buttons.forEach { button ->
                                println("[BUTTONS] Buttons for ${node.name} is $button")
                            }
                            _state.update {
                                it.copy(
                                    nodeName = node.name,
                                    nodeType = node.type,
                                    location = "${node.type} Unit",
                                    fieldsConfig = node.config,
                                    buttons = node.buttons,
                                    selectedFieldKey = if (node.type == "AirGradien") "field2" else "field3",
                                    isLoading = false
                                )
                            }
                        }
                        .onError { error ->
                            _state.update { it.copy(isLoading = false, error = error.asUiText().toString()) }
                            viewModelScope.launch {
                                SnackbarManager.showSnackbar(error.asUiText().asString())
                            }
                        }
                    
                    nodeRepository.getSensorData(id, key, limit = 20)
                        .onSuccess { sensorDataList ->
                            lastSensorDataList = sensorDataList
                            if (sensorDataList.isNotEmpty()) {
                                val latest = sensorDataList.first()
                                val nodeType = _state.value.nodeType

                                if (nodeType == "AirGradien") {
                                    val pm25 = latest.fields["field2"]?.toFloatOrNull() ?: 0f
                                    val battery = latest.fields["field8"]
                                    val longitude = latest.fields["field9"]?.toDoubleOrNull()
                                    val latitude = latest.fields["field10"]?.toDoubleOrNull()
                                    val altitude = latest.fields["field11"]?.toDoubleOrNull()

                                    _state.update {
                                        it.copy(
                                            currentPm25 = pm25,
                                            latestFields = latest.fields,
                                            battery = battery,
                                            longitude = longitude,
                                            latitude = latitude,
                                            altitude = altitude,
                                            isLoading = false
                                        )
                                    }
                                } else {
                                    // TrapGradien
                                    val pm25 = latest.fields["field3"]?.toFloatOrNull() ?: 0f
                                    val purificationStatus = latest.fields["field1"]?.toIntOrNull() ?: 0

                                    _state.update {
                                        it.copy(
                                            currentPm25 = pm25,
                                            latestFields = latest.fields,
                                            isPurificationOn = purificationStatus > 0,
                                            // Ionizer status heuristic for TrapGradien
                                            isIonizerOn = latest.fields["field2"] == "1" || latest.fields["field1"] == "1",
                                            isLoading = false
                                        )
                                    }
                                }
                                refreshSensorHistory()
                            }
                        }
                        .onError { error ->
                            viewModelScope.launch {
                                SnackbarManager.showSnackbar(error.asUiText().asString())
                            }
                        }
                }
            }
        }
    }
}
