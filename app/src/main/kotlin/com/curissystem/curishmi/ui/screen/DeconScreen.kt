package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.dialog.StartDialog
import com.curissystem.curishmi.ui.dialog.StatusDialog
import com.curissystem.curishmi.ui.viewmodel.DeconViewModel

/**
 * Decon screen — mirrors DeconContentView.xaml.
 * Shows one card per device; each card has enclosure picker, recipe picker,
 * progress bar, and action buttons.
 */
@Composable
fun DeconScreen(
    navController: NavHostController,
    viewModel: DeconViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var startDialogDevice by remember { mutableStateOf<Int?>(null) }
    var statusDialogDevice by remember { mutableStateOf<Int?>(null) }

    if (uiState.isLoading) {
        LoadingOverlay("Loading devices…")
        return
    }

    uiState.errorMessage?.let { msg ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = msg, color = MaterialTheme.colorScheme.error)
        }
        return
    }

    if (uiState.devices.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No devices configured. Please update the configuration.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(uiState.devices) { index, device ->
            val state = uiState.deviceStates.getOrNull(index) ?: DeviceControlState()
            DeviceCard(
                deviceName = device.name,
                deviceIp = device.tcpIpAddress,
                state = state,
                onStart = { startDialogDevice = index },
                onAbort = { viewModel.requestAbort(index) },
                onReset = { viewModel.requestReset(index) },
                onClearAbort = { viewModel.clearAbort(index) },
                onViewStatus = { statusDialogDevice = index }
            )
        }
    }

    startDialogDevice?.let { idx ->
        val state = uiState.deviceStates.getOrNull(idx) ?: DeviceControlState()
        StartDialog(
            deviceState = state,
            onDismiss = { startDialogDevice = null },
            onStart = { enc, rec, userId ->
                viewModel.startRun(idx, enc, rec, userId)
                startDialogDevice = null
            }
        )
    }

    statusDialogDevice?.let { idx ->
        val state = uiState.deviceStates.getOrNull(idx) ?: DeviceControlState()
        StatusDialog(
            deviceState = state,
            onDismiss = { statusDialogDevice = null }
        )
    }
}

@Composable
private fun DeviceCard(
    deviceName: String,
    deviceIp: String,
    state: DeviceControlState,
    onStart: () -> Unit,
    onAbort: () -> Unit,
    onReset: () -> Unit,
    onClearAbort: () -> Unit,
    onViewStatus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = deviceName, style = MaterialTheme.typography.titleMedium)
                    Text(text = deviceIp, style = MaterialTheme.typography.bodySmall)
                }
                StatusChip(status = state.status)
            }

            // Device info
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("SN: ${state.serialNumber}", style = MaterialTheme.typography.bodySmall)
                Text("Model: ${state.modelNumber}", style = MaterialTheme.typography.bodySmall)
                Text("Completed: ${state.completedCycles}", style = MaterialTheme.typography.bodySmall)
            }

            // Progress bar (visible when running)
            if (state.running && state.phaseNumber >= 0) {
                LabeledProgressBar(
                    label = "Phase ${state.phaseNumber} Progress",
                    progress = state.phaseProgress.toFloat().coerceIn(0f, 1f)
                )
                if (state.liquidFlow.isNotEmpty())
                    Text("Liquid: ${state.liquidFlow}", style = MaterialTheme.typography.bodySmall)
                if (state.airFlow.isNotEmpty())
                    Text("Air: ${state.airFlow}", style = MaterialTheme.typography.bodySmall)
            }

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.isIdleCanInitiateJob && !state.running && !state.complete && !state.isDisconnected) {
                    Button(onClick = onStart) { Text("Start") }
                }
                if (state.canAbort) {
                    OutlinedButton(onClick = onAbort, colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )) { Text("Abort") }
                }
                if (state.canReset) {
                    OutlinedButton(onClick = onReset) { Text("Reset") }
                }
                if (state.errorCondition) {
                    OutlinedButton(onClick = onClearAbort) { Text("Clear Abort") }
                }
                OutlinedButton(onClick = onViewStatus) { Text("Status") }
            }
        }
    }
}
