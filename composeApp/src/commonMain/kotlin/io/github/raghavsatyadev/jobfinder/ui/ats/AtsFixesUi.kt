@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_fixes_title
import io.github.raghavsatyadev.jobfinder.resources.ats_formatting_title
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_edit_note_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_hourglass_top_filled
import io.github.raghavsatyadev.jobfinder.resources.improve_button_running
import io.github.raghavsatyadev.jobfinder.resources.improve_open
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_button_running
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_open
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_images
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_multi_column
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_dates
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_education_section
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_email
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_experience_section
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_phone
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_no_skills_section
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_odd_characters
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_tables
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_too_long
import io.github.raghavsatyadev.jobfinder.resources.resume_flag_too_short
import io.github.raghavsatyadev.jobfinder.shared.model.AtsReview
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeFlag
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Resume formatting flags, top fixes, and optional improve / interview prep actions. Only the
 * reading text is placed inside [SelectionContainer]; action buttons remain cleanly outside it.
 */
@Composable
fun AtsFixesSection(
  review: AtsReview,
  onImprove: (() -> Unit)? = null,
  improveExpanded: Boolean = false,
  improveRunning: Boolean = false,
  improveReady: Boolean = false,
  onInterviewPrep: (() -> Unit)? = null,
  interviewPrepExpanded: Boolean = false,
  interviewPrepRunning: Boolean = false,
  interviewPrepReady: Boolean = false,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    if (review.formatting.isNotEmpty() || review.fixes.isNotEmpty()) {
      SelectionContainer { FixesBody(review) }
    }
    if (onImprove != null || onInterviewPrep != null) {
      AtsActionButtons(
        onImprove = onImprove,
        improveExpanded = improveExpanded,
        improveRunning = improveRunning,
        improveReady = improveReady,
        onInterviewPrep = onInterviewPrep,
        interviewPrepExpanded = interviewPrepExpanded,
        interviewPrepRunning = interviewPrepRunning,
        interviewPrepReady = interviewPrepReady,
      )
    }
  }
}

@Composable
internal fun FixesBody(review: AtsReview) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (review.formatting.isNotEmpty()) {
      Text(
        stringResource(Res.string.ats_formatting_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        review.formatting.forEach {
          Text(
            "• ${stringResource(it.text)}",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
          )
        }
      }
    }
    if (review.fixes.isNotEmpty()) {
      Text(
        stringResource(Res.string.ats_fixes_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
      )
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        review.fixes.forEachIndexed { index, fix ->
          Text(
            "${index + 1}. $fix",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
          )
        }
      }
    }
  }
}

@Composable
internal fun AtsActionButtons(
  onImprove: (() -> Unit)?,
  improveExpanded: Boolean = false,
  improveRunning: Boolean = false,
  improveReady: Boolean = false,
  onInterviewPrep: (() -> Unit)?,
  interviewPrepExpanded: Boolean = false,
  interviewPrepRunning: Boolean = false,
  interviewPrepReady: Boolean = false,
) {
  val shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp))
  val padding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
  // Each button already takes a 48dp touch slot, so wrapped rows need no extra gap.
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    if (onImprove != null) {
      val showRunning = !improveExpanded && improveRunning
      val label =
        stringResource(
          if (showRunning) Res.string.improve_button_running else Res.string.improve_open
        )
      val icon =
        vectorResource(
          when {
            showRunning -> Res.drawable.ic_hourglass_top_filled
            !improveExpanded && improveReady -> Res.drawable.ic_check_filled
            else -> Res.drawable.ic_auto_awesome_filled
          }
        )
      val colors =
        when {
          improveExpanded ->
            ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          showRunning ->
            ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          else -> ButtonDefaults.filledTonalButtonColors()
        }
      FilledTonalButton(
        onClick = onImprove,
        shapes = shapes,
        colors = colors,
        contentPadding = padding,
      ) {
        Icon(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label)
      }
    }
    if (onInterviewPrep != null) {
      val showRunning = !interviewPrepExpanded && interviewPrepRunning
      val label =
        stringResource(
          if (showRunning) Res.string.interview_prep_button_running
          else Res.string.interview_prep_open
        )
      val icon =
        vectorResource(
          when {
            showRunning -> Res.drawable.ic_hourglass_top_filled
            !interviewPrepExpanded && interviewPrepReady -> Res.drawable.ic_check_filled
            else -> Res.drawable.ic_edit_note_filled
          }
        )
      val useTonal = interviewPrepExpanded || showRunning || interviewPrepReady
      if (useTonal) {
        val colors =
          when {
            interviewPrepExpanded ->
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            showRunning ->
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            else -> ButtonDefaults.filledTonalButtonColors()
          }
        FilledTonalButton(
          onClick = onInterviewPrep,
          shapes = shapes,
          colors = colors,
          contentPadding = padding,
        ) {
          Icon(icon, null, Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(label)
        }
      } else {
        OutlinedButton(
          onClick = onInterviewPrep,
          shapes = shapes,
          contentPadding = padding,
        ) {
          Icon(icon, null, Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(label)
        }
      }
    }
  }
}

/** What the formatting problem means, in a sentence. */
val ResumeFlag.text: StringResource
  get() =
    when (this) {
      ResumeFlag.TOO_SHORT -> Res.string.resume_flag_too_short
      ResumeFlag.TOO_LONG -> Res.string.resume_flag_too_long
      ResumeFlag.NO_EMAIL -> Res.string.resume_flag_no_email
      ResumeFlag.NO_PHONE -> Res.string.resume_flag_no_phone
      ResumeFlag.NO_EXPERIENCE_SECTION -> Res.string.resume_flag_no_experience_section
      ResumeFlag.NO_EDUCATION_SECTION -> Res.string.resume_flag_no_education_section
      ResumeFlag.NO_SKILLS_SECTION -> Res.string.resume_flag_no_skills_section
      ResumeFlag.NO_DATES -> Res.string.resume_flag_no_dates
      ResumeFlag.ODD_CHARACTERS -> Res.string.resume_flag_odd_characters
      ResumeFlag.TABLES -> Res.string.resume_flag_tables
      ResumeFlag.IMAGES -> Res.string.resume_flag_images
      ResumeFlag.MULTI_COLUMN -> Res.string.resume_flag_multi_column
    }

@Preview(name = "ATS Fixes Light", widthDp = 420, showBackground = true)
@Composable
private fun AtsFixesLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsFixesSection(
        review = SampleData.review,
        onImprove = {},
        onInterviewPrep = {},
        interviewPrepRunning = true,
      )
    }
  }
}

@Preview(
  name = "ATS Fixes Dark",
  widthDp = 420,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AtsFixesDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsFixesSection(
        review = SampleData.review,
        onImprove = {},
        onInterviewPrep = {},
        interviewPrepExpanded = true,
      )
    }
  }
}
