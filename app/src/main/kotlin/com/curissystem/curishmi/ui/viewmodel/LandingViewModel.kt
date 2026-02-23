package com.curissystem.curishmi.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.BuildConfig
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.services.PinSettingsService
import com.curissystem.curishmi.util.DebugAgentLog
import com.curissystem.curishmi.services.TimezonePreferenceService
import com.curissystem.curishmi.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class LandingUiState(
    val currentDate: String = "",
    val currentTime: String = "",
    val modelNumber: String = "CURISHMI",
    val serialNumber: String = "HIN00000",
    val versionNumber: String = "App Version: ${BuildConfig.VERSION_NAME}",
    val systemReady: Boolean = false,
    val systemLoading: Boolean = true,
    val selectedRoute: String = Routes.DECON,
    val menuDisabled: Boolean = false,
    val errorState: Boolean = false,
    val errorMessage: String = "",
    val blinkBool: Boolean = true,
    val deconRunning: Boolean = false,
    val deconMessage: String = "",
    val pendingInitErrorDialog: String? = null,
    val pendingNoDevicesDialog: Boolean = false
)

@HiltViewModel
class LandingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val globalData: GlobalData,
    private val pinSettings: PinSettingsService,
    private val timezonePreference: TimezonePreferenceService
) : ViewModel() {

    private val _uiState = MutableStateFlow(LandingUiState())
    val uiState: StateFlow<LandingUiState> = _uiState.asStateFlow()

    val bypassPins: Boolean get() = pinSettings.bypassPins

    init {
        startClock()
        initializeApp()
    }

    fun verifyPinForSecret(pin: String): Boolean =
        globalData.hmiUsers.any { it.admin && !it.isHidden && it.pin == pin }

    private fun startClock() {
        viewModelScope.launch {
            while (isActive) {
                val tz = timezonePreference.currentTimeZone
                val dateFmt = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).apply { timeZone = tz }
                val timeFmt = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).apply { timeZone = tz }
                val now = Date()
                _uiState.update {
                    it.copy(
                        currentDate = dateFmt.format(now),
                        currentTime = "${timeFmt.format(now)} ${timezonePreference.timeZoneLabel}",
                        blinkBool = !it.blinkBool
                    )
                }
                delay(1000)
            }
        }
    }

    @SuppressLint("HardwareIds")
    private fun initializeApp() {
        viewModelScope.launch {
            val deviceId = Settings.Secure.getString(
                context.contentResolver, Settings.Secure.ANDROID_ID
            ) ?: ""

            val maxAttempts = 3
            var success = false
            for (attempt in 1..maxAttempts) {
                try {
                    success = globalData.init(deviceId)
                } catch (e: Exception) {
                    success = false
                }
                if (success) break
                if (attempt < maxAttempts) delay(2000)
            }

            if (success) {
                val chamber = globalData.chamberConfig
                val devices = globalData.devices
                // #region agent log
                DebugAgentLog.log("LandingViewModel.kt:initializeApp", "init_success", mapOf("deviceIdPrefix" to deviceId.take(8), "devicesSize" to devices.size), "H2,H3,H4")
                // #endregion
                _uiState.update {
                    it.copy(
                        systemReady = true,
                        systemLoading = false,
                        modelNumber = chamber.name.ifEmpty { "CURISHMI" },
                        serialNumber = chamber.chamberSN.ifEmpty { "HIN00000" },
                        pendingNoDevicesDialog = devices.isEmpty()
                    )
                }
            } else {
                // #region agent log
                DebugAgentLog.log("LandingViewModel.kt:initializeApp", "init_failed", mapOf("lastInitError" to (globalData.lastInitError.take(100))), "H4")
                // #endregion
                val msg = globalData.lastInitError.ifEmpty { "Initialization failed" }
                _uiState.update {
                    it.copy(
                        systemLoading = false,
                        errorState = true,
                        errorMessage = msg,
                        pendingInitErrorDialog = "The system could not load required data. Please verify the device configuration or restart the application.\n\nDetails: ${msg.lines().firstOrNull() ?: msg}"
                    )
                }
            }
        }
    }

    fun clearInitErrorDialog() {
        _uiState.update { it.copy(pendingInitErrorDialog = null) }
    }

    fun clearNoDevicesDialog() {
        _uiState.update { it.copy(pendingNoDevicesDialog = false) }
    }

    fun selectMenuItem(route: String) {
        if (_uiState.value.menuDisabled) return
        _uiState.update { it.copy(selectedRoute = route) }
    }

    fun setMenuDisabled(disabled: Boolean) {
        _uiState.update { it.copy(menuDisabled = disabled) }
    }
}
