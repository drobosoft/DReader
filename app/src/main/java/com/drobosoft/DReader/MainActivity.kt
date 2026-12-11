package com.drobosoft.DReader

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.Surface
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.db.TranslationDatabase
import com.drobosoft.DReader.ui.reader.ReaderScreen
import com.drobosoft.DReader.ui.reader.ReaderViewModel
import com.drobosoft.DReader.ui.settings.AppearanceSettingsScreen
import com.drobosoft.DReader.ui.settings.ControlSettingsScreen
import com.drobosoft.DReader.ui.settings.EInkSettingsScreen
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.settings.SettingsSection
import com.drobosoft.DReader.ui.settings.TranslationSettingsScreen
import com.drobosoft.DReader.ui.theme.DReaderTheme
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.ImmersiveModeHelper
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute : NavKey {
    @Serializable data class Reader(val bookUri: String) : NavRoute()
    @Serializable object TranslationSettings : NavRoute()
    @Serializable object AppearanceSettings : NavRoute()
    @Serializable object ControlSettings : NavRoute()
    @Serializable object EInkSettings : NavRoute()
}

class MainActivity : ComponentActivity() {
    
    private lateinit var readerRepository: ReaderRepository
    private lateinit var userPrefsRepository: UserPreferencesRepository
    private lateinit var eInkManager: EInkManager
    private var bookOpenHandler: ((Uri) -> Unit)? = null
    private var pendingBookUri: Uri? = null
    
    private val bookPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                persistReadPermission(uri, result.data?.flags ?: 0)
                openBook(uri)
            }
        }
    }
    
    private var useHwButtonsSetting = true
    private var reverseButtonsSetting = false
    
    var onPageKey: ((Boolean) -> Boolean)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dm = resources.displayMetrics
        Log.d(
            "DReaderDpi",
            "densityDpi=${dm.densityDpi}, density=${dm.density}"
        )
        
        readerRepository = ReaderRepository(this)
        userPrefsRepository = UserPreferencesRepository(this)
        eInkManager = EInkManager.create()

        lifecycleScope.launch {
            userPrefsRepository.userSettings.collect { settings ->
                reverseButtonsSetting = settings.reverseHwButtons
                useHwButtonsSetting = settings.useHwButtons
            }
        }
        
        setContent {
            DReaderTheme {
                var startReady by remember { mutableStateOf(false) }
                var initialRoute by remember { mutableStateOf<NavRoute?>(null) }
                
                LaunchedEffect(intent) {
                    val explicitUri = bookUriFromIntent(intent)
                    if (explicitUri != null) {
                        persistReadPermission(explicitUri, intent.flags)
                        initialRoute = NavRoute.Reader(explicitUri.toString())
                    } else {
                        val lastUri = userPrefsRepository.getLastBookUri().first()
                        initialRoute = NavRoute.Reader(lastUri ?: "")
                    }
                    startReady = true
                }
                
                @OptIn(ExperimentalMaterial3Api::class)
                CompositionLocalProvider(LocalRippleConfiguration provides null) {
                    if (startReady && initialRoute != null) {
                        @Suppress("UNCHECKED_CAST")
                        val backStack = rememberNavBackStack(initialRoute!! as NavKey) as NavBackStack<NavRoute>
                        
                        DReaderApp(
                            backStack = backStack,
                            readerRepository = readerRepository,
                            userPrefsRepository = userPrefsRepository,
                            eInkManager = eInkManager,
                            toggleImmersive = { enabled ->
                                ImmersiveModeHelper.setImmersiveMode(window, enabled)
                            },
                            onPageKeyProvider = { listener ->
                                onPageKey = listener
                                {
                                    if (onPageKey === listener) onPageKey = null
                                }
                            },
                            onExternalBookOpenProvider = { handler ->
                                setBookOpenHandler(handler)
                            },
                            onOpenBookPicker = {
                                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "*/*"
                                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/epub+zip", "application/pdf"))
                                }
                                bookPickerLauncher.launch(intent)
                            }
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
    
    @SuppressLint("RestrictedApi")
    @Suppress("DEPRECATION")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        
        // Log all key events for debugging Boox Leaf 2
        if (event.action == KeyEvent.ACTION_DOWN) {
            readerLifecycleDebug { "HW_KEY_EVENT: code=$keyCode useHw=$useHwButtonsSetting" }
        }

        // Only intercept if the master switch is ON
        if (!useHwButtonsSetting) return super.dispatchKeyEvent(event)
        
        if (event.action == KeyEvent.ACTION_DOWN) {
            // Comprehensive key matching for Boox Leaf 2 and other e-readers
            var isNext = (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || 
                          keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || 
                          keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                          keyCode == KeyEvent.KEYCODE_PAGE_DOWN ||
                          keyCode == 93) // Extra Boox mapping
            
            var isPrev = (keyCode == KeyEvent.KEYCODE_VOLUME_UP || 
                          keyCode == KeyEvent.KEYCODE_DPAD_LEFT || 
                          keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                          keyCode == KeyEvent.KEYCODE_PAGE_UP ||
                          keyCode == 92) // Extra Boox mapping
            
            if (isNext || isPrev) {
                // Apply reverse logic
                val finalIsNext = if (reverseButtonsSetting) !isNext else isNext
                
                readerLifecycleDebug { "HW_KEY_INTERCEPTED: code=$keyCode isNext=$finalIsNext reverse=$reverseButtonsSetting" }
                
                val pageKeyHandler = onPageKey
                val handled = pageKeyHandler?.invoke(finalIsNext) == true
                readerLifecycleDebug {
                    "HW_KEY_DISPATCH: code=$keyCode handlerRegistered=${pageKeyHandler != null} handled=$handled"
                }
                if (handled) {
                    return true // Consume to prevent volume popup
                }
            }
        }
        
        // Even if not matched, consume volume keys to prevent popup if turning is enabled
        if (useHwButtonsSetting && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            return true 
        }

        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val uri = bookUriFromIntent(intent) ?: return
        persistReadPermission(uri, intent.flags)
        openBook(uri)
    }

    private fun bookUriFromIntent(intent: Intent): Uri? {
        if (intent.action != Intent.ACTION_VIEW) return null
        val uri = intent.data ?: return null
        val mimeType = intent.type?.substringBefore(';')?.lowercase()
        val path = uri.lastPathSegment?.lowercase().orEmpty()
        return uri.takeIf {
            mimeType == "application/epub+zip" ||
                mimeType == "application/pdf" ||
                path.endsWith(".epub") ||
                path.endsWith(".pdf")
        }
    }

    private fun openBook(uri: Uri) {
        val handler = bookOpenHandler
        if (handler == null) {
            pendingBookUri = uri
        } else {
            handler(uri)
        }
    }

    private fun setBookOpenHandler(handler: ((Uri) -> Unit)?) {
        bookOpenHandler = handler
        if (handler != null) {
            pendingBookUri?.let { uri ->
                pendingBookUri = null
                handler(uri)
            }
        }
    }

    private fun persistReadPermission(uri: Uri, flags: Int) {
        val takeFlags = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        if (takeFlags == 0) return
        try {
            contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (_: Exception) {}
    }
}

@Composable
fun DReaderApp(
    backStack: NavBackStack<NavRoute>,
    readerRepository: ReaderRepository,
    userPrefsRepository: UserPreferencesRepository,
    eInkManager: EInkManager,
    toggleImmersive: (Boolean) -> Unit,
    onPageKeyProvider: (((Boolean) -> Boolean) -> (() -> Unit)),
    onExternalBookOpenProvider: (((Uri) -> Unit)?) -> Unit,
    onOpenBookPicker: () -> Unit
) {
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(userPrefsRepository) as T
            }
        }
    )

    DisposableEffect(backStack) {
        onExternalBookOpenProvider { uri ->
            val route = NavRoute.Reader(uri.toString())
            if (route !in backStack) {
                backStack.clear()
                backStack.add(route)
            }
        }
        onDispose { onExternalBookOpenProvider(null) }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is NavRoute.Reader -> NavEntry(route) {
                    toggleImmersive(true)
                    val readerViewModel: ReaderViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val database = TranslationDatabase.getDatabase(readerRepository.context)
                                val aiClient = OpenAiCompatibleClient()
                                @Suppress("UNCHECKED_CAST")
                                return ReaderViewModel(
                                    readerRepository,
                                    userPrefsRepository,
                                    database,
                                    aiClient,
                                    eInkManager
                                ) as T
                            }
                        }
                    )
                    
                    LaunchedEffect(route.bookUri) {
                        readerViewModel.openBook(Uri.parse(route.bookUri))
                    }
                    
                    ReaderScreen(
                        viewModel = readerViewModel,
                        settingsViewModel = settingsViewModel,
                        onPageKeyProvider = onPageKeyProvider,
                        onOpenBookPicker = onOpenBookPicker
                    )
                }
                is NavRoute.TranslationSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    TranslationSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.AppearanceSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    AppearanceSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.ControlSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    ControlSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.EInkSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    EInkSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
            }
        }
    )
}

private fun SettingsSection.toNavRoute(): NavRoute? = when (this) {
    SettingsSection.Appearance -> NavRoute.AppearanceSettings
    SettingsSection.Translation -> NavRoute.TranslationSettings
    SettingsSection.Controls -> NavRoute.ControlSettings
    SettingsSection.EInk -> NavRoute.EInkSettings
    SettingsSection.Pdf -> null
}
