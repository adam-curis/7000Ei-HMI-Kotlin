package com.curissystem.curishmi.model

import com.google.gson.annotations.SerializedName

/**
 * Ported from IntegrationConfig.Shared.Model.
 * These types are deserialized from jsonChamber / jsonDevices / jsonPrograms
 * fields stored in ConfigData.
 */

data class Chamber(
    @SerializedName("ChamberSN") val chamberSN: String = "",
    @SerializedName("Name") val name: String = "",
    @SerializedName("CustomerId") val customerId: String? = null,
    @SerializedName("Customer") val customer: Customer? = null,
    @SerializedName("Devices") val devices: List<ChamberDevice> = emptyList(),
    @SerializedName("Programs") val programs: List<ChamberProgram> = emptyList(),
    @SerializedName("Attributes") val attributes: List<ItemAttribute> = emptyList(),
    @SerializedName("DeconInstructions") val deconInstructions: List<EnclosureInstructionsConfig>? = null
)

data class Customer(
    @SerializedName("Id") val id: String = "",
    @SerializedName("Name") val name: String = ""
)

data class ChamberDevice(
    @SerializedName("Id") val id: String = "",
    @SerializedName("Name") val name: String = "",
    @SerializedName("TCPIPAddress") val tcpIpAddress: String = "",
    @SerializedName("ModelNumber") val modelNumber: String = "",
    @SerializedName("SerialNumber") val serialNumber: String = ""
) {
    fun clone() = copy(id = id)
}

data class ChamberProgram(
    @SerializedName("Id") val id: String = "",
    @SerializedName("Name") val name: String = "",
    @SerializedName("Description") val description: String = ""
)

data class ItemAttribute(
    @SerializedName("Key") val key: String = "",
    @SerializedName("Value") val value: String = ""
)

data class HmiVariableDisplay(
    @SerializedName("Name") val name: String = "",
    @SerializedName("RegisterAddress") val registerAddress: Int = 0,
    @SerializedName("Label") val label: String = "",
    @SerializedName("Unit") val unit: String = "",
    @SerializedName("Scale") val scale: Double = 1.0
)

data class CyclePhaseAlert(
    @SerializedName("PhaseNumber") val phaseNumber: Int = 0,
    @SerializedName("PhaseName") val phaseName: String = "",
    @SerializedName("AlertMessage") val alertMessage: String = ""
)

data class JobPostConfig(
    @SerializedName("EmailEnabled") val emailEnabled: Boolean = false,
    @SerializedName("EmailAddress") val emailAddress: String = "",
    @SerializedName("WebEnabled") val webEnabled: Boolean = false,
    @SerializedName("WebUrl") val webUrl: String = ""
)

data class ServiceEntry(
    @SerializedName("ServiceId") val serviceId: Int = 0,
    @SerializedName("UserId") val userId: Int = 0,
    @SerializedName("SignatureId") val signatureId: String? = null,
    @SerializedName("EnclosureName") val enclosureName: String = "",
    @SerializedName("RecipeName") val recipeName: String = "",
    @SerializedName("StartUtc") val startUtc: String? = null,
    @SerializedName("StopUtc") val stopUtc: String? = null,
    @SerializedName("Completed") val completed: Boolean = false,
    @SerializedName("Aborted") val aborted: Boolean = false
)

data class DeviceProceadure(
    @SerializedName("Id") val id: Int = 0,
    @SerializedName("Name") val name: String = "",
    @SerializedName("Description") val description: String = "",
    @SerializedName("FunctionCode") val functionCode: Int = 0
)
