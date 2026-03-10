package com.rago.worklogpro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rago.worklogpro.data.local.dao.UserDao
import com.rago.worklogpro.data.local.entity.UserEntity

@Database(entities = [UserEntity::class], version = 1, exportSchema = false)
abstract class WorkLogDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
