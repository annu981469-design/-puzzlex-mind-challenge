package com.puzzlex.mindchallenge

import android.content.Context
import io.appwrite.Client
import io.appwrite.models.User
import io.appwrite.services.Account

/**
 * Appwrite's Android SDK persists the session cookie on-device.
 * The anonymous session is device-bound; it is not recoverable by username alone.
 */
object AppwriteSessionManager {
    private lateinit var account: Account

    fun initialize(context: Context) {
        val client = Client(context)
            .setEndpoint(AppwriteConfig.ENDPOINT)
            .setProject(AppwriteConfig.PROJECT_ID)
        account = Account(client)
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
        return try {
            account.get()
        } catch (_: Exception) {
            null
        }
    }
}
