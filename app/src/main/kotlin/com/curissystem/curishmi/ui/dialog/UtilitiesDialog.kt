package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.DeviceProceadure

/**
 * Replaces UtilitiesPopup.
 * Syncfusion SfComboBox → ExposedDropdownMenuBox.
 * SfGauges → Compose Canvas gauge (placeholder box for now).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilitiesDialog(
    deviceState: DeviceControlState,
    onPullFunctions: () -> Unit,
    onRunFunction: (function: DeviceProceadure) -> Unit,
    onCheckUpdates: () -> Unit,
    onUpdateDevice: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFunction by remember { mutableStateOf<DeviceProceadure?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val functions = deviceState.customFunctions

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(440.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Utilities", style = MaterialTheme.typography.titleLarge)

                // Custom function dropdown (replaces SfComboBox)
                if (functions.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selectedFunction?.name ?: "Select Function",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Function") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            functions.forEach { fn ->
                                DropdownMenuItem(
                                    text = { Text(fn.name) },
                                    onClick = { selectedFunction = fn; expanded = false }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { selectedFunction?.let { onRunFunction(it) } },
                        enabled = selectedFunction != null,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Run Function") }
                } else {
                    Text("No custom functions available", style = MaterialTheme.typography.bodyMedium)
                }

                OutlinedButton(
                    onClick = onPullFunctions,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Update Functions") }

                HorizontalDivider()

                Text("Device updates", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCheckUpdates,
                        modifier = Modifier.weight(1f)
                    ) { Text("Check For Updates") }
                    Button(
                        onClick = onUpdateDevice,
                        modifier = Modifier.weight(1f)
                    ) { Text("Update Device") }
                }

                HorizontalDivider()

                // Gauge placeholder — replace with Canvas-drawn gauge as needed
                Text("Device gauges", style = MaterialTheme.typography.titleSmall)
                deviceState.enclosureStatus.gaugeDisplays.forEach { gauge ->
                    Column {
                        Text("${gauge.label}: ${gauge.value} ${gauge.unit}", style = MaterialTheme.typography.bodySmall)
                        LinearProgressIndicator(
                            progress = { ((gauge.value - gauge.min) / (gauge.max - gauge.min)).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Close") }
            }
        }
    }
}
