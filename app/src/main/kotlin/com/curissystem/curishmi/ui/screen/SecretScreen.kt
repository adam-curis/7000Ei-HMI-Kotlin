package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.ChamberDevice
import com.curissystem.curishmi.model.EnclosureInstructions
import com.curissystem.curishmi.model.Instruction
import com.curissystem.curishmi.model.InstructionSet
import com.curissystem.curishmi.ui.common.SectionHeader
import com.curissystem.curishmi.ui.viewmodel.SecretViewModel

/** Mirrors SecretContentView — debug/inspection view for devices and enclosure instructions. */
@Composable
fun SecretScreen(
    navController: NavHostController,
    viewModel: SecretViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Row(modifier = Modifier.fillMaxSize()) {
        // Devices column
        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
            item { SectionHeader("Devices") }
            items(uiState.devices) { device ->
                DeviceListRow(
                    device = device,
                    isSelected = uiState.selectedDevice?.id == device.id,
                    onClick = { viewModel.selectDevice(device) }
                )
            }
        }

        VerticalDivider()

        // Enclosure instructions column
        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
            item { SectionHeader("Enclosures") }
            items(uiState.enclosureInstructions) { enc ->
                EnclosureRow(
                    enc = enc,
                    isSelected = uiState.selectedEnclosure?.name == enc.name,
                    onClick = { viewModel.selectEnclosure(enc) }
                )
            }
        }

        VerticalDivider()

        // Instruction sets column
        uiState.selectedEnclosure?.let { enc ->
            LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
                item { SectionHeader("Instruction Sets") }
                items(enc.instructionSets) { set ->
                    InstructionSetRow(
                        set = set,
                        isSelected = uiState.selectedSet?.name == set.name,
                        onClick = { viewModel.selectInstructionSet(set) }
                    )
                }
            }
        }

        VerticalDivider()

        // Instructions column
        uiState.selectedSet?.let { set ->
            LazyColumn(modifier = Modifier.weight(1.5f).fillMaxHeight().padding(8.dp)) {
                item { SectionHeader("Instructions") }
                items(set.instructions) { instruction ->
                    InstructionRow(instruction = instruction)
                }
            }
        }
    }
}

@Composable
private fun DeviceListRow(device: ChamberDevice, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(device.name, style = MaterialTheme.typography.bodyLarge)
            Text(device.tcpIpAddress, style = MaterialTheme.typography.bodySmall)
        }
    }
    HorizontalDivider()
}

@Composable
private fun EnclosureRow(enc: EnclosureInstructions, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Text(enc.name, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
    }
    HorizontalDivider()
}

@Composable
private fun InstructionSetRow(set: InstructionSet, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Text(set.name, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
    }
    HorizontalDivider()
}

@Composable
private fun InstructionRow(instruction: Instruction) {
    Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        if (instruction.checkable) {
            Checkbox(checked = instruction.isChecked, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(instruction.name, style = MaterialTheme.typography.bodyMedium)
    }
    HorizontalDivider()
}
