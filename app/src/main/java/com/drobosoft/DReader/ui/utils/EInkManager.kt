package com.drobosoft.DReader.ui.utils

import android.os.Build
import android.view.View
import java.lang.reflect.Method

enum class RefreshMode {
    FAST,
    QUALITY,
    FULL
}

internal fun epdModeName(mode: RefreshMode): String = when (mode) {
    RefreshMode.FAST -> "MODE_A2"
    RefreshMode.QUALITY -> "MODE_REGAL"
    RefreshMode.FULL -> "MODE_GC"
}

interface EInkManager {
    fun requestRefresh(view: View, mode: RefreshMode)

    companion object {
        private val EINK_MANUFACTURERS = listOf(
            "ONYX", "BOOX", "BOYUE", "MEEBOOK", "BIGME", "HISENSE", "SUPERNOTE", "POCKETBOOK", "KINDLE"
        )

        fun isEInkDevice(): Boolean {
            val id = "${Build.MANUFACTURER} ${Build.BRAND} ${Build.MODEL}".uppercase()
            return EINK_MANUFACTURERS.any { id.contains(it) }
        }

        fun create(): EInkManager {
            val manufacturer = Build.MANUFACTURER.uppercase()
            return if (manufacturer.contains("ONYX")) {
                BooxEInkManager()
            } else {
                DummyEInkManager()
            }
        }
    }
}

class DummyEInkManager : EInkManager {
    override fun requestRefresh(view: View, mode: RefreshMode) {}
}

/**
 * Real implementation for Onyx BOOX devices using reflection to call the EPD SDK.
 */
class BooxEInkManager : EInkManager {

    private var epdControllerClass: Class<*>? = null
    private var setUpdateModeMethod: Method? = null
    private var epdModeEnum: Class<*>? = null

    init {
        try {
            epdControllerClass = Class.forName("com.onyx.android.sdk.api.device.EPDController")
            epdModeEnum = Class.forName("com.onyx.android.sdk.api.device.epd.EPDMode")
            setUpdateModeMethod = epdControllerClass?.getMethod("setUpdateMode", View::class.java, epdModeEnum)
        } catch (e: Exception) {
            // Onyx SDK not bundled; Boox E-Ink Center controls refresh mode externally
        }
    }

    override fun requestRefresh(view: View, mode: RefreshMode) {
        try {
            val onyxMode = mapToOnyxMode(mode)
            if (onyxMode != null && setUpdateModeMethod != null) {
                setUpdateModeMethod?.invoke(null, view, onyxMode)
                view.invalidate()
            } else {
                view.invalidate()
            }
        } catch (e: Exception) {
            view.invalidate()
        }
    }

    private fun mapToOnyxMode(mode: RefreshMode): Any? {
        val enumConstants = epdModeEnum?.enumConstants ?: return null
        val modeName = epdModeName(mode)
        return enumConstants.firstOrNull { it.toString() == modeName }
    }
}
