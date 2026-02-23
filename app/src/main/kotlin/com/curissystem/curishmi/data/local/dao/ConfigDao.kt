package com.curissystem.curishmi.data.local.dao

import androidx.room.*
import com.curissystem.curishmi.data.local.entity.ConfigDataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConfigDao {

    @Query("SELECT * FROM ConfigData LIMIT 1")
    suspend fun getConfig(): ConfigDataEntity?

    @Query("SELECT * FROM ConfigData WHERE guid = :guid LIMIT 1")
    suspend fun getConfigByGuid(guid: String): ConfigDataEntity?

    @Query("SELECT * FROM ConfigData LIMIT 1")
    fun observeConfig(): Flow<ConfigDataEntity?>

    @Query("SELECT * FROM ConfigData WHERE guid = :guid LIMIT 1")
    fun observeConfigByGuid(guid: String): Flow<ConfigDataEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: ConfigDataEntity): Long

    @Update
    suspend fun update(config: ConfigDataEntity)

    @Query("DELETE FROM ConfigData")
    suspend fun deleteAll()
}
