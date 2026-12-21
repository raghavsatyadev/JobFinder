@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_arrow_back_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_flag
import io.github.raghavsatyadev.jobfinder.resources.ic_more_vert_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_star_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_star_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_unarchive
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_restore
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_star
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_unstar
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_close
import io.github.raghavsatyadev.jobfinder.resources.jobs_more_actions
import io.github.raghavsatyadev.jobfinder.resources.jobs_report
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun DetailTopBar(
  title: String?,
  job: Job?,
  canReport: Boolean,
  busy: Boolean,
  scrolled: Boolean,
  readingWidth: Dp,
  onClose: () -> Unit,
  onEvent: (JobDetailEvent) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animate = animationsEnabled()
  val barColor by
    animateColorAsState(
      targetValue =
        if (scrolled) MaterialTheme.colorScheme.surfaceContainer
        else MaterialTheme.colorScheme.surfaceContainerLowest,
      animationSpec = if (animate) AppMotion.effectsSpec() else snap(),
    )
  Surface(color = barColor, modifier = modifier.fillMaxWidth().detailBodyFade()) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
      Row(
        modifier =
          Modifier.widthIn(max = readingWidth + 32.dp)
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconTooltip(stringResource(Res.string.jobs_detail_close)) {
          IconButton(onClick = onClose, shapes = IconButtonDefaults.shapes()) {
            Icon(
              vectorResource(Res.drawable.ic_arrow_back_filled),
              stringResource(Res.string.jobs_detail_close),
            )
          }
        }
        Box(
          Modifier.weight(1f).padding(horizontal = 4.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          androidx.compose.animation.AnimatedVisibility(
            visible = scrolled && !title.isNullOrBlank(),
            enter = fadeIn(if (animate) AppMotion.effectsSpec() else snap()),
            exit = fadeOut(if (animate) AppMotion.effectsSpec() else snap()),
          ) {
            Text(
              title.orEmpty(),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (job != null) {
          DetailOverflowMenu(
            job = job,
            canReport = canReport,
            busy = busy,
            onEvent = onEvent,
            onDelete = onDelete,
          )
        }
      }
      if (scrolled) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      }
    }
  }
}

@Composable
private fun DetailOverflowMenu(
  job: Job,
  canReport: Boolean,
  busy: Boolean,
  onEvent: (JobDetailEvent) -> Unit,
  onDelete: () -> Unit,
) {
  var open by remember { mutableStateOf(false) }
  val online = !LocalComputerOffline.current
  Box {
    IconTooltip(stringResource(Res.string.jobs_more_actions)) {
      IconButton(onClick = { open = true }, shapes = IconButtonDefaults.shapes()) {
        Icon(
          vectorResource(Res.drawable.ic_more_vert_filled),
          stringResource(Res.string.jobs_more_actions),
        )
      }
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      DropdownMenuItem(
        text = {
          Text(
            stringResource(
              if (job.starred) Res.string.jobs_action_unstar else Res.string.jobs_action_star
            )
          )
        },
        leadingIcon = {
          Icon(
            vectorResource(
              if (job.starred) Res.drawable.ic_star_filled else Res.drawable.ic_star_outline
            ),
            contentDescription = null,
            tint =
              if (job.starred) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        onClick = {
          open = false
          onEvent(JobDetailEvent.ToggleStar)
        },
      )
      if (canReport && job.status == JobStatus.NEW) {
        DropdownMenuItem(
          text = { Text(stringResource(Res.string.jobs_report)) },
          leadingIcon = { Icon(vectorResource(Res.drawable.ic_flag), contentDescription = null) },
          enabled = online,
          onClick = {
            open = false
            onEvent(JobDetailEvent.OpenReport)
          },
        )
      }
      HorizontalDivider()
      if (job.status != JobStatus.ARCHIVED) {
        DropdownMenuItem(
          text = { Text(stringResource(Res.string.jobs_action_archive)) },
          leadingIcon = {
            Icon(vectorResource(Res.drawable.ic_archive), contentDescription = null)
          },
          enabled = !busy,
          onClick = {
            open = false
            onEvent(JobDetailEvent.ChangeStatus(JobStatus.ARCHIVED))
          },
        )
      }
      if (job.status != JobStatus.NEW) {
        DropdownMenuItem(
          text = { Text(stringResource(Res.string.jobs_action_restore)) },
          leadingIcon = {
            Icon(vectorResource(Res.drawable.ic_unarchive), contentDescription = null)
          },
          enabled = !busy,
          onClick = {
            open = false
            onEvent(JobDetailEvent.ChangeStatus(JobStatus.NEW))
          },
        )
      }
      DropdownMenuItem(
        text = {
          Text(
            stringResource(Res.string.jobs_action_delete),
            color = MaterialTheme.colorScheme.error,
          )
        },
        leadingIcon = {
          Icon(
            vectorResource(Res.drawable.ic_delete_outline),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
          )
        },
        enabled = !busy,
        onClick = {
          open = false
          onDelete()
        },
      )
    }
  }
}
