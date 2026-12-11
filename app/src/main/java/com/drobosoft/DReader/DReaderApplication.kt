package com.drobosoft.DReader

import android.app.Application
import com.drobosoft.DReader.data.api.CronetManager

class DReaderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CronetManager.installProviderAsync(this)
    }
}
