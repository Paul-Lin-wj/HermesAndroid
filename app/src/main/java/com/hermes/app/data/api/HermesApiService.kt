package com.hermes.app.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object HermesApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var baseUrl = "http://0.0.0.0:8787"

    fun setBaseUrl(url: String) {
        baseUrl = url.removeSuffix("/")
    }

    suspend fun getSessions(): Result<List<SessionData>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/sessions")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}"))
            }

            val body = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response"))
            val json = JSONObject(body)
            val sessionsArray = json.getJSONArray("sessions")

            val sessions = mutableListOf<SessionData>()
            for (i in 0 until sessionsArray.length()) {
                val sessionJson = sessionsArray.getJSONObject(i)
                sessions.add(SessionData(
                    id = sessionJson.getString("session_id"),
                    title = sessionJson.optString("title", "Untitled"),
                    workspace = sessionJson.optString("workspace", ""),
                    model = sessionJson.optString("model", ""),
                    messageCount = sessionJson.optInt("message_count", 0),
                    createdAt = sessionJson.optLong("created_at", 0),
                    updatedAt = sessionJson.optLong("updated_at", 0),
                    pinned = sessionJson.optBoolean("pinned", false),
                    archived = sessionJson.optBoolean("archived", false),
                    profile = sessionJson.optString("profile", "default")
                ))
            }

            Result.success(sessions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/sessions/$sessionId")
                .delete()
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

    suspend fun getProfiles(): Result<List<ProfileData>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/api/profiles")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}"))
            }

            val body = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response"))
            val json = JSONObject(body)
            val profilesArray = json.getJSONArray("profiles")

            val profiles = mutableListOf<ProfileData>()
            for (i in 0 until profilesArray.length()) {
                val profileJson = profilesArray.getJSONObject(i)
                profiles.add(ProfileData(
                    name = profileJson.getString("name"),
                    isActive = profileJson.optBoolean("is_active", false),
                    model = profileJson.optString("model", ""),
                    provider = profileJson.optString("provider", ""),
                    skillCount = profileJson.optInt("skill_count", 0)
                ))
            }

            Result.success(profiles)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class SessionData(
        val id: String,
        val title: String,
        val workspace: String,
        val model: String,
        val messageCount: Int,
        val createdAt: Long,
        val updatedAt: Long,
        val pinned: Boolean,
        val archived: Boolean,
        val profile: String
    )

    data class ProfileData(
        val name: String,
        val isActive: Boolean,
        val model: String,
        val provider: String,
        val skillCount: Int
    )
}
