package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.UserEntry

/**
 * Replaces UserPopup + SfDataForm with a Compose form.
 * Validates: first/last name non-empty, PIN >= 5 chars.
 */
@Composable
fun UserDialog(
    user: UserEntry,
    onSave: (UserEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var first by remember { mutableStateOf(user.first) }
    var last by remember { mutableStateOf(user.last) }
    var pin by remember { mutableStateOf(user.pin) }
    var phone by remember { mutableStateOf(user.phone) }
    var isAdmin by remember { mutableStateOf(user.admin) }
    var firstError by remember { mutableStateOf("") }
    var lastError by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }

    fun validate(): Boolean {
        firstError = if (first.isBlank()) "First name is required" else ""
        lastError = if (last.isBlank()) "Last name is required" else ""
        pinError = if (pin.length < 5) "PIN must be at least 5 characters" else ""
        return firstError.isEmpty() && lastError.isEmpty() && pinError.isEmpty()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.width(420.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (user.userId == 0) "Add User" else "Edit User",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = first, onValueChange = { first = it; firstError = "" },
                    label = { Text("First Name") },
                    isError = firstError.isNotEmpty(),
                    supportingText = { if (firstError.isNotEmpty()) Text(firstError) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = last, onValueChange = { last = it; lastError = "" },
                    label = { Text("Last Name") },
                    isError = lastError.isNotEmpty(),
                    supportingText = { if (lastError.isNotEmpty()) Text(lastError) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = pin, onValueChange = { pin = it; pinError = "" },
                    label = { Text("PIN Code") },
                    isError = pinError.isNotEmpty(),
                    supportingText = { if (pinError.isNotEmpty()) Text(pinError) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAdmin, onCheckedChange = { isAdmin = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Is Admin", style = MaterialTheme.typography.bodyLarge)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (validate()) onSave(user.copy(first = first, last = last, pin = pin, phone = phone, admin = isAdmin))
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                }
            }
        }
    }
}
