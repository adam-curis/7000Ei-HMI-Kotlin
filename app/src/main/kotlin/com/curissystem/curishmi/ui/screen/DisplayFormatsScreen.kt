package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.ui.common.SectionHeader
import com.curissystem.curishmi.ui.viewmodel.DisplayFormatsViewModel

/** Mirrors DisplayFormatsContentView — timezone preference toggle. */
@Composable
fun DisplayFormatsScreen(
    navController: NavHostController,
    viewModel: DisplayFormatsViewModel = hiltViewModel()
) {
    val useLocalTime by viewModel.useLocalTimeFlow.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("Display Formats")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Timestamp Display", style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Use Local Time", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (useLocalTime) "Showing local device time" else "Showing UTC time",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Switch(checked = useLocalTime, onCheckedChange = viewModel::setUseLocalTime)
                }

                HorizontalDivider()
                Text(
                    text = "Current setting: ${if (useLocalTime) "Local Time" else "UTC"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
