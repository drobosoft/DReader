package com.drobosoft.DReader

import com.drobosoft.DReader.data.api.GoogleLanguageCodes
import com.drobosoft.DReader.data.api.GoogleTranslateProvider
import com.drobosoft.DReader.data.api.ProviderFailure
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.retryInvalidAiResponseOnce
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import kotlinx.coroutines.test.runTest

class TranslationProviderTest {
    @Test fun friendlyLanguageNamesNormalizeToGoogleCodes() {
        assertEquals("cs", GoogleLanguageCodes.normalize("Czech"))
        assertEquals("de", GoogleLanguageCodes.normalize("de"))
        assertEquals("en", GoogleLanguageCodes.normalize("English"))
    }

    @Test fun requestUsesConfiguredTargetLanguageCode() {
        val request = GoogleTranslateProvider(OkHttpClient()).buildRequest("text", "auto", "German")
        assertNotNull(request)
        assertEquals("de", request!!.url.queryParameter("tl"))
        assertEquals("auto", request.url.queryParameter("sl"))
    }

    @Test
    fun malformedAiResponseRetriesOnce() = runTest {
        var attempts = 0

        val result = retryInvalidAiResponseOnce {
            attempts++
            if (attempts == 1) throw TranslationFailure.Invalid()
            "valid response"
        }

        assertEquals("valid response", result)
        assertEquals(2, attempts)
    }

    @Test
    fun connectionFailureIsNotAutomaticallyRetried() = runTest {
        var attempts = 0

        try {
            retryInvalidAiResponseOnce {
                attempts++
                throw ProviderFailure.Connection()
            }
        } catch (_: ProviderFailure.Connection) {
            assertEquals(1, attempts)
            return@runTest
        }

        throw AssertionError("Expected a connection failure")
    }
}
