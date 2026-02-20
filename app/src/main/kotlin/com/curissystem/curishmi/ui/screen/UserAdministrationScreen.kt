package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.UserEntry
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.dialog.UserDialog
import com.curissystem.curishmi.ui.dialog.QuestionDialog
import com.curissystem.curishmi.ui.viewmodel.UserAdministrationViewModel

/** Mirrors UserAdministrationContentView — replaces SfDataGrid with LazyColumn table. */
@Composable
fun UserAdministrationScreen(
    navController: NavHostController,
    viewModel: UserAdministrationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var editingUser by remember { mutableStateOf<UserEntry?>(null) }
    var deletingUser by remember { mutableStateOf<UserEntry?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader("User Administration")
        Spacer(Modifier.height(8.dp))

        uiState.errorMessage?.let { ErrorBanner(it, { viewModel.clearMessages() }, Modifier.padding(bottom = 8.dp)) }
        uiState.successMessage?.let {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(it, modifier = Modifier.padding(12.dp))
            }
        }

        if (uiState.isLoading) {
            LoadingOverlay()
        } else {
            // Table header
            TableHeader(
                headers = listOf("Full Name", "Admin", "Phone", "", ""),
                weights = listOf(2f, 1f, 2f, 0.5f, 0.5f)
            )
            HorizontalDivider()

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.users, key = { it.userId }) { user ->
                    UserRow(
                        user = user,
                        onEdit = { editingUser = user },
                        onDelete = { deletingUser = user }
                    )
                    HorizontalDivider()
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { editingUser = UserEntry() },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Add User")
            }
        }
    }

    editingUser?.let { user ->
        UserDialog(
            user = user,
            onSave = { updated -> viewModel.saveUser(updated); editingUser = null },
            onDismiss = { editingUser = null }
        )
    }

    deletingUser?.let { user ->
        QuestionDialog(
            title = "Delete User",
            message = "Are you sure you want to delete ${user.fullName}?",
            onConfirm = { viewModel.deleteUser(user); deletingUser = null },
            onDismiss = { deletingUser = null }
        )
    }
}

@Composable
private fun UserRow(user: UserEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(user.fullName, modifier = Modifier.weight(2f), fontWeight = FontWeight.Medium)
        Text(if (user.admin) "Yes" else "No", modifier = Modifier.weight(1f))
        Text(user.phone, modifier = Modifier.weight(2f))
        IconButton(onClick = onEdit, modifier = Modifier.weight(0.5f)) {
            Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onDelete, modifier = Modifier.weight(0.5f)) {
            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
        }
    }
}
