@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.detail_section_resume_fixes
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_hourglass_top_filled
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_running
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsFixesSection
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Expandable "Resume fixes" section showing ATS formatting flags, top fixes, and the inline
 * interview prep panel. Placed right after the actual job description by default.
 */
@Composable
internal fun ResumeFixesCard(
  job: Job,
  state: JobDetailUiState,
  canImproveResume: Boolean,
  improveDialog: @Composable (Long, () -> Unit) -> Unit,
  canInterviewPrep: Boolean,
  interviewPrepInline:
    @Composable
    (Long, Boolean, () -> Unit, (InterviewPrepState?) -> Unit) -> Unit,
) {
  val readyReview = state.ats?.takeIf { it.state == AtsState.READY }?.review ?: return
  if (
    readyReview.formatting.isEmpty() &&
      readyReview.fixes.isEmpty() &&
      !canImproveResume &&
      !canInterviewPrep
  ) {
    return
  }
  var improving by rememberSaveable(job.id) { mutableStateOf(false) }
  var prepping by rememberSaveable(job.id) { mutableStateOf(false) }
  var prepRequested by rememberSaveable(job.id) { mutableStateOf(false) }
  var prepState by rememberSaveable(job.id) { mutableStateOf<InterviewPrepState?>(null) }
  val prepRunning = prepRequested && prepState == InterviewPrepState.QUEUED
  val prepReady = prepRequested && prepState == InterviewPrepState.READY
  ExpandableSection(
    key = "${job.id}-resume-fixes",
    title = stringResource(Res.string.detail_section_resume_fixes),
    icon = vectorResource(Res.drawable.ic_auto_awesome_filled),
    initiallyExpanded = true,
    selectable = false,
    badge = { expanded -> if (prepRunning && (!prepping || !expanded)) WritingStatusPill() },
    alwaysMountedFooter = { sectionExpanded ->
      // Keep mounted outside AnimatedVisibility & SelectionContainer so hiding never cancels AI.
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
  // Outside any selectable section: a dialog over selectable text crashes on a press.
  if (improving) improveDialog(job.id) { improving = false }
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
