package com.curissystem.curishmi.model

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ported from _7000Ei_HMI.Model.EnclosureInstructions and
 * IntegrationConfig.Shared.Model (EnclosureInstructionsConfig).
 */

data class EnclosureInstructions(
    @SerializedName("Name") var name: String = "",
    @SerializedName("Enabled") var enabled: Boolean = false,
    @SerializedName("UseAlt") var useAlt: Boolean = false,
    @SerializedName("post") var post: Boolean = false,
    @SerializedName("PrimeTime") var primeTime: Int = 0,
    @SerializedName("ViewIn") var viewIn: String = "View in",
    @SerializedName("InstructionSets") var instructionSets: List<InstructionSet> = emptyList()
)

data class InstructionSet(
    @SerializedName("Name") var name: String = "New Set",
    @SerializedName("AltName") var altName: String = "New Set",
    @SerializedName("UseAlt") var useAlt: Boolean = false,
    @SerializedName("ViewIn") var viewIn: String = "View in",
    @SerializedName("IsChecked") var isChecked: Boolean = false,
    @SerializedName("Checkable") var checkable: Boolean = false,
    @SerializedName("Instructions") var instructions: List<Instruction> = emptyList()
)

data class Instruction(
    @SerializedName("Name") var name: String = "New Item",
    @SerializedName("AltName") var altName: String = "New Item",
    @SerializedName("IsChecked") var isChecked: Boolean = false,
    @SerializedName("Checkable") var checkable: Boolean = true
)

/** Config-format instructions as they come from Chamber.DeconInstructions */
data class EnclosureInstructionsConfig(
    @SerializedName("name") val name: String = "",
    @SerializedName("enabled") val enabled: Boolean = false,
    @SerializedName("useAlt") val useAlt: Boolean = false,
    @SerializedName("post") val post: Boolean = false,
    @SerializedName("primeTime") val primeTime: Int = 0,
    @SerializedName("viewIn") val viewIn: String = "",
    @SerializedName("instructionSets") val instructionSets: List<InstructionSetConfig> = emptyList()
)

data class InstructionSetConfig(
    @SerializedName("name") val name: String = "",
    @SerializedName("altName") val altName: String = "",
    @SerializedName("useAlt") val useAlt: Boolean = false,
    @SerializedName("viewIn") val viewIn: String = "",
    @SerializedName("isChecked") val isChecked: Boolean = false,
    @SerializedName("checkable") val checkable: Boolean = false,
    @SerializedName("instructions") val instructions: List<InstructionConfig> = emptyList()
)

data class InstructionConfig(
    @SerializedName("name") val name: String = "",
    @SerializedName("altName") val altName: String = "",
    @SerializedName("isChecked") val isChecked: Boolean = false,
    @SerializedName("checkable") val checkable: Boolean = true
)

/** Per-recipe display info for Start popup (MAUI parity) */
data class RecipeMeta(
    val name: String = "",
    val estimatedDuration: String = "",
    val estimatedLiquid: String = "",
    val revision: String = ""
)

/** Observable state for a running enclosure (replaces DeconEnclosureControl in the control layer) */
data class EnclosureState(
    val name: String = "",
    val busy: Boolean = false,
    val liquid: Double = 0.0,
    val totalTime: String = "",
    val phaseTime: String = "",
    val recipeNames: List<String> = emptyList(),
    val selectedRecipe: String = "",
    val recipeMetas: List<RecipeMeta> = emptyList()
)

/** Mirrors EnclosureStatus from IntegrationConfig.Shared */
data class EnclosureStatus(
    val gaugeDisplays: List<GaugeDisplay> = emptyList(),
    val messageDisplays: List<MessageDisplay> = emptyList(),
    val boolDisplays: List<BoolDisplay> = emptyList()
)

data class GaugeDisplay(
    val label: String = "",
    val value: Double = 0.0,
    val min: Double = 0.0,
    val max: Double = 100.0,
    val unit: String = ""
)

data class MessageDisplay(val label: String = "", val value: String = "")
data class BoolDisplay(val label: String = "", val value: Boolean = false)

/** Runtime device control state (replaces ObservableObject in DeconDeviceControl) */
data class DeviceControlState(
    val running: Boolean = false,
    val powered: Boolean = false,
    val statusValue: Int = 0,
    val complete: Boolean = false,
    val canReset: Boolean = false,
    val status: String = "Disconnected",
    val isDisconnected: Boolean = true,
    val serialNumber: String = "unknown",
    val modelNumber: String = "unknown",
    val available: Boolean = false,
    val errorCondition: Boolean = false,
    val currentEnclosure: Int = 0,
    val currentRecipe: Int = 0,
    val enclosures: Int = 0,
    val disabled: Boolean = false,
    val liquidFlow: String = "",
    val airFlow: String = "",
    val completedCycles: Int = 0,
    val abortedCycles: Int = 0,
    val waitForCompletion: Boolean = false,
    val canAbort: Boolean = false,
    val housekeeping: Boolean = false,
    val developerMode: Boolean = false,
    val devicePriming: Boolean = false,
    val deconMode: Boolean = false,
    val phaseNumber: Int = -1,
    val name: String = "name",
    val ip: String = "ipaddress",
    val primeTime: Int = 0,
    val primeHasDuration: Boolean = false,
    val revision: Int = 0,
    val hasFunctions: Boolean = false,
    val enabled: Boolean = true,
    val isIdleCanInitiateJob: Boolean = true,
    val isWaitingOnState: Boolean = false,
    val phaseProgress: Double = 0.0,
    val enclosureStatus: EnclosureStatus = EnclosureStatus(),
    val enclosureStates: List<EnclosureState> = emptyList(),
    val selectedEnclosureIndex: Int = -1,
    val customFunctions: List<DeviceProceadure> = emptyList()
)

data class DeviceConfig(
    val id: String? = null,
    val customFunctions: List<DeviceProceadure> = emptyList()
)

/** Modbus write command */
data class MbCommand(
    val isCoil: Boolean = false,
    val address: Int = 0,
    val coilsOut: BooleanArray? = null,
    val regsOut: IntArray? = null
)

data class AppError(
    val message: String = "",
    val time: String = ""
)

data class CurisMenuItem(
    val name: String,
    val displayName: String,
    val route: String,
    val visible: Boolean = true
)
