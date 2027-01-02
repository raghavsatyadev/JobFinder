@file:OptIn(
  ExperimentalMaterial3AdaptiveApi::class,
  ExperimentalMaterial3ExpressiveApi::class,
)

package io.github.raghavsatyadev.jobfinder.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyDockItem
import io.github.raghavsatyadev.appkit.energy.EnergyNavRail
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.appkit.motion.FlyToTargetHost
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_settings
import io.github.raghavsatyadev.jobfinder.resources.ic_settings_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_travel_explore
import io.github.raghavsatyadev.jobfinder.resources.ic_travel_explore_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_work_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_work_outline
import io.github.raghavsatyadev.jobfinder.resources.nav_ai_filters
import io.github.raghavsatyadev.jobfinder.resources.nav_jobs
import io.github.raghavsatyadev.jobfinder.resources.nav_links
import io.github.raghavsatyadev.jobfinder.resources.nav_settings
import io.github.raghavsatyadev.jobfinder.ui.components.LocalFloatingBarSpace
import io.github.raghavsatyadev.jobfinder.ui.components.LocalScrollBars
import io.github.raghavsatyadev.jobfinder.ui.components.ScrollBars
import io.github.raghavsatyadev.jobfinder.ui.jobs.AppliedFlights
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobDetailPlaceholderContent
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsListContent
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsPreviewData
import io.github.raghavsatyadev.jobfinder.ui.jobs.LocalAppliedFlights
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin

/** The top-level destinations, in the order the navigation bar or rail shows them. */
enum class TopLevel(
  val root: JobFinderRoute,
  val label: StringResource,
  val icon: DrawableResource,
  val selectedIcon: DrawableResource,
) {
  Jobs(
    JobsRoute,
    Res.string.nav_jobs,
    Res.drawable.ic_work_outline,
    Res.drawable.ic_work_filled,
  ),
  Links(
    LinksRoute,
    Res.string.nav_links,
    Res.drawable.ic_travel_explore,
    Res.drawable.ic_travel_explore_filled,
  ),
  AiFilters(
    AiFiltersRoute,
    Res.string.nav_ai_filters,
    Res.drawable.ic_auto_awesome,
    Res.drawable.ic_auto_awesome_filled,
  ),
  Settings(
    SettingsRoute,
    Res.string.nav_settings,
    Res.drawable.ic_settings,
    Res.drawable.ic_settings_filled,
  ),
}

private val TABS = TopLevel.entries.toImmutableList()

/**
 * The app frame: a floating tab bar on phones and a rail on wider windows, backed by
 * [JobFinderNavHost] with saved multi-tab back stacks and a responsive list-detail layout when the
 * window is wide enough. A job card grows into its detail through the shared transition scope.
 * [navigation] switches the destination from outside the UI.
 */
@Composable
fun AppShell(initial: TopLevel = TopLevel.Jobs, navigation: Flow<TopLevel> = emptyFlow()) {
  val koin = getKoin()
  val desktop = remember(koin) { koin.getOrNull<DesktopFeatures>() != null }
  var current by rememberSaveable { mutableStateOf(initial) }
  var atRoot by rememberSaveable { mutableStateOf(true) }
  val taps = remember { MutableSharedFlow<TabRequest>(extraBufferCapacity = 2) }
  val requests = remember(navigation) { merge(taps, navigation.map { TabRequest.External(it) }) }

  AppShellContent(
    desktop = desktop,
    current = current,
    atRoot = atRoot,
    onSelect = { taps.tryEmit(TabRequest.Tap(it)) },
  ) { sideBySide ->
    JobFinderNavHost(
      initial = initial,
      desktop = desktop,
      sideBySide = sideBySide,
      requests = requests,
      onStateChanged = { tab, root ->
        current = tab
        atRoot = root
      },
    )
  }
}

/** Stateless app shell chrome for [AppShell] and previews. */
@Composable
fun AppShellContent(
  desktop: Boolean,
  current: TopLevel = TopLevel.Jobs,
  atRoot: Boolean = true,
  onSelect: (TopLevel) -> Unit = {},
  content: @Composable (sideBySide: Boolean) -> Unit,
) {
  val bars = remember { ScrollBars() }
  // A list scrolled down hides the bars; another destination starts with them back.
  LaunchedEffect(current) { bars.visible = true }

  val windowInfo = currentWindowAdaptiveInfo()
  val posture = windowInfo.windowPosture
  // Two panes side by side (expanded width >= 840.dp or a vertical separating fold, when not in
  // tabletop posture) take the rail: an inner screen there hides the floating bar and shows no back
  // arrow, which would leave no way out.
  val sideBySide =
    !posture.isTabletop &&
      (windowInfo.windowSizeClass.minWidthDp >= TWO_PANE_MIN_WIDTH_DP ||
        posture.hingeList.any { it.isVertical && it.isSeparating })
  val floating =
    !sideBySide &&
      NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(windowInfo) ==
        NavigationSuiteType.NavigationBar
  val appliedFlights = remember { AppliedFlights() }
  CompositionLocalProvider(
    LocalScrollBars provides bars,
    LocalAppliedFlights provides appliedFlights,
  ) {
    // Tokens fly over every pane: from a job's Mark applied to the list's Applied chip.
    FlyToTargetHost {
      Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        StageLight(hue = { current.energyHue() }, gain = { 0.28f })
        if (floating) {
          FloatingFrame(current, atRoot, onSelect) { content(false) }
        } else {
          val railItems = TABS.map { destination ->
            EnergyDockItem(
              label = stringResource(destination.label),
              hue = destination.energyHue(),
              icon = { isSelected ->
                Icon(
                  vectorResource(if (isSelected) destination.selectedIcon else destination.icon),
                  contentDescription = null,
                )
              },
            )
          }
          Row(Modifier.fillMaxSize()) {
            EnergyNavRail(
              items = railItems,
              selectedIndex = TABS.indexOf(current).coerceAtLeast(0),
              onSelect = { idx -> TABS.getOrNull(idx)?.let(onSelect) },
              expanded = desktop,
            )
            Box(
              Modifier.weight(1f)
                .fillMaxSize()
                .consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
            ) {
              content(sideBySide)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PreviewJobsBody(sideBySide: Boolean) {
  CompositionLocalProvider(LocalSideBySide provides sideBySide) {
    if (sideBySide) {
      Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(0.46f).fillMaxHeight()) {
          JobsListContent(
            state = JobsPreviewData.list(),
            selectedJobId = null,
            now = JobsPreviewData.NOW,
            canPull = false,
          )
        }
        PaneDivider()
        Box(Modifier.weight(0.54f).fillMaxHeight()) { JobDetailPlaceholderContent() }
      }
    } else {
      JobsListContent(
        state = JobsPreviewData.list(),
        selectedJobId = null,
        now = JobsPreviewData.NOW,
      )
    }
  }
}

@Preview(name = "Phone Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AppShellPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    AppShellContent(desktop = false) { sideBySide -> PreviewJobsBody(sideBySide) }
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
    AppShellContent(desktop = false) { sideBySide -> PreviewJobsBody(sideBySide) }
  }
}

@Preview(name = "Desktop Rail", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun AppShellRailLightPreview() {
  PreviewHost(darkTheme = false) {
    AppShellContent(desktop = true) { sideBySide -> PreviewJobsBody(sideBySide) }
  }
}

/**
 * The screens with a floating tab bar over them. They run on under the bar; [LocalFloatingBarSpace]
 * tells them how much room to leave at the end and keeps their own buttons above it. Away from a
 * destination's root ([atRoot] false) the bar slides down and fades out on the fast spatial and
 * effects springs, and comes back the same way.
 */
@Composable
private fun FloatingFrame(
  current: TopLevel,
  atRoot: Boolean,
  onSelect: (TopLevel) -> Unit,
  content: @Composable () -> Unit,
) {
  Box(Modifier.fillMaxSize()) {
    CompositionLocalProvider(
      LocalFloatingBarSpace provides FloatingTabBarHeight + FLOATING_BAR_GAP * 2,
      content = content,
    )
    // Slides away while a list scrolls down or an inner screen opens, and back up when it scrolls
    // up or the inner screen closes.
    val animate = animationsEnabled()
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
      visible = atRoot && LocalScrollBars.current?.visible != false,
      enter =
        if (animate) {
          slideInVertically(motion.fastSpatialSpec()) { it } + fadeIn(motion.fastEffectsSpec())
        } else {
          EnterTransition.None
        },
      exit =
        if (animate) {
          slideOutVertically(motion.fastSpatialSpec()) { it } + fadeOut(motion.fastEffectsSpec())
        } else {
          ExitTransition.None
        },
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(bottom = FLOATING_BAR_GAP),
    ) {
      FloatingTabBar(TABS, current, onSelect)
    }
  }
}

private val FLOATING_BAR_GAP = 12.dp
private const val TWO_PANE_MIN_WIDTH_DP = 840
