package com.sohan.systemtools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class NetClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
    private val json = "application/json; charset=utf-8".toMediaType()
    private val base = AgentService.FIREBASE_URL

    suspend fun put(path: String, body: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$base$path").put(body.toRequestBody(json)).build()
            client.newCall(req).execute().use { it.body?.string() }
        } catch (e: Exception) { e.printStackTrace(); null }
    }

    suspend fun post(path: String, body: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$base$path").post(body.toRequestBody(json)).build()
            client.newCall(req).execute().use { it.body?.string() }
        } catch (e: Exception) { e.printStackTrace(); null }
    }

    suspend fun get(path: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$base$path").get().build()
            client.newCall(req).execute().use { it.body?.string() }
        } catch (e: Exception) { e.printStackTrace(); null }
    }

    suspend fun delete(path: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$base$path").delete().build()
            client.newCall(req).execute().use { it.body?.string() }
        } catch (e: Exception) { e.printStackTrace(); null }
    }
}
