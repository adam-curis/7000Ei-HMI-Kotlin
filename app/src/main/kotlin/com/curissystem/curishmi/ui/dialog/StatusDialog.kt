package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.BoolDisplay
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.MessageDisplay
import com.curissystem.curishmi.ui.common.StatusChip

/**
 * Replaces StatusPopup.
 * Syncfusion SfListView → LazyColumn.
 */
@Composable
fun StatusDialog(
    deviceState: DeviceControlState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(480.dp).heightIn(max = 600.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Device Status", style = MaterialTheme.typography.titleLarge)
                    StatusChip(status = deviceState.status)
                }

                // Message displays
                if (deviceState.enclosureStatus.messageDisplays.isNotEmpty()) {
                    Text("Messages", style = MaterialTheme.typography.titleSmall)
                    LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                        items(deviceState.enclosureStatus.messageDisplays) { display ->
                            MessageRow(display = display)
                        }
                    }
                }

                // Bool displays
                if (deviceState.enclosureStatus.boolDisplays.isNotEmpty()) {
                    Text("Status Flags", style = MaterialTheme.typography.titleSmall)
                    LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                        items(deviceState.enclosureStatus.boolDisplays) { display ->
                            BoolRow(display = display)
                        }
                    }
                }

                // Summary info
                Text("Completed: ${deviceState.completedCycles}   Aborted: ${deviceState.abortedCycles}",
                    style = MaterialTheme.typography.bodySmall)

                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Close") }
            }
        }
    }
}

@Composable
private fun MessageRow(display: MessageDisplay) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(display.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(display.value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun BoolRow(display: BoolDisplay) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(display.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Icon(
            imageVector = if (display.value)
                androidx.compose.material.icons.Icons.Default.CheckCircle
            else
                androidx.compose.material.icons.Icons.Default.Cancel,
            contentDescription = null,
            tint = if (display.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
    }
}
