@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownPadding
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_flag
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_send_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_unarchive
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_applied
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_restore
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_view
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_description_empty
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_description_failed
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_description_loading
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_excluded_reason
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_found_via
import io.github.raghavsatyadev.jobfinder.resources.jobs_label_none
import io.github.raghavsatyadev.jobfinder.resources.jobs_report
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsPill
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.components.jobAtsKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobCompanyKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobLogoKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobMetaKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobTitleKey
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContent
import io.github.raghavsatyadev.jobfinder.ui.components.stale
import io.github.raghavsatyadev.jobfinder.ui.components.tone
import io.github.raghavsatyadev.jobfinder.ui.translate.shownTranslation
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private val ActionButtonCorner = RoundedCornerShape(12.dp)
private val ActionButtonPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
private val ActionIconSize = 18.dp
private val ActionIconGap = 6.dp

@Composable
internal fun ExcludedReason(reason: String) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        stringResource(Res.string.jobs_detail_excluded_reason),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      Text(reason, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
internal fun ReportIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
  IconTooltip(stringResource(Res.string.jobs_report), modifier = modifier) {
    IconButton(
      onClick = onClick,
      enabled = !LocalComputerOffline.current,
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_flag),
        contentDescription = stringResource(Res.string.jobs_report),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/** One label per job, as in the old app; "None" clears it. */
@Composable
internal fun LabelPicker(current: JobLabel?, onPick: (JobLabel?) -> Unit) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    LabelChip(stringResource(Res.string.jobs_label_none), current == null) { onPick(null) }
    JobLabel.CHOICES.forEach { label ->
      LabelChip(stringResource(label.label), current == label) { onPick(label) }
    }
  }
}

@Composable
internal fun LabelChip(text: String, selected: Boolean, onClick: () -> Unit) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    shape = MaterialTheme.shapes.small,
    label = { Text(text) },
    leadingIcon =
      if (selected) {
        {
          Icon(
            vectorResource(Res.drawable.ic_check_filled),
            null,
            Modifier.size(FilterChipDefaults.IconSize),
          )
        }
      } else null,
  )
}

@Composable
internal fun Description(state: JobDetailUiState, job: Job) {
  val description = state.shownTranslation()?.description ?: job.description
  when {
    !description.isNullOrBlank() ->
      DescriptionText(
        description,
        Modifier.stale(
          state.descriptionLoading,
          stringResource(Res.string.jobs_detail_description_loading),
        ),
      )
    state.descriptionLoading -> {
      val text = stringResource(Res.string.jobs_detail_description_loading)
      Row(verticalAlignment = Alignment.CenterVertically) {
        LoadingIndicator(Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
      }
    }
    state.descriptionFailed ->
      Text(
        stringResource(Res.string.jobs_detail_description_failed),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
      )
    else ->
      Text(
        stringResource(Res.string.jobs_detail_description_empty),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
  }
}

/** A job description's Markdown, tidied deterministically by [DescriptionFormat]. */
@Composable
fun DescriptionText(markdown: String, modifier: Modifier = Modifier) {
  Markdown(
    content = remember(markdown) { DescriptionFormat.tidy(markdown) },
    colors =
      markdownColor(dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    typography = descriptionTypography(),
    padding = descriptionPadding(),
    modifier = modifier.fillMaxWidth(),
  )
}

/** Editorial rhythm: generous room between sections/paragraphs, tight inside lists. */
@Composable
private fun descriptionPadding() =
  markdownPadding(
    block = 10.dp,
    list = 8.dp,
    listItemTop = 3.dp,
    listItemBottom = 3.dp,
    listIndent = 16.dp,
  )

/** Headings sized for a pane, with comfortable reading line-height and accented sub-headings. */
@Composable
private fun descriptionTypography() =
  MaterialTheme.typography.let { type ->
    val colors = MaterialTheme.colorScheme
    val section = type.titleMedium.copy(fontWeight = FontWeight.Bold, color = colors.onSurface)
    val subsection = type.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = colors.primary)
    val body = type.bodyMedium.copy(lineHeight = 22.sp)
    markdownTypography(
      h1 = section,
      h2 = section,
      h3 = section,
      h4 = subsection,
      h5 = subsection,
      h6 = subsection,
      text = body,
      paragraph = body,
      ordered = body,
      bullet = body,
      list = body,
    )
  }

private enum class ActionRole {
  PRIMARY,
  TONAL,
  OUTLINED,
  DESTRUCTIVE,
}

private data class ActionSpec(
  val label: String,
  val icon: ImageVector,
  val role: ActionRole,
  val enabled: Boolean,
  val onClick: () -> Unit,
)

/**
 * Uniform action bar below the header: primary "View job" CTA, secondary status actions, and
 * destructive delete — sharing one 40dp look (each in its own 48dp touch slot), morphing shapes,
 * and balanced alignment on narrow phones (2 balanced rows) as well as wide screens (single flow
 * row).
 */
@Composable
internal fun Actions(
  job: Job,
  busy: Boolean,
  onEvent: (JobDetailEvent) -> Unit,
  onDelete: () -> Unit,
) {
  val uriHandler = LocalUriHandler.current
  val viewAction =
    ActionSpec(
      label = stringResource(Res.string.jobs_action_view),
      icon = vectorResource(Res.drawable.ic_open_in_new_filled),
      role = ActionRole.PRIMARY,
      enabled = true,
      onClick = { runCatching { uriHandler.openUri(job.externalUrl) } },
    )
  val appliedAction =
    if (job.status != JobStatus.APPLIED) {
      ActionSpec(
        label = stringResource(Res.string.jobs_action_applied),
        icon = vectorResource(Res.drawable.ic_send_filled),
        role = ActionRole.TONAL,
        enabled = !busy,
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.APPLIED)) },
      )
    } else null
  val archiveAction =
    if (job.status != JobStatus.ARCHIVED) {
      ActionSpec(
        label = stringResource(Res.string.jobs_action_archive),
        icon = vectorResource(Res.drawable.ic_archive),
        role = ActionRole.OUTLINED,
        enabled = !busy,
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.ARCHIVED)) },
      )
    } else null
  val restoreAction =
    if (job.status != JobStatus.NEW) {
      ActionSpec(
        label = stringResource(Res.string.jobs_action_restore),
        icon = vectorResource(Res.drawable.ic_unarchive),
        role = if (appliedAction == null) ActionRole.TONAL else ActionRole.OUTLINED,
        enabled = !busy,
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.NEW)) },
      )
    } else null
  val deleteAction =
    ActionSpec(
      label = stringResource(Res.string.jobs_action_delete),
      icon = vectorResource(Res.drawable.ic_delete_outline),
      role = ActionRole.DESTRUCTIVE,
      enabled = !busy,
      onClick = onDelete,
    )

  // Most to least prominent, in the same order on every width.
  val allActions =
    listOfNotNull(
      viewAction,
      appliedAction ?: restoreAction,
      archiveAction,
      restoreAction.takeIf { appliedAction != null },
      deleteAction,
    )
  val fontScale = LocalDensity.current.fontScale

  BoxWithConstraints(Modifier.fillMaxWidth()) {
    // Narrower than this, three buttons in a row would cut their labels: let them wrap instead.
    val compactGrid = maxWidth >= 340.dp && maxWidth < 460.dp && fontScale <= 1.2f
    if (compactGrid) {
      val topRow = allActions.take(2)
      val bottomRow = allActions.drop(2)
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          topRow.forEach { spec ->
            ActionButton(spec, Modifier.weight(1f))
          }
        }
        if (bottomRow.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            bottomRow.forEach { spec ->
              ActionButton(spec, Modifier.weight(1f))
            }
          }
        }
      }
    } else {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        allActions.forEach { spec -> ActionButton(spec) }
      }
    }
  }
}

@Composable
private fun ActionButton(spec: ActionSpec, modifier: Modifier = Modifier) {
  val shapes = ButtonDefaults.shapes(shape = ActionButtonCorner)
  val content: @Composable () -> Unit = {
    Icon(spec.icon, contentDescription = null, modifier = Modifier.size(ActionIconSize))
    Spacer(Modifier.width(ActionIconGap))
    Text(spec.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
  }
  when (spec.role) {
    ActionRole.PRIMARY ->
      Button(
        onClick = spec.onClick,
        enabled = spec.enabled,
        shapes = shapes,
        contentPadding = ActionButtonPadding,
        modifier = modifier,
      ) {
        content()
      }
    ActionRole.TONAL ->
      FilledTonalButton(
        onClick = spec.onClick,
        enabled = spec.enabled,
        shapes = shapes,
        contentPadding = ActionButtonPadding,
        modifier = modifier,
      ) {
        content()
      }
    ActionRole.OUTLINED ->
      OutlinedButton(
        onClick = spec.onClick,
        enabled = spec.enabled,
        shapes = shapes,
        contentPadding = ActionButtonPadding,
        modifier = modifier,
      ) {
        content()
      }
    ActionRole.DESTRUCTIVE ->
      OutlinedButton(
        onClick = spec.onClick,
        enabled = spec.enabled,
        shapes = shapes,
        contentPadding = ActionButtonPadding,
        colors =
          ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        modifier = modifier,
      ) {
        content()
      }
  }
}

/** The card's pieces again (logo, title, company, meta) so each flies to its twin. */
@Composable
internal fun Header(state: JobDetailUiState, job: Job, now: Long) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      CompanyLogo(
        job,
        size = DetailLogo,
        modifier = Modifier.sharedContent(jobLogoKey(job.id), CardLogo / DetailLogo),
      )
      Spacer(Modifier.width(16.dp))
      Column(Modifier.weight(1f)) {
        Text(
          state.shownTranslation()?.title ?: job.title,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.SemiBold,
          modifier =
            Modifier.sharedContent(jobTitleKey(job.id), titleRatio(detail = false)).semantics {
              heading()
            },
        )
        Text(
          job.companyName,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.sharedContent(jobCompanyKey(job.id), companyRatio(detail = false)),
        )
      }
    }
    JobMeta(job, Modifier.sharedContent(jobMetaKey(job.id)))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      // The status pill does not fly (the card shows it only in Starred): it fades with the body.
      StatusPill(stringResource(job.status.label), job.status.tone, Modifier.detailBodyFade())
      // The card's ATS pill flies here.
      job.ats?.let { AtsPill(it, Modifier.sharedContent(jobAtsKey(job.id))) }
      // The source line does not fly: it fades first on the way back to the card.
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.detailBodyFade()) {
        SiteLogo(state.siteLogoKey)
        Spacer(Modifier.width(6.dp))
        val source =
          listOfNotNull(
              state.siteName,
              state.linkTitle?.let { stringResource(Res.string.jobs_detail_found_via, it) },
              relativeTime(job.updatedAt, now),
            )
            .joinToString(" · ")
        Text(
          source,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
