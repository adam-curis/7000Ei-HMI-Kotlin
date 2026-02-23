package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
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
import com.curissystem.curishmi.ui.dialog.SignatureDialog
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
                headers = listOf("Job ID", "Enclosure", "Recipe", "Start", "Stop", "User", "Sign", "View", "Result"),
                weights = listOf(1.3f, 1.3f, 1.3f, 1.7f, 1.7f, 1.2f, 0.7f, 0.7f, 0.7f)
            )
            HorizontalDivider()
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.entries) { entry ->
                    JobReportRow(
                        entry = entry,
                        userName = viewModel.getUserName(entry.userId),
                        startFormatted = viewModel.formatTimestamp(entry.startTime ?: entry.startUtc, uiState.useLocalTime),
                        stopFormatted = viewModel.formatTimestamp(entry.stopTime ?: entry.stopUtc, uiState.useLocalTime),
                        isSigned = viewModel.isSigned(entry),
                        onSign = { viewModel.openSigning(entry) },
                        onView = { viewModel.selectEntry(entry) }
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

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Start ${uiState.pageStart}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(end = 8.dp)
                )
                IconButton(onClick = { viewModel.firstPage() }, enabled = viewModel.canGoPrevPage()) {
                    Icon(Icons.Default.FirstPage, contentDescription = "First page")
                }
                IconButton(onClick = { viewModel.prevPage() }, enabled = viewModel.canGoPrevPage()) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous page")
                }
                IconButton(onClick = { viewModel.nextPage() }, enabled = viewModel.canGoNextPage()) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next page")
                }
                IconButton(onClick = { viewModel.lastPage() }, enabled = viewModel.canGoNextPage()) {
                    Icon(Icons.Default.LastPage, contentDescription = "Last page")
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

    uiState.signingEntry?.let { entry ->
        SignatureDialog(
            users = uiState.users,
            onSign = { user, _ ->
                viewModel.signReport(entry, user)
            },
            onDismiss = { viewModel.cancelSigning() }
        )
    }
}

@Composable
private fun JobReportRow(
    entry: ServiceEntry,
    userName: String,
    startFormatted: String,
    stopFormatted: String,
    isSigned: Boolean,
    onSign: () -> Unit,
    onView: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildJobId(entry),
            modifier = Modifier.weight(1.3f),
            style = MaterialTheme.typography.bodySmall
        )
        Text(entry.enclosureName, modifier = Modifier.weight(1.3f), style = MaterialTheme.typography.bodyMedium)
        Text(entry.recipeName, modifier = Modifier.weight(1.3f), style = MaterialTheme.typography.bodyMedium)
        Text(startFormatted, modifier = Modifier.weight(1.7f), style = MaterialTheme.typography.bodySmall)
        Text(stopFormatted, modifier = Modifier.weight(1.7f), style = MaterialTheme.typography.bodySmall)
        Text(userName, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall)

        IconButton(
            modifier = Modifier.weight(0.7f),
            onClick = onSign,
            enabled = !isSigned
        ) {
            Icon(
                imageVector = if (isSigned) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = if (isSigned) "Signed" else "Sign report"
            )
        }

        IconButton(
            modifier = Modifier.weight(0.7f),
            onClick = onView
        ) {
            Icon(Icons.Default.Visibility, contentDescription = "View report")
        }

        val badge = when {
            entry.completed -> "✓"
            entry.aborted -> "✗"
            else -> "…"
        }
        Text(badge, modifier = Modifier.weight(0.7f))
    }
}

private fun buildJobId(entry: ServiceEntry): String {
    val startPart = entry.startUtc?.take(10)?.replace("-", "") ?: "00000000"
    return "${startPart}_JR${entry.serviceId.toString().padStart(5, '0')}"
}
