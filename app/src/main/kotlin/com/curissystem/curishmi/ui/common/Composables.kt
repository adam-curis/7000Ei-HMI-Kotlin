package com.curissystem.curishmi.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.curissystem.curishmi.ui.theme.StatusComplete
import com.curissystem.curishmi.ui.theme.StatusDisconnected
import com.curissystem.curishmi.ui.theme.StatusError
import com.curissystem.curishmi.ui.theme.StatusRunning

/** Reusable loading overlay */
@Composable
fun LoadingOverlay(message: String = "Loading…") {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator()
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Simple section header card */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Status chip using device status string to pick color */
@Composable
fun StatusChip(status: String, modifier: Modifier = Modifier) {
    val color = when {
        status.equals("running", true) || status.contains("phase", true) -> StatusRunning
        status.equals("complete", true) || status.equals("completed", true) -> StatusComplete
        status.equals("error", true) || status.contains("error", true) -> StatusError
        status.equals("disconnected", true) -> StatusDisconnected
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** A simple data table row */
@Composable
fun TableRow(cells: List<String>, weights: List<Float>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        cells.forEachIndexed { i, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(weights.getOrElse(i) { 1f }).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** Table header row */
@Composable
fun TableHeader(headers: List<String>, weights: List<Float>, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            headers.forEachIndexed { i, header ->
                Text(
                    text = header,
                    modifier = Modifier.weight(weights.getOrElse(i) { 1f }).padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Error banner */
@Composable
fun ErrorBanner(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    }
}

/** Progress bar with label */
@Composable
fun LabeledProgressBar(label: String, progress: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    }
}
