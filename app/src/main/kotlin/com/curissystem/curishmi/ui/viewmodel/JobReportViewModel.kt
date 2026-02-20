package com.curissystem.curishmi.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.ServiceEntry
import com.curissystem.curishmi.model.UserEntry
import com.curissystem.curishmi.network.DeviceApiService
import com.curissystem.curishmi.util.PdfReportGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class JobReportUiState(
    val entries: List<ServiceEntry> = emptyList(),
    val users: List<UserEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val useLocalTime: Boolean = true,
    val selectedEntry: ServiceEntry? = null,
    val pdfBytes: ByteArray? = null
)

@HiltViewModel
class JobReportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val globalData: GlobalData
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobReportUiState())
    val uiState: StateFlow<JobReportUiState> = _uiState.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val device = globalData.getFirstDevice()
                val entries = if (device != null) {
                    val api = DeviceApiService.create(device.tcpIpAddress)
                    api.getJobs().body() ?: emptyList()
                } else emptyList()

                _uiState.update { it.copy(entries = entries, users = globalData.hmiUsers, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun selectEntry(entry: ServiceEntry) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedEntry = entry, pdfBytes = null) }
            generatePdf(entry)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedEntry = null, pdfBytes = null) }
    }

    private suspend fun generatePdf(entry: ServiceEntry) {
        try {
            val user = globalData.hmiUsers.firstOrNull { it.userId == entry.userId }
            val pdf = PdfReportGenerator.generate(
                context = context,
                entry = entry,
                user = user,
                chamberSN = globalData.chamberConfig.chamberSN,
                useLocalTime = _uiState.value.useLocalTime
            )
            _uiState.update { it.copy(pdfBytes = pdf) }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "Failed to generate PDF: ${e.message}") }
        }
    }

    fun toggleTimezone() {
        _uiState.update { it.copy(useLocalTime = !it.useLocalTime) }
        _uiState.value.selectedEntry?.let { selectEntry(it) }
    }

    fun formatTimestamp(isoTimestamp: String?, useLocalTime: Boolean): String {
        if (isoTimestamp.isNullOrEmpty()) return ""
        return try {
            val parseFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = parseFmt.parse(isoTimestamp) ?: return isoTimestamp
            val displayFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).apply {
                timeZone = if (useLocalTime) TimeZone.getDefault() else TimeZone.getTimeZone("UTC")
            }
            displayFmt.format(date)
        } catch (e: Exception) {
            isoTimestamp
        }
    }

    fun getUserName(userId: Int): String =
        globalData.hmiUsers.firstOrNull { it.userId == userId }?.fullName ?: "Unknown"
}
