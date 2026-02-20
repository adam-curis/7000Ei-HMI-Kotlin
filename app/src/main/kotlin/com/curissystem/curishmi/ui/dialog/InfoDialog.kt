package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** Replaces InfoPopup — a simple informational dialog. */
@Composable
fun InfoDialog(title: String, info: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(400.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(info, style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("OK") }
            }
        }
    }
}
