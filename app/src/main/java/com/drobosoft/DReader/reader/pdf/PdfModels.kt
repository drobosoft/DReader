package com.drobosoft.DReader.reader.pdf

import org.json.JSONObject

data class PdfBook(
    val uriString: String,
    val title: String,
    val totalPages: Int
)

data class PdfCropMargins(
    val topPct: Float = 0f,
    val bottomPct: Float = 0f,
    val leftPct: Float = 0f,
    val rightPct: Float = 0f
)

data class PdfInternalLink(
    val bounds: PdfLinkBounds,
    val targetPageIndex: Int
) {
    fun contains(x: Float, y: Float): Boolean =
        x >= bounds.left && x <= bounds.right && y >= bounds.top && y <= bounds.bottom
}

data class PdfLinkBounds(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class PdfRenderedPage(
    val bitmap: android.graphics.Bitmap,
    val internalLinks: List<PdfInternalLink>
)

data class PdfOutlineEntry(
    val title: String,
    val targetPageIndex: Int?,
    val level: Int
)

internal fun transformPdfLinkBounds(
    bounds: PdfLinkBounds,
    pageWidth: Int,
    pageHeight: Int,
    cropMargins: PdfCropMargins,
    rotationDegrees: Int,
    targetWidth: Int,
    targetHeight: Int
): PdfLinkBounds? {
    val cropLeft = (pageWidth * cropMargins.leftPct).toInt()
    val cropTop = (pageHeight * cropMargins.topPct).toInt()
    val cropRight = (pageWidth * (1f - cropMargins.rightPct)).toInt()
    val cropBottom = (pageHeight * (1f - cropMargins.bottomPct)).toInt()
    val croppedWidth = (cropRight - cropLeft).coerceAtLeast(1)
    val croppedHeight = (cropBottom - cropTop).coerceAtLeast(1)
    val rotation = ((rotationDegrees % 360) + 360) % 360
    val quarterTurn = rotation == 90 || rotation == 270
    val rotatedWidth = if (quarterTurn) croppedHeight else croppedWidth
    val rotatedHeight = if (quarterTurn) croppedWidth else croppedHeight
    val scale = minOf(targetWidth.toFloat() / rotatedWidth, targetHeight.toFloat() / rotatedHeight)
    val dx = (targetWidth - rotatedWidth * scale) / 2f
    val dy = (targetHeight - rotatedHeight * scale) / 2f

    fun map(x: Float, y: Float): Pair<Float, Float> {
        val localX = x - cropLeft
        val localY = y - cropTop
        val rotated = when (rotation) {
            90 -> (croppedHeight - localY) to localX
            180 -> (croppedWidth - localX) to (croppedHeight - localY)
            270 -> localY to (croppedWidth - localX)
            else -> localX to localY
        }
        return (dx + rotated.first * scale) to (dy + rotated.second * scale)
    }

    val corners = listOf(
        map(bounds.left, bounds.top),
        map(bounds.right, bounds.top),
        map(bounds.right, bounds.bottom),
        map(bounds.left, bounds.bottom)
    )
    val left = corners.minOf { it.first }.coerceIn(0f, targetWidth.toFloat())
    val top = corners.minOf { it.second }.coerceIn(0f, targetHeight.toFloat())
    val right = corners.maxOf { it.first }.coerceIn(0f, targetWidth.toFloat())
    val bottom = corners.maxOf { it.second }.coerceIn(0f, targetHeight.toFloat())
    return if (right > left && bottom > top) {
        PdfLinkBounds(left, top, right, bottom)
    } else {
        null
    }
}

internal fun combinePdfCropMargins(
    automatic: PdfCropMargins,
    manual: PdfCropMargins
): PdfCropMargins {
    fun combined(auto: Float, adjustment: Float): Float {
        val safeAuto = auto.takeIf { it.isFinite() }?.coerceIn(0f, 0.49f) ?: 0f
        val safeAdjustment = adjustment.takeIf { it.isFinite() }?.coerceIn(-0.2f, 0.2f) ?: 0f
        return (safeAuto + safeAdjustment).coerceIn(-0.2f, 0.49f)
    }

    fun limitPair(first: Float, second: Float): Pair<Float, Float> {
        val total = first + second
        if (total <= 0.98f) return first to second

        val positiveTotal = maxOf(first, 0f) + maxOf(second, 0f)
        if (positiveTotal <= 0f) return first to second
        val scale = (0.98f - minOf(first, 0f) - minOf(second, 0f)).coerceAtLeast(0f) / positiveTotal
        return (if (first > 0f) first * scale else first) to
                (if (second > 0f) second * scale else second)
    }

    val top = combined(automatic.topPct, manual.topPct)
    val bottom = combined(automatic.bottomPct, manual.bottomPct)
    val left = combined(automatic.leftPct, manual.leftPct)
    val right = combined(automatic.rightPct, manual.rightPct)
    val (safeTop, safeBottom) = limitPair(top, bottom)
    val (safeLeft, safeRight) = limitPair(left, right)
    return PdfCropMargins(safeTop, safeBottom, safeLeft, safeRight)
}

data class PdfSettings(
    val autoCrop: Boolean = false,
    val manualCropTopPct: Float = 0f,
    val manualCropBottomPct: Float = 0f,
    val manualCropLeftPct: Float = 0f,
    val manualCropRightPct: Float = 0f,
    val rotationDegrees: Int = 0
) {
    fun toJSON(): JSONObject = JSONObject().apply {
        put("autoCrop", autoCrop)
        put("manualCropTopPct", manualCropTopPct.toDouble())
        put("manualCropBottomPct", manualCropBottomPct.toDouble())
        put("manualCropLeftPct", manualCropLeftPct.toDouble())
        put("manualCropRightPct", manualCropRightPct.toDouble())
        put("rotationDegrees", rotationDegrees)
    }

    companion object {
        fun fromJSON(json: JSONObject): PdfSettings = PdfSettings(
            autoCrop = json.optBoolean("autoCrop", false),
            manualCropTopPct = json.optDouble("manualCropTopPct", 0.0).toFloat(),
            manualCropBottomPct = json.optDouble("manualCropBottomPct", 0.0).toFloat(),
            manualCropLeftPct = json.optDouble("manualCropLeftPct", 0.0).toFloat(),
            manualCropRightPct = json.optDouble("manualCropRightPct", 0.0).toFloat(),
            rotationDegrees = json.optInt("rotationDegrees", 0)
        )
    }
}
