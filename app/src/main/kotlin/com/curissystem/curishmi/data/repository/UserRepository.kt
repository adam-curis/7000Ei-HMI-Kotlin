package com.curissystem.curishmi.data.repository

import com.curissystem.curishmi.data.local.dao.UserDao
import com.curissystem.curishmi.model.UserEntry
import com.curissystem.curishmi.model.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(private val userDao: UserDao) {

    fun observeVisibleUsers(): Flow<List<UserEntry>> =
        userDao.observeVisibleUsers().map { list -> list.map { it.toDomain() } }

    suspend fun getAllUsers(): List<UserEntry> =
        userDao.getAllUsers().map { it.toDomain() }

    suspend fun getUserById(userId: Int): UserEntry? =
        userDao.getUserById(userId)?.toDomain()

    suspend fun save(user: UserEntry) = userDao.insert(user.toEntity())

    suspend fun update(user: UserEntry) = userDao.update(user.toEntity())

    suspend fun delete(user: UserEntry) = userDao.delete(user.toEntity())

    suspend fun deleteById(userId: Int) = userDao.deleteById(userId)
}
