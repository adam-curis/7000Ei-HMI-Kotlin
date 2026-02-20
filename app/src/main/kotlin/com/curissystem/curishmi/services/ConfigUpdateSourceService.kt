package com.curissystem.curishmi.services

import com.curissystem.curishmi.data.preferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfigUpdateSourceService @Inject constructor(private val prefs: AppPreferences) {

    private val _source = MutableStateFlow(prefs.configUpdateSource)
    val sourceFlow: StateFlow<String> = _source.asStateFlow()

    var source: String
        get() = _source.value
        set(value) { prefs.configUpdateSource = value; _source.value = value }

    val isDeviceSource get() = source == "device"
    val isLocalSource get() = source == "local"
}
