package com.hermes.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hermes.app.data.local.database.entities.MessageEntity
import com.hermes.app.data.local.database.entities.SessionEntity

@Database(
    entities = [SessionEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HermesDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun messageDao(): MessageDao

    companion object {
        const val DATABASE_NAME = "hermes_database"
    }
}
