package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.network.LogEntry
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.viewmodel.AuditLogViewModel

/** Mirrors AuditLogContentView — replaces SfDataGrid with LazyColumn. */
@Composable
fun AuditLogScreen(
    navController: NavHostController,
    viewModel: AuditLogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("Audit Log", modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (uiState.useLocalTime) "Local" else "UTC", style = MaterialTheme.typography.bodySmall)
                Switch(
                    checked = uiState.useLocalTime,
                    onCheckedChange = { viewModel.toggleTimezone() },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(Icons.Default.Refresh, "Refresh")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        uiState.errorMessage?.let { ErrorBanner(it, {}, Modifier.padding(bottom = 8.dp)) }

        if (uiState.isLoading) {
            LoadingOverlay()
        } else {
            TableHeader(
                headers = listOf("Category", "Message", "Timestamp"),
                weights = listOf(1.5f, 4f, 2f)
            )
            HorizontalDivider()
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.entries) { entry ->
                    AuditLogRow(
                        entry = entry,
                        timestamp = viewModel.formatTimestamp(entry.timestamp, uiState.useLocalTime)
                    )
                    HorizontalDivider()
                }
                if (uiState.entries.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No audit log entries", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogRow(entry: LogEntry, timestamp: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(entry.category, modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
        Text(entry.text, modifier = Modifier.weight(4f), style = MaterialTheme.typography.bodyMedium)
        Text(timestamp, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
    }
}
