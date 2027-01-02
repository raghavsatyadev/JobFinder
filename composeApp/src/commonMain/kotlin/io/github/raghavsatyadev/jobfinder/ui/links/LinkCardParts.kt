@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_close
import io.github.raghavsatyadev.jobfinder.resources.common_delete
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_save
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_edit_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_browser_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_warning_amber_filled
import io.github.raghavsatyadev.jobfinder.resources.links_broken_explain
import io.github.raghavsatyadev.jobfinder.resources.links_broken_explain_title
import io.github.raghavsatyadev.jobfinder.resources.links_broken_summary
import io.github.raghavsatyadev.jobfinder.resources.links_delete
import io.github.raghavsatyadev.jobfinder.resources.links_delete_item
import io.github.raghavsatyadev.jobfinder.resources.links_delete_text
import io.github.raghavsatyadev.jobfinder.resources.links_delete_title
import io.github.raghavsatyadev.jobfinder.resources.links_edit
import io.github.raghavsatyadev.jobfinder.resources.links_edit_item
import io.github.raghavsatyadev.jobfinder.resources.links_edit_text
import io.github.raghavsatyadev.jobfinder.resources.links_edit_title
import io.github.raghavsatyadev.jobfinder.resources.links_error_title_required
import io.github.raghavsatyadev.jobfinder.resources.links_field_title
import io.github.raghavsatyadev.jobfinder.resources.links_field_title_hint
import io.github.raghavsatyadev.jobfinder.resources.links_field_url
import io.github.raghavsatyadev.jobfinder.resources.links_open_in_browser
import io.github.raghavsatyadev.jobfinder.resources.links_open_in_browser_item
import io.github.raghavsatyadev.jobfinder.resources.links_scan_now
import io.github.raghavsatyadev.jobfinder.resources.links_scan_now_item
import io.github.raghavsatyadev.jobfinder.resources.links_why
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.Link
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BrokenWarning(
  link: Link,
  scanning: Boolean,
  canOpenPage: Boolean,
  onEvent: (LinksEvent) -> Unit,
) {
  GlassPanel(
    shape = MaterialTheme.shapes.medium,
    hue = EnergyHue.Coral,
    glow = { 0.24f },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          vectorResource(Res.drawable.ic_warning_amber_filled),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.width(8.dp))
        Text(
          stringResource(Res.string.links_broken_summary, link.scrapeFailureCount),
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.weight(1f),
        )
      }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        EnergyGhostButton(onClick = { onEvent(LinksEvent.Explain(link)) }, hue = EnergyHue.Coral) {
          Text(stringResource(Res.string.links_why))
        }
        if (canOpenPage) {
          EnergyGhostButton(
            onClick = { onEvent(LinksEvent.OpenPage(link)) },
            hue = EnergyHue.Coral,
          ) {
            Icon(vectorResource(Res.drawable.ic_open_in_browser_filled), contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(Res.string.links_open_in_browser))
          }
        }
        EnergySecondaryButton(
          onClick = { onEvent(LinksEvent.ScanLink(link)) },
          enabled = !scanning && !LocalComputerOffline.current,
          hue = EnergyHue.Coral,
        ) {
          Icon(vectorResource(Res.drawable.ic_refresh_filled), contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text(stringResource(Res.string.links_scan_now))
        }
      }
    }
  }
}

@Composable
internal fun CardActions(
  link: Link,
  scanning: Boolean,
  showOpenPage: Boolean,
  onEvent: (LinksEvent) -> Unit,
) {
  val online = !LocalComputerOffline.current
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (showOpenPage) {
      IconTooltip(stringResource(Res.string.links_open_in_browser)) {
        EnergyIconButton(onClick = { onEvent(LinksEvent.OpenPage(link)) }) {
          Icon(
            vectorResource(Res.drawable.ic_open_in_browser_filled),
            contentDescription = stringResource(Res.string.links_open_in_browser_item, link.title),
          )
        }
      }
    }
    if (!link.isBroken) {
      IconTooltip(stringResource(Res.string.links_scan_now)) {
        EnergyIconButton(
          onClick = { onEvent(LinksEvent.ScanLink(link)) },
          enabled = !scanning && online,
          hue = EnergyHue.Emerald,
        ) {
          Icon(
            vectorResource(Res.drawable.ic_refresh_filled),
            contentDescription = stringResource(Res.string.links_scan_now_item, link.title),
          )
        }
      }
    }
    IconTooltip(stringResource(Res.string.links_edit)) {
      EnergyIconButton(onClick = { onEvent(LinksEvent.StartEdit(link)) }, enabled = online) {
        Icon(
          vectorResource(Res.drawable.ic_edit_filled),
          contentDescription = stringResource(Res.string.links_edit_item, link.title),
        )
      }
    }
    IconTooltip(stringResource(Res.string.links_delete)) {
      EnergyIconButton(
        onClick = { onEvent(LinksEvent.AskDelete(link)) },
        enabled = online,
        hue = EnergyHue.Coral,
      ) {
        Icon(
          vectorResource(Res.drawable.ic_delete_outline_filled),
          contentDescription = stringResource(Res.string.links_delete_item, link.title),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
internal fun Dialogs(state: LinksUiState, onEvent: (LinksEvent) -> Unit) {
  state.edit?.let { EditLinkDialog(it, onEvent) }
  state.pendingDelete?.let { link ->
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_outline_filled),
      title = stringResource(Res.string.links_delete_title),
      text = stringResource(Res.string.links_delete_text, link.title),
      confirmLabel = stringResource(Res.string.common_delete),
      onConfirm = { onEvent(LinksEvent.ConfirmDelete) },
      onDismiss = { onEvent(LinksEvent.CancelDelete) },
    )
  }
  state.explaining?.let { link ->
    EnergyDialog(
      modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
      properties = DialogProperties(usePlatformDefaultWidth = false),
      onDismissRequest = { onEvent(LinksEvent.CloseExplain) },
      hue = EnergyHue.Coral,
      icon = {
        Icon(vectorResource(Res.drawable.ic_warning_amber_filled), contentDescription = null)
      },
      title = { Text(stringResource(Res.string.links_broken_explain_title)) },
      text = {
        Text(stringResource(Res.string.links_broken_explain, ServerEvent.BROKEN_LINK_THRESHOLD))
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (state.canOpenPages) {
            EnergyGhostButton(onClick = { onEvent(LinksEvent.OpenPage(link)) }) {
              Text(stringResource(Res.string.links_open_in_browser))
            }
          }
          EnergyButton(onClick = { onEvent(LinksEvent.ScanLink(link)) }, hue = EnergyHue.Emerald) {
            Text(stringResource(Res.string.links_scan_now))
          }
        }
      },
      dismissButton = {
        EnergyGhostButton(onClick = { onEvent(LinksEvent.CloseExplain) }) {
          Text(stringResource(Res.string.common_close))
        }
      },
    )
  }
}

@Composable
internal fun EditLinkDialog(edit: LinkEditState, onEvent: (LinksEvent) -> Unit) {
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { if (!edit.saving) onEvent(LinksEvent.CancelEdit) },
    hue = EnergyHue.Emerald,
    icon = { Icon(vectorResource(Res.drawable.ic_edit_filled), contentDescription = null) },
    title = { Text(stringResource(Res.string.links_edit_title)) },
    text = {
      Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          stringResource(Res.string.links_edit_text),
          style = MaterialTheme.typography.bodyMedium,
        )
        EnergyTextField(
          value = edit.title,
          onValueChange = { onEvent(LinksEvent.EditTitle(it)) },
          label = stringResource(Res.string.links_field_title),
          placeholder = stringResource(Res.string.links_field_title_hint),
          isError = edit.titleMissing,
          supportingText =
            if (edit.titleMissing) stringResource(Res.string.links_error_title_required) else null,
          singleLine = true,
          enabled = !edit.saving,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
          modifier = Modifier.fillMaxWidth(),
        )
        EnergyTextField(
          value = edit.url,
          onValueChange = { onEvent(LinksEvent.EditUrl(it)) },
          label = stringResource(Res.string.links_field_url),
          isError = edit.urlError != null,
          supportingText = edit.urlError?.let { urlErrorText(it) },
          singleLine = true,
          enabled = !edit.saving,
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
          modifier = Modifier.fillMaxWidth(),
        )
        if (edit.saveFailed) {
          Text(
            edit.saveErrorMessage ?: stringResource(Res.string.common_error_generic),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
      }
    },
    confirmButton = {
      EnergyButton(
        onClick = { onEvent(LinksEvent.SaveEdit) },
        enabled = !edit.saving,
        hue = EnergyHue.Emerald,
      ) {
        if (edit.saving) {
          EnergyOpenRing(size = 18.dp, strokeWidth = 2.dp, hue = EnergyHue.Emerald)
          Spacer(Modifier.width(8.dp))
        }
        Text(stringResource(Res.string.common_save))
      }
    },
    dismissButton = {
      EnergyGhostButton(onClick = { onEvent(LinksEvent.CancelEdit) }, enabled = !edit.saving) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
  )
}
