@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySnackbarHost
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_stale
import io.github.raghavsatyadev.jobfinder.resources.ic_add_filled
import io.github.raghavsatyadev.jobfinder.resources.links_add
import io.github.raghavsatyadev.jobfinder.shared.model.ScanState
import io.github.raghavsatyadev.jobfinder.ui.components.ADD_LINK_KEY
import io.github.raghavsatyadev.jobfinder.ui.components.ErrorState
import io.github.raghavsatyadev.jobfinder.ui.components.FabCorner
import io.github.raghavsatyadev.jobfinder.ui.components.LoadingState
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.LocalScrollBars
import io.github.raghavsatyadev.jobfinder.ui.components.OfflineNote
import io.github.raghavsatyadev.jobfinder.ui.components.ScrollBars
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.components.stale
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** The Searches screen for [state]; stateless, so previews and screenshots can show any state. */
@Composable
fun LinksContent(
  state: LinksUiState,
  onEvent: (LinksEvent) -> Unit,
  onAddLink: () -> Unit,
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
  val offline = LocalComputerOffline.current
  // Scrolling down hides the toolbar and the floating tab bar; scrolling up shows them.
  val bars = LocalScrollBars.current ?: remember { ScrollBars() }
  DisposableEffect(bars) { onDispose { bars.visible = true } }
  val gridState = rememberLazyGridState()
  val atTop by remember {
    derivedStateOf {
      gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
    }
  }
  var searchFocused by remember { mutableStateOf(false) }
  // Kept while typing a search, and at the top of the grid, where there is nothing to make room
  // for.
  val showHeader = bars.visible || searchFocused || atTop
  val animate = animationsEnabled()
  val enter = if (animate) expandVertically() + fadeIn() else EnterTransition.None
  val exit = if (animate) shrinkVertically() + fadeOut() else ExitTransition.None
  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = screenInsets(),
    floatingActionButton = {
      if (!state.links.isNullOrEmpty() && !offline) {
        EnergyButton(
          onClick = onAddLink,
          hue = EnergyHue.Emerald,
          modifier = Modifier.sharedContainer(ADD_LINK_KEY, corner = FabCorner),
        ) {
          Icon(vectorResource(Res.drawable.ic_add_filled), contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(stringResource(Res.string.links_add))
        }
      }
    },
    snackbarHost = { EnergySnackbarHost(snackbarHostState) },
  ) { padding ->
    val links = state.links
    Column(Modifier.fillMaxSize().paddingAbove(padding).nestedScroll(bars.connection)) {
      AnimatedVisibility(
        visible = !links.isNullOrEmpty() && showHeader,
        enter = enter,
        exit = exit,
        modifier = Modifier.onFocusChanged { searchFocused = it.hasFocus },
      ) {
        LinksToolbar(
          view = state.view,
          boards = state.boards,
          onChange = { onEvent(LinksEvent.ChangeView(it)) },
        )
      }
      ScanBanner(state.scan)
      if (offline) OfflineNote()
      when {
        links == null && state.loadFailed ->
          ErrorState(
            message = state.loadErrorMessage ?: stringResource(Res.string.common_error_generic),
            onRetry = { onEvent(LinksEvent.Retry) },
          )
        links == null -> LoadingState()
        links.isEmpty() -> EmptyLinks(state.supportedSites, onAddLink)
        else -> {
          val groups = state.groups.orEmpty()
          if (groups.all { it.links.isEmpty() }) {
            NoMatchingLinks(onClear = { onEvent(LinksEvent.ChangeView(state.view.cleared())) })
          } else {
            LinksGrid(
              groups = groups,
              state = state,
              gridState = gridState,
              onEvent = onEvent,
              modifier = Modifier.stale(state.stale, stringResource(Res.string.common_stale)),
            )
          }
        }
      }
    }
  }
  Dialogs(state, onEvent)
}

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LinksLightPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(state = LinksPreviewData.list(), onEvent = {}, onAddLink = {})
  }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun LinksDarkPreview() {
  PreviewHost(darkTheme = true) {
    LinksContent(state = LinksPreviewData.list(), onEvent = {}, onAddLink = {})
  }
}

@Preview(name = "Grouped Wide", widthDp = 840, heightDp = 1000, showBackground = true)
@Composable
private fun LinksGroupedPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(
      state =
        LinksPreviewData.list()
          .copy(view = LinksView(groupByBoard = true, sort = LinkSort.FAILING)),
      onEvent = {},
      onAddLink = {},
    )
  }
}

@Preview(name = "Scanning", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LinksScanningPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(
      state =
        LinksPreviewData.list(
          scanningLinkIds = setOf(2L),
          canOpenPages = true,
          scan =
            ScanState(scanning = true, startedAt = SampleData.NOW, linksTotal = 3, linksDone = 1),
        ),
      onEvent = {},
      onAddLink = {},
    )
  }
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LinksEmptyPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(state = LinksPreviewData.empty(), onEvent = {}, onAddLink = {})
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LinksLoadingPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(state = LinksPreviewData.loading(), onEvent = {}, onAddLink = {})
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LinksErrorPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(state = LinksPreviewData.error(), onEvent = {}, onAddLink = {})
  }
}

@Preview(name = "Edit Dialog", widthDp = 412, heightDp = 720, showBackground = true)
@Composable
private fun LinksEditDialogPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(
      state = LinksPreviewData.list(edit = LinksPreviewData.editOtherBoard()),
      onEvent = {},
      onAddLink = {},
    )
  }
}

@Preview(name = "Broken Explain", widthDp = 412, heightDp = 720, showBackground = true)
@Composable
private fun LinksBrokenExplainDialogPreview() {
  PreviewHost(darkTheme = false) {
    LinksContent(
      state = LinksPreviewData.list(explaining = LinksPreviewData.brokenLink, canOpenPages = true),
      onEvent = {},
      onAddLink = {},
    )
  }
}
