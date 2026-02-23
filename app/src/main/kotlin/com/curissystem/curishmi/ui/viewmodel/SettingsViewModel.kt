package com.curissystem.curishmi.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.ChamberRegistrationRequest
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.LoginModel
import com.curissystem.curishmi.network.IntegrationConfigApiService
import com.curissystem.curishmi.services.FunctionUpdateSettingsService
import com.curissystem.curishmi.services.PinSettingsService
import com.curissystem.curishmi.util.decodeChamberFromEncoded
import com.curissystem.curishmi.util.sha256Hex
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
    private val serviceLogin = LoginModel(
        username = "trinity",
        password = "vY95bApDv!4zXLP",
        rememberMe = false
    )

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
                val useManualGuid = functionUpdateSettings.useManualGuid
                val manualGuid = functionUpdateSettings.manualGuid.trim()
                val resolvedGuid = if (useManualGuid) manualGuid else globalData.guid

                if (resolvedGuid.isBlank()) {
                    _uiState.update { it.copy(isUpdating = false, errorMessage = "GUID is empty") }
                    return@launch
                }

                if (functionUpdateSettings.useLocalSource) {
                    _uiState.update {
                        it.copy(
                            isUpdating = false,
                            errorMessage = "Local source update is not available in Android build"
                        )
                    }
                    return@launch
                }

                val loginApi = IntegrationConfigApiService.create()
                val loginResponse = loginApi.login(serviceLogin)
                val responseToken = loginResponse.body()?.token
                if (!loginResponse.isSuccessful || responseToken.isNullOrBlank()) {
                    _uiState.update { it.copy(isUpdating = false, errorMessage = "Unable to authenticate with config server") }
                    return@launch
                }

                val token = responseToken
                val api = IntegrationConfigApiService.create(token)

                var chamberResponse = api.getChamberByGuid(resolvedGuid)
                if (!chamberResponse.isSuccessful) {
                    val createResp = api.createChamber(ChamberRegistrationRequest(guid = resolvedGuid))
                    if (createResp.isSuccessful) {
                        chamberResponse = api.getChamberByGuid(resolvedGuid)
                    }
                }

                val latestConfigResp = api.getLatestChamberConfig(resolvedGuid)
                val encoded = latestConfigResp.body()?.configEncodedString.orEmpty()
                val expectedHash = latestConfigResp.body()?.hashValue.orEmpty().lowercase()

                val chamberFromConfig = if (encoded.isNotBlank()) {
                    val actualHash = sha256Hex(encoded)
                    if (expectedHash.isNotBlank() && actualHash != expectedHash) {
                        _uiState.update { it.copy(isUpdating = false, errorMessage = "Configuration hash validation failed") }
                        return@launch
                    }
                    decodeChamberFromEncoded(encoded)
                } else null

                val finalChamber = chamberFromConfig ?: chamberResponse.body()
                if (finalChamber == null) {
                    _uiState.update { it.copy(isUpdating = false, errorMessage = "Unable to load chamber configuration") }
                    return@launch
                }

                globalData.updateConfiguration(finalChamber, targetGuid = resolvedGuid)
                _uiState.update {
                    it.copy(
                        isUpdating = false,
                        statusMessage = "Configuration updated successfully",
                        currentGuid = globalData.guid,
                        deviceIp = globalData.getFirstDevice()?.tcpIpAddress ?: ""
                    )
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
