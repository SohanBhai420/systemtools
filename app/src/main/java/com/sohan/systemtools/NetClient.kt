package com.sohan.systemtools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class NetClient {
    private val client = OkHttpClient.Builder().build()
    private val json = "application/json; charset=utf-8".toMediaType()

    suspend fun post(body: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(AgentService.SERVER_URL)
                .header("X-Rat-Secret", AgentService.SECRET)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 10; SM-G975F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36")
                .header("Accept", "*/*")
                .post(body.toRequestBody(json))
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (e: Exception) { e.printStackTrace(); null }
    }
}
