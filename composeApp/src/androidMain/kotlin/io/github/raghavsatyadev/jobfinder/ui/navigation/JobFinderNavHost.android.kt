@file:OptIn(ExperimentalSharedTransitionApi::class)

package io.github.raghavsatyadev.jobfinder.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.raghavsatyadev.appkit.nav.AppNavTransitions
import io.github.raghavsatyadev.appkit.nav.LocalSharedTransitionScope as AppKitSharedTransitionScope
import io.github.raghavsatyadev.appkit.nav.selectTopLevelTab
import io.github.raghavsatyadev.appkit.nav.serializableNavType
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.ui.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlin.reflect.typeOf
import kotlinx.coroutines.flow.Flow

/**
 * Pure Android Jetpack Compose Navigation (`androidx.navigation:navigation-compose:2.10.2`) host
 * with `SeekableTransitionState` native predictive back, multi-back-stack tab state saving, and
 * responsive two-pane foldable synchronization.
 */
@Composable
actual fun JobFinderNavHost(
  initial: TopLevel,
  desktop: Boolean,
  sideBySide: Boolean,
  requests: Flow<TabRequest>,
  onStateChanged: (currentTab: TopLevel, atRoot: Boolean) -> Unit,
) {
  val navController = rememberNavController()
  val jobDetailTypeMap = remember { mapOf(typeOf<Job?>() to serializableNavType<Job?>()) }
  var twoPaneJobId by rememberSaveable { mutableStateOf<Long?>(null) }
  var twoPaneJobPreview by remember { mutableStateOf<Job?>(null) }
  var twoPaneSection by rememberSaveable { mutableStateOf<String?>(null) }
  var prevSideBySide by rememberSaveable { mutableStateOf(sideBySide) }

  val currentEntry by navController.currentBackStackEntryAsState()
  val dest = currentEntry?.destination
  val activeTab = dest.topLevelOrNull() ?: initial
  val atRoot = dest.isTopLevelRoot()

  LaunchedEffect(activeTab, atRoot) { onStateChanged(activeTab, atRoot) }

  // Foldable fold sync: when collapsing from two-pane to single-pane, keep the open detail on show.
  LaunchedEffect(sideBySide) {
    if (!sideBySide && prevSideBySide) {
      val openJobId = twoPaneJobId
      val openSection = twoPaneSection
      if (dest?.hasRoute<JobsRoute>() == true && openJobId != null) {
        navController.navigate(JobDetailRoute(openJobId, twoPaneJobPreview)) {
          launchSingleTop = true
        }
      } else if (dest?.hasRoute<SettingsRoute>() == true && openSection != null) {
        navController.navigate(SettingsSectionRoute(openSection)) { launchSingleTop = true }
      }
    }
    prevSideBySide = sideBySide
  }

  LaunchedEffect(navController, requests) {
    requests.collect { request ->
      val target =
        when (request) {
          is TabRequest.Tap -> request.tab
          is TabRequest.External -> request.tab
        }
      val currentTab = navController.currentDestination.topLevelOrNull()
      if (currentTab == target) {
        if (request is TabRequest.Tap) {
          navController.popBackStack(target.root, inclusive = false)
        }
      } else {
        navController.selectTopLevelTab(target.root)
      }
    }
  }

  val instant = desktop || sideBySide
  val move = !instant && animationsEnabled()

  SharedTransitionLayout {
    val sharedScope = this@SharedTransitionLayout.takeUnless { instant }
    val popIfInner: () -> Unit = {
      if (!navController.currentDestination.isTopLevelRoot()) {
        navController.popBackStack()
      }
    }
    CompositionLocalProvider(
      LocalSharedTransitionScope provides sharedScope,
      AppKitSharedTransitionScope provides sharedScope,
      LocalSideBySide provides sideBySide,
    ) {
      NavHost(
        navController = navController,
        startDestination = initial.root,
        enterTransition = {
          if (targetState.destination.isInnerOf(initialState.destination)) {
            AppNavTransitions.containerEnter(move)
          } else {
            AppNavTransitions.tabEnter(move)
          }
        },
        exitTransition = {
          if (targetState.destination.isInnerOf(initialState.destination)) {
            AppNavTransitions.containerExit(JOB_CONTAINER_DURATION, move)
          } else {
            AppNavTransitions.tabExit(move)
          }
        },
        popEnterTransition = {
          if (initialState.destination.isInnerOf(targetState.destination)) {
            AppNavTransitions.containerPopEnter(move)
          } else {
            AppNavTransitions.tabEnter(move)
          }
        },
        popExitTransition = {
          if (initialState.destination.isInnerOf(targetState.destination)) {
            AppNavTransitions.containerPopExit(JOB_CONTAINER_DURATION, move)
          } else {
            AppNavTransitions.tabExit(move)
          }
        },
        predictivePopEnterTransition = {
          if (initialState.destination.isInnerOf(targetState.destination)) {
            AppNavTransitions.containerPopEnter(move)
          } else {
            AppNavTransitions.tabEnter(move)
          }
        },
        predictivePopExitTransition = {
          if (initialState.destination.isInnerOf(targetState.destination)) {
            AppNavTransitions.containerPopExit(JOB_CONTAINER_DURATION, move)
          } else {
            AppNavTransitions.tabExit(move)
          }
        },
      ) {
        composable<JobsRoute> {
          JobsRouteScreen(
            scope = this,
            sideBySide = sideBySide,
            desktop = desktop,
            twoPaneJobId = twoPaneJobId,
            twoPanePreview = twoPaneJobPreview,
            onSelectTwoPaneJob = { id, job ->
              twoPaneJobId = id
              twoPaneJobPreview = job
            },
            onOpenSinglePaneJob = { detail ->
              if (navController.currentDestination.isTopLevelRoot()) {
                navController.navigate(detail)
              }
            },
          )
        }

        composable<JobDetailRoute>(typeMap = jobDetailTypeMap) { entry ->
          val route = entry.toRoute<JobDetailRoute>()
          LaunchedEffect(sideBySide, route.jobId) {
            if (sideBySide) {
              twoPaneJobId = route.jobId
              twoPaneJobPreview = route.preview
              navController.popBackStack()
            }
          }
          JobDetailRouteScreen(scope = this, route = route, onBack = popIfInner)
        }

        composable<LinksRoute> {
          LinksRouteScreen(
            scope = this,
            onAddLink = {
              if (navController.currentDestination.isTopLevelRoot()) {
                navController.navigate(AddLinkRoute) { launchSingleTop = true }
              }
            },
          )
        }

        composable<AddLinkRoute> { AddLinkRouteScreen(scope = this, onBack = popIfInner) }

        composable<AiFiltersRoute> { AiFiltersRouteScreen(scope = this) }

        composable<SettingsRoute> {
          SettingsRouteScreen(
            scope = this,
            sideBySide = sideBySide,
            desktop = desktop,
            twoPaneSection = twoPaneSection,
            onSelectTwoPaneSection = { twoPaneSection = it },
            onOpenSinglePaneSection = { section ->
              if (navController.currentDestination.isTopLevelRoot()) {
                navController.navigate(SettingsSectionRoute(section.name))
              }
            },
            onOpenHelp = {
              if (!navController.currentDestination.hasRouteOrFalse<HelpRoute>()) {
                navController.navigate(HelpRoute) { launchSingleTop = true }
              }
            },
          )
        }

        composable<SettingsSectionRoute> { entry ->
          val route = entry.toRoute<SettingsSectionRoute>()
          LaunchedEffect(sideBySide, route.section) {
            if (sideBySide) {
              twoPaneSection = route.section
              navController.popBackStack()
            }
          }
          SettingsSectionRouteScreen(
            scope = this,
            route = route,
            sideBySide = sideBySide,
            onBack = popIfInner,
          )
        }

        composable<HelpRoute> { HelpRouteScreen(scope = this, onBack = popIfInner) }
      }
    }
  }
}

private inline fun <reified T : Any> NavDestination?.hasRouteOrFalse(): Boolean =
  this?.hasRoute<T>() == true

private fun NavDestination.isInnerOf(parent: NavDestination): Boolean =
  (hasRoute<JobDetailRoute>() && parent.hasRoute<JobsRoute>()) ||
    (hasRoute<AddLinkRoute>() && parent.hasRoute<LinksRoute>()) ||
    ((hasRoute<SettingsSectionRoute>() || hasRoute<HelpRoute>()) &&
      parent.hasRoute<SettingsRoute>())

private fun NavDestination?.topLevelOrNull(): TopLevel? {
  if (this == null) return null
  return when {
    hasRoute<JobsRoute>() || hasRoute<JobDetailRoute>() -> TopLevel.Jobs
    hasRoute<LinksRoute>() || hasRoute<AddLinkRoute>() -> TopLevel.Links
    hasRoute<AiFiltersRoute>() -> TopLevel.AiFilters
    hasRoute<SettingsRoute>() || hasRoute<SettingsSectionRoute>() || hasRoute<HelpRoute>() ->
      TopLevel.Settings
    else -> null
  }
}

private fun NavDestination?.isTopLevelRoot(): Boolean {
  if (this == null) return true
  return hasRoute<JobsRoute>() ||
    hasRoute<LinksRoute>() ||
    hasRoute<AiFiltersRoute>() ||
    hasRoute<SettingsRoute>()
}
