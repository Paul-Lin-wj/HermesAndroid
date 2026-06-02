package com.hermes.app.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

object ChatApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var baseUrl = "http://0.0.0.0:8787"

    fun setBaseUrl(url: String) {
        baseUrl = url.removeSuffix("/")
    }

    private val jsonMediaType = "application/json".toMediaType()

    suspend fun startChat(request: ChatStartRequest): Result<ChatStartResponse> = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("session_id", request.sessionId)
                put("message", request.message)
                put("model", request.model)
                put("model_provider", request.modelProvider)
                put("profile", request.profile)
                if (request.attachments.isNotEmpty()) {
                    val attachmentsArray = org.json.JSONArray()
                    request.attachments.forEach { attachment ->
                        attachmentsArray.put(JSONObject().apply {
                            put("name", attachment.name)
                            put("type", attachment.type)
                            put("content", attachment.content)
                        })
                    }
                    put("attachments", attachmentsArray)
                }
            }

            val requestBody = RequestBody.create(jsonMediaType, json.toString())

            val httpRequest = Request.Builder()
                .url("$baseUrl/api/chat/start")
                .post(requestBody)
                .build()

            val response = client.newCall(httpRequest).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
            }

            val body = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response"))

            val jsonResponse = JSONObject(body)
            val streamId = jsonResponse.optString("stream_id")
            val effectiveModel = jsonResponse.optString("effective_model")
            val effectiveProvider = jsonResponse.optString("effective_model_provider")

            Result.success(ChatStartResponse(
                streamId = streamId,
                effectiveModel = effectiveModel,
                effectiveProvider = effectiveProvider
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenToStream(streamId: String): Flow<StreamEvent> = flow {
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$baseUrl/api/chat/stream?stream_id=$streamId")
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    emit(StreamEvent.Error("HTTP ${response.code}: ${response.message}"))
                    return@withContext
                }

                val reader = BufferedReader(InputStreamReader(response.body?.byteStream()))
                var line: String?

                while (reader.readLine().also { line = it } != null) {
                    val currentLine = line ?: continue
                    when {
                        currentLine.startsWith("data: ") -> {
                            val data = currentLine.removePrefix("data: ")
                            if (data.trim() == "[DONE]") {
                                emit(StreamEvent.Done)
                                break
                            }

                            try {
                                val jsonData = JSONObject(data)
                                val eventType = jsonData.optString("type")

                                when (eventType) {
                                    "content" -> emit(StreamEvent.Content(jsonData.optString("content")))
                                    "thinking" -> emit(StreamEvent.Thinking(jsonData.optString("content")))
                                    "tool_call" -> emit(StreamEvent.ToolCall(
                                        jsonData.optString("name"),
                                        jsonData.optString("arguments")
                                    ))
                                    "done" -> {
                                        emit(StreamEvent.Done)
                                        break
                                    }
                                    "error" -> {
                                        emit(StreamEvent.Error(jsonData.optString("message")))
                                        break
                                    }
                                }
                            } catch (e: Exception) {
                                emit(StreamEvent.Error("Failed to parse event: ${e.message}"))
                            }
                        }
                    }
                }

                response.close()
                emit(StreamEvent.Closed)
            } catch (e: Exception) {
                emit(StreamEvent.Error("Stream error: ${e.message}"))
            }
        }
    }.flowOn(Dispatchers.Default)

    suspend fun cancelStream(streamId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/chat/cancel?stream_id=$streamId")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStreamStatus(streamId: String): Result<StreamStatus> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/chat/stream/status?stream_id=$streamId")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}"))
            }

            val body = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response"))

            val json = JSONObject(body)
            Result.success(StreamStatus(
                active = json.optBoolean("active", false)
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSession(sessionId: String): Result<SessionData> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/session?session_id=$sessionId&messages=1&resolve_model=0")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}"))
            }

            val body = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response"))

            val json = JSONObject(body)
            val sessionObj = json.optJSONObject("session")

            if (sessionObj == null) {
                return@withContext Result.failure(Exception("Session not found"))
            }

            val messagesArray = sessionObj.optJSONArray("messages") ?: org.json.JSONArray()
            val messages = mutableListOf<MessageData>()

            for (i in 0 until messagesArray.length()) {
                val msg = messagesArray.getJSONObject(i)
                messages.add(MessageData(
                    role = msg.optString("role", "user"),
                    content = msg.optString("content", ""),
                    timestamp = msg.optLong("created_at", 0)
                ))
            }

            Result.success(SessionData(
                sessionId = sessionObj.optString("session_id"),
                title = sessionObj.optString("title", ""),
                model = sessionObj.optString("model", ""),
                messageCount = sessionObj.optInt("message_count", 0),
                messages = messages
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Data classes
    data class ChatStartRequest(
        val sessionId: String? = null,
        val message: String,
        val model: String,
        val modelProvider: String,
        val profile: String = "default",
        val attachments: List<Attachment> = emptyList()
    )

    data class Attachment(
        val name: String,
        val type: String,
        val content: String
    )

    data class ChatStartResponse(
        val streamId: String,
        val effectiveModel: String,
        val effectiveProvider: String
    )

    data class StreamStatus(
        val active: Boolean
    )

    data class SessionData(
        val sessionId: String,
        val title: String,
        val model: String,
        val messageCount: Int,
        val messages: List<MessageData>
    )

    data class MessageData(
        val role: String,
        val content: String,
        val timestamp: Long
    )

    sealed class StreamEvent {
        data class Content(val content: String) : StreamEvent()
        data class Thinking(val content: String) : StreamEvent()
        data class ToolCall(val name: String, val arguments: String) : StreamEvent()
        data class Error(val message: String) : StreamEvent()
        object Done : StreamEvent()
        object Closed : StreamEvent()
    }
}
