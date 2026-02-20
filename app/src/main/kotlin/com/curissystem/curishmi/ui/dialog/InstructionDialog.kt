package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.EnclosureInstructions
import com.curissystem.curishmi.model.Instruction
import com.curissystem.curishmi.model.InstructionSet

/**
 * Replaces InstructionPopup.
 * Syncfusion SfTreeView / SfListView → nested LazyColumn with expand/collapse state.
 */
@Composable
fun InstructionDialog(
    instructions: EnclosureInstructions,
    onSelectAll: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val expandedSets = remember { mutableStateListOf<String>() }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(500.dp).heightIn(max = 700.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(instructions.name, style = MaterialTheme.typography.titleLarge)

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(instructions.instructionSets) { set ->
                        val isExpanded = set.name in expandedSets
                        InstructionSetItem(
                            set = set,
                            isExpanded = isExpanded,
                            onToggle = {
                                if (isExpanded) expandedSets.remove(set.name)
                                else expandedSets.add(set.name)
                            }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onSelectAll != null) {
                        OutlinedButton(onClick = onSelectAll, modifier = Modifier.weight(1f)) {
                            Text("Select All")
                        }
                    }
                    Button(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Close") }
                }
            }
        }
    }
}

@Composable
private fun InstructionSetItem(
    set: InstructionSet,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Column {
        TextButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = (if (isExpanded) "▼ " else "▶ ") + set.name,
                style = MaterialTheme.typography.titleSmall
            )
        }
        if (isExpanded) {
            Column(modifier = Modifier.padding(start = 16.dp)) {
                set.instructions.forEach { instruction ->
                    InstructionItem(instruction = instruction)
                }
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun InstructionItem(instruction: Instruction) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        if (instruction.checkable) {
            Checkbox(checked = instruction.isChecked, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(instruction.name, style = MaterialTheme.typography.bodyMedium)
    }
}
