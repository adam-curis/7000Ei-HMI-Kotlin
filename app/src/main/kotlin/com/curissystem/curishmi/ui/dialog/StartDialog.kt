package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.DeviceControlState

/**
 * Replaces StartPopup.
 * Selects enclosure and recipe, then initiates the run via callback.
 * Syncfusion SfComboBox → ExposedDropdownMenuBox, SfButton → Button.
 */
@Composable
fun StartDialog(
    deviceState: DeviceControlState,
    onDismiss: () -> Unit,
    onStart: (enclosureIndex: Int, recipeIndex: Int, userId: Int) -> Unit
) {
    val enclosures = deviceState.enclosureStates
    var selectedEncIndex by remember { mutableStateOf(0) }
    var selectedRecIndex by remember { mutableStateOf(0) }
    var encExpanded by remember { mutableStateOf(false) }
    var recExpanded by remember { mutableStateOf(false) }

    val recipeNames = enclosures.getOrNull(selectedEncIndex)?.recipeNames ?: emptyList()

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(400.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Start Decon Cycle", style = MaterialTheme.typography.titleLarge)

                // Enclosure dropdown
                ExposedDropdownMenuBox(expanded = encExpanded, onExpandedChange = { encExpanded = it }) {
                    OutlinedTextField(
                        value = enclosures.getOrNull(selectedEncIndex)?.name ?: "Select Enclosure",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Enclosure") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(encExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = encExpanded, onDismissRequest = { encExpanded = false }) {
                        enclosures.forEachIndexed { i, enc ->
                            DropdownMenuItem(
                                text = { Text(enc.name) },
                                onClick = { selectedEncIndex = i; selectedRecIndex = 0; encExpanded = false }
                            )
                        }
                    }
                }

                // Recipe dropdown
                ExposedDropdownMenuBox(expanded = recExpanded, onExpandedChange = { recExpanded = it }) {
                    OutlinedTextField(
                        value = recipeNames.getOrNull(selectedRecIndex) ?: "Select Recipe",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Recipe") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(recExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = recExpanded, onDismissRequest = { recExpanded = false }) {
                        recipeNames.forEachIndexed { i, recipe ->
                            DropdownMenuItem(
                                text = { Text(recipe) },
                                onClick = { selectedRecIndex = i; recExpanded = false }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = { onStart(selectedEncIndex, selectedRecIndex, 0) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Start") }
                }
            }
        }
    }
}
