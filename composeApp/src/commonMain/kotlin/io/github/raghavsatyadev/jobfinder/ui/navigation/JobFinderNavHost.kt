package io.github.raghavsatyadev.jobfinder.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.raghavsatyadev.appkit.nav.ProvideNavVisibility
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.ui.components.HELP_KEY
import io.github.raghavsatyadev.jobfinder.ui.components.HelpButtonCorner
import io.github.raghavsatyadev.jobfinder.ui.components.LocalEntryVisibilityScope
import io.github.raghavsatyadev.jobfinder.ui.components.LocalFloatingBarSpace
import io.github.raghavsatyadev.jobfinder.ui.components.settingsSectionKey
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.filters.AiFiltersScreen
import io.github.raghavsatyadev.jobfinder.ui.help.HelpScreen
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobDetailPane
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobDetailPlaceholder
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsListPane
import io.github.raghavsatyadev.jobfinder.ui.links.AddLinkScreen
import io.github.raghavsatyadev.jobfinder.ui.links.LinksScreen
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsPlaceholder
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsScreen
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsSection
import kotlinx.coroutines.flow.Flow

/** True when list and detail sit side by side; [JobFinderNavHost] provides it. */
val LocalSideBySide = staticCompositionLocalOf { false }

/** Duration (ms) matching `AppMotion.screenTransformSpec` for card-to-detail container morphs. */
internal const val JOB_CONTAINER_DURATION = 260

/** Top-level tab navigation signal into [JobFinderNavHost]. */
sealed interface TabRequest {
  /** User tapped a tab in the dock or rail: tapping the active tab pops to its root. */
  data class Tap(val tab: TopLevel) : TabRequest

  /** External switch (notification tap or warning banner): selects the tab. */
  data class External(val tab: TopLevel) : TabRequest
}

/**
 * Platform navigation host:
 * - `androidMain`: 100% pure Google `androidx.navigation:navigation-compose:2.10.2`
 * - `nonAndroidMain` (`jvmMain` + `iosMain`):
 *   `org.jetbrains.androidx.navigation:navigation-compose:2.10.0`
 */
@Composable
expect fun JobFinderNavHost(
  initial: TopLevel,
  desktop: Boolean,
  sideBySide: Boolean,
  requests: Flow<TabRequest>,
  onStateChanged: (currentTab: TopLevel, atRoot: Boolean) -> Unit,
)

/**
 * Provides both AppKit's [ProvideNavVisibility] and JobFinder's [LocalEntryVisibilityScope]. An
 * [inner] screen hides the floating tab bar, so it reserves `0.dp` at the bottom.
 */
@Composable
internal fun NavEntryScope(
  scope: AnimatedVisibilityScope,
  inner: Boolean = false,
  content: @Composable () -> Unit,
) {
  ProvideNavVisibility(scope) {
    CompositionLocalProvider(
      LocalEntryVisibilityScope provides scope,
      LocalFloatingBarSpace provides if (inner) 0.dp else LocalFloatingBarSpace.current,
      content = content,
    )
  }
}

@Composable
internal fun JobsRouteScreen(
  scope: AnimatedVisibilityScope,
  sideBySide: Boolean,
  desktop: Boolean,
  twoPaneJobId: Long?,
  twoPanePreview: Job?,
  onSelectTwoPaneJob: (Long?, Job?) -> Unit,
  onOpenSinglePaneJob: (JobDetailRoute) -> Unit,
) {
  NavEntryScope(scope) {
    if (!sideBySide) {
      JobsListPane(
        selectedJobId = null,
        onOpenJob = { job -> onOpenSinglePaneJob(JobDetailRoute(job.id, preview = job)) },
      )
    } else {
      if (!desktop && twoPaneJobId != null && LocalNavigationEventDispatcherOwner.current != null) {
        NavigationBackHandler(
          state = rememberNavigationEventState(NavigationEventInfo.None),
          isBackEnabled = true,
          onBackCompleted = { onSelectTwoPaneJob(null, null) },
        )
      }
      Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(0.46f).fillMaxHeight()) {
          JobsListPane(
            selectedJobId = twoPaneJobId,
            onOpenJob = { job ->
              if (twoPaneJobId != job.id) onSelectTwoPaneJob(job.id, job)
            },
          )
        }
        PaneDivider()
        Box(Modifier.weight(0.54f).fillMaxHeight()) {
          if (twoPaneJobId != null) {
            key(twoPaneJobId) {
              JobDetailPane(
                route = JobDetailRoute(twoPaneJobId, preview = twoPanePreview),
                onClose = { onSelectTwoPaneJob(null, null) },
              )
            }
          } else {
            JobDetailPlaceholder()
          }
        }
      }
    }
  }
}

@Composable
internal fun JobDetailRouteScreen(
  scope: AnimatedVisibilityScope,
  route: JobDetailRoute,
  onBack: () -> Unit,
) {
  NavEntryScope(scope, inner = true) { JobDetailPane(route, onClose = onBack) }
}

@Composable
internal fun LinksRouteScreen(scope: AnimatedVisibilityScope, onAddLink: () -> Unit) {
  NavEntryScope(scope) { LinksScreen(onAddLink = onAddLink) }
}

@Composable
internal fun AddLinkRouteScreen(scope: AnimatedVisibilityScope, onBack: () -> Unit) {
  NavEntryScope(scope, inner = true) { AddLinkScreen(onDone = onBack) }
}

@Composable
internal fun AiFiltersRouteScreen(scope: AnimatedVisibilityScope) {
  NavEntryScope(scope) { AiFiltersScreen() }
}

@Composable
internal fun SettingsRouteScreen(
  scope: AnimatedVisibilityScope,
  sideBySide: Boolean,
  desktop: Boolean,
  twoPaneSection: String?,
  onSelectTwoPaneSection: (String?) -> Unit,
  onOpenSinglePaneSection: (SettingsSection) -> Unit,
  onOpenHelp: () -> Unit,
) {
  NavEntryScope(scope) {
    if (!sideBySide) {
      SettingsScreen(
        onOpenSection = onOpenSinglePaneSection,
        onOpenHelp = onOpenHelp,
        selected = null,
      )
    } else {
      val activeSection = SettingsSection.entries.firstOrNull { it.name == twoPaneSection }
      if (
        !desktop && activeSection != null && LocalNavigationEventDispatcherOwner.current != null
      ) {
        NavigationBackHandler(
          state = rememberNavigationEventState(NavigationEventInfo.None),
          isBackEnabled = true,
          onBackCompleted = { onSelectTwoPaneSection(null) },
        )
      }
      Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(0.42f).fillMaxHeight()) {
          SettingsScreen(
            onOpenSection = { section -> onSelectTwoPaneSection(section.name) },
            onOpenHelp = onOpenHelp,
            selected = activeSection,
          )
        }
        PaneDivider()
        Box(Modifier.weight(0.58f).fillMaxHeight()) {
          if (activeSection != null) {
            key(activeSection) {
              SettingsScreen(
                section = activeSection,
                onBack = { onSelectTwoPaneSection(null) },
                backArrow = false,
              )
            }
          } else {
            SettingsPlaceholder()
          }
        }
      }
    }
  }
}

@Composable
internal fun SettingsSectionRouteScreen(
  scope: AnimatedVisibilityScope,
  route: SettingsSectionRoute,
  sideBySide: Boolean,
  onBack: () -> Unit,
) {
  val section = SettingsSection.entries.firstOrNull { it.name == route.section }
  NavEntryScope(scope, inner = true) {
    Box(Modifier.sharedContainer(settingsSectionKey(route.section), fullScreen = true)) {
      SettingsScreen(section = section, onBack = onBack, backArrow = !sideBySide)
    }
  }
}

@Composable
internal fun HelpRouteScreen(scope: AnimatedVisibilityScope, onBack: () -> Unit) {
  NavEntryScope(scope, inner = true) {
    Box(Modifier.sharedContainer(HELP_KEY, fullScreen = true, corner = HelpButtonCorner)) {
      HelpScreen(onBack = onBack)
    }
  }
}

@Composable
internal fun PaneDivider() {
  Box(
    Modifier.fillMaxHeight()
      .width(1.dp)
      .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
  )
}
