package com.drobosoft.DReader.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal typealias SettingsUpdate = (UserSettings) -> UserSettings

internal class SettingsUpdateBatcher(
    scope: CoroutineScope,
    private val batchWindowMillis: Long = 40L,
    private val persist: suspend (List<SettingsUpdate>) -> Unit
) {
    private val updates = Channel<SettingsUpdate>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (firstUpdate in updates) {
                delay(batchWindowMillis)
                val batch = mutableListOf(firstUpdate)
                while (true) {
                    val nextUpdate = updates.tryReceive().getOrNull() ?: break
                    batch.add(nextUpdate)
                }

                try {
                    persist(batch)
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Exception) {
                    Log.e("SettingsViewModel", "Failed to persist settings batch", failure)
                }
            }
        }
    }

    fun submit(update: SettingsUpdate) {
        updates.trySend(update)
    }
}

class SettingsViewModel(
    private val userPrefsRepository: UserPreferencesRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = userPrefsRepository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    private val settingsUpdateBatcher = SettingsUpdateBatcher(viewModelScope) { batch ->
        userPrefsRepository.updateSettings { current ->
            batch.fold(current) { settings, update -> update(settings) }
        }
    }

    fun updateSettings(update: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            userPrefsRepository.updateSettings(update)
        }
    }

    fun updateSettingsFromSlider(update: (UserSettings) -> UserSettings) {
        settingsUpdateBatcher.submit(update)
    }
}
