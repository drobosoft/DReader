package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.api.formatCleanErrorMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatCleanErrorMessageTest {

    @Test
    fun formatsCustomAiJsonError() {
        val raw = """API Error 400 - {"error":{"message":"Failed to generate JSON. Please adjust your prompt. See 'failed_generation' for more details.","type":"invalid_request_error","param":null,"code":"json_validate_failed"}}"""
        val result = formatCleanErrorMessage(raw)
        assertEquals("API Error 400 - Failed to generate JSON. Please adjust your prompt. See 'failed_generation' for more details.", result)
    }

    @Test
    fun formatsHttpJsonError() {
        val raw = """HTTP 400: {"error":{"message":"Model not found."}}"""
        val result = formatCleanErrorMessage(raw)
        assertEquals("HTTP 400 - Model not found.", result)
    }

    @Test
    fun formatsRawTextError() {
        val raw = "Server error (HTTP 500)"
        val result = formatCleanErrorMessage(raw)
        assertEquals("Server error (HTTP 500)", result)
    }
}
