package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.RecipeMeta
import com.curissystem.curishmi.ui.theme.CurisBodyText
import com.curissystem.curishmi.ui.theme.CurisButton

/**
 * MAUI StartPopup parity: ~1050×650, White, Padding 10.
 * Title 40sp #595959; Left: Enclosure/Recipe (17+25sp); Right: Estimated duration, liquid (mL), revision.
 * Start Instructions 275dp #1C4CA1 when showInstructionsButton; Confirmation when ready; Begin Cycle 275dp when ready.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartDialog(
    deviceState: DeviceControlState,
    initialEncIndex: Int = 0,
    initialRecIndex: Int = 0,
    showInstructionsButton: Boolean = false,
    ready: Boolean = false,
    confirmation: String = "",
    onDismiss: () -> Unit,
    onInstructions: () -> Unit = {},
    onStart: (enclosureIndex: Int, recipeIndex: Int, userId: Int) -> Unit
) {
    val enclosures = deviceState.enclosureStates
    var selectedEncIndex by remember { mutableStateOf(initialEncIndex) }
    var selectedRecIndex by remember { mutableStateOf(initialRecIndex) }
    var encExpanded by remember { mutableStateOf(false) }
    var recExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(initialEncIndex, initialRecIndex) {
        selectedEncIndex = initialEncIndex.coerceIn(0, (enclosures.size - 1).coerceAtLeast(0))
        selectedRecIndex = initialRecIndex.coerceAtLeast(0)
    }

    val enc = enclosures.getOrNull(selectedEncIndex)
    val recipeNames = enc?.recipeNames ?: emptyList()
    val recipeMetas = enc?.recipeMetas ?: emptyList()
    val meta: RecipeMeta? = recipeMetas.getOrNull(selectedRecIndex)
    val recipeName = recipeNames.getOrNull(selectedRecIndex) ?: meta?.name ?: ""

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .widthIn(min = 400.dp, max = 1050.dp)
                .heightIn(min = 400.dp, max = 650.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(10.dp)) {
                Text(
                    "Start Decon Cycle",
                    style = MaterialTheme.typography.headlineLarge,
                    color = CurisBodyText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(30.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Enclosure", style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                            Text(enc?.name ?: "", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Recipe", style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                            Text(recipeName.ifEmpty { "Select Recipe" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                        }
                        ExposedDropdownMenuBox(expanded = encExpanded, onExpandedChange = { encExpanded = it }) {
                            OutlinedTextField(
                                value = enc?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Change Enclosure") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(encExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = encExpanded, onDismissRequest = { encExpanded = false }) {
                                enclosures.forEachIndexed { i, e ->
                                    DropdownMenuItem(text = { Text(e.name) }, onClick = { selectedEncIndex = i; selectedRecIndex = 0; encExpanded = false })
                                }
                            }
                        }
                        ExposedDropdownMenuBox(expanded = recExpanded, onExpandedChange = { recExpanded = it }) {
                            OutlinedTextField(
                                value = recipeName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Change Recipe") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(recExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = recExpanded, onDismissRequest = { recExpanded = false }) {
                                recipeNames.forEachIndexed { i, name ->
                                    DropdownMenuItem(text = { Text(name) }, onClick = { selectedRecIndex = i; recExpanded = false })
                                }
                            }
                        }
                    }
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Estimated duration", style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                            Text(meta?.estimatedDuration ?: "-", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Estimated curoxide use", style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                            Text("${meta?.estimatedLiquid ?: "-"} mL", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Recipe revision", style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                            Text(meta?.revision ?: "-", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showInstructionsButton) {
                        Button(
                            onClick = onInstructions,
                            colors = ButtonDefaults.buttonColors(containerColor = CurisButton),
                            modifier = Modifier.width(275.dp)
                        ) { Text("Start Instructions", fontWeight = FontWeight.Bold) }
                    }
                    if (ready && confirmation.isNotEmpty()) {
                        Text(confirmation, style = MaterialTheme.typography.bodyLarge, color = CurisBodyText)
                    }
                    Button(
                        onClick = { onStart(selectedEncIndex, selectedRecIndex, 0) },
                        enabled = ready,
                        modifier = Modifier.width(275.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CurisButton)
                    ) { Text("Begin Cycle", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
