package com.curissystem.curishmi.control

import android.util.Log
import com.curissystem.curishmi.model.*
import com.curissystem.curishmi.modbus.ModbusClient
import com.curissystem.curishmi.network.AuditLogService
import com.curissystem.curishmi.network.DeviceApiService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.ConcurrentLinkedQueue

private const val TAG = "DeconDeviceControl"

/** Phase name arrays — mirrored from C# DeconDeviceControl */
private val PHASES = arrayOf("Select", "Safety", "Purging Nozzle", "Sampling",
    "Conditioning", "Optimization 1", "Optimization 2", "Aeration", "Extraction", "Recovery")
private val PHASE_MAP = arrayOf("Selecting Enclosure", "Safety Period", "Purging Nozzle", "Sampling",
    "Conditioning", "Optimization 1", "Optimization 2", "Aerating", "Extracting", "Recovering")

/**
 * Kotlin port of C# DeconDeviceControl.
 * Manages Modbus polling, command queue, and observable device state via StateFlow.
 */
class DeconDeviceControl(
    val device: ChamberDevice,
    val globalData: GlobalData,
    private val logger: AuditLogService? = null
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val commandQueue = ConcurrentLinkedQueue<MbCommand>()
    private var modbusClient: ModbusClient? = null
    private var apiService: DeviceApiService? = null
    private var pollingJob: Job? = null

    private val _state = MutableStateFlow(DeviceControlState(
        name = device.name,
        ip = device.tcpIpAddress
    ))
    val state: StateFlow<DeviceControlState> = _state.asStateFlow()

    fun start() {
        apiService = DeviceApiService.create(device.tcpIpAddress)
        modbusClient = ModbusClient(device.tcpIpAddress)
        val cfg = globalData.deviceConfigs.firstOrNull { it.id == device.id }
        _state.update {
            it.copy(
                customFunctions = cfg?.customFunctions ?: emptyList(),
                hasFunctions = !(cfg?.customFunctions.isNullOrEmpty()),
                enclosureStates = globalData.enclosureInstructions.map { enc ->
                    EnclosureState(
                        name = enc.name,
                        recipeNames = enc.instructionSets.map { set -> set.name },
                        selectedRecipe = enc.instructionSets.firstOrNull()?.name ?: ""
                    )
                }
            )
        }
        pollingJob = scope.launch { pollingLoop() }
        logger?.log("Event", "Device control started for ${device.name}")
    }

    fun stop() {
        pollingJob?.cancel()
        scope.launch { modbusClient?.disconnect() }
        logger?.log("Event", "Device control stopped for ${device.name}")
    }

    fun enqueueCoils(address: Int, values: BooleanArray) {
        commandQueue.add(MbCommand(isCoil = true, address = address, coilsOut = values))
    }

    fun enqueueRegisters(address: Int, values: IntArray) {
        commandQueue.add(MbCommand(isCoil = false, address = address, regsOut = values))
    }

    suspend fun clearAbort() {
        enqueueCoils(8, booleanArrayOf(false))
        logger?.log("Action", "Clear abort sent for ${device.name}")
    }

    suspend fun startRun(enclosureIndex: Int, recipeIndex: Int, userId: Int) {
        _state.update { it.copy(isWaitingOnState = true) }
        enqueueRegisters(100, intArrayOf(enclosureIndex, recipeIndex))
        enqueueCoils(0, booleanArrayOf(true))
        logger?.log("Action", "Start run enclosure=$enclosureIndex recipe=$recipeIndex user=$userId")
    }

    suspend fun requestAbort() {
        enqueueCoils(8, booleanArrayOf(true))
        logger?.log("Action", "Abort requested for ${device.name}")
    }

    suspend fun requestReset() {
        enqueueCoils(4, booleanArrayOf(true))
        logger?.log("Action", "Reset requested for ${device.name}")
    }

    suspend fun runCustomFunction(functionCode: Int) {
        // Mirror MAUI utility action shape: write function code and trigger execution coil.
        enqueueRegisters(110, intArrayOf(functionCode))
        enqueueCoils(10, booleanArrayOf(true))
        logger?.log("Action", "Custom function $functionCode triggered for ${device.name}")
    }

    suspend fun checkForUpdates() {
        enqueueCoils(12, booleanArrayOf(true))
        logger?.log("Action", "Check for updates sent for ${device.name}")
    }

    suspend fun applyDeviceUpdate() {
        enqueueCoils(13, booleanArrayOf(true))
        logger?.log("Action", "Device update sent for ${device.name}")
    }

    private suspend fun pollingLoop() {
        val client = modbusClient ?: return
        if (!client.connect()) {
            _state.update { it.copy(isDisconnected = true, status = "Disconnected") }
            return
        }
        _state.update { it.copy(isDisconnected = false, status = "Connected") }

        while (currentCoroutineContext().isActive) {
            try {
                drainCommandQueue(client)
                pollDeviceState(client)
                delay(500)
            } catch (e: CancellationException) {
                break
            } catch (e: Exception) {
                Log.e(TAG, "Poll error: ${e.message}")
                _state.update { it.copy(isDisconnected = true, status = "Disconnected") }
                delay(2000)
                if (!client.connect()) {
                    delay(5000)
                }
            }
        }
        client.disconnect()
    }

    private suspend fun drainCommandQueue(client: ModbusClient) {
        while (commandQueue.isNotEmpty()) {
            val cmd = commandQueue.poll() ?: break
            if (cmd.isCoil && cmd.coilsOut != null) {
                client.writeMultipleCoils(cmd.address, cmd.coilsOut)
            } else if (!cmd.isCoil && cmd.regsOut != null) {
                client.writeMultipleRegisters(cmd.address, cmd.regsOut)
            }
        }
    }

    private suspend fun pollDeviceState(client: ModbusClient) {
        val coils = client.readCoils(0, 16) ?: return
        val regs = client.readHoldingRegisters(0, 32) ?: return

        val running = coils.getOrElse(0) { false }
        val complete = coils.getOrElse(1) { false }
        val errorCondition = coils.getOrElse(2) { false }
        val canReset = coils.getOrElse(3) { false }
        val canAbort = coils.getOrElse(4) { false }
        val powered = coils.getOrElse(5) { false }

        val statusValue = regs.getOrElse(0) { 0 }
        val phaseNumber = regs.getOrElse(1) { -1 }
        val currentEnclosure = regs.getOrElse(2) { 0 }
        val currentRecipe = regs.getOrElse(3) { 0 }
        val completedCycles = regs.getOrElse(4) { 0 }
        val abortedCycles = regs.getOrElse(5) { 0 }
        val phaseProgressRaw = regs.getOrElse(6) { 0 }
        val phaseProgress = phaseProgressRaw / 100.0

        val phaseName = PHASE_MAP.getOrElse(phaseNumber) { "Unknown" }
        val status = when {
            errorCondition -> "Error"
            running -> phaseName
            complete -> "Complete"
            powered -> "Idle"
            else -> "Disconnected"
        }

        _state.update {
            it.copy(
                running = running,
                complete = complete,
                errorCondition = errorCondition,
                canReset = canReset,
                canAbort = canAbort,
                powered = powered,
                statusValue = statusValue,
                phaseNumber = phaseNumber,
                currentEnclosure = currentEnclosure,
                currentRecipe = currentRecipe,
                completedCycles = completedCycles,
                abortedCycles = abortedCycles,
                phaseProgress = phaseProgress,
                status = status,
                isDisconnected = false,
                isWaitingOnState = false
            )
        }
    }

    fun dispose() {
        stop()
        scope.cancel()
    }
}
