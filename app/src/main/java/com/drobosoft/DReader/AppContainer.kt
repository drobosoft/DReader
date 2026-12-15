package com.drobosoft.DReader

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.api.HttpClientProvider
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.db.TranslationDatabase
import com.drobosoft.DReader.ui.reader.ReaderViewModel
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.utils.EInkManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val readerRepository: ReaderRepository by lazy {
        ReaderRepository(appContext)
    }

    val userPrefsRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val translationDatabase: TranslationDatabase by lazy {
        TranslationDatabase.getDatabase(appContext)
    }

    val aiClient: OpenAiCompatibleClient by lazy {
        OpenAiCompatibleClient(httpClient = HttpClientProvider.openAiClient)
    }

    val eInkManager: EInkManager by lazy {
        EInkManager.create()
    }

    fun readerViewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (!modelClass.isAssignableFrom(ReaderViewModel::class.java)) {
                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}",
                    )
                }
                @Suppress("UNCHECKED_CAST")
                return ReaderViewModel(
                    readerRepository = readerRepository,
                    userPrefs = userPrefsRepository,
                    database = translationDatabase,
                    aiClient = aiClient,
                    eInkManager = eInkManager,
                ) as T
            }
        }

    fun settingsViewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (!modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}",
                    )
                }
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(userPrefsRepository) as T
            }
        }
}
