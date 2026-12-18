package com.drobosoft.DReader.ui.utils

import android.os.Build
import android.util.Log
import android.view.View
import java.lang.reflect.Method

internal fun epdModeCandidates(mode: RefreshMode): List<String> = when (mode) {
    RefreshMode.FAST -> listOf("GU", "MODE_A2")
    RefreshMode.QUALITY -> listOf("REGAL", "MODE_REGAL")
    RefreshMode.FULL -> listOf("GC", "MODE_GC")
}

enum class RefreshMode {
    FAST,
    QUALITY,
    FULL
}

interface EInkManager {
    fun requestRefresh(view: View, mode: RefreshMode)

    companion object {
        fun isEInkDevice(): Boolean {
            val manufacturer = (Build.MANUFACTURER ?: "").uppercase()
            return manufacturer.contains("ONYX")
        }

        fun create(): EInkManager =
            if (isEInkDevice()) BooxEInkManager() else DummyEInkManager()
    }
}

class DummyEInkManager : EInkManager {
    override fun requestRefresh(view: View, mode: RefreshMode) {}
}

/**
 * Real implementation for Onyx BOOX devices using reflection to call the EPD SDK.
 */
class BooxEInkManager : EInkManager {

    private data class EpdApi(
        val modeClass: Class<*>,
        val setDefaultMode: Method,
        val invalidateWithMode: Method?
    )

    private val epdApi: EpdApi? = loadEpdApi()

    private fun loadEpdApi(): EpdApi? {
        val apiVariants = listOf(
            Triple(
                "com.onyx.android.sdk.api.device.epd.EpdController",
                "com.onyx.android.sdk.api.device.epd.UpdateMode",
                "setViewDefaultUpdateMode"
            ),
            Triple(
                "com.onyx.android.sdk.api.device.EPDController",
                "com.onyx.android.sdk.api.device.epd.EPDMode",
                "setUpdateMode"
            )
        )
        var lastFailure: Exception? = null

        for ((controllerName, modeName, setterName) in apiVariants) {
            try {
                val controllerClass = Class.forName(controllerName)
                val modeClass = Class.forName(modeName)
                val setter = controllerClass.getMethod(setterName, View::class.java, modeClass)
                val invalidate = try {
                    controllerClass.getMethod("invalidate", View::class.java, modeClass)
                } catch (_: NoSuchMethodException) {
                    null
                }
                Log.i(TAG, "Using Onyx EPD API $controllerName.$setterName")
                return EpdApi(modeClass, setter, invalidate)
            } catch (failure: ReflectiveOperationException) {
                lastFailure = failure
            } catch (failure: LinkageError) {
                Log.w(TAG, "Could not load Onyx EPD API $controllerName", failure)
            }
        }

        Log.w(TAG, "Onyx EPD API unavailable; using Android invalidate() fallback", lastFailure)
        return null
    }

    override fun requestRefresh(view: View, mode: RefreshMode) {
        val api = epdApi
        if (api == null) {
            view.invalidate()
            return
        }

        try {
            val candidates = epdModeCandidates(mode)
            val onyxMode = api.modeClass.enumConstants
                ?.firstOrNull { it.toString() in candidates }
            if (onyxMode == null) {
                Log.w(TAG, "Onyx EPD mode unavailable for $mode; expected one of $candidates")
                view.invalidate()
                return
            }

            if (mode == RefreshMode.FULL && api.invalidateWithMode != null) {
                api.invalidateWithMode.invoke(null, view, onyxMode)
            } else {
                api.setDefaultMode.invoke(null, view, onyxMode)
                view.invalidate()
            }
        } catch (failure: Exception) {
            Log.e(TAG, "Onyx EPD refresh failed for $mode; using Android invalidate() fallback", failure)
            view.invalidate()
        }
    }

    private companion object {
        const val TAG = "BooxEInkManager"
    }
}
