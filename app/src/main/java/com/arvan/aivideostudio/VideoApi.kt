package com.arvan.aivideostudio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object VideoApi {
    private const val BASE = "https://apihub.agnes-ai.com"
    private const val MODEL = "agnes-video-2.5-flash"

    private fun request(url: String, apiKey: String, method: String, body: JSONObject? = null): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 30000
            readTimeout = 60000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = if (text.isBlank()) JSONObject() else JSONObject(text)
            if (code !in 200..299) {
                val detail = json.opt("error") ?: json.opt("message") ?: json.opt("detail") ?: text
                throw IllegalStateException("Agnes API ($code): $detail")
            }
            return json
        } finally {
            connection.disconnect()
        }
    }

    suspend fun create(
        apiKey: String,
        type: String,
        prompt: String,
        imageUri: String,
        duration: Int,
    ): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("model", MODEL)
            .put("prompt", prompt)
            .put("seconds", duration.toString())
            .put("size", "720P")
            .put("aspect_ratio", "9:16")
            .put("n", 1)
        if (type == "image_to_video") {
            body.put("mode", "keyframe")
            body.put("first_frame", imageUri)
        } else {
            body.put("mode", "text")
        }
        request("$BASE/v1/videos", apiKey, "POST", body)
    }

    suspend fun status(apiKey: String, videoId: String): JSONObject = withContext(Dispatchers.IO) {
        val encodedId = URLEncoder.encode(videoId, "UTF-8")
        val encodedModel = URLEncoder.encode(MODEL, "UTF-8")
        request("$BASE/agnesapi?video_id=$encodedId&model_name=$encodedModel", apiKey, "GET")
    }
}
