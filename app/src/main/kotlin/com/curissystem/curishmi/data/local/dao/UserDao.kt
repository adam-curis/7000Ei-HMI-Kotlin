package com.curissystem.curishmi.data.local.dao

import androidx.room.*
import com.curissystem.curishmi.data.local.entity.UserEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM user_entries WHERE is_hidden = 0")
    fun observeVisibleUsers(): Flow<List<UserEntryEntity>>

    @Query("SELECT * FROM user_entries")
    suspend fun getAllUsers(): List<UserEntryEntity>

    @Query("SELECT * FROM user_entries WHERE user_id = :userId")
    suspend fun getUserById(userId: Int): UserEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntryEntity)

    @Update
    suspend fun update(user: UserEntryEntity)

    @Delete
    suspend fun delete(user: UserEntryEntity)

    @Query("DELETE FROM user_entries WHERE user_id = :userId")
    suspend fun deleteById(userId: Int)
}
