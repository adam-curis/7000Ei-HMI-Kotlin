package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.curissystem.curishmi.model.CurisMenuItem
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SystemUiState(
    val menuItems: List<CurisMenuItem> = emptyList(),
    val selectedRoute: String? = null
)

@HiltViewModel
class SystemViewModel @Inject constructor(
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SystemUiState(
            menuItems = listOf(
                CurisMenuItem("Display Formats", "Display Formats", Routes.DISPLAY_FORMATS),
                CurisMenuItem("Secret", "Debug / Secret", Routes.SECRET)
            )
        )
    )
    val uiState: StateFlow<SystemUiState> = _uiState.asStateFlow()

    fun selectMenu(route: String) {
        _uiState.update { it.copy(selectedRoute = route) }
    }
}
