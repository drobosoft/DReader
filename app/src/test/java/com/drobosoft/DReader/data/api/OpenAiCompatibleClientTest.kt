package com.drobosoft.DReader.data.api

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenAiCompatibleClientTest {
    private class FakeOpenAiApi : OpenAiCompatibleApi {
        override suspend fun getCompletion(
            apiKey: String,
            request: ChatCompletionRequest,
        ): retrofit2.Response<ChatCompletionResponse> {
            val response = ChatCompletionResponse(
                id = "test",
                choices = listOf(
                    ChatCompletionChoice(
                        ChatCompletionMessage(
                            role = "assistant",
                            content = "TEST",
                        )
                    )
                ),
            )
            return retrofit2.Response.success(response)
        }
    }

    private class CapturingOpenAiApi : OpenAiCompatibleApi {
        lateinit var lastRequest: ChatCompletionRequest

        override suspend fun getCompletion(
            apiKey: String,
            request: ChatCompletionRequest,
        ): retrofit2.Response<ChatCompletionResponse> {
            lastRequest = request
            return retrofit2.Response.success(
                ChatCompletionResponse(
                    id = "test",
                    choices = listOf(
                        ChatCompletionChoice(
                            ChatCompletionMessage(role = "assistant", content = "{}"),
                        ),
                    ),
                ),
            )
        }
    }

    @Test
    fun updateUrlNormalizesMissingTrailingSlash() = runBlocking {
        val client = OpenAiCompatibleClient(
            customUrl = "https://default.example/v1",
            injectedApi = FakeOpenAiApi(),
            httpClient = OkHttpClient(),
        )

        client.updateUrl("https://example.com/v1")
        val first = client.translateParagraph(
            apiKey = "test-key",
            text = "Hello",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        client.updateUrl("https://another.example/v1")
        client.updateUrl("https://example.com/v1")
        val second = client.translateParagraph(
            apiKey = "test-key",
            text = "Again",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        assertEquals("TEST", first)
        assertEquals("TEST", second)
    }

    @Test
    fun explainTermUsesExplicitBaseUrlWithoutChangingCurrentUrl() = runBlocking {
        val requestHosts = mutableListOf<String>()
        val responseJson =
            """{"id":"test","choices":[{"message":{"role":"assistant","content":"TEST"}}]}"""
        val httpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requestHosts += chain.request().url.host
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(responseJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val client = OpenAiCompatibleClient(
            customUrl = "https://default.example/v1",
            httpClient = httpClient,
        )

        client.explainTerm(
            apiKey = "test-key",
            term = "word",
            context = "A sentence.",
            sourceLanguage = "en",
            targetLanguage = "cs",
            baseUrl = "https://explanation.example/v1",
        )
        client.translateParagraph(
            apiKey = "test-key",
            text = "Hello",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        assertEquals(
            listOf("explanation.example", "default.example"),
            requestHosts,
        )
    }

    @Test
    fun explainTermPromptCoversWordsPhrasesAndConcepts() = runBlocking {
        val api = CapturingOpenAiApi()
        val client = OpenAiCompatibleClient(
            injectedApi = api,
            httpClient = OkHttpClient(),
        )

        client.explainTerm(
            apiKey = "test-key",
            term = "Am Rio de la Plata",
            context = "A book passage.",
            sourceLanguage = "es",
            targetLanguage = "cs",
        )

        val prompt = api.lastRequest.messages.last().content
        assertTrue(prompt.contains("inputType: \"WORD\""))
        assertTrue(prompt.contains("inputType: \"PHRASE\""))
        assertTrue(prompt.contains("inputType: \"CONCEPT\""))
        assertTrue(prompt.contains("\"inputType\", \"translation\""))
    }
}
