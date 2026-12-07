@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownPadding
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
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
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsPill
import io.github.raghavsatyadev.jobfinder.ui.components.StatusPill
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

@Composable
internal fun ExcludedReason(reason: String) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp)) {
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
internal fun Section(
  title: String,
  selectable: Boolean = false,
  action: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.weight(1f).semantics { heading() },
      )
      action?.invoke()
    }
    // Only reading text (description, reviews, findings) can be selected and copied; dialogs
    // stay outside it, since a press on a dialog's text would reach the page's selection.
    if (selectable) {
      SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
      }
    } else {
      content()
    }
  }
}

/** One label per job, as in the old app; "None" clears it. */
@Composable
internal fun LabelPicker(current: JobLabel?, onPick: (JobLabel?) -> Unit) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

/** A job description's Markdown, tidied by [DescriptionFormat]. */
@Composable
fun DescriptionText(markdown: String, modifier: Modifier = Modifier) {
  Markdown(
    content = remember(markdown) { DescriptionFormat.tidy(markdown) },
    typography = descriptionTypography(),
    padding = descriptionPadding(),
    modifier = modifier.fillMaxWidth(),
  )
}

/** Room between paragraphs and around lists, tight between a list's items. */
@Composable
private fun descriptionPadding() =
  markdownPadding(
    block = 6.dp,
    list = 4.dp,
    listItemTop = 2.dp,
    listItemBottom = 2.dp,
    listIndent = 12.dp,
  )

/** Headings sized for a pane, not a page: a job description's `##` must not out-shout the title. */
@Composable
private fun descriptionTypography() =
  MaterialTheme.typography.let { type ->
    // Bold and a step above the text, so sections stand out without out-shouting the job title.
    val section = type.titleLarge.copy(fontWeight = FontWeight.Bold)
    val subsection = type.titleMedium.copy(fontWeight = FontWeight.Bold)
    markdownTypography(
      h1 = section,
      h2 = section,
      h3 = section,
      h4 = subsection,
      h5 = subsection,
      h6 = subsection,
      text = type.bodyLarge,
      paragraph = type.bodyLarge,
    )
  }

/**
 * View is the main action; status moves sit beside it and delete sits last, in the error colour.
 */
@Composable
internal fun Actions(
  job: Job,
  busy: Boolean,
  onEvent: (JobDetailEvent) -> Unit,
  onDelete: () -> Unit,
) {
  val uriHandler = LocalUriHandler.current
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Button(
      onClick = { runCatching { uriHandler.openUri(job.externalUrl) } },
      shapes = ButtonDefaults.shapes(),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_open_in_new_filled),
        null,
        Modifier.size(ButtonDefaults.IconSize),
      )
      Spacer(Modifier.size(ButtonDefaults.IconSpacing))
      Text(stringResource(Res.string.jobs_action_view))
    }
    StarButton(job.starred, onClick = { onEvent(JobDetailEvent.ToggleStar) })
    if (job.status != JobStatus.APPLIED) {
      FilledTonalButton(
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.APPLIED)) },
        enabled = !busy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_send_filled),
          null,
          Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.jobs_action_applied))
      }
    }
    if (job.status != JobStatus.ARCHIVED) {
      FilledTonalButton(
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.ARCHIVED)) },
        enabled = !busy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Icon(vectorResource(Res.drawable.ic_archive), null, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.jobs_action_archive))
      }
    }
    if (job.status != JobStatus.NEW) {
      FilledTonalButton(
        onClick = { onEvent(JobDetailEvent.ChangeStatus(JobStatus.NEW)) },
        enabled = !busy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_unarchive),
          null,
          Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.jobs_action_restore))
      }
    }
    OutlinedButton(
      onClick = onDelete,
      enabled = !busy,
      shapes = ButtonDefaults.shapes(),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_delete_outline),
        null,
        Modifier.size(ButtonDefaults.IconSize),
      )
      Spacer(Modifier.size(ButtonDefaults.IconSpacing))
      Text(stringResource(Res.string.jobs_action_delete))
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
