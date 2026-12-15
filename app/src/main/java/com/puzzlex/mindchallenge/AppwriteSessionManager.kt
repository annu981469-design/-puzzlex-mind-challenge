package com.puzzlex.mindchallenge

import android.content.Context
import io.appwrite.Client
import io.appwrite.models.User
import io.appwrite.services.Account
import io.appwrite.services.Functions
import io.appwrite.enums.ExecutionMethod

/**
 * Device-bound anonymous Appwrite session plus authenticated PuzzleX API calls.
 * No server API key is shipped in the Android application.
 */
object AppwriteSessionManager {
    private lateinit var account: Account
    private lateinit var functions: Functions

    fun initialize(context: Context) {
        val client = Client(context)
            .setEndpoint(AppwriteConfig.ENDPOINT)
            .setProject(AppwriteConfig.PROJECT_ID)
        account = Account(client)
        functions = Functions(client)
    }

    suspend fun restoreOrCreateDeviceSession(): User<Map<String, Any>> {
        check(::account.isInitialized) { "Call initialize(context) before using Appwrite." }
        return try {
            account.get()
        } catch (_: Exception) {
            account.createAnonymousSession()
            account.get()
        }
    }

    suspend fun currentUser(): User<Map<String, Any>>? {
        check(::account.isInitialized) { "Call initialize(context) before using Appwrite." }
        return try { account.get() } catch (_: Exception) { null }
    }

    suspend fun callApi(path: String, method: String = "GET", body: String = ""): String {
        check(::functions.isInitialized) { "Call initialize(context) before using Appwrite." }
        val execution = functions.createExecution(
            functionId = "puzzlex-api",
            body = body,
            async = false,
            path = path,
            method = if (method.equals("GET", ignoreCase = true)) ExecutionMethod.GET else ExecutionMethod.POST
        )
        if (execution.responseStatusCode >= 400) {
            throw IllegalStateException("PuzzleX API ${execution.responseStatusCode}: ${execution.responseBody}")
        }
        return execution.responseBody
    }
}
