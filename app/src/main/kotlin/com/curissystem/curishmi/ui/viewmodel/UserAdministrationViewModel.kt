package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.UserEntry
import com.curissystem.curishmi.network.DeviceApiService
import com.curissystem.curishmi.services.BypassUserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserAdminUiState(
    val users: List<UserEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class UserAdministrationViewModel @Inject constructor(
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserAdminUiState())
    val uiState: StateFlow<UserAdminUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val device = globalData.getFirstDevice()
                val users = if (device != null) {
                    val api = DeviceApiService.create(device.tcpIpAddress)
                    val resp = api.getUsers()
                    if (resp.isSuccessful) {
                        val list = (resp.body() ?: emptyList()).toMutableList()
                        BypassUserProfile.ensurePresent(list)
                        globalData.hmiUsers = list
                        list
                    } else {
                        fallbackUsers()
                    }
                } else {
                    fallbackUsers()
                }
                _uiState.update { it.copy(users = users.filter { u -> !u.isHidden }, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun saveUser(user: UserEntry) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val device = globalData.getFirstDevice()
                if (device != null) {
                    val api = DeviceApiService.create(device.tcpIpAddress)
                    val isNew = user.userId == 0
                    val resp = if (isNew) api.addUser(user) else api.updateUser(user.userId, user)
                    if (resp.isSuccessful) {
                        loadUsers()
                        _uiState.update { it.copy(successMessage = "User saved") }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to save user") }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteUser(user: UserEntry) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val device = globalData.getFirstDevice()
                if (device != null) {
                    val api = DeviceApiService.create(device.tcpIpAddress)
                    api.deleteUser(user.userId)
                    loadUsers()
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun fallbackUsers(): List<UserEntry> {
        val users = mutableListOf(
            UserEntry(9001, "Curis", "Admin", "", "121357", true, false, true, "800-928-8708"),
            UserEntry(9002, "Manufacturer", "Admin", "", "179358", true, false, true, "xxx-xxx-xxxx")
        )
        BypassUserProfile.ensurePresent(users)
        globalData.hmiUsers = users
        return users
    }
}
