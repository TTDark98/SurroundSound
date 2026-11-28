package com.example.surroundsound.auth

import android.content.Context
import com.example.surroundsound.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AuthUser(val id: Long, val email: String)

/** Small REST client for the companion backend in /backend. */
object AuthApi {
    private const val PREFS = "surroundsound.auth"
    private const val TOKEN_KEY = "access_token"
    private val baseUrl: String get() = BuildConfig.AUTH_API_BASE_URL.trimEnd('/')

    fun savedToken(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TOKEN_KEY, null)

    private fun saveToken(context: Context, token: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(TOKEN_KEY, token).apply()
    }

    fun clearToken(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(TOKEN_KEY).apply()
    }

    suspend fun register(context: Context, email: String, password: String): AuthUser =
        authenticate(context, "/auth/register", email, password)

    suspend fun login(context: Context, email: String, password: String): AuthUser =
        authenticate(context, "/auth/login", email, password)

    private suspend fun authenticate(
        context: Context,
        path: String,
        email: String,
        password: String
    ): AuthUser = withContext(Dispatchers.IO) {
        val result = request("POST", path, JSONObject().put("email", email).put("password", password))
        saveToken(context, result.getString("token"))
        result.getJSONObject("user").toUser()
    }

    suspend fun currentUser(token: String): AuthUser = withContext(Dispatchers.IO) {
        request("GET", "/auth/me", token = token).getJSONObject("user").toUser()
    }

    suspend fun logout(context: Context) = withContext(Dispatchers.IO) {
        val token = savedToken(context)
        try {
            if (token != null) request("POST", "/auth/logout", token = token)
        } catch (_: Exception) {
            // A local sign-out must still work while the API is unavailable.
        } finally {
            clearToken(context)
        }
    }

    private fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        token: String? = null
    ): JSONObject {
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
            if (token != null) setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (body != null) connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val payload = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = if (payload.isBlank()) JSONObject() else JSONObject(payload)
            if (status !in 200..299) throw AuthException(json.optString("error", "Request failed ($status)"))
            json
        } catch (error: AuthException) {
            throw error
        } catch (error: Exception) {
            throw AuthException("Could not reach the login server. Check your connection and API URL.", error)
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.toUser() = AuthUser(getLong("id"), getString("email"))
}

class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause)
