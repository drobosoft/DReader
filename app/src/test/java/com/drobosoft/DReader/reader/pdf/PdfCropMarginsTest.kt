package com.drobosoft.DReader.reader.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfCropMarginsTest {
    @Test
    fun manualMarginsAreAddedToAutomaticCrop() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.12f, bottomPct = 0.08f, leftPct = 0.15f, rightPct = 0.1f),
            manual = PdfCropMargins(topPct = 0.03f, bottomPct = 0.02f, leftPct = 0.04f, rightPct = 0.05f)
        )

        assertEquals(0.15f, margins.topPct, 0.0001f)
        assertEquals(0.10f, margins.bottomPct, 0.0001f)
        assertEquals(0.19f, margins.leftPct, 0.0001f)
        assertEquals(0.15f, margins.rightPct, 0.0001f)
    }

    @Test
    fun opposingMarginsKeepAtLeastTwoPercentOfThePage() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.4f, bottomPct = 0.4f),
            manual = PdfCropMargins(topPct = 0.2f, bottomPct = 0.2f)
        )

        assertEquals(0.98f, margins.topPct + margins.bottomPct, 0.0001f)
        assertTrue(margins.topPct in 0f..0.49f)
        assertTrue(margins.bottomPct in 0f..0.49f)
    }

    @Test
    fun negativeManualMarginsReduceAutomaticCrop() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.15f, bottomPct = 0.1f, leftPct = 0.05f),
            manual = PdfCropMargins(topPct = -0.1f, bottomPct = -0.2f, leftPct = -0.1f, rightPct = -0.05f)
        )

        assertEquals(0.05f, margins.topPct, 0.0001f)
        assertEquals(-0.1f, margins.bottomPct, 0.0001f)
        assertEquals(-0.05f, margins.leftPct, 0.0001f)
        assertEquals(-0.05f, margins.rightPct, 0.0001f)
    }

    @Test
    fun invalidMarginsAreIgnored() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = Float.NaN, leftPct = Float.POSITIVE_INFINITY),
            manual = PdfCropMargins(bottomPct = -0.1f, rightPct = 0.1f)
        )

        assertEquals(PdfCropMargins(bottomPct = -0.1f, rightPct = 0.1f), margins)
    }
}
