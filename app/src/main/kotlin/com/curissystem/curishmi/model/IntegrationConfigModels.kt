package com.curissystem.curishmi.model

import com.google.gson.annotations.SerializedName

data class LoginModel(
    @SerializedName("Username") val username: String,
    @SerializedName("Password") val password: String,
    @SerializedName("RememberMe") val rememberMe: Boolean = false
)

data class LoginResult(
    @SerializedName(value = "Token", alternate = ["token"]) val token: String = ""
)

data class ChamberRegistrationRequest(
    @SerializedName("GUID") val guid: String,
    @SerializedName("DeviceType") val deviceType: String = "hdtCURISHMI"
)

data class ChamberConfig(
    @SerializedName("ConfigEncodedString") val configEncodedString: String = "",
    @SerializedName("HashValue") val hashValue: String = "",
    @SerializedName("Revision") val revision: Int = 0
)

data class ServiceEntrySummary(
    @SerializedName("FirstId") val firstId: Int = 1,
    @SerializedName("LastId") val lastId: Int = 1
)
