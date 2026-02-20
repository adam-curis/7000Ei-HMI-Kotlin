package com.curissystem.curishmi.model

import com.curissystem.curishmi.data.local.entity.UserEntryEntity

data class UserEntry(
    val userId: Int = 0,
    val first: String = "",
    val last: String = "",
    val passwordHash: String = "",
    val pin: String = "",
    val admin: Boolean = false,
    val isDefault: Boolean = false,
    val isHidden: Boolean = false,
    val phone: String = ""
) {
    val fullName get() = "$first $last"

    fun toEntity() = UserEntryEntity(
        userId = userId, first = first, last = last,
        passwordHash = passwordHash, pin = pin,
        admin = admin, isDefault = isDefault,
        isHidden = isHidden, phone = phone
    )
}

fun UserEntryEntity.toDomain() = UserEntry(
    userId = userId, first = first, last = last,
    passwordHash = passwordHash, pin = pin,
    admin = admin, isDefault = isDefault,
    isHidden = isHidden, phone = phone
)
