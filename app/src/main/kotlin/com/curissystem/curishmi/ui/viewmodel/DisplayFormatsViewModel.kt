package com.curissystem.curishmi.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.curissystem.curishmi.services.TimezonePreferenceService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class DisplayFormatsViewModel @Inject constructor(
    private val timezoneService: TimezonePreferenceService
) : ViewModel() {

    val useLocalTimeFlow: StateFlow<Boolean> = timezoneService.useLocalTimeFlow

    fun setUseLocalTime(value: Boolean) {
        timezoneService.useLocalTime = value
    }
}
