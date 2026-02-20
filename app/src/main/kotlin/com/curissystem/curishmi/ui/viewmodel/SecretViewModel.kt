package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.curissystem.curishmi.model.ChamberDevice
import com.curissystem.curishmi.model.EnclosureInstructions
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.InstructionSet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SecretUiState(
    val devices: List<ChamberDevice> = emptyList(),
    val selectedDevice: ChamberDevice? = null,
    val enclosureInstructions: List<EnclosureInstructions> = emptyList(),
    val selectedEnclosure: EnclosureInstructions? = null,
    val selectedSet: InstructionSet? = null
)

@HiltViewModel
class SecretViewModel @Inject constructor(
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecretUiState())
    val uiState: StateFlow<SecretUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                devices = globalData.devices,
                enclosureInstructions = globalData.enclosureInstructions
            )
        }
    }

    fun selectDevice(device: ChamberDevice) {
        _uiState.update { it.copy(selectedDevice = device, selectedEnclosure = null, selectedSet = null) }
    }

    fun selectEnclosure(enclosure: EnclosureInstructions) {
        _uiState.update { it.copy(selectedEnclosure = enclosure, selectedSet = null) }
    }

    fun selectInstructionSet(set: InstructionSet) {
        _uiState.update { it.copy(selectedSet = set) }
    }
}
