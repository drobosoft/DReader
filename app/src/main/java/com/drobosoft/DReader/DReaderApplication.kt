package com.drobosoft.DReader

import android.app.Application
import com.drobosoft.DReader.data.api.CronetManager

class DReaderApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        CronetManager.installProviderAsync(this)
    }
}
