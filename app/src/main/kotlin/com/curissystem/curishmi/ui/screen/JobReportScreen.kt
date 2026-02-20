package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.clickable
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
import com.curissystem.curishmi.model.ServiceEntry
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.dialog.JobDetailDialog
import com.curissystem.curishmi.ui.viewmodel.JobReportViewModel

/** Mirrors JobReportContentView — replaces SfDataGrid with LazyColumn. */
@Composable
fun JobReportScreen(
    navController: NavHostController,
    viewModel: JobReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("Job Reports", modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (uiState.useLocalTime) "Local" else "UTC", style = MaterialTheme.typography.bodySmall)
                Switch(
                    checked = uiState.useLocalTime,
                    onCheckedChange = { viewModel.toggleTimezone() },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(onClick = { viewModel.loadReports() }) {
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
                headers = listOf("Enclosure", "Recipe", "Start", "Stop", "User", ""),
                weights = listOf(1.5f, 1.5f, 2f, 2f, 2f, 0.8f)
            )
            HorizontalDivider()
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.entries) { entry ->
                    JobReportRow(
                        entry = entry,
                        userName = viewModel.getUserName(entry.userId),
                        startFormatted = viewModel.formatTimestamp(entry.startUtc, uiState.useLocalTime),
                        stopFormatted = viewModel.formatTimestamp(entry.stopUtc, uiState.useLocalTime),
                        onClick = { viewModel.selectEntry(entry) }
                    )
                    HorizontalDivider()
                }
                if (uiState.entries.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No job reports available")
                        }
                    }
                }
            }
        }
    }

    uiState.selectedEntry?.let { entry ->
        JobDetailDialog(
            entry = entry,
            pdfBytes = uiState.pdfBytes,
            useLocalTime = uiState.useLocalTime,
            getUserName = viewModel::getUserName,
            onDismiss = { viewModel.clearSelection() }
        )
    }
}

@Composable
private fun JobReportRow(
    entry: ServiceEntry,
    userName: String,
    startFormatted: String,
    stopFormatted: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(entry.enclosureName, modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
        Text(entry.recipeName, modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
        Text(startFormatted, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
        Text(stopFormatted, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
        Text(userName, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
        val badge = when {
            entry.completed -> "✓"
            entry.aborted -> "✗"
            else -> "…"
        }
        Text(badge, modifier = Modifier.weight(0.8f))
    }
}
