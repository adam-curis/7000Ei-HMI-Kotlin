package com.curissystem.curishmi.services

import com.curissystem.curishmi.data.preferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinSettingsService @Inject constructor(private val prefs: AppPreferences) {

    private val _bypassPins = MutableStateFlow(prefs.bypassPins)
    val bypassPinsFlow: StateFlow<Boolean> = _bypassPins.asStateFlow()

    var bypassPins: Boolean
        get() = _bypassPins.value
        set(value) {
            prefs.bypassPins = value
            _bypassPins.value = value
        }
}
