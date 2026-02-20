package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.UserEntry

/**
 * Replaces SignaturePopup.
 * User selects themselves from a dropdown and enters PIN to sign off.
 */
@Composable
fun SignatureDialog(
    users: List<UserEntry>,
    onSign: (user: UserEntry, pin: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedUser by remember { mutableStateOf<UserEntry?>(null) }
    var pin by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(380.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Signature Required", style = MaterialTheme.typography.titleLarge)

                // User dropdown (replaces SfComboBox)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedUser?.fullName ?: "Select User",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("User") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        users.filter { !it.isHidden }.forEach { user ->
                            DropdownMenuItem(
                                text = { Text(user.fullName) },
                                onClick = { selectedUser = user; expanded = false }
                            )
                        }
                    }
                }

                PinDialog(
                    prompt = "Enter PIN for ${selectedUser?.fullName ?: "selected user"}",
                    onConfirm = { enteredPin ->
                        val user = selectedUser
                        if (user == null) {
                            errorMessage = "Please select a user"
                        } else if (enteredPin != user.pin) {
                            errorMessage = "Incorrect PIN"
                        } else {
                            onSign(user, enteredPin)
                        }
                    },
                    onDismiss = onDismiss
                )

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
