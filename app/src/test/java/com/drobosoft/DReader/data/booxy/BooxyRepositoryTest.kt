package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.content.ContextWrapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class BooxyRepositoryTest {
    private lateinit var repository: BooxyRepository
    private lateinit var tempDir: File

    private class TestContext(private val noBackupDir: File) : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this

        override fun getNoBackupFilesDir(): File = noBackupDir
    }

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("booxy-repository-test").toFile()
        tempDir.deleteOnExit()
        repository = BooxyRepository(TestContext(tempDir))
    }

    @Test
    fun normalizeAuthorForInputReversesSurnameFirstNames() {
        assertEquals("Karl May", repository.normalizeAuthorForInput("May, Karl"))
    }

    @Test
    fun normalizeAuthorForInputRemovesUnknownAuthor() {
        assertEquals("", repository.normalizeAuthorForInput("Unknown Author"))
    }

    @Test
    fun titleQueriesRemoveFileSuffixAndSeriesNumbers() {
        val queries = repository.buildTitleSearchQueries(
            "34 - SENDADOR 01 - AM RIO DE LA PLATA.epub",
            "",
        )

        assertTrue(queries.contains("AM RIO DE LA PLATA"))
        assertTrue(queries.none { it.contains("34") || it.contains("01") || it.endsWith(".epub") })
    }
}
