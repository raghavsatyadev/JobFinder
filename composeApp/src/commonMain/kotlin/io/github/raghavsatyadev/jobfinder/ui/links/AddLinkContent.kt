@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.appkit.energy.energyTopBarColors
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.ic_arrow_back_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_travel_explore_filled
import io.github.raghavsatyadev.jobfinder.resources.links_add_browse
import io.github.raghavsatyadev.jobfinder.resources.links_add_browse_again
import io.github.raghavsatyadev.jobfinder.resources.links_add_browse_intro
import io.github.raghavsatyadev.jobfinder.resources.links_add_conflict_hint
import io.github.raghavsatyadev.jobfinder.resources.links_add_conflict_title
import io.github.raghavsatyadev.jobfinder.resources.links_add_intro
import io.github.raghavsatyadev.jobfinder.resources.links_add_title
import io.github.raghavsatyadev.jobfinder.resources.links_error_title_required
import io.github.raghavsatyadev.jobfinder.resources.links_field_site_name
import io.github.raghavsatyadev.jobfinder.resources.links_field_site_name_hint
import io.github.raghavsatyadev.jobfinder.resources.links_field_title
import io.github.raghavsatyadev.jobfinder.resources.links_field_title_hint
import io.github.raghavsatyadev.jobfinder.resources.links_field_url
import io.github.raghavsatyadev.jobfinder.resources.links_field_url_hint
import io.github.raghavsatyadev.jobfinder.resources.links_supported_sites
import io.github.raghavsatyadev.jobfinder.resources.nav_back
import io.github.raghavsatyadev.jobfinder.ui.components.ADD_LINK_KEY
import io.github.raghavsatyadev.jobfinder.ui.components.FabCorner
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.scrollBottom
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * The add-search screen for [state]. On desktop ([desktop] set) the user can browse to the search
 * page in the scanner's browser; everywhere the URL can be pasted. Stateless, for previews.
 */
@Composable
fun AddLinkContent(
  state: AddLinkUiState,
  onEvent: (AddLinkEvent) -> Unit,
  onDone: () -> Unit,
  desktop: DesktopFeatures? = null,
  canBrowse: Boolean = desktop != null,
) {
  if (state.browsing && desktop != null) {
    desktop.AddLinkBrowser(
      onPicked = { url, title -> onEvent(AddLinkEvent.Picked(url, title)) },
      onCancel = { onEvent(AddLinkEvent.CancelBrowse) },
    )
    return
  }
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      // Nothing here flies back into the FAB: the bar and the form fade at once on close.
      TopAppBar(
        title = { Text(stringResource(Res.string.links_add_title)) },
        colors = energyTopBarColors(),
        modifier = Modifier.detailBodyFade(),
        navigationIcon = {
          IconTooltip(stringResource(Res.string.nav_back)) {
            EnergyIconButton(onClick = onDone) {
              Icon(
                vectorResource(Res.drawable.ic_arrow_back_filled),
                contentDescription = stringResource(Res.string.nav_back),
              )
            }
          }
        },
      )
    },
    contentWindowInsets = screenInsets(),
    modifier = Modifier.sharedContainer(ADD_LINK_KEY, fullScreen = true, corner = FabCorner),
  ) { padding ->
    Box(Modifier.fillMaxSize()) {
      StageLight(hue = { EnergyHue.Emerald }, gain = { 0.25f })
      Box(
        Modifier.fillMaxSize()
          .paddingAbove(padding)
          .imePadding()
          .detailBodyFade()
          .verticalScroll(rememberScrollState())
          .padding(bottom = scrollBottom()),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          Modifier.widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          val created = state.created
          if (created != null) {
            Created(created, onDone = onDone, onAddAnother = { onEvent(AddLinkEvent.AddAnother) })
          } else {
            AddLinkForm(state, onEvent, canBrowse = canBrowse)
          }
        }
      }
    }
  }
}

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

@Composable
private fun AddLinkForm(
  state: AddLinkUiState,
  onEvent: (AddLinkEvent) -> Unit,
  canBrowse: Boolean,
) {
  Text(
    stringResource(
      if (canBrowse) Res.string.links_add_browse_intro else Res.string.links_add_intro
    ),
    style = MaterialTheme.typography.bodyLarge,
  )
  if (canBrowse) {
    EnergySecondaryButton(
      onClick = { onEvent(AddLinkEvent.Browse) },
      enabled = !state.saving,
      hue = EnergyHue.Emerald,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Icon(vectorResource(Res.drawable.ic_travel_explore_filled), contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text(
        stringResource(
          if (state.url.isBlank()) Res.string.links_add_browse
          else Res.string.links_add_browse_again
        )
      )
    }
  } else if (state.sites.isNotEmpty()) {
    Text(
      stringResource(Res.string.links_supported_sites),
      style = MaterialTheme.typography.titleSmall,
      modifier = Modifier.semantics { heading() },
    )
    SiteChips(state.sites)
  }
  EnergyTextField(
    value = state.url,
    onValueChange = { onEvent(AddLinkEvent.UrlChanged(it)) },
    label = stringResource(Res.string.links_field_url),
    placeholder = stringResource(Res.string.links_field_url_hint),
    isError = state.urlError != null,
    supportingText = state.urlError?.let { urlErrorText(it) },
    enabled = !state.saving,
    singleLine = false,
    minLines = 2,
    maxLines = 4,
    hue = EnergyHue.Emerald,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
    modifier = Modifier.fillMaxWidth(),
  )
  val customBoard = state.customBoard
  AnimatedVisibility(
    visible = customBoard != null,
    enter =
      expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) +
        fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
    exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
  ) {
    EnergyTextField(
      value = state.siteName,
      onValueChange = { onEvent(AddLinkEvent.SiteNameChanged(it)) },
      label = stringResource(Res.string.links_field_site_name),
      placeholder = customBoard.orEmpty(),
      supportingText = stringResource(Res.string.links_field_site_name_hint, customBoard.orEmpty()),
      enabled = !state.saving,
      singleLine = true,
      hue = EnergyHue.Emerald,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      modifier = Modifier.fillMaxWidth(),
    )
  }
  EnergyTextField(
    value = state.title,
    onValueChange = { onEvent(AddLinkEvent.TitleChanged(it)) },
    label = stringResource(Res.string.links_field_title),
    placeholder = stringResource(Res.string.links_field_title_hint),
    isError = state.titleMissing,
    supportingText =
      if (state.titleMissing) stringResource(Res.string.links_error_title_required) else null,
    enabled = !state.saving,
    singleLine = true,
    hue = EnergyHue.Emerald,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    keyboardActions = KeyboardActions(onDone = { onEvent(AddLinkEvent.Save) }),
    modifier = Modifier.fillMaxWidth(),
  )
  val motion = MaterialTheme.motionScheme
  AnimatedVisibility(
    visible = state.conflictMessage != null,
    enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
    exit = fadeOut(motion.fastEffectsSpec()),
  ) {
    Notice(
      title = stringResource(Res.string.links_add_conflict_title),
      text =
        listOfNotNull(
            state.conflictMessage?.takeIf { it.isNotBlank() },
            stringResource(Res.string.links_add_conflict_hint),
          )
          .joinToString("\n\n"),
    )
  }
  if (state.saveFailed) {
    Text(
      state.saveErrorMessage ?: stringResource(Res.string.common_error_generic),
      color = MaterialTheme.colorScheme.error,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
  }
  SaveButton(
    saving = state.saving,
    anyway = state.conflictMessage != null,
    onClick = { onEvent(AddLinkEvent.Save) },
  )
}
