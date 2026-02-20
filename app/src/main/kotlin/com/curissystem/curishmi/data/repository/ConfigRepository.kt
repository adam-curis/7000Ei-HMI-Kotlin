package com.curissystem.curishmi.data.repository

import com.curissystem.curishmi.data.local.dao.ConfigDao
import com.curissystem.curishmi.data.local.entity.ConfigDataEntity
import com.curissystem.curishmi.data.preferences.AppPreferences
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfigRepository @Inject constructor(
    private val configDao: ConfigDao,
    private val prefs: AppPreferences
) {
    private val gson = Gson()

    fun observeConfig(): Flow<ConfigDataEntity?> = configDao.observeConfig()

    suspend fun getOrCreate(guid: String): ConfigDataEntity {
        val existing = configDao.getConfig()
        if (existing != null) return existing
        val new = ConfigDataEntity(guid = guid)
        configDao.insert(new)
        return configDao.getConfig()!!
    }

    suspend fun save(config: ConfigDataEntity) {
        if (config.id == 0) configDao.insert(config)
        else configDao.update(config)
    }

    suspend fun updateJsonField(
        id: Int,
        updater: (ConfigDataEntity) -> ConfigDataEntity
    ) {
        val current = configDao.getConfig() ?: return
        configDao.update(updater(current))
    }
}
