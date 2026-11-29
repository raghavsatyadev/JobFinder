package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline

/**
 * Wraps a Compose preview in [AppTheme] and a themed [Surface]. Pass [darkTheme] explicitly for
 * dark previews so both Android Studio and Desktop preview renderers show the dark palette.
 */
@Composable
internal fun PreviewHost(
  darkTheme: Boolean = isSystemInDarkTheme(),
  offline: Boolean = false,
  fillMaxSize: Boolean = true,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalComputerOffline provides offline) {
    AppTheme(darkTheme = darkTheme) {
      Surface(
        modifier = if (fillMaxSize) Modifier.fillMaxSize() else Modifier,
        color = MaterialTheme.colorScheme.background,
      ) {
        content()
      }
    }
  }
}
