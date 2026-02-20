package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.control.DeconDeviceControl
import com.curissystem.curishmi.model.ChamberDevice
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.GlobalData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeconUiState(
    val devices: List<ChamberDevice> = emptyList(),
    val deviceStates: List<DeviceControlState> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class DeconViewModel @Inject constructor(
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeconUiState())
    val uiState: StateFlow<DeconUiState> = _uiState.asStateFlow()

    private val deviceControls = mutableListOf<DeconDeviceControl>()

    init {
        observeInitState()
    }

    private fun observeInitState() {
        viewModelScope.launch {
            globalData.initState.collectLatest { initState ->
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

    override fun onCleared() {
        super.onCleared()
        deviceControls.forEach { it.dispose() }
    }
}
