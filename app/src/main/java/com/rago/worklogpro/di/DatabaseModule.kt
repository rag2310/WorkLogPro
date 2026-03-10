package com.rago.worklogpro.di

import android.content.Context
import androidx.room.Room
import com.rago.worklogpro.data.local.WorkLogDatabase
import com.rago.worklogpro.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideWorkLogDatabase(
        @ApplicationContext context: Context
    ): WorkLogDatabase {
        return Room.databaseBuilder(
            context,
            WorkLogDatabase::class.java,
            "worklog_db"
        ).build()
    }

    @Provides
    fun provideUserDao(database: WorkLogDatabase): UserDao {
        return database.userDao()
    }
}
