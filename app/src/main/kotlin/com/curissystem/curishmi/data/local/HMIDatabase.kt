package com.curissystem.curishmi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.curissystem.curishmi.data.local.dao.ConfigDao
import com.curissystem.curishmi.data.local.dao.UserDao
import com.curissystem.curishmi.data.local.entity.ConfigDataEntity
import com.curissystem.curishmi.data.local.entity.UserEntryEntity

@Database(
    entities = [ConfigDataEntity::class, UserEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HMIDatabase : RoomDatabase() {
    abstract fun configDao(): ConfigDao
    abstract fun userDao(): UserDao
}
