package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.control.DeconDeviceControl
import com.curissystem.curishmi.model.ChamberDevice
import com.curissystem.curishmi.model.ChamberRegistrationRequest
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.DeviceProceadure
import com.curissystem.curishmi.model.EnclosureInstructions
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.LoginModel
import com.curissystem.curishmi.network.DeviceApiService
import com.curissystem.curishmi.network.IntegrationConfigApiService
import com.curissystem.curishmi.services.FunctionUpdateSettingsService
import com.curissystem.curishmi.services.PinSettingsService
import com.curissystem.curishmi.util.DebugAgentLog
import com.curissystem.curishmi.util.decodeChamberFromEncoded
import com.curissystem.curishmi.util.sha256Hex
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeconUiState(
    val devices: List<ChamberDevice> = emptyList(),
    val deviceStates: List<DeviceControlState> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

@HiltViewModel
class DeconViewModel @Inject constructor(
    private val globalData: GlobalData,
    private val functionUpdateSettings: FunctionUpdateSettingsService,
    private val pinSettings: PinSettingsService
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeconUiState())
    val uiState: StateFlow<DeconUiState> = _uiState.asStateFlow()

    private val deviceControls = mutableListOf<DeconDeviceControl>()
    private val pendingUpdatePackets = mutableMapOf<Int, String>()
    private val serviceLogin = LoginModel(
        username = "trinity",
        password = "vY95bApDv!4zXLP",
        rememberMe = false
    )
    private val gson = Gson()

    init {
        observeInitState()
    }

    private fun observeInitState() {
        viewModelScope.launch {
            globalData.initState.collectLatest { initState ->
                // #region agent log
                val stateStr = when (initState) { is GlobalData.InitState.Ready -> "Ready"; is GlobalData.InitState.Error -> "Error"; is GlobalData.InitState.Loading -> "Loading"; else -> "Idle" }
                DebugAgentLog.log("DeconViewModel.kt:observeInitState", "initState_received", mapOf("initState" to stateStr), "H1,H4")
                // #endregion
                when (initState) {
                    is GlobalData.InitState.Ready -> setupDevices()
                    is GlobalData.InitState.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = initState.message)
                    }
                    else -> {}
                }
            }
        }
    }

    private fun setupDevices() {
        val devices = globalData.devices
        // #region agent log
        DebugAgentLog.log("DeconViewModel.kt:setupDevices", "setupDevices_called", mapOf("devicesSize" to devices.size), "H1,H2")
        // #endregion
        _uiState.update { it.copy(devices = devices, isLoading = false) }

        deviceControls.forEach { it.dispose() }
        deviceControls.clear()

        devices.forEach { device ->
            val ctrl = DeconDeviceControl(device, globalData)
            deviceControls.add(ctrl)
            ctrl.start()

            viewModelScope.launch {
                ctrl.state.collectLatest { state ->
                    val idx = deviceControls.indexOf(ctrl)
                    if (idx >= 0) {
                        val current = _uiState.value.deviceStates.toMutableList()
                        while (current.size <= idx) current.add(DeviceControlState())
                        current[idx] = state
                        _uiState.update { it.copy(deviceStates = current) }
                    }
                }
            }
        }
    }

    fun startRun(deviceIndex: Int, enclosureIndex: Int, recipeIndex: Int, userId: Int) {
        viewModelScope.launch {
            deviceControls.getOrNull(deviceIndex)?.startRun(enclosureIndex, recipeIndex, userId)
        }
    }

    fun requestAbort(deviceIndex: Int) {
        viewModelScope.launch {
            deviceControls.getOrNull(deviceIndex)?.requestAbort()
        }
    }

    fun requestReset(deviceIndex: Int) {
        viewModelScope.launch {
            deviceControls.getOrNull(deviceIndex)?.requestReset()
        }
    }

    fun clearAbort(deviceIndex: Int) {
        viewModelScope.launch {
            deviceControls.getOrNull(deviceIndex)?.clearAbort()
        }
    }

    fun runUtilityFunction(deviceIndex: Int, function: DeviceProceadure) {
        viewModelScope.launch {
            deviceControls.getOrNull(deviceIndex)?.runCustomFunction(function.functionCode)
            _uiState.update { it.copy(statusMessage = "Running utility: ${function.name}") }
        }
    }

    fun checkDeviceUpdates(deviceIndex: Int) {
        viewModelScope.launch {
            try {
                val control = deviceControls.getOrNull(deviceIndex)
                val state = _uiState.value.deviceStates.getOrNull(deviceIndex)
                if (control == null || state == null) {
                    _uiState.update { it.copy(statusMessage = "Unable to locate device control") }
                    return@launch
                }

                val resolvedGuid = resolveGuid()
                if (resolvedGuid.isBlank()) {
                    _uiState.update { it.copy(statusMessage = "GUID is empty, cannot check for updates") }
                    return@launch
                }

                val token = IntegrationConfigApiService.create().login(serviceLogin).body()?.token
                if (token.isNullOrBlank()) {
                    _uiState.update { it.copy(statusMessage = "Unable to authenticate with config server") }
                    return@launch
                }

                val api = IntegrationConfigApiService.create(token)
                var chamberResp = api.getChamberByGuid(resolvedGuid)
                if (!chamberResp.isSuccessful) {
                    api.createChamber(ChamberRegistrationRequest(guid = resolvedGuid))
                    chamberResp = api.getChamberByGuid(resolvedGuid)
                }

                val latest = api.getLatestChamberConfig(resolvedGuid).body()
                if (latest == null || latest.configEncodedString.isBlank()) {
                    _uiState.update { it.copy(statusMessage = "No update configuration found for GUID") }
                    return@launch
                }
                val expectedHash = latest.hashValue.lowercase()
                val actualHash = sha256Hex(latest.configEncodedString)
                if (expectedHash.isNotBlank() && expectedHash != actualHash) {
                    _uiState.update { it.copy(statusMessage = "Update config hash validation failed") }
                    return@launch
                }

                pendingUpdatePackets[deviceIndex] = mapOf(
                    "ConfigEncodedString" to latest.configEncodedString,
                    "HashValue" to latest.hashValue,
                    "Revision" to latest.revision
                ).let { gson.toJson(it) }

                val availableRevision = latest.revision
                val currentRevision = state.revision
                _uiState.update {
                    it.copy(
                        statusMessage = if (availableRevision > currentRevision) {
                            "Update available: $currentRevision -> $availableRevision"
                        } else {
                            "No update available (current revision $currentRevision)"
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusMessage = "Check update failed: ${e.message}") }
            }
        }
    }

    fun updateDevice(deviceIndex: Int) {
        viewModelScope.launch {
            try {
                val device = _uiState.value.devices.getOrNull(deviceIndex)
                if (device == null) {
                    _uiState.update { it.copy(statusMessage = "No device selected for update") }
                    return@launch
                }
                val packet = pendingUpdatePackets[deviceIndex]
                if (packet.isNullOrBlank()) {
                    _uiState.update { it.copy(statusMessage = "No checked update packet available. Run check first.") }
                    return@launch
                }

                val payload = packet.toRequestBody("application/json".toMediaType())
                val response = DeviceApiService.create(device.tcpIpAddress).updateConfig(payload)
                _uiState.update {
                    it.copy(
                        statusMessage = if (response.isSuccessful) {
                            "Device update sent, please wait about 1 minute for reconnect."
                        } else {
                            "Update command not received (HTTP ${response.code()})"
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusMessage = "Device update failed: ${e.message}") }
            }
        }
    }

    fun pullFunctions(deviceIndex: Int) {
        viewModelScope.launch {
            try {
                val resolvedGuid = resolveGuid()
                if (resolvedGuid.isBlank()) {
                    _uiState.update { it.copy(statusMessage = "GUID is empty, cannot pull functions") }
                    return@launch
                }
                val token = IntegrationConfigApiService.create().login(serviceLogin).body()?.token
                if (token.isNullOrBlank()) {
                    _uiState.update { it.copy(statusMessage = "Unable to authenticate with config server") }
                    return@launch
                }
                val api = IntegrationConfigApiService.create(token)
                val latest = api.getLatestChamberConfig(resolvedGuid).body()
                if (latest == null || latest.configEncodedString.isBlank()) {
                    _uiState.update { it.copy(statusMessage = "No config found for GUID") }
                    return@launch
                }
                val expectedHash = latest.hashValue.lowercase()
                val actualHash = sha256Hex(latest.configEncodedString)
                if (expectedHash.isNotBlank() && expectedHash != actualHash) {
                    _uiState.update { it.copy(statusMessage = "Function config hash validation failed") }
                    return@launch
                }
                val chamber = decodeChamberFromEncoded(latest.configEncodedString)
                if (chamber == null) {
                    _uiState.update { it.copy(statusMessage = "Unable to decode function configuration") }
                    return@launch
                }
                globalData.updateConfiguration(chamber, targetGuid = resolvedGuid)
                setupDevices()
                _uiState.update { it.copy(statusMessage = "Functions updated from server configuration") }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusMessage = "Function update failed: ${e.message}") }
            }
        }
    }

    private fun resolveGuid(): String {
        val manualEnabled = functionUpdateSettings.useManualGuid
        val manualGuid = functionUpdateSettings.manualGuid.trim()
        return if (manualEnabled) manualGuid else globalData.guid
    }

    fun getEnclosureInstructions(enclosureIndex: Int): EnclosureInstructions? =
        globalData.enclosureInstructions.getOrNull(enclosureIndex)

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun bypassPinsEnabled(): Boolean = pinSettings.bypassPins

    fun verifyAdminPin(pin: String): Boolean =
        globalData.hmiUsers.any { it.admin && !it.isHidden && it.pin == pin }

    override fun onCleared() {
        super.onCleared()
        deviceControls.forEach { it.dispose() }
    }
}
