package com.curissystem.curishmi.services

import com.curissystem.curishmi.data.preferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimezonePreferenceService @Inject constructor(private val prefs: AppPreferences) {

    private val _useLocalTime = MutableStateFlow(prefs.useLocalTime)
    val useLocalTimeFlow: StateFlow<Boolean> = _useLocalTime.asStateFlow()

    var useLocalTime: Boolean
        get() = _useLocalTime.value
        set(value) {
            prefs.useLocalTime = value
            _useLocalTime.value = value
        }

    val currentTimeZone: TimeZone
        get() = if (useLocalTime) TimeZone.getDefault() else TimeZone.getTimeZone("UTC")

    val timeZoneLabel: String
        get() = if (useLocalTime) "Local" else "UTC"
}
