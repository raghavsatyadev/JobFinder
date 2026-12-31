package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline

/**
 * Wraps a Compose preview in [AppTheme] and a pure-canvas container. Pass [darkTheme] explicitly
 * for dark previews so both Android Studio and Desktop preview renderers show the dark palette.
 */
@Composable
internal fun PreviewHost(
  darkTheme: Boolean = false,
  offline: Boolean = false,
  fillMaxSize: Boolean = true,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalComputerOffline provides offline) {
    AppTheme(darkTheme = darkTheme) {
      CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(
          modifier =
            (if (fillMaxSize) Modifier.fillMaxSize() else Modifier).background(
              MaterialTheme.colorScheme.background
            )
        ) {
          content()
        }
      }
    }
  }
}
