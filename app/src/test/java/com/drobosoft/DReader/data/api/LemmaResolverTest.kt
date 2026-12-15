package com.drobosoft.DReader.data.api

import android.content.ContextWrapper
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class LemmaResolverTest {

    private lateinit var tempDir: File
    private lateinit var tempFile: File
    private lateinit var lemmaResolver: LemmaResolver

    private class TestContext(private val dbFile: File) : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this

        override fun getDatabasePath(name: String): File = dbFile
    }

    @Before
    fun setUp() {
        tempDir = java.nio.file.Files.createTempDirectory("lemma-resolver-test").toFile()
        tempDir.deleteOnExit()
        tempFile = File(tempDir, "lemma_index.db")
        tempFile.deleteOnExit()
        val context = TestContext(tempFile)
        lemmaResolver = LemmaResolver(context)
    }

    @Test
    fun testFallbackStemEnglish() {
        val resultsCats = lemmaResolver.resolve("cats", "en")
        assertEquals(listOf("cat"), resultsCats)

        val resultsCities = lemmaResolver.resolve("cities", "en")
        assertEquals(listOf("city"), resultsCities)

        val resultsRunning = lemmaResolver.resolve("running", "en")
        assertEquals(listOf("runn"), resultsRunning)
    }

    @Test
    fun testFallbackStemGerman() {
        val resultsHaeusern = lemmaResolver.resolve("häusern", "de")
        assertEquals(listOf("häuse"), resultsHaeusern)
    }

    @Test
    fun testUnsupportedLanguage() {
        val results = lemmaResolver.resolve("chat", "fr")
        assertEquals(listOf("chat"), results)
    }
}
