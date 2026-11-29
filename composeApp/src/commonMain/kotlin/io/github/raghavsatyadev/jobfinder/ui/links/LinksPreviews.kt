package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.shared.model.ScanState
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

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
