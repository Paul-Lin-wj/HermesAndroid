package com.hermes.app.data.repository

import com.hermes.app.data.local.database.MessageDao
import com.hermes.app.data.local.database.SessionDao
import com.hermes.app.data.local.database.entities.MessageEntity
import com.hermes.app.data.local.database.entities.SessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao,
    private val messageDao: MessageDao
) {
    
    fun getAllSessions(): Flow<List<SessionEntity>> {
        return sessionDao.getAllSessions()
    }

    suspend fun insertSession(session: SessionEntity) {
        sessionDao.insertSession(session)
    }

    suspend fun deleteSession(session: SessionEntity) {
        sessionDao.deleteSession(session)
        messageDao.deleteMessagesBySession(session.id)
    }
}
