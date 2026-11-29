@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import io.github.raghavsatyadev.jobfinder.ui.components.LocalEntryVisibilityScope
import io.github.raghavsatyadev.jobfinder.ui.filters.AiFiltersContent
import io.github.raghavsatyadev.jobfinder.ui.filters.AiFiltersPreviewData
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobDetailPlaceholderContent
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsListContent
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsPreviewData
import io.github.raghavsatyadev.jobfinder.ui.links.LinksContent
import io.github.raghavsatyadev.jobfinder.ui.links.LinksPreviewData
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsContent
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsPlaceholder
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsUiState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlinx.collections.immutable.toImmutableList

private val ALL_TABS = TopLevel.entries.toImmutableList()

@Composable
private fun previewEntries(): (NavKey) -> NavEntry<NavKey> = entryProvider {
  entry<JobsRoute>(
    metadata =
      ListDetailSceneStrategy.listPane(detailPlaceholder = { JobDetailPlaceholderContent() })
  ) {
    CompositionLocalProvider(
      LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current
    ) {
      JobsListContent(
        state = JobsPreviewData.list(),
        selectedJobId = null,
        now = JobsPreviewData.NOW,
      )
    }
  }
  entry<LinksRoute> {
    CompositionLocalProvider(
      LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current
    ) {
      LinksContent(state = LinksPreviewData.list(), onEvent = {}, onAddLink = {})
    }
  }
  entry<AiFiltersRoute> {
    CompositionLocalProvider(
      LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current
    ) {
      AiFiltersContent(state = AiFiltersPreviewData.loaded(), onEvent = {})
    }
  }
  entry<SettingsRoute>(
    metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { SettingsPlaceholder() })
  ) {
    CompositionLocalProvider(
      LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current
    ) {
      SettingsContent(
        state = SettingsUiState(loading = false, desktop = true),
        onEvent = {},
        snackbar = remember { SnackbarHostState() },
      )
    }
  }
}

@Preview(name = "Phone Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AppShellPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    AppShellContent(desktop = false, entries = previewEntries())
  }
}

@Preview(
  name = "Phone Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AppShellPhoneDarkPreview() {
  PreviewHost(darkTheme = true) {
    AppShellContent(desktop = false, entries = previewEntries())
  }
}

@Preview(name = "Desktop Rail", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun AppShellRailLightPreview() {
  PreviewHost(darkTheme = false) {
    AppShellContent(desktop = true, entries = previewEntries())
  }
}

@Preview(name = "Tab Bar Light", widthDp = 412, showBackground = true)
@Composable
private fun FloatingTabBarLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(12.dp)) {
      FloatingTabBar(tabs = ALL_TABS, selected = TopLevel.Jobs, onSelect = {})
    }
  }
}

@Preview(
  name = "Tab Bar Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun FloatingTabBarDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(12.dp)) {
      FloatingTabBar(tabs = ALL_TABS, selected = TopLevel.Settings, onSelect = {})
    }
  }
}
