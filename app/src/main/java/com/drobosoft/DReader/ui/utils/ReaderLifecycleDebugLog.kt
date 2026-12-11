package com.drobosoft.DReader.ui.utils

import android.util.Log
import com.drobosoft.DReader.BuildConfig

internal inline fun readerLifecycleDebug(message: () -> String) {
    if (BuildConfig.DEBUG) Log.d("ReaderLifecycle", message())
}