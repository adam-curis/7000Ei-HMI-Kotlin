package com.curissystem.curishmi.data.preferences

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps SharedPreferences for all app-level settings.
 * Replaces MAUI Preferences static API used by TimezonePreferenceService,
 * PinSettingsService, FunctionUpdateSettingsService, and ConfigUpdateSourceService.
 */
@Singleton
class AppPreferences @Inject constructor(@ApplicationContext context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("curis_hmi_prefs", Context.MODE_PRIVATE)

    // ── Timezone ──────────────────────────────────────────────────────────────
    var useLocalTime: Boolean
        get() = prefs.getBoolean(KEY_TIMEZONE, true)
        set(value) = prefs.edit().putBoolean(KEY_TIMEZONE, value).apply()

    // ── PIN bypass ────────────────────────────────────────────────────────────
    var bypassPins: Boolean
        get() = prefs.getBoolean(KEY_BYPASS_PINS, false)
        set(value) = prefs.edit().putBoolean(KEY_BYPASS_PINS, value).apply()

    // ── Function-update source ────────────────────────────────────────────────
    var useLocalSource: Boolean
        get() = prefs.getBoolean(KEY_LOCAL_SOURCE, false)
        set(value) = prefs.edit().putBoolean(KEY_LOCAL_SOURCE, value).apply()

    var useManualGuid: Boolean
        get() = prefs.getBoolean(KEY_MANUAL_GUID_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_MANUAL_GUID_ENABLED, value).apply()

    var manualGuid: String
        get() = prefs.getString(KEY_MANUAL_GUID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_MANUAL_GUID, value.trim()).apply()

    // ── Config update source ──────────────────────────────────────────────────
    var configUpdateSource: String
        get() = prefs.getString(KEY_CONFIG_UPDATE_SOURCE, "device") ?: "device"
        set(value) = prefs.edit().putString(KEY_CONFIG_UPDATE_SOURCE, value).apply()

    // ── App language ──────────────────────────────────────────────────────────
    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    companion object {
        private const val KEY_TIMEZONE = "Global_UseLocalTime"
        private const val KEY_BYPASS_PINS = "PinSettings_BypassPins"
        private const val KEY_LOCAL_SOURCE = "FunctionUpdate_UseLocalSource"
        private const val KEY_MANUAL_GUID_ENABLED = "FunctionUpdate_UseManualGuid"
        private const val KEY_MANUAL_GUID = "FunctionUpdate_ManualGuid"
        private const val KEY_CONFIG_UPDATE_SOURCE = "ConfigUpdate_Source"
        private const val KEY_LANGUAGE = "app_language"
    }
}
