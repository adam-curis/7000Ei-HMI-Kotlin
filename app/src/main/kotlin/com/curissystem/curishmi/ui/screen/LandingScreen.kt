package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.CurisMenuItem
import com.curissystem.curishmi.ui.common.LoadingOverlay
import com.curissystem.curishmi.ui.common.StatusChip
import com.curissystem.curishmi.ui.viewmodel.LandingViewModel

/**
 * Main landing screen — mirrors LandingView.xaml.
 * Left rail: navigation menu. Right: current content screen.
 */
@Composable
fun LandingScreen(
    navController: NavHostController,
    viewModel: LandingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.systemLoading) {
        LoadingOverlay("Initializing…")
        return
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // ── Left navigation rail ─────────────────────────────────────────────
        NavigationRail(
            modifier = Modifier
                .width(180.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Spacer(Modifier.height(16.dp))

            // App info header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = uiState.modelNumber,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = uiState.serialNumber, style = MaterialTheme.typography.bodySmall)
                Text(text = uiState.currentTime, style = MaterialTheme.typography.bodySmall)
                Text(text = uiState.currentDate, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            // Menu items
            LazyColumn {
                items(uiState.menuItems) { item ->
                    MenuItemRow(
                        item = item,
                        isSelected = uiState.selectedRoute == item.route,
                        enabled = !uiState.menuDisabled,
                        onClick = { viewModel.selectMenuItem(item.route) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if (uiState.errorState) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ── Right content area ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            when (uiState.selectedRoute) {
                com.curissystem.curishmi.ui.navigation.Routes.DECON ->
                    DeconScreen(navController = navController)
                com.curissystem.curishmi.ui.navigation.Routes.JOB_REPORTS ->
                    JobReportScreen(navController = navController)
                com.curissystem.curishmi.ui.navigation.Routes.SETTINGS ->
                    SettingsScreen(navController = navController)
                com.curissystem.curishmi.ui.navigation.Routes.USER_ADMIN ->
                    UserAdministrationScreen(navController = navController)
                com.curissystem.curishmi.ui.navigation.Routes.AUDIT_LOG ->
                    AuditLogScreen(navController = navController)
                else -> DeconScreen(navController = navController)
            }
        }
    }
}

@Composable
private fun MenuItemRow(
    item: CurisMenuItem,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected)
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    else
        MaterialTheme.colorScheme.surface.copy(alpha = 0f)

    Surface(
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = item.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}
