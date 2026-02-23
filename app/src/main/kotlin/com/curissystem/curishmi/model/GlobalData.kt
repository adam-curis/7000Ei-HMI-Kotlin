package com.curissystem.curishmi.model

import android.util.Log
import com.curissystem.curishmi.BuildConfig
import com.curissystem.curishmi.data.local.entity.ConfigDataEntity
import com.curissystem.curishmi.data.preferences.AppPreferences
import com.curissystem.curishmi.data.repository.ConfigRepository
import com.curissystem.curishmi.data.repository.UserRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Base64
import com.curissystem.curishmi.util.DebugAgentLog
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "GlobalData"

/**
 * Singleton app state — mirrors the C# GlobalData class.
 * Holds parsed config objects deserialized from the Room ConfigDataEntity JSON blobs.
 */
@Singleton
class GlobalData @Inject constructor(
    val configRepository: ConfigRepository,
    val userRepository: UserRepository,
    val prefs: AppPreferences
) {
    private val gson = Gson()

    var lastInitError: String = ""
        private set

    var guid: String = ""

    var chamberConfig: Chamber = Chamber()
    var devices: List<ChamberDevice> = emptyList()
    var hmiVariables: List<HmiVariableDisplay> = emptyList()
    var phaseAlerts: List<CyclePhaseAlert> = emptyList()
    var enclosureInstructions: List<EnclosureInstructions> = emptyList()
    var jobPostConfig: JobPostConfig = JobPostConfig()
    var deviceConfigs: MutableList<DeviceConfig> = mutableListOf()
    var activeError: AppError? = null

    var hmiUsers: List<UserEntry> = emptyList()
    var hmiAdmins: List<UserEntry> = emptyList()

    private val _initState = MutableStateFlow<InitState>(InitState.Idle)
    val initState: StateFlow<InitState> = _initState.asStateFlow()

    suspend fun init(deviceId: String): Boolean {
        lastInitError = ""
        _initState.value = InitState.Loading
        // #region agent log
        DebugAgentLog.log("GlobalData.kt:init", "init_start", mapOf("deviceIdLen" to deviceId.length), "H1,H2,H3")
        // #endregion
        return try {
            guid = deviceId
            val entity = configRepository.getOrCreate(deviceId)
            // #region agent log
            DebugAgentLog.log("GlobalData.kt:init", "entity_loaded", mapOf("jsonDevicesLen" to (entity.jsonDevices?.length ?: 0)), "H2,H5")
            // #endregion

            chamberConfig = parseJsonOrDefault(entity.jsonChamber, Chamber())
            devices = parseJsonListOrDefault(entity.jsonDevices)
            if (devices.isEmpty() && BuildConfig.DEBUG) {
                devices = listOf(
                    ChamberDevice(
                        id = "demo",
                        name = "Demo device",
                        tcpIpAddress = "127.0.0.1",
                        modelNumber = "7000Ei",
                        serialNumber = "DEMO"
                    )
                )
            }
            // #region agent log
            DebugAgentLog.log("GlobalData.kt:init", "devices_parsed", mapOf("devicesSize" to devices.size), "H2,H5")
            // #endregion
            hmiVariables = parseJsonListOrDefault(entity.jsonHMIVariables)
            phaseAlerts = parseJsonListOrDefault(entity.jsonPhaseAlerts)
            enclosureInstructions = parseJsonListOrDefault(entity.jsonInstructions)
            jobPostConfig = parseJsonOrDefault(entity.jsonJobPostConfig, JobPostConfig())
            deviceConfigs = buildDeviceConfigs(entity.jsonDeviceConfigList).toMutableList()
            activeError = if (!entity.jsonError.isNullOrEmpty())
                parseJsonOrDefault(entity.jsonError, null) else null

            _initState.value = InitState.Ready
            // #region agent log
            DebugAgentLog.log("GlobalData.kt:init", "init_ready", mapOf("devicesSize" to devices.size), "H1,H2")
            // #endregion
            true
        } catch (e: Exception) {
            lastInitError = e.toString()
            Log.e(TAG, "InitDB failure: $lastInitError")
            _initState.value = InitState.Error(lastInitError)
            // #region agent log
            DebugAgentLog.log("GlobalData.kt:init", "init_error", mapOf("message" to (e.message ?: "")), "H4")
            // #endregion
            false
        }
    }

    fun getFirstDevice(): ChamberDevice? = devices.firstOrNull()

    fun tryApplyDeconInstructionsFromEncodedConfig(encodedConfig: String, overwrite: Boolean = false): Boolean {
        if (encodedConfig.isBlank()) return false
        if (!overwrite && enclosureInstructions.isNotEmpty()) return false
        return try {
            val decoded = Base64.getDecoder().decode(encodedConfig)
            val json = GZIPInputStream(decoded.inputStream()).bufferedReader().readText()
            val root = gson.fromJson(json, Map::class.java)
            val rawInstructions = gson.toJson(root["DeconInstructions"])
            val type = object : TypeToken<List<EnclosureInstructionsConfig>>() {}.type
            val configInstructions: List<EnclosureInstructionsConfig> = gson.fromJson(rawInstructions, type)
            if (configInstructions.isEmpty()) return false
            enclosureInstructions = convertInstructions(configInstructions)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply encoded config: ${e.message}")
            false
        }
    }

    private fun buildDeviceConfigs(json: String): List<DeviceConfig> {
        val existing: List<DeviceConfig> = parseJsonListOrDefault(json)
        val deviceIds = devices.map { it.id }.toSet()
        val filtered = existing.filter { it.id in deviceIds }.toMutableList()
        devices.forEach { dev ->
            if (filtered.none { it.id == dev.id }) {
                filtered.add(DeviceConfig(id = dev.id))
            }
        }
        return filtered
    }

    private inline fun <reified T> parseJsonOrDefault(json: String?, default: T): T {
        if (json.isNullOrEmpty()) return default
        return try {
            gson.fromJson(json, T::class.java) ?: default
        } catch (e: Exception) {
            Log.w(TAG, "JSON parse failed: ${e.message}")
            default
        }
    }

    private inline fun <reified T> parseJsonListOrDefault(json: String?): List<T> {
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            val type = object : TypeToken<List<T>>() {}.type
            gson.fromJson<List<T>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.w(TAG, "JSON list parse failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun updateConfiguration(chamber: Chamber, targetGuid: String = guid) {
        guid = targetGuid
        chamberConfig = chamber
        devices = chamber.devices
        applyAttributes(chamber.attributes)
        if (!chamber.deconInstructions.isNullOrEmpty()) {
            enclosureInstructions = convertInstructions(chamber.deconInstructions)
        }
        deviceConfigs = buildDeviceConfigs(gson.toJson(deviceConfigs)).toMutableList()

        val entity = configRepository.getOrCreate(targetGuid)
        val updated = entity.copy(
            guid = targetGuid,
            jsonChamber = gson.toJson(chamber),
            jsonDevices = gson.toJson(devices),
            jsonHMIVariables = gson.toJson(hmiVariables),
            jsonPhaseAlerts = gson.toJson(phaseAlerts),
            jsonInstructions = gson.toJson(enclosureInstructions),
            jsonJobPostConfig = gson.toJson(jobPostConfig),
            jsonDeviceConfigList = gson.toJson(deviceConfigs),
            jsonAttributes = gson.toJson(chamber.attributes),
            lastUpdate = System.currentTimeMillis()
        )
        configRepository.save(updated)
    }

    suspend fun updateLocalConfig() {
        val entity = configRepository.getOrCreate(guid)
        val updated = entity.copy(
            jsonChamber = gson.toJson(chamberConfig),
            jsonDevices = gson.toJson(devices),
            jsonHMIVariables = gson.toJson(hmiVariables),
            jsonPhaseAlerts = gson.toJson(phaseAlerts),
            jsonInstructions = gson.toJson(enclosureInstructions),
            jsonJobPostConfig = gson.toJson(jobPostConfig),
            jsonDeviceConfigList = gson.toJson(deviceConfigs),
            lastUpdate = System.currentTimeMillis()
        )
        configRepository.save(updated)
    }

    private fun applyAttributes(attributes: List<ItemAttribute>) {
        if (attributes.isEmpty()) return
        val byKey = attributes.associateBy { it.key }
        byKey["Devices"]?.value?.takeIf { it.isNotBlank() }?.let {
            devices = parseJsonListOrDefault(it)
        }
        byKey["HMIVariables"]?.value?.takeIf { it.isNotBlank() }?.let {
            hmiVariables = parseJsonListOrDefault(it)
        }
        byKey["PhaseAlerts"]?.value?.takeIf { it.isNotBlank() }?.let {
            phaseAlerts = parseJsonListOrDefault(it)
        }
        byKey["Instructions"]?.value?.takeIf { it.isNotBlank() }?.let {
            val configs: List<EnclosureInstructionsConfig> = parseJsonListOrDefault(it)
            enclosureInstructions = convertInstructions(configs)
        }
        byKey["JobPostConfig"]?.value?.takeIf { it.isNotBlank() }?.let {
            jobPostConfig = parseJsonOrDefault(it, JobPostConfig())
        }
        byKey["Proceadures"]?.value?.takeIf { it.isNotBlank() }?.let { procJson ->
            val allProcs: List<DeviceProceadure> = parseJsonListOrDefault(procJson)
            val functions = allProcs.filter { it.type == 4 }
            if (functions.isNotEmpty()) {
                val remapped = buildDeviceConfigs(gson.toJson(deviceConfigs)).map { cfg ->
                    cfg.copy(customFunctions = functions)
                }
                deviceConfigs = remapped.toMutableList()
            }
        }
    }

    sealed class InitState {
        object Idle : InitState()
        object Loading : InitState()
        object Ready : InitState()
        data class Error(val message: String) : InitState()
    }
}

fun convertInstructions(configs: List<EnclosureInstructionsConfig>): List<EnclosureInstructions> =
    configs.map { inst ->
        EnclosureInstructions(
            name = inst.name,
            enabled = inst.enabled,
            useAlt = inst.useAlt,
            post = inst.post,
            primeTime = inst.primeTime,
            viewIn = inst.viewIn,
            instructionSets = inst.instructionSets.map { s ->
                InstructionSet(
                    name = s.name,
                    altName = s.altName,
                    useAlt = s.useAlt,
                    viewIn = s.viewIn,
                    isChecked = s.isChecked,
                    checkable = s.checkable,
                    instructions = s.instructions.map { i ->
                        Instruction(name = i.name, altName = i.altName, isChecked = i.isChecked, checkable = i.checkable)
                    }
                )
            }
        )
    }
