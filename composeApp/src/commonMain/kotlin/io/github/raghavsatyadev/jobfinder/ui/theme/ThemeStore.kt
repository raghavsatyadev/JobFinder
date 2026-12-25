package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.russhwolf.settings.Settings
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The light/dark choice, kept on this device (SharedPreferences on Android, Java preferences on the
 * desktop), not on the computer: a phone and its computer can each have their own. An old "SYSTEM"
 * value reads as dark.
 */
object ThemeStore {
  private const val KEY = "ui.theme"

  private var transientMode: AppThemeMode? = null

  // Null where the platform store can't start (previews, screenshot tests): then it stays dark.
  private val settings: Settings? by lazy {
    if (transientMode != null) return@lazy null
    try {
      Settings()
    } catch (_: Exception) {
      null
    }
  }

  private val _mode by lazy {
    MutableStateFlow(transientMode ?: AppThemeMode.fromStorage(settings?.getStringOrNull(KEY)))
  }

  val mode: StateFlow<AppThemeMode>
    get() = _mode.asStateFlow()

  /** Uses [initial] in memory only, without reading or writing the platform preferences store. */
  fun useTransient(initial: AppThemeMode) {
    transientMode = initial
    _mode.value = initial
  }

  fun set(mode: AppThemeMode) {
    _mode.value = mode
    if (transientMode == null) settings?.putString(KEY, mode.toStorage())
  }
}

/** Whether the app shows dark colours, as saved in [ThemeStore]. */
@Composable fun savedDarkTheme(): Boolean = ThemeStore.mode.collectAsState().value.isDark
