package com.curissystem.curishmi.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.model.ServiceEntry
import com.curissystem.curishmi.model.ServiceEntrySummary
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
    val pdfBytes: ByteArray? = null,
    val signingEntry: ServiceEntry? = null,
    val pageStart: Int = 1,
    val pageSize: Int = 10,
    val summary: ServiceEntrySummary? = null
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
                if (device == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "No device configured") }
                    return@launch
                }
                val api = DeviceApiService.create(device.tcpIpAddress)
                val state = _uiState.value
                val entries = api.getReports(state.pageStart, state.pageSize).body() ?: emptyList()
                val summary = api.getJobsSummary().body()
                _uiState.update {
                    it.copy(
                        entries = entries,
                        users = globalData.hmiUsers,
                        isLoading = false,
                        summary = summary
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun refreshReportsFromStart() {
        _uiState.update { it.copy(pageStart = 1) }
        loadReports()
    }

    fun loadLatestIfNeeded() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val device = globalData.getFirstDevice()
                if (device == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "No device configured") }
                    return@launch
                }
                val api = DeviceApiService.create(device.tcpIpAddress)
                val summary = api.getJobsSummary().body()
                val start = if (summary != null) {
                    maxOf(summary.lastId - (_uiState.value.pageSize - 1), summary.firstId)
                } else {
                    _uiState.value.pageStart
                }
                _uiState.update { it.copy(pageStart = start, summary = summary, isLoading = false) }
                loadReports()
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

    fun openSigning(entry: ServiceEntry) {
        _uiState.update { it.copy(signingEntry = entry) }
    }

    fun cancelSigning() {
        _uiState.update { it.copy(signingEntry = null) }
    }

    fun signReport(entry: ServiceEntry, signer: UserEntry) {
        viewModelScope.launch {
            try {
                val device = globalData.getFirstDevice()
                if (device == null) {
                    _uiState.update { it.copy(errorMessage = "No device configured", signingEntry = null) }
                    return@launch
                }
                val api = DeviceApiService.create(device.tcpIpAddress)
                val signedJob = entry.copy(signatureId = signer.userId.toString())
                val resp = api.signJob(entry.serviceId, signedJob)
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(signingEntry = null, errorMessage = null) }
                    loadReports()
                } else {
                    _uiState.update { it.copy(errorMessage = "Failed to sign report (${resp.code()})", signingEntry = null) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed to sign report: ${e.message}", signingEntry = null) }
            }
        }
    }

    private suspend fun generatePdf(entry: ServiceEntry) {
        try {
            val device = globalData.getFirstDevice()
            val fullEntry = if (device != null) {
                DeviceApiService.create(device.tcpIpAddress).getReport(entry.serviceId).body() ?: entry
            } else entry
            val user = globalData.hmiUsers.firstOrNull { it.userId == fullEntry.userId }
            val pdf = PdfReportGenerator.generate(
                context = context,
                entry = fullEntry,
                user = user,
                chamberSN = globalData.chamberConfig.chamberSN,
                useLocalTime = _uiState.value.useLocalTime
            )
            _uiState.update { it.copy(pdfBytes = pdf, selectedEntry = fullEntry) }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "Failed to generate PDF: ${e.message}") }
        }
    }

    fun toggleTimezone() {
        _uiState.update { it.copy(useLocalTime = !it.useLocalTime) }
        _uiState.value.selectedEntry?.let { selectEntry(it) }
    }

    fun canGoPrevPage(): Boolean {
        val state = _uiState.value
        val firstId = state.summary?.firstId ?: 1
        return firstId < state.pageStart
    }

    fun canGoNextPage(): Boolean {
        val state = _uiState.value
        val lastId = state.summary?.lastId ?: return false
        return lastId > (state.pageStart + (state.pageSize - 1))
    }

    fun prevPage() {
        val state = _uiState.value
        val firstId = state.summary?.firstId ?: 1
        val newStart = maxOf(state.pageStart - state.pageSize, firstId)
        _uiState.update { it.copy(pageStart = newStart) }
        loadReports()
    }

    fun nextPage() {
        val state = _uiState.value
        val lastId = state.summary?.lastId ?: return
        val newStart = minOf(state.pageStart + state.pageSize, lastId)
        _uiState.update { it.copy(pageStart = newStart) }
        loadReports()
    }

    fun firstPage() {
        val firstId = _uiState.value.summary?.firstId ?: 1
        _uiState.update { it.copy(pageStart = firstId) }
        loadReports()
    }

    fun lastPage() {
        val state = _uiState.value
        val summary = state.summary ?: return
        val start = maxOf(summary.lastId - (state.pageSize - 1), summary.firstId)
        _uiState.update { it.copy(pageStart = start) }
        loadReports()
    }

    fun isSigned(entry: ServiceEntry): Boolean {
        val raw = entry.signatureId?.trim()
        return !raw.isNullOrEmpty() && raw != "0"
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
