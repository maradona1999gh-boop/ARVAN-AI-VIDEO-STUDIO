package com.arvan.aivideostudio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object VideoApi {
    private fun request(url: String, method: String, body: JSONObject? = null): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 90000
            readTimeout = 90000
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = if (text.isBlank()) JSONObject() else JSONObject(text)
            if (code !in 200..299) {
                val detail = json.opt("detail")
                throw IllegalStateException(detail?.toString() ?: "Server error ($code)")
            }
            return json
        } finally {
            connection.disconnect()
        }
    }

    suspend fun create(
        baseUrl: String,
        type: String,
        prompt: String,
        imageUri: String,
        model: String,
        duration: Int,
        resolution: String,
    ): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("type", type)
            .put("prompt", prompt)
            .put("model", model)
            .put("duration", duration)
            .put("resolution", resolution)
            .put("generate_audio", true)
        if (type == "image_to_video") body.put("image_uri", imageUri)
        request("${baseUrl.trimEnd('/')}/api/v1/generations", "POST", body)
    }

    suspend fun status(baseUrl: String, id: String, type: String): JSONObject = withContext(Dispatchers.IO) {
        request("${baseUrl.trimEnd('/')}/api/v1/generations/$id?type=$type", "GET")
    }
}
