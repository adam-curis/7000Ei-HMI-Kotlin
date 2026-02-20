package com.curissystem.curishmi.di

import android.content.Context
import androidx.room.Room
import com.curissystem.curishmi.data.local.HMIDatabase
import com.curissystem.curishmi.data.local.dao.ConfigDao
import com.curissystem.curishmi.data.local.dao.UserDao
import com.curissystem.curishmi.data.preferences.AppPreferences
import com.curissystem.curishmi.data.repository.ConfigRepository
import com.curissystem.curishmi.data.repository.UserRepository
import com.curissystem.curishmi.model.GlobalData
import com.curissystem.curishmi.network.DeviceApiService
import com.curissystem.curishmi.network.AuditApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHMIDatabase(@ApplicationContext context: Context): HMIDatabase {
        return Room.databaseBuilder(
            context,
            HMIDatabase::class.java,
            ".CURISHMI.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideConfigDao(db: HMIDatabase): ConfigDao = db.configDao()

    @Provides
    @Singleton
    fun provideUserDao(db: HMIDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideAppPreferences(@ApplicationContext context: Context): AppPreferences =
        AppPreferences(context)

    @Provides
    @Singleton
    fun provideConfigRepository(
        configDao: ConfigDao,
        appPreferences: AppPreferences
    ): ConfigRepository = ConfigRepository(configDao, appPreferences)

    @Provides
    @Singleton
    fun provideUserRepository(
        userDao: UserDao
    ): UserRepository = UserRepository(userDao)

    @Provides
    @Singleton
    fun provideGlobalData(
        configRepository: ConfigRepository,
        userRepository: UserRepository,
        appPreferences: AppPreferences
    ): GlobalData = GlobalData(configRepository, userRepository, appPreferences)
}
