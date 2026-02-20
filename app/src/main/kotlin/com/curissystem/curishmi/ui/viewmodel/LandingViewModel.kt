package com.curissystem.curishmi.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.BuildConfig
import com.curissystem.curishmi.model.CurisMenuItem
import com.curissystem.curishmi.model.GlobalData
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
    val menuItems: List<CurisMenuItem> = emptyList(),
    val selectedRoute: String = Routes.DECON,
    val menuDisabled: Boolean = false,
    val errorState: Boolean = false,
    val errorMessage: String = "",
    val deconRunning: Boolean = false,
    val deconMessage: String = ""
)

@HiltViewModel
class LandingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(LandingUiState())
    val uiState: StateFlow<LandingUiState> = _uiState.asStateFlow()

    init {
        buildMenu()
        startClock()
        initializeApp()
    }

    private fun buildMenu() {
        _uiState.update {
            it.copy(
                menuItems = listOf(
                    CurisMenuItem("Decon", "Home", Routes.DECON),
                    CurisMenuItem("Job Reports", "Job Reports", Routes.JOB_REPORTS),
                    CurisMenuItem("Update", "Update", Routes.SETTINGS),
                    CurisMenuItem("User Admin", "User Administration", Routes.USER_ADMIN),
                    CurisMenuItem("Audit Log", "Audit Log", Routes.AUDIT_LOG)
                )
            )
        }
    }

    private fun startClock() {
        viewModelScope.launch {
            val dateFmt = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())
            val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            while (isActive) {
                val now = Date()
                _uiState.update {
                    it.copy(currentDate = dateFmt.format(now), currentTime = timeFmt.format(now))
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
                val device = globalData.getFirstDevice()
                _uiState.update {
                    it.copy(
                        systemReady = true,
                        systemLoading = false,
                        modelNumber = chamber.name.ifEmpty { "CURISHMI" },
                        serialNumber = chamber.chamberSN.ifEmpty { "HIN00000" }
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        systemLoading = false,
                        errorState = true,
                        errorMessage = globalData.lastInitError.ifEmpty { "Initialization failed" }
                    )
                }
            }
        }
    }

    fun selectMenuItem(route: String) {
        if (_uiState.value.menuDisabled) return
        _uiState.update { it.copy(selectedRoute = route) }
    }

    fun setMenuDisabled(disabled: Boolean) {
        _uiState.update { it.copy(menuDisabled = disabled) }
    }
}
