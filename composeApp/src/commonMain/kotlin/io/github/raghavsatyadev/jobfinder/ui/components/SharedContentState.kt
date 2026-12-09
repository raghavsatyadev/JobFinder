package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable

/**
 * The shared content state for [key]. On Android (Compose 1.14) it seeks the moving bounds toward
 * their target while predictive back scrubs the transition (SeekToTarget); Desktop and iOS (CMP
 * 1.13) use the plain state, which has no deferred-transition behaviour to configure.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal expect fun SharedTransitionScope.rememberSeekableSharedContentState(
  key: Any
): SharedTransitionScope.SharedContentState
