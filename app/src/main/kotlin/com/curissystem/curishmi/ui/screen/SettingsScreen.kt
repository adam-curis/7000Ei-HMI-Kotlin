package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.viewmodel.SettingsViewModel

/** Mirrors SettingsContentView — device configuration fetch and settings toggles. */
@Composable
fun SettingsScreen(
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Update Configuration")

        uiState.errorMessage?.let { ErrorBanner(it, { viewModel.clearMessages() }) }
        uiState.statusMessage?.let {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()) {
                Text(it, modifier = Modifier.padding(12.dp))
            }
        }

        // Device info
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Device IP: ${uiState.deviceIp}", style = MaterialTheme.typography.bodyMedium)
                Text("Device GUID: ${uiState.currentGuid}", style = MaterialTheme.typography.bodySmall)
            }
        }

        // Fetch from device
        Button(
            onClick = { viewModel.fetchConfig() },
            enabled = !uiState.isUpdating,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isUpdating) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text("Fetch Configuration from Device")
        }

        HorizontalDivider()
        SectionHeader("Advanced Settings")

        // PIN bypass
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bypass PINs", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = uiState.bypassPins, onCheckedChange = viewModel::setBypassPins)
        }

        // Local source toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Use Local Source", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = uiState.useLocalSource, onCheckedChange = viewModel::setUseLocalSource)
        }

        // Manual GUID toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Use Manual GUID", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = uiState.useManualGuid, onCheckedChange = viewModel::setUseManualGuid)
        }

        if (uiState.useManualGuid) {
            OutlinedTextField(
                value = uiState.manualGuid,
                onValueChange = viewModel::setManualGuid,
                label = { Text("Manual GUID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}
