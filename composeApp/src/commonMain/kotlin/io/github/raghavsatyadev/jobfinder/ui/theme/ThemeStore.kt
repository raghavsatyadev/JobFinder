package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Light, dark, or whatever the phone or computer uses. */
enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK;

  /** Whether this mode shows dark colours, given the system's own setting. */
  fun isDark(systemDark: Boolean) =
    when (this) {
      SYSTEM -> systemDark
      LIGHT -> false
      DARK -> true
    }
}

/**
 * The light/dark choice, kept on this device (SharedPreferences on Android, Java preferences on the
 * desktop), not on the computer: a phone and its computer can each have their own.
 */
object ThemeStore {
  private const val KEY = "ui.theme"

  // Null where the platform store can't start (previews, screenshot tests): then it follows the
  // system.
  private val settings: Settings? by lazy {
    try {
      Settings()
    } catch (_: Exception) {
      null
    }
  }

  private val _mode = MutableStateFlow<ThemeMode?>(null)

  val mode: StateFlow<ThemeMode?>
    get() {
      if (_mode.value == null) {
        val saved = settings?.getStringOrNull(KEY)
        _mode.value = ThemeMode.entries.find { it.name == saved } ?: ThemeMode.SYSTEM
      }
      return _mode.asStateFlow()
    }

  fun set(mode: ThemeMode) {
    _mode.value = mode
    settings?.putString(KEY, mode.name)
  }
}

/** Whether the app shows dark colours: the saved choice, or the system's when it follows it. */
@Composable
fun savedDarkTheme(): Boolean {
  val mode = ThemeStore.mode.collectAsState().value ?: ThemeMode.SYSTEM
  return mode.isDark(isSystemInDarkTheme())
}
