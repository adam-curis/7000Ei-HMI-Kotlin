package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.curissystem.curishmi.model.CurisMenuItem
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.UserEntry
import com.curissystem.curishmi.services.PinSettingsService
import com.curissystem.curishmi.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SystemUiState(
    val menuItems: List<CurisMenuItem> = emptyList(),
    val selectedRoute: String? = null,
    val bypassPins: Boolean = false,
    val admins: List<UserEntry> = emptyList()
)

@HiltViewModel
class SystemViewModel @Inject constructor(
    private val globalData: GlobalData,
    pinSettings: PinSettingsService
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SystemUiState(
            menuItems = listOf(
                CurisMenuItem("User Admin", "User Administration", Routes.USER_ADMIN),
                CurisMenuItem("Audit Log", "Audit Log", Routes.AUDIT_LOG),
                CurisMenuItem("Display Formats", "Display Format", Routes.DISPLAY_FORMATS),
                CurisMenuItem("Update", "Update", Routes.SETTINGS)
            ),
            selectedRoute = Routes.USER_ADMIN,
            bypassPins = pinSettings.bypassPins,
            admins = globalData.hmiUsers.filter { it.admin && !it.isHidden }
        )
    )
    val uiState: StateFlow<SystemUiState> = _uiState.asStateFlow()

    fun selectMenu(route: String) {
        _uiState.update { it.copy(selectedRoute = route) }
    }

    fun verifyAdminPin(pin: String): Boolean =
        _uiState.value.admins.any { it.pin == pin }
}
