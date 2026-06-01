package com.hermes.app.di

import android.content.Context
import androidx.room.Room
import com.hermes.app.data.local.database.HermesDatabase
import com.hermes.app.data.local.database.MessageDao
import com.hermes.app.data.local.database.SessionDao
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
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideHermesDatabase(
        @ApplicationContext context: Context
    ): HermesDatabase {
        return Room.databaseBuilder(
            context,
            HermesDatabase::class.java,
            HermesDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideSessionDao(database: HermesDatabase): SessionDao {
        return database.sessionDao()
    }

    @Provides
    @Singleton
    fun provideMessageDao(database: HermesDatabase): MessageDao {
        return database.messageDao()
    }
}
