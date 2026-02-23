package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.ImageLoader
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.DeviceControlState
import com.curissystem.curishmi.model.EnclosureInstructions
import com.curissystem.curishmi.model.RecipeMeta
import com.curissystem.curishmi.ui.common.*
import com.curissystem.curishmi.ui.dialog.InstructionDialog
import com.curissystem.curishmi.ui.dialog.PinDialog
import com.curissystem.curishmi.ui.dialog.StartDialog
import com.curissystem.curishmi.ui.dialog.StatusDialog
import com.curissystem.curishmi.ui.dialog.UtilitiesDialog
import com.curissystem.curishmi.ui.theme.CurisAbort
import com.curissystem.curishmi.ui.theme.CurisBodyText
import com.curissystem.curishmi.ui.theme.CurisButton
import com.curissystem.curishmi.ui.theme.CurisLabelBlue
import com.curissystem.curishmi.ui.theme.CurisProgressTrack
import com.curissystem.curishmi.ui.viewmodel.DeconViewModel

/**
 * Decon screen — mirrors DeconContentView.xaml.
 * Shows one card per device; each card has enclosure picker, recipe picker,
 * progress bar, and action buttons.
 */
@Composable
fun DeconScreen(
    navController: NavHostController,
    viewModel: DeconViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    data class PendingStart(val deviceIndex: Int, val encIndex: Int, val recIndex: Int, val userId: Int)

    var startDialogDevice by remember { mutableStateOf<Int?>(null) }
    var statusDialogDevice by remember { mutableStateOf<Int?>(null) }
    var utilitiesDialogDevice by remember { mutableStateOf<Int?>(null) }
    var utilityPinPromptDevice by remember { mutableStateOf<Int?>(null) }
    var pendingStart by remember { mutableStateOf<PendingStart?>(null) }
    var instructionDialog by remember { mutableStateOf<EnclosureInstructions?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var selectionByIndex by remember { mutableStateOf<Map<Int, Pair<Int, Int>>>(emptyMap()) }

    if (uiState.isLoading) {
        LoadingOverlay("Loading devices…")
        return
    }

    uiState.errorMessage?.let { msg ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = msg, color = MaterialTheme.colorScheme.error)
        }
        return
    }

    if (uiState.devices.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No devices configured. Please update the configuration.")
        }
        return
    }

    val context = LocalContext.current
    val svgImageLoader = remember {
        ImageLoader.Builder(context).components { add(SvgDecoder.Factory()) }.build()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (uiState.statusMessage != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(uiState.statusMessage ?: "", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = viewModel::clearStatusMessage) { Text("Dismiss") }
                    }
                }
            }
        }

        itemsIndexed(uiState.devices) { index, device ->
            val state = uiState.deviceStates.getOrNull(index) ?: DeviceControlState()
            val sel = selectionByIndex[index] ?: (0 to 0)
            DeviceCard(
                deviceName = device.name,
                state = state,
                imageLoader = svgImageLoader,
                selectedEncIndex = sel.first,
                selectedRecIndex = sel.second,
                onEncSelected = { selectionByIndex = selectionByIndex + (index to (it to sel.second)) },
                onRecSelected = { selectionByIndex = selectionByIndex + (index to (sel.first to it)) },
                onStart = { startDialogDevice = index },
                onAbort = { viewModel.requestAbort(index) },
                onReset = { viewModel.requestReset(index) },
                onClearAbort = { viewModel.clearAbort(index) },
                onViewStatus = { statusDialogDevice = index },
                onUtilities = {
                    if (viewModel.bypassPinsEnabled()) {
                        utilitiesDialogDevice = index
                    } else {
                        utilityPinPromptDevice = index
                    }
                }
            )
        }
    }

    startDialogDevice?.let { idx ->
        val state = uiState.deviceStates.getOrNull(idx) ?: DeviceControlState()
        val sel = selectionByIndex[idx] ?: (0 to 0)
        StartDialog(
            deviceState = state,
            initialEncIndex = sel.first,
            initialRecIndex = sel.second,
            onDismiss = { startDialogDevice = null },
            onStart = { enc, rec, userId ->
                selectionByIndex = selectionByIndex + (idx to (enc to rec))
                val instructions = viewModel.getEnclosureInstructions(enc)
                if (instructions == null) {
                    viewModel.startRun(idx, enc, rec, userId)
                } else {
                    pendingStart = PendingStart(idx, enc, rec, userId)
                    instructionDialog = instructions
                }
                startDialogDevice = null
            }
        )
    }

    instructionDialog?.let { instructions ->
        InstructionDialog(
            instructions = instructions,
            onDismiss = {
                val req = pendingStart
                if (req != null) {
                    viewModel.startRun(req.deviceIndex, req.encIndex, req.recIndex, req.userId)
                }
                pendingStart = null
                instructionDialog = null
            }
        )
    }

    statusDialogDevice?.let { idx ->
        val state = uiState.deviceStates.getOrNull(idx) ?: DeviceControlState()
        StatusDialog(
            deviceState = state,
            onDismiss = { statusDialogDevice = null }
        )
    }

    utilitiesDialogDevice?.let { idx ->
        val state = uiState.deviceStates.getOrNull(idx) ?: DeviceControlState()
        UtilitiesDialog(
            deviceState = state,
            onPullFunctions = { viewModel.pullFunctions(idx) },
            onRunFunction = { fn -> viewModel.runUtilityFunction(idx, fn) },
            onCheckUpdates = { viewModel.checkDeviceUpdates(idx) },
            onUpdateDevice = { viewModel.updateDevice(idx) },
            onDismiss = { utilitiesDialogDevice = null }
        )
    }

    utilityPinPromptDevice?.let { idx ->
        PinDialog(
            prompt = "Enter admin PIN to open Utilities",
            onConfirm = { pin ->
                if (viewModel.verifyAdminPin(pin)) {
                    utilityPinPromptDevice = null
                    utilitiesDialogDevice = idx
                } else {
                    pinError = "Invalid admin PIN"
                }
            },
            onDismiss = { utilityPinPromptDevice = null }
        )
    }

    pinError?.let { message ->
        AlertDialog(
            onDismissRequest = { pinError = null },
            confirmButton = {
                TextButton(onClick = { pinError = null }) { Text("OK") }
            },
            title = { Text("Access denied") },
            text = { Text(message) }
        )
    }
}

// MAUI DeconContentView phase names (mirrors DeconDeviceControl.PHASE_MAP)
private val PHASE_NAMES = arrayOf(
    "Selecting Enclosure", "Safety Period", "Purging Nozzle", "Sampling",
    "Conditioning", "Optimization 1", "Optimization 2", "Aerating", "Extracting", "Recovering"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceCard(
    deviceName: String,
    state: DeviceControlState,
    imageLoader: ImageLoader,
    selectedEncIndex: Int,
    selectedRecIndex: Int,
    onEncSelected: (Int) -> Unit,
    onRecSelected: (Int) -> Unit,
    onStart: () -> Unit,
    onAbort: () -> Unit,
    onReset: () -> Unit,
    onClearAbort: () -> Unit,
    onViewStatus: () -> Unit,
    onUtilities: () -> Unit
) {
    val enclosures = state.enclosureStates
    val enc = enclosures.getOrNull(selectedEncIndex)
    val recipeNames = enc?.recipeNames ?: emptyList()
    val recipeMetas = enc?.recipeMetas ?: emptyList()
    val meta: RecipeMeta? = recipeMetas.getOrNull(selectedRecIndex)
    val recipeName = recipeNames.getOrNull(selectedRecIndex) ?: meta?.name ?: ""
    var encExpanded by remember { mutableStateOf(false) }
    var recExpanded by remember { mutableStateOf(false) }
    val phaseName = if (state.phaseNumber in PHASE_NAMES.indices) PHASE_NAMES[state.phaseNumber] else state.status
    val runningRecipeName = state.enclosureStates.getOrNull(state.currentEnclosure)?.recipeNames?.getOrNull(state.currentRecipe) ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: device image (MAUI skei.png / assets/images/skei.svg)
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data("file:///android_asset/images/skei.svg")
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "7000Ei device",
                modifier = Modifier
                    .width(120.dp)
                    .height(300.dp),
                contentScale = ContentScale.Fit
            )

            // Center: device name (40sp), utilities, serial (17sp), status (25sp), System Status button
            Column(
                modifier = Modifier.weight(1.3f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deviceName,
                        color = CurisBodyText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp
                    )
                    if (state.enabled && state.hasFunctions) {
                        IconButton(onClick = onUtilities) {
                            Icon(Icons.Default.Build, contentDescription = "Utilities", tint = CurisBodyText)
                        }
                    }
                }
                Text(text = state.serialNumber, color = CurisBodyText, fontSize = 17.sp)
                Text(text = state.status, color = CurisBodyText, fontSize = 25.sp)
                if (state.enabled) {
                    OutlinedButton(
                        onClick = onViewStatus,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CurisButton),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CurisButton),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text("System Status", fontWeight = FontWeight.Bold, fontSize = 25.sp)
                    }
                }
            }

            // Right: idle panel (enclosure/recipe/duration/Start) or running panel (phase/recipe/progress/Abort)
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!state.running) {
                    Text("Select Enclosure", color = CurisLabelBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    ExposedDropdownMenuBox(expanded = encExpanded, onExpandedChange = { encExpanded = it }) {
                        OutlinedTextField(
                            value = enc?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = encExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CurisBodyText, unfocusedBorderColor = CurisBodyText, focusedTextColor = CurisBodyText, unfocusedTextColor = CurisBodyText)
                        )
                        DropdownMenu(expanded = encExpanded, onDismissRequest = { encExpanded = false }) {
                            enclosures.forEachIndexed { i, e ->
                                DropdownMenuItem(text = { Text(e.name) }, onClick = { onEncSelected(i); onRecSelected(0); encExpanded = false })
                            }
                        }
                    }
                    Text("Select Recipe", color = CurisLabelBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    ExposedDropdownMenuBox(expanded = recExpanded, onExpandedChange = { recExpanded = it }) {
                        OutlinedTextField(
                            value = recipeName.ifEmpty { "Select Recipe" },
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = recExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CurisBodyText, unfocusedBorderColor = CurisBodyText, focusedTextColor = CurisBodyText, unfocusedTextColor = CurisBodyText)
                        )
                        DropdownMenu(expanded = recExpanded, onDismissRequest = { recExpanded = false }) {
                            recipeNames.forEachIndexed { i, name ->
                                DropdownMenuItem(text = { Text(name) }, onClick = { onRecSelected(i); recExpanded = false })
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estimated duration", color = CurisBodyText, fontSize = 17.sp)
                        Text(meta?.estimatedDuration ?: "-", color = CurisBodyText, fontSize = 17.sp)
                    }
                    when {
                        state.isWaitingOnState -> Text("Waiting on finalization…", color = CurisBodyText, fontSize = 17.sp)
                        state.isDisconnected -> Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Gray, disabledContainerColor = androidx.compose.ui.graphics.Color.Gray)
                        ) { Text("Waiting for connection", color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 25.sp) }
                        !state.isIdleCanInitiateJob -> Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Gray, disabledContainerColor = androidx.compose.ui.graphics.Color.Gray)
                        ) { Text("Starting…", color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 25.sp) }
                        else -> Button(
                            onClick = onStart,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CurisButton),
                            shape = RoundedCornerShape(5.dp)
                        ) { Text("Start Cycle", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, fontSize = 25.sp) }
                    }
                } else {
                    Text(text = phaseName, color = CurisBodyText, fontSize = 40.sp)
                    Text(text = runningRecipeName.ifEmpty { state.status }, color = CurisBodyText, fontSize = 25.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Phase", color = CurisBodyText, fontSize = 17.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LinearProgressIndicator(
                                progress = { state.phaseProgress.toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.height(10.dp).weight(1f),
                                color = CurisButton,
                                trackColor = CurisProgressTrack,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            Text(state.enclosureStatus.messageDisplays.firstOrNull()?.value ?: "", color = CurisBodyText, fontSize = 17.sp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Total", color = CurisBodyText, fontSize = 17.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LinearProgressIndicator(
                                progress = { 0f },
                                modifier = Modifier.height(10.dp).weight(1f),
                                color = CurisButton,
                                trackColor = CurisProgressTrack,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            Text("", color = CurisBodyText, fontSize = 17.sp)
                        }
                    }
                    if (state.canAbort && state.enabled) {
                        OutlinedButton(
                            onClick = onAbort,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CurisAbort),
                            border = androidx.compose.foundation.BorderStroke(3.dp, CurisAbort),
                            shape = RoundedCornerShape(5.dp)
                        ) { Text("Abort Decontamination", fontWeight = FontWeight.Bold, fontSize = 25.sp, color = CurisAbort) }
                    }
                }
            }
        }
    }
}
