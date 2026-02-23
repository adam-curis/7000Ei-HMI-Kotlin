package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.ui.common.LoadingOverlay
import com.curissystem.curishmi.ui.dialog.InfoDialog
import com.curissystem.curishmi.ui.dialog.PinDialog
import com.curissystem.curishmi.ui.theme.CurisBodyText
import com.curissystem.curishmi.ui.theme.CurisLoading
import com.curissystem.curishmi.ui.navigation.Routes
import com.curissystem.curishmi.ui.viewmodel.LandingViewModel

/**
 * MAUI parity: top status bar (time | error strip | date) + center content + bottom 3 icon tabs
 * (Settings/System, Home/Decon, Job Reports). Date tap → PIN → Secret.
 */
@Composable
fun LandingScreen(
    navController: NavHostController,
    viewModel: LandingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSecretPin by remember { mutableStateOf(false) }

    if (uiState.systemLoading) {
        LoadingOverlay("Initializing…")
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // ── Top bar: time | error strip | date (MAUI RowDefinitions 1*,1*,3*,1*,1*) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.currentTime,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = CurisBodyText
            )
            Box(
                modifier = Modifier.weight(3f),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.errorState) {
                    Surface(
                        color = if (uiState.blinkBool) Color.Red else Color.Transparent,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            Text(
                text = uiState.currentDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = CurisBodyText,
                modifier = Modifier.clickable {
                    if (viewModel.bypassPins) {
                        viewModel.selectMenuItem(Routes.SECRET)
                    } else {
                        showSecretPin = true
                    }
                }
            )
        }

        // ── Content area (MAUI 10* row) ──
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (uiState.selectedRoute) {
                Routes.DECON -> DeconScreen(navController = navController)
                Routes.JOB_REPORTS -> JobReportScreen(navController = navController)
                Routes.SETTINGS -> SystemScreen(navController = navController)
                Routes.SECRET -> SecretScreen(navController = navController)
                else -> DeconScreen(navController = navController)
            }
        }

        // ── Bottom nav: 3 icon tabs (MAUI ImageButtons 100px, Spacing 20) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(Color.White),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.selectMenuItem(Routes.SETTINGS) },
                modifier = Modifier.size(100.dp)
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = if (uiState.selectedRoute == Routes.SETTINGS)
                        MaterialTheme.colorScheme.primary else CurisBodyText
                )
            }
            Spacer(Modifier.width(20.dp))
            IconButton(
                onClick = { viewModel.selectMenuItem(Routes.DECON) },
                modifier = Modifier.size(100.dp)
            ) {
                Icon(
                    Icons.Default.Home,
                    contentDescription = "Home",
                    tint = if (uiState.selectedRoute == Routes.DECON)
                        MaterialTheme.colorScheme.primary else CurisBodyText
                )
            }
            Spacer(Modifier.width(20.dp))
            IconButton(
                onClick = { viewModel.selectMenuItem(Routes.JOB_REPORTS) },
                modifier = Modifier.size(100.dp)
            ) {
                Icon(
                    Icons.Default.Assessment,
                    contentDescription = "Job Reports",
                    tint = if (uiState.selectedRoute == Routes.JOB_REPORTS)
                        MaterialTheme.colorScheme.primary else CurisBodyText
                )
            }
        }
    }

    if (showSecretPin) {
        PinDialog(
            prompt = "Please enter PIN to continue.",
            onConfirm = { pin ->
                if (viewModel.verifyPinForSecret(pin)) {
                    showSecretPin = false
                    viewModel.selectMenuItem(Routes.SECRET)
                }
            },
            onDismiss = { showSecretPin = false }
        )
    }

    uiState.pendingInitErrorDialog?.let { message ->
        InfoDialog(
            title = "Initialization Error",
            info = message,
            onDismiss = viewModel::clearInitErrorDialog
        )
    }

    if (uiState.pendingNoDevicesDialog) {
        InfoDialog(
            title = "Error",
            info = "Unable to load decontamination interface. Please verify your Device configuration.",
            onDismiss = viewModel::clearNoDevicesDialog
        )
    }
}
