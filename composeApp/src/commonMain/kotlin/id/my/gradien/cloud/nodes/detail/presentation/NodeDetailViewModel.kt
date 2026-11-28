package id.my.gradien.cloud.nodes.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.core.network.utils.onError
import id.my.gradien.cloud.core.network.utils.onSuccess
import id.my.gradien.cloud.core.session.SessionManager
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.utils.asUiText
import id.my.gradien.cloud.nodes.core.domain.NodeRepository
import id.my.gradien.cloud.nodes.core.domain.models.Node
import id.my.gradien.cloud.nodes.core.domain.models.NodeConfig
import id.my.gradien.cloud.nodes.core.domain.models.SensorData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NodeDetailViewModel(
    private val sessionManager: SessionManager,
    private val nodeRepository: NodeRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NodeDetailState())
    val state: StateFlow<NodeDetailState> = _state.asStateFlow()

    private var lastSensorDataList: List<SensorData> = emptyList()
    private var latestUtcTimestamp: String? = null

    fun initNode(id: String, key: String) {
        _state.update { it.copy(nodeId = id, nodeKey = key) }
        loadNodeDetail(id, key)
    }

    fun onEvent(event: NodeDetailEvent) {
        when (event) {
            NodeDetailEvent.OnRefresh -> refresh()
            is NodeDetailEvent.OnTimeRangeSelected -> {
                _state.update { it.copy(selectedTimeRange = event.timeRange) }
            }
            is NodeDetailEvent.OnChartRangeSelected -> {
                _state.update { it.copy(selectedChartRange = event.chartRange) }
                if (event.chartRange != ChartRange.CUSTOM) {
                    fetchSensorDataForRange(event.chartRange)
                }
            }
            is NodeDetailEvent.OnCustomRangeApplied -> {
                _state.update {
                    it.copy(
                        selectedChartRange = ChartRange.CUSTOM,
                        customStartTime = event.start,
                        customEndTime = event.end
                    )
                }
                fetchSensorDataForRange(ChartRange.CUSTOM, event.start, event.end)
            }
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

    private fun refresh() {
        val id = _state.value.nodeId
        val key = _state.value.nodeKey
        if (id.isBlank() || key.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }
            val email = sessionManager.email.first()
            val password = sessionManager.password.first()
            if (email != null && password != null) {
                nodeRepository.getNodeDetails(email, password, id)
                    .onSuccess { applyNodeDetails(it) }
                    .onError { error ->
                        SnackbarManager.showSnackbar(error.asUiText().asString())
                    }
            }
            fetchSensorDataInternal(
                id = id,
                key = key,
                range = _state.value.selectedChartRange,
                customStart = _state.value.customStartTime,
                customEnd = _state.value.customEndTime
            )
            _state.update { it.copy(isRefreshing = false) }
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

    private fun fetchSensorDataForRange(
        range: ChartRange,
        customStart: String = _state.value.customStartTime,
        customEnd: String = _state.value.customEndTime
    ) {
        val id = _state.value.nodeId
        val key = _state.value.nodeKey
        if (id.isBlank() || key.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }
            fetchSensorDataInternal(id, key, range, customStart, customEnd)
            _state.update { it.copy(isRefreshing = false) }
        }
    }

    private suspend fun fetchSensorDataInternal(
        id: String,
        key: String,
        range: ChartRange,
        customStart: String,
        customEnd: String
    ) {
        val result = when (range) {
            ChartRange.LAST_100 -> nodeRepository.getSensorData(id, key, limit = 100)
            ChartRange.LAST_24H -> {
                val endUtc = latestUtcTimestamp
                val startUtc = endUtc?.let { subtractHoursUtc(it, 24) }
                if (startUtc != null && endUtc != null) {
                    nodeRepository.getSensorData(id, key, start = startUtc, end = endUtc)
                } else {
                    nodeRepository.getSensorData(id, key, limit = 100)
                }
            }
            ChartRange.CUSTOM -> {
                if (customStart.isNotBlank() && customEnd.isNotBlank()) {
                    nodeRepository.getSensorData(id, key, start = customStart, end = customEnd)
                } else {
                    nodeRepository.getSensorData(id, key, limit = 100)
                }
            }
        }

        result
            .onSuccess { sensorDataList ->
                applySensorDataList(sensorDataList)
            }
            .onError { error ->
                _state.update { it.copy(isLoading = false) }
                SnackbarManager.showSnackbar(error.asUiText().asString())
            }
    }

    private fun refreshSensorHistory() {
        val histories = _state.value.fieldsConfig.keys.associateWith { fieldKey ->
            lastSensorDataList.mapNotNull { data ->
                val value = data.fields[fieldKey]?.toFloatOrNull() ?: return@mapNotNull null
                formatUtcToWibTime(data.createdAt) to value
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
                            applyNodeDetails(node)
                        }
                        .onError { error ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = error.asUiText().toString()
                                )
                            }
                            SnackbarManager.showSnackbar(error.asUiText().asString())
                        }

                    fetchSensorDataInternal(
                        id = id,
                        key = key,
                        range = _state.value.selectedChartRange,
                        customStart = _state.value.customStartTime,
                        customEnd = _state.value.customEndTime
                    )
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private fun applyNodeDetails(node: Node) {
        val sortedConfig = sortFieldsConfig(node.config)
        val isAirGradien = node.type.equals("AirGradien", ignoreCase = true) ||
            (node.buttons.isEmpty() && sortedConfig.keys.any {
                it in setOf("field9", "field10", "field11", "field12")
            })
        val defaultFieldKey = when {
            sortedConfig.containsKey("field1") -> "field1"
            sortedConfig.isNotEmpty() -> sortedConfig.keys.first()
            else -> if (isAirGradien) "field2" else "field3"
        }
        val defaultSamp = node.buttons
            .find { it.command == "SAMP_TIME" }
            ?.defaultValue
            ?.toIntOrNull()
            ?: _state.value.samplingTime

        val resolvedType = node.type.ifBlank {
            if (isAirGradien) "AirGradien" else "TrapGradien"
        }

        _state.update {
            it.copy(
                nodeName = node.name,
                nodeType = resolvedType,
                location = if (isAirGradien) "Mobile Telemetry" else "Stationary Cluster",
                fieldsConfig = sortedConfig,
                buttons = node.buttons,
                selectedFieldKey = if (it.selectedFieldKey in sortedConfig) it.selectedFieldKey else defaultFieldKey,
                samplingTime = defaultSamp,
                isOnline = node.issues.none { issue ->
                    issue.status.equals("Unresolved", ignoreCase = true)
                }
            )
        }
    }

    private fun applySensorDataList(sensorDataList: List<SensorData>) {
        lastSensorDataList = sensorDataList
        if (sensorDataList.isEmpty()) {
            _state.update {
                it.copy(
                    sensorHistories = emptyMap(),
                    isLoading = false
                )
            }
            return
        }

        val latest = sensorDataList.first()
        latestUtcTimestamp = latest.createdAt
        val isAirGradien = _state.value.isAirGradien
        val wibTime = formatUtcToWibTime(latest.createdAt)

        if (isAirGradien) {
            val fieldsConfig = _state.value.fieldsConfig
            val batteryKey = findFieldKeyByTitle(fieldsConfig, "battery") ?: "field8"
            val lonKey = findFieldKeyByTitle(fieldsConfig, "longitude") ?: "field9"
            val latKey = findFieldKeyByTitle(fieldsConfig, "latitude") ?: "field10"
            val altKey = findFieldKeyByTitle(fieldsConfig, "altitude") ?: "field11"
            val speedKey = findFieldKeyByTitle(fieldsConfig, "speed") ?: "field12"

            val pm25 = latest.fields["field2"]?.toFloatOrNull() ?: 0f
            val battery = latest.fields[batteryKey]
            val longitude = latest.fields[lonKey]?.toDoubleOrNull()
            val latitude = latest.fields[latKey]?.toDoubleOrNull()
            val altitude = latest.fields[altKey]?.toDoubleOrNull()
            val groundSpeed = latest.fields[speedKey]?.toDoubleOrNull()

            _state.update {
                it.copy(
                    currentPm25 = pm25,
                    latestFields = latest.fields,
                    lastUpdatedTimeWib = wibTime,
                    lastUpdatedUtc = latest.createdAt,
                    battery = battery,
                    longitude = longitude,
                    latitude = latitude,
                    altitude = altitude,
                    groundSpeed = groundSpeed,
                    isOnline = true,
                    isLoading = false
                )
            }
        } else {
            val pm25 = latest.fields["field3"]?.toFloatOrNull() ?: 0f
            val purificationStatus = latest.fields["field1"]?.toIntOrNull() ?: 0

            _state.update {
                it.copy(
                    currentPm25 = pm25,
                    latestFields = latest.fields,
                    lastUpdatedTimeWib = wibTime,
                    lastUpdatedUtc = latest.createdAt,
                    isPurificationOn = purificationStatus > 0,
                    isIonizerOn = purificationStatus == 1,
                    isOnline = true,
                    isLoading = false
                )
            }
        }
        refreshSensorHistory()
    }

    private fun sortFieldsConfig(config: Map<String, NodeConfig>): Map<String, NodeConfig> {
        return config.entries
            .sortedBy { entry ->
                entry.key.removePrefix("field").toIntOrNull() ?: Int.MAX_VALUE
            }
            .associate { it.key to it.value }
    }

    private fun findFieldKeyByTitle(config: Map<String, NodeConfig>, keyword: String): String? {
        return config.entries.firstOrNull {
            it.value.title.contains(keyword, ignoreCase = true)
        }?.key
    }

    private fun formatUtcToWibTime(createdAt: String): String {
        val parts = createdAt.trim().split(" ")
        if (parts.size < 2) return createdAt.takeLast(5)
        val timeParts = parts[1].split(":")
        if (timeParts.size < 2) return createdAt.takeLast(5)
        val utcHour = timeParts[0].toIntOrNull() ?: return createdAt.takeLast(5)
        val minute = timeParts[1].toIntOrNull() ?: return createdAt.takeLast(5)
        val wibHour = (utcHour + 7) % 24
        return "${wibHour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }

    private fun subtractHoursUtc(timestamp: String, hours: Int): String? {
        val parts = timestamp.trim().split(" ")
        if (parts.size != 2) return null
        val dateParts = parts[0].split("-").mapNotNull { it.toIntOrNull() }
        val timeParts = parts[1].split(":").mapNotNull { it.toIntOrNull() }
        if (dateParts.size != 3 || timeParts.size != 3) return null

        var year = dateParts[0]
        var month = dateParts[1]
        var day = dateParts[2]
        var hour = timeParts[0] - hours
        val minute = timeParts[1]
        val second = timeParts[2]

        while (hour < 0) {
            hour += 24
            day -= 1
            if (day < 1) {
                month -= 1
                if (month < 1) {
                    month = 12
                    year -= 1
                }
                day = daysInMonth(year, month)
            }
        }

        val y = year.toString().padStart(4, '0')
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        val h = hour.toString().padStart(2, '0')
        val min = minute.toString().padStart(2, '0')
        val s = second.toString().padStart(2, '0')
        return "$y-$m-$d $h:$min:$s"
    }

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        else -> 30
    }
}
