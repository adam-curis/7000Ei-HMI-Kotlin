package com.curissystem.curishmi.data.repository

import com.curissystem.curishmi.data.local.dao.ConfigDao
import com.curissystem.curishmi.data.local.entity.ConfigDataEntity
import com.curissystem.curishmi.data.preferences.AppPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfigRepository @Inject constructor(
    private val configDao: ConfigDao,
    private val prefs: AppPreferences
) {
    fun observeConfig(): Flow<ConfigDataEntity?> = configDao.observeConfig()
    fun observeConfig(guid: String): Flow<ConfigDataEntity?> = configDao.observeConfigByGuid(guid)

    suspend fun getOrCreate(guid: String): ConfigDataEntity {
        val existing = configDao.getConfigByGuid(guid)
        if (existing != null) return existing
        val new = ConfigDataEntity(guid = guid)
        configDao.insert(new)
        return configDao.getConfigByGuid(guid)!!
    }

    suspend fun save(config: ConfigDataEntity) {
        if (config.id == 0) configDao.insert(config)
        else configDao.update(config)
    }

    suspend fun updateJsonField(
        guid: String,
        updater: (ConfigDataEntity) -> ConfigDataEntity
    ) {
        val current = configDao.getConfigByGuid(guid) ?: return
        configDao.update(updater(current))
    }
}
