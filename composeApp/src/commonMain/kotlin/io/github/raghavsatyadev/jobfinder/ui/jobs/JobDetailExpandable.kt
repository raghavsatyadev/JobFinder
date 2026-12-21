@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_section_title
import io.github.raghavsatyadev.jobfinder.resources.detail_collapse_section
import io.github.raghavsatyadev.jobfinder.resources.detail_expand_section
import io.github.raghavsatyadev.jobfinder.resources.detail_section_company_and_salary
import io.github.raghavsatyadev.jobfinder.resources.detail_section_others
import io.github.raghavsatyadev.jobfinder.resources.detail_section_resume_fixes
import io.github.raghavsatyadev.jobfinder.resources.ghost_section_title
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_description_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_filter_list_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_hourglass_top_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_keyboard_arrow_down_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_payments
import io.github.raghavsatyadev.jobfinder.resources.ic_radar_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh
import io.github.raghavsatyadev.jobfinder.resources.ic_view_agenda_filled
import io.github.raghavsatyadev.jobfinder.resources.insights_section_title
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_running
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_description
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_labels
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_refresh_description
import io.github.raghavsatyadev.jobfinder.resources.jobs_label_none
import io.github.raghavsatyadev.jobfinder.resources.jobs_notes
import io.github.raghavsatyadev.jobfinder.resources.tips_section_title
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsFixesSection
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsPill
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsSection
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.ghost.GhostSection
import io.github.raghavsatyadev.jobfinder.ui.insights.InsightsSection
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import io.github.raghavsatyadev.jobfinder.ui.tips.TipsSection
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Renders the user-ordered sections as expandable cards: Labels starts collapsed (1 click to
 * expand), while ATS review, Actual JD, Resume fixes, Company & salary, and Others start expanded.
 */
@Composable
internal fun MovableSection(
  section: DetailSection,
  firstCompanyOrTips: DetailSection?,
  firstGhostOrNotes: DetailSection?,
  shown: List<DetailSection>,
  state: JobDetailUiState,
  job: Job,
  now: Long,
  onEvent: (JobDetailEvent) -> Unit,
  canImproveResume: Boolean,
  improveDialog: @Composable (Long, () -> Unit) -> Unit,
  canInterviewPrep: Boolean,
  interviewPrepInline:
    @Composable
    (Long, Boolean, () -> Unit, (InterviewPrepState?) -> Unit) -> Unit,
) {
  when (section) {
    DetailSection.LABELS -> {
      val currentLabel = (job.labels - JobLabel.STARRED).firstOrNull()
      ExpandableSection(
        key = "${job.id}-labels",
        title = stringResource(Res.string.jobs_detail_labels),
        icon = vectorResource(Res.drawable.ic_filter_list_filled),
        initiallyExpanded = false,
        badge = { LabelHeaderPill(currentLabel) },
      ) {
        LabelPicker(currentLabel) { onEvent(JobDetailEvent.SetLabel(it)) }
      }
    }
    DetailSection.ATS -> {
      var improving by rememberSaveable(job.id) { mutableStateOf(false) }
      var prepping by rememberSaveable(job.id) { mutableStateOf(false) }
      var prepRequested by rememberSaveable(job.id) { mutableStateOf(false) }
      var prepState by rememberSaveable(job.id) { mutableStateOf<InterviewPrepState?>(null) }
      val readyReview = state.ats?.takeIf { it.state == AtsState.READY }?.review
      val prepRunning = prepRequested && prepState == InterviewPrepState.QUEUED
      val prepReady = prepRequested && prepState == InterviewPrepState.READY

      ExpandableSection(
        key = "${job.id}-ats",
        title = stringResource(Res.string.ats_section_title),
        icon = vectorResource(Res.drawable.ic_radar_filled),
        initiallyExpanded = true,
        // Only a finished review is all text; the other states hold buttons.
        selectable = readyReview != null && !state.atsFailed,
        badge = { expanded ->
          if (!expanded && readyReview != null) {
            AtsPill(readyReview.summary)
          }
        },
      ) {
        AtsSection(
          status = state.ats,
          loadFailed = state.atsFailed,
          onRetry = { onEvent(JobDetailEvent.RetryAts) },
          onScoreAnyway = { onEvent(JobDetailEvent.ScoreAtsAnyway) },
          includeFixes = false,
        )
      }
      if (
        readyReview != null &&
          (readyReview.formatting.isNotEmpty() ||
            readyReview.fixes.isNotEmpty() ||
            canImproveResume ||
            canInterviewPrep)
      ) {
        // Controls and the inline interview prep stay outside SelectionContainer; AtsFixesSection
        // wraps only its reading text in SelectionContainer.
        ExpandableSection(
          key = "${job.id}-resume-fixes",
          title = stringResource(Res.string.detail_section_resume_fixes),
          icon = vectorResource(Res.drawable.ic_auto_awesome_filled),
          initiallyExpanded = true,
          selectable = false,
          badge = { expanded ->
            if (prepRunning && (!prepping || !expanded)) {
              WritingStatusPill()
            }
          },
          alwaysMountedFooter = { sectionExpanded ->
            // Mounted outside AnimatedVisibility & SelectionContainer so hiding or collapsing
            // never cancels background AI generation and live status stays up to date.
            if (canInterviewPrep && prepRequested) {
              interviewPrepInline(job.id, sectionExpanded && prepping, { prepping = false }) {
                prepState = it
              }
            }
          },
        ) {
          AtsFixesSection(
            review = readyReview,
            onImprove = if (canImproveResume) ({ improving = true }) else null,
            onInterviewPrep =
              if (canInterviewPrep)
                ({
                  prepRequested = true
                  prepping = !prepping
                })
              else null,
            interviewPrepExpanded = prepping,
            interviewPrepRunning = prepRunning,
            interviewPrepReady = prepReady,
          )
        }
      }
      // Outside any selectable section: a dialog over selectable text crashes on a press.
      if (improving) improveDialog(job.id) { improving = false }
    }
    DetailSection.COMPANY,
    DetailSection.TIPS -> {
      if (section != firstCompanyOrTips) return
      val hasInsights =
        DetailSection.COMPANY in shown && (state.insights != null || state.insightsFailed)
      val hasTips = DetailSection.TIPS in shown && (state.tips != null || state.tipsFailed)
      if (hasInsights || hasTips) {
        ExpandableSection(
          key = "${job.id}-company-salary",
          title = stringResource(Res.string.detail_section_company_and_salary),
          icon = vectorResource(Res.drawable.ic_payments),
          initiallyExpanded = true,
        ) {
          if (hasInsights) {
            SectionSubHeading(stringResource(Res.string.insights_section_title))
            InsightsSection(
              state.insights,
              state.insightsFailed,
              onRetry = { onEvent(JobDetailEvent.RetryInsights) },
            )
          }
          if (hasInsights && hasTips) SectionSubDivider()
          if (hasTips) {
            SectionSubHeading(stringResource(Res.string.tips_section_title))
            TipsSection(
              state.tips,
              state.tipsFailed,
              onWrite = { onEvent(JobDetailEvent.WriteTips) },
            )
          }
        }
      }
    }
    DetailSection.DESCRIPTION ->
      ExpandableSection(
        key = "${job.id}-description",
        title = stringResource(Res.string.jobs_detail_description),
        icon = vectorResource(Res.drawable.ic_description_filled),
        initiallyExpanded = true,
        selectable = true,
        action = {
          IconTooltip(stringResource(Res.string.jobs_detail_refresh_description)) {
            IconButton(
              onClick = { onEvent(JobDetailEvent.RefreshDescription) },
              enabled = !state.descriptionLoading,
              shapes = IconButtonDefaults.shapes(),
            ) {
              Icon(
                vectorResource(Res.drawable.ic_refresh),
                stringResource(Res.string.jobs_detail_refresh_description),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
      ) {
        Description(state, job)
      }
    DetailSection.GHOST,
    DetailSection.NOTES -> {
      if (section != firstGhostOrNotes) return
      val hasGhost = DetailSection.GHOST in shown && (state.ghost != null || state.ghostFailed)
      val hasNotes = DetailSection.NOTES in shown
      if (hasGhost || hasNotes) {
        ExpandableSection(
          key = "${job.id}-others",
          title = stringResource(Res.string.detail_section_others),
          icon = vectorResource(Res.drawable.ic_view_agenda_filled),
          initiallyExpanded = true,
        ) {
          if (hasGhost) {
            SectionSubHeading(stringResource(Res.string.ghost_section_title))
            GhostSection(
              state.ghost,
              state.ghostFailed,
              now,
              onRetry = { onEvent(JobDetailEvent.RetryGhost) },
            )
          }
          if (hasGhost && hasNotes) SectionSubDivider()
          if (hasNotes) {
            SectionSubHeading(stringResource(Res.string.jobs_notes))
            JobNotesSection(
              notes = state.notes,
              now = now,
              onAdd = { onEvent(JobDetailEvent.AddNote(it)) },
              onEdit = { id, text -> onEvent(JobDetailEvent.EditNote(id, text)) },
              onDelete = { onEvent(JobDetailEvent.DeleteNote(it)) },
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun ExpandableSection(
  key: String,
  title: String,
  icon: ImageVector? = null,
  initiallyExpanded: Boolean = true,
  selectable: Boolean = false,
  badge: (@Composable (expanded: Boolean) -> Unit)? = null,
  action: (@Composable () -> Unit)? = null,
  alwaysMountedFooter: (@Composable (expanded: Boolean) -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  var expanded by rememberSaveable(key) { mutableStateOf(initiallyExpanded) }
  val animate = animationsEnabled()
  val chevronRotation by
    animateFloatAsState(
      targetValue = if (expanded) 180f else 0f,
      animationSpec = if (animate) AppMotion.containerSpec() else snap(),
    )
  val toggleLabel =
    stringResource(
      if (expanded) Res.string.detail_collapse_section else Res.string.detail_expand_section,
      title,
    )
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClickLabel = toggleLabel, role = Role.Button) { expanded = !expanded }
            .semantics {
              // Screen readers say "expanded" or "collapsed" from which of these is offered.
              if (expanded) {
                collapse {
                  expanded = false
                  true
                }
              } else {
                expand {
                  expanded = true
                  true
                }
              }
            }
            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (icon != null) {
          Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f).semantics { heading() },
        )
        badge?.invoke(expanded)
        action?.invoke()
        Icon(
          vectorResource(Res.drawable.ic_keyboard_arrow_down_filled),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(24.dp).rotate(chevronRotation),
        )
      }
      AnimatedVisibility(
        visible = expanded,
        enter =
          if (animate) {
            expandVertically(AppMotion.containerSpec()) + fadeIn(AppMotion.effectsSpec())
          } else {
            fadeIn(snap())
          },
        exit =
          if (animate) {
            shrinkVertically(AppMotion.effectsSpec()) + fadeOut(AppMotion.effectsSpec())
          } else {
            fadeOut(snap())
          },
      ) {
        Column(
          Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (selectable) {
            SelectionContainer {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
            }
          } else {
            content()
          }
        }
      }
      alwaysMountedFooter?.invoke(expanded)
    }
  }
}

@Composable
private fun LabelHeaderPill(currentLabel: JobLabel?) {
  val colors = MaterialTheme.colorScheme
  val (container, content) =
    when (currentLabel) {
      null -> colors.surfaceContainerHigh to colors.onSurfaceVariant
      JobLabel.OFFER,
      JobLabel.INTERVIEWING -> colors.tertiaryContainer to colors.onTertiaryContainer
      JobLabel.REJECTED,
      JobLabel.GHOSTED -> colors.errorContainer to colors.onErrorContainer
      JobLabel.CONSIDERING,
      JobLabel.SUBMITTED,
      JobLabel.STARRED -> colors.secondaryContainer to colors.onSecondaryContainer
    }
  Surface(shape = RoundedCornerShape(50), color = container, contentColor = content) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (currentLabel != null) {
        Icon(
          vectorResource(Res.drawable.ic_check_filled),
          contentDescription = null,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        stringResource(currentLabel?.label ?: Res.string.jobs_label_none),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (currentLabel != null) FontWeight.SemiBold else FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun WritingStatusPill() {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_hourglass_top_filled),
        contentDescription = null,
        modifier = Modifier.size(14.dp),
      )
      Text(
        stringResource(Res.string.interview_prep_running),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun SectionSubHeading(title: String) {
  Text(
    title,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.semantics { heading() },
  )
}

@Composable
private fun SectionSubDivider() {
  HorizontalDivider(
    modifier = Modifier.padding(vertical = 4.dp),
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
  )
}
