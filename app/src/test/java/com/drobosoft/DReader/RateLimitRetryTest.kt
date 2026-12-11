package com.drobosoft.DReader

import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.retryRateLimitedWithFallback
import kotlinx.coroutines.test.runTest

class RateLimitRetryTest {
    @Test
    fun retriesWholeProviderBeforeFailingOver() = runTest {
        val attempts = mutableListOf<Int>()

        val result = retryRateLimitedWithFallback(
            providerCount = 2,
            retryDelayMillis = { 0L }
        ) { providerIndex ->
            attempts += providerIndex
            if (providerIndex == 0) throw TranslationFailure.RateLimit()
            "translated batch"
        }

        assertEquals("translated batch", result)
        assertEquals(listOf(0, 0, 1), attempts)
    }

    @Test
    fun nonRateLimitFailuresDoNotTriggerFallback() = runTest {
        val attempts = mutableListOf<Int>()

        try {
            retryRateLimitedWithFallback(
                providerCount = 2,
                retryDelayMillis = { 0L }
            ) { providerIndex ->
                attempts += providerIndex
                throw TranslationFailure.Authentication(401)
            }
        } catch (_: TranslationFailure.Authentication) {
            assertEquals(listOf(0), attempts)
            return@runTest
        }

        assertTrue(false)
    }

    @Test
    fun retriesServiceUnavailableAsProviderOverload() = runTest {
        val attempts = mutableListOf<Int>()

        retryRateLimitedWithFallback(
            providerCount = 2,
            retryDelayMillis = { 0L }
        ) { providerIndex ->
            attempts += providerIndex
            if (providerIndex == 0) throw TranslationFailure.Server(503)
            "translated batch"
        }

        assertEquals(listOf(0, 0, 1), attempts)
    }
}
