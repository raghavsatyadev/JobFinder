package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkLightPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(
      state = LinksPreviewData.addLink(title = "", url = ""),
      onEvent = {},
      onDone = {},
    )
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
private fun AddLinkDarkPreview() {
  PreviewHost(darkTheme = true) {
    AddLinkContent(
      state = LinksPreviewData.addLink(title = "", url = ""),
      onEvent = {},
      onDone = {},
    )
  }
}

@Preview(name = "Desktop Browse", widthDp = 760, heightDp = 760, showBackground = true)
@Composable
private fun AddLinkDesktopPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(
      state = LinksPreviewData.addLink(),
      onEvent = {},
      onDone = {},
      canBrowse = true,
    )
  }
}

@Preview(name = "Custom Board", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkCustomBoardPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(
      state =
        LinksPreviewData.addLink(
          title = "Android, open to India",
          url = "https://jobgether.com/remote-jobs/android?location=india",
        ),
      onEvent = {},
      onDone = {},
    )
  }
}

@Preview(name = "Invalid", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkInvalidPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(
      state =
        LinksPreviewData.addLink(
          title = "",
          url = "linkedin.com/jobs",
          titleMissing = true,
          urlError = UrlError.Invalid,
        ),
      onEvent = {},
      onDone = {},
    )
  }
}

@Preview(name = "Saving", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkSavingPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(state = LinksPreviewData.addLink(saving = true), onEvent = {}, onDone = {})
  }
}

@Preview(name = "Conflict", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkConflictPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(
      state =
        LinksPreviewData.addLink(
          url = "https://www.linkedin.com/jobs/view/4012345678",
          conflictMessage =
            "No jobs were found on this LinkedIn page. This usually means it shows a single " +
              "job instead of a list of jobs.",
        ),
      onEvent = {},
      onDone = {},
    )
  }
}

@Preview(name = "Created", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AddLinkCreatedPreview() {
  PreviewHost(darkTheme = false) {
    AddLinkContent(state = LinksPreviewData.created(newJobs = 12), onEvent = {}, onDone = {})
  }
}
