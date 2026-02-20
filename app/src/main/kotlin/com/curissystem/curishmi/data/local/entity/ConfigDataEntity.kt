package com.curissystem.curishmi.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Mirrors the C# ConfigData EF model stored in SQLite.
 * All JSON blobs are stored as strings; deserialization into domain objects
 * is handled by ConfigRepository.
 */
@Entity(tableName = "ConfigData")
data class ConfigDataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val guid: String = "",
    val jsonRoutines: String = "",
    val jsonDevices: String = "",
    val jsonPrograms: String = "",
    val jsonAttributes: String = "",
    val jsonChamber: String = "",
    val jsonCustomer: String = "",
    val jsonEmail: String = "",
    val jsonWeb: String = "",
    val jsonHMIVariables: String = "",
    val jsonPhaseAlerts: String = "",
    val jsonInstructions: String = "",
    val jsonJobPostConfig: String = "",
    val jsonError: String? = null,
    val jsonDeviceConfigList: String = "",
    val lastUpdate: Long? = null
)
