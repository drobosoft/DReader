package com.drobosoft.DReader.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiKeyPreferencesTest {
    private class FakeApiKeyStore : ApiKeyStore {
        private val keys = mutableMapOf<String, String>()

        override fun readAll(): Map<String, String> =
            keys.toMap()

        override fun writeAll(keys: Map<String, String>) {
            this.keys.clear()
            this.keys.putAll(keys)
        }

        override fun clear() {
            keys.clear()
        }
    }

    @Test
    fun providerJsonNeverIncludesApiKeyByDefault() {
        val json = CustomAiProvider(
            id = "provider-1",
            name = "Test",
            url = "https://example.test",
            model = "model",
            apiKey = "secret",
        ).toJSON()

        assertFalse(json.has("apiKey"))
    }

    @Test
    fun providerJsonCanIncludeApiKeyExplicitlyForMigration() {
        val json = CustomAiProvider(
            id = "provider-1",
            apiKey = "secret",
        ).toJSON(includeApiKey = true)

        assertEquals("secret", json.optString("apiKey"))
    }

    @Test
    fun fakeStoreStoresKeysAndCanClearThem() {
        val store = FakeApiKeyStore()
        store.writeAll(mapOf("provider-1" to "secret"))

        assertEquals("secret", store.readAll()["provider-1"])

        store.clear()
        assertTrue(store.readAll().isEmpty())
    }
}
