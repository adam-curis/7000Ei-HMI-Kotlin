package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.BoolDisplay
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.GaugeDisplay
import com.curissystem.curishmi.model.MessageDisplay
import com.curissystem.curishmi.ui.theme.CurisBodyText
import com.curissystem.curishmi.ui.theme.CurisButton

/**
 * MAUI StatusPopup parity: 800 width, White, Stroke 3 #1C4CA1, Padding 10.
 * Title "System Status" 35sp #595959. Gauges: Value 20sp Bold (00.00), Name 20sp. Message: Name + Message Red/Green. Bool: Name + Ellipse 35×35 Blue/White.
 */
@Composable
fun StatusDialog(
    deviceState: DeviceControlState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .width(800.dp)
                .heightIn(max = 600.dp)
                .border(3.dp, CurisButton, MaterialTheme.shapes.medium),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "System Status",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CurisBodyText,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(deviceState.enclosureStatus.gaugeDisplays) { gauge ->
                        GaugeRow(gauge = gauge)
                    }
                    items(deviceState.enclosureStatus.messageDisplays) { display ->
                        MessageRow(display = display)
                    }
                    items(deviceState.enclosureStatus.boolDisplays) { display ->
                        BoolRow(display = display)
                    }
                }

                Text(
                    "Completed: ${deviceState.completedCycles}   Aborted: ${deviceState.abortedCycles}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CurisBodyText
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CurisButton)
                ) { Text("Close") }
            }
        }
    }
}

@Composable
private fun GaugeRow(gauge: GaugeDisplay) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "%.2f".format(gauge.value),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = CurisBodyText
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = gauge.label,
            style = MaterialTheme.typography.bodyMedium,
            color = CurisBodyText
        )
    }
}

@Composable
private fun MessageRow(display: MessageDisplay) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(display.label, style = MaterialTheme.typography.bodyMedium, color = CurisBodyText, modifier = Modifier.weight(1f))
        Text(
            display.value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (display.value.contains("error", ignoreCase = true) || display.value.contains("fail", ignoreCase = true)) Color.Red else Color(0xFF2E7D32)
        )
    }
}

@Composable
private fun BoolRow(display: BoolDisplay) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(display.label, style = MaterialTheme.typography.bodyMedium, color = CurisBodyText, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(if (display.value) Color.Blue else Color.White)
                .border(2.dp, CurisBodyText, CircleShape)
        )
    }
}
