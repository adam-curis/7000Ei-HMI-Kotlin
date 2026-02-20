package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.network.AuditLogService
import com.curissystem.curishmi.network.LogEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class AuditLogUiState(
    val entries: List<LogEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val useLocalTime: Boolean = true
)

@HiltViewModel
class AuditLogViewModel @Inject constructor(
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuditLogUiState())
    val uiState: StateFlow<AuditLogUiState> = _uiState.asStateFlow()

    private var auditService: AuditLogService? = null

    init {
        setupAuditService()
        refresh()
    }

    private fun setupAuditService() {
        val device = globalData.getFirstDevice()
        val sn = globalData.chamberConfig.chamberSN.ifEmpty { "unknown" }
        auditService = AuditLogService(sn).also { it.setDevice(device) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val entries = auditService?.getLogs() ?: emptyList()
                _uiState.update { it.copy(entries = entries, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun formatTimestamp(isoTimestamp: String, useLocalTime: Boolean): String {
        return try {
            val parseFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
            val date = parseFmt.parse(isoTimestamp) ?: return isoTimestamp
            val displayFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
                timeZone = if (useLocalTime) TimeZone.getDefault() else TimeZone.getTimeZone("UTC")
            }
            displayFmt.format(date)
        } catch (e: Exception) {
            isoTimestamp
        }
    }

    fun toggleTimezone() {
        _uiState.update { it.copy(useLocalTime = !it.useLocalTime) }
    }
}
