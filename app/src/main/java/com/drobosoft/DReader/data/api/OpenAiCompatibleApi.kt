package com.drobosoft.DReader.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class ChatCompletionMessage(@Json(name = "role") val role: String, @Json(name = "content") val content: String)

@JsonClass(generateAdapter = true)
data class ChatCompletionResponseFormat(@Json(name = "type") val type: String)

@JsonClass(generateAdapter = true)
data class ChatCompletionRequest(
    @Json(name = "model") val model: String,
    @Json(name = "messages") val messages: List<ChatCompletionMessage>,
    @Json(name = "response_format") val responseFormat: ChatCompletionResponseFormat? = null,
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "reasoning_effort") val reasoningEffort: String? = null
)

@JsonClass(generateAdapter = true)
data class ChatCompletionChoice(@Json(name = "message") val message: ChatCompletionMessage)

@JsonClass(generateAdapter = true)
data class ChatCompletionResponse(@Json(name = "id") val id: String, @Json(name = "choices") val choices: List<ChatCompletionChoice>)

sealed class TranslationFailure(val detailedMessage: String) : Exception(detailedMessage) {
    class Configuration(msg: String = "API key or URL is not configured.") : TranslationFailure("Config error: $msg")
    class Connection(msg: String = "Network failure or timeout.") : TranslationFailure("Connection error: $msg")
    class RateLimit(val retryAfter: String? = null) : TranslationFailure("Rate limit reached (429).")
    class Authentication(code: Int) : TranslationFailure("Auth failed ($code). Check your key.")
    class Server(val code: Int) : TranslationFailure("Server error ($code). Service might be down.")
    class Empty : TranslationFailure("Received empty response from AI.")
    class Invalid : TranslationFailure("Invalid or malformed response from AI.")
    class Unknown(msg: String = "Unknown AI error.") : TranslationFailure(msg)
}

interface OpenAiCompatibleApi {
    @POST("chat/completions")
    suspend fun getCompletion(@Header("Authorization") apiKey: String, @Body request: ChatCompletionRequest): Response<ChatCompletionResponse>
}
