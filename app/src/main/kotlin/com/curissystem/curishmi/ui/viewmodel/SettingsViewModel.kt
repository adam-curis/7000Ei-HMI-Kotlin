package com.curissystem.curishmi.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.network.DeviceApiService
import com.curissystem.curishmi.services.FunctionUpdateSettingsService
import com.curissystem.curishmi.services.PinSettingsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val useLocalSource: Boolean = false,
    val useManualGuid: Boolean = false,
    val manualGuid: String = "",
    val bypassPins: Boolean = false,
    val isUpdating: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val currentGuid: String = "",
    val deviceIp: String = ""
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val globalData: GlobalData,
    private val functionUpdateSettings: FunctionUpdateSettingsService,
    private val pinSettings: PinSettingsService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                useLocalSource = functionUpdateSettings.useLocalSource,
                useManualGuid = functionUpdateSettings.useManualGuid,
                manualGuid = functionUpdateSettings.manualGuid,
                bypassPins = pinSettings.bypassPins,
                currentGuid = globalData.guid,
                deviceIp = globalData.getFirstDevice()?.tcpIpAddress ?: ""
            )
        }
    }

    fun setUseLocalSource(value: Boolean) {
        functionUpdateSettings.useLocalSource = value
        _uiState.update { it.copy(useLocalSource = value) }
    }

    fun setUseManualGuid(value: Boolean) {
        functionUpdateSettings.useManualGuid = value
        _uiState.update { it.copy(useManualGuid = value) }
    }

    fun setManualGuid(value: String) {
        functionUpdateSettings.manualGuid = value
        _uiState.update { it.copy(manualGuid = value) }
    }

    fun setBypassPins(value: Boolean) {
        pinSettings.bypassPins = value
        _uiState.update { it.copy(bypassPins = value) }
    }

    fun fetchConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, statusMessage = null, errorMessage = null) }
            try {
                val device = globalData.getFirstDevice()
                if (device == null) {
                    _uiState.update { it.copy(isUpdating = false, errorMessage = "No device configured") }
                    return@launch
                }
                val api = DeviceApiService.create(device.tcpIpAddress)
                val resp = api.getConfig()
                if (resp.isSuccessful) {
                    resp.body()?.let { chamber ->
                        globalData.updateConfiguration(chamber)
                        _uiState.update { it.copy(isUpdating = false, statusMessage = "Configuration updated successfully") }
                    }
                } else {
                    _uiState.update { it.copy(isUpdating = false, errorMessage = "Failed to fetch config: ${resp.code()}") }
                }
            } catch (e: Exception) {
                Log.e("SettingsVM", "fetchConfig error", e)
                _uiState.update { it.copy(isUpdating = false, errorMessage = e.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }
}

private suspend fun GlobalData.updateConfiguration(chamber: com.curissystem.curishmi.model.Chamber) {
    chamberConfig = chamber
    devices = chamber.devices
}
