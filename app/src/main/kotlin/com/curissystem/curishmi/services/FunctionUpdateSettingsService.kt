package com.curissystem.curishmi.services

import com.curissystem.curishmi.data.preferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FunctionUpdateSettingsService @Inject constructor(private val prefs: AppPreferences) {

    private val _useLocalSource = MutableStateFlow(prefs.useLocalSource)
    val useLocalSourceFlow: StateFlow<Boolean> = _useLocalSource.asStateFlow()

    private val _useManualGuid = MutableStateFlow(prefs.useManualGuid)
    val useManualGuidFlow: StateFlow<Boolean> = _useManualGuid.asStateFlow()

    private val _manualGuid = MutableStateFlow(prefs.manualGuid)
    val manualGuidFlow: StateFlow<String> = _manualGuid.asStateFlow()

    var useLocalSource: Boolean
        get() = _useLocalSource.value
        set(value) { prefs.useLocalSource = value; _useLocalSource.value = value }

    var useManualGuid: Boolean
        get() = _useManualGuid.value
        set(value) { prefs.useManualGuid = value; _useManualGuid.value = value }

    var manualGuid: String
        get() = _manualGuid.value
        set(value) { prefs.manualGuid = value; _manualGuid.value = value.trim() }
}
