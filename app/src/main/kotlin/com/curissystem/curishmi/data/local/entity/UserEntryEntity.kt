package com.curissystem.curishmi.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Mirrors the C# UserEntry model / user_entries SQLite table. */
@Entity(tableName = "user_entries")
data class UserEntryEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: Int = 0,

    @ColumnInfo(name = "first")
    val first: String = "",

    @ColumnInfo(name = "last")
    val last: String = "",

    @ColumnInfo(name = "password_hash")
    val passwordHash: String = "",

    @ColumnInfo(name = "pin")
    val pin: String = "",

    @ColumnInfo(name = "admin")
    val admin: Boolean = false,

    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,

    @ColumnInfo(name = "is_hidden")
    val isHidden: Boolean = false,

    @ColumnInfo(name = "phone")
    val phone: String = ""
)
