@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_category_experience
import io.github.raghavsatyadev.jobfinder.resources.ats_category_hard_skill
import io.github.raghavsatyadev.jobfinder.resources.ats_category_role
import io.github.raghavsatyadev.jobfinder.resources.ats_category_soft_skill
import io.github.raghavsatyadev.jobfinder.resources.ats_disqualifiers_title
import io.github.raghavsatyadev.jobfinder.resources.ats_failed
import io.github.raghavsatyadev.jobfinder.resources.ats_keyword_exact
import io.github.raghavsatyadev.jobfinder.resources.ats_keyword_missing
import io.github.raghavsatyadev.jobfinder.resources.ats_keyword_partial
import io.github.raghavsatyadev.jobfinder.resources.ats_keyword_partial_label
import io.github.raghavsatyadev.jobfinder.resources.ats_keywords_title
import io.github.raghavsatyadev.jobfinder.resources.ats_load_failed
import io.github.raghavsatyadev.jobfinder.resources.ats_no_description
import io.github.raghavsatyadev.jobfinder.resources.ats_no_resume
import io.github.raghavsatyadev.jobfinder.resources.ats_not_shortlisted
import io.github.raghavsatyadev.jobfinder.resources.ats_pill
import io.github.raghavsatyadev.jobfinder.resources.ats_pill_description
import io.github.raghavsatyadev.jobfinder.resources.ats_queued
import io.github.raghavsatyadev.jobfinder.resources.ats_retry
import io.github.raghavsatyadev.jobfinder.resources.ats_score_achievements
import io.github.raghavsatyadev.jobfinder.resources.ats_score_anyway
import io.github.raghavsatyadev.jobfinder.resources.ats_score_education
import io.github.raghavsatyadev.jobfinder.resources.ats_score_experience
import io.github.raghavsatyadev.jobfinder.resources.ats_score_formatting
import io.github.raghavsatyadev.jobfinder.resources.ats_score_keywords
import io.github.raghavsatyadev.jobfinder.resources.ats_score_trajectory
import io.github.raghavsatyadev.jobfinder.resources.ats_score_value
import io.github.raghavsatyadev.jobfinder.resources.ats_scores_title
import io.github.raghavsatyadev.jobfinder.resources.ats_shortlisted
import io.github.raghavsatyadev.jobfinder.resources.ats_skipped
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_keyboard_arrow_down_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_remove_filled
import io.github.raghavsatyadev.jobfinder.resources.offline_later
import io.github.raghavsatyadev.jobfinder.shared.model.AtsKeyword
import io.github.raghavsatyadev.jobfinder.shared.model.AtsReview
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.AtsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.AtsSummary
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordCategory
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordMatch
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordPriority
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousReasoningStrip
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** One decimal, as the scores are given: `7.6`, `10.0`. */
fun oneDecimal(value: Double): String = ((value * 10).roundToInt() / 10.0).toString()

/** Shortlisted is good news, a match under 40% screens the resume out, the rest sits between. */
fun AtsSummary.tone(): StatusTone =
  when {
    shortlisted -> StatusTone.Positive
    atsMatch < 40 -> StatusTone.Negative
    else -> StatusTone.Neutral
  }

/** The job card's score: keyword match and overall. */
@Composable
fun AtsPill(summary: AtsSummary, modifier: Modifier = Modifier) {
  val verdict =
    stringResource(
      if (summary.shortlisted) Res.string.ats_shortlisted else Res.string.ats_not_shortlisted
    )
  val description =
    stringResource(
      Res.string.ats_pill_description,
      summary.atsMatch,
      oneDecimal(summary.overall),
      verdict,
    )
  StatusPill(
    stringResource(Res.string.ats_pill, summary.atsMatch, oneDecimal(summary.overall)),
    summary.tone(),
    modifier.clearAndSetSemantics { contentDescription = description },
  )
}

/**
 * The job detail's ATS review, or why there is none yet. [onImprove] opens the resume fix plan;
 * `null` where no computer writes one.
 */
@Composable
fun AtsSection(
  status: AtsStatus?,
  loadFailed: Boolean,
  onRetry: () -> Unit,
  onImprove: (() -> Unit)? = null,
  onInterviewPrep: (() -> Unit)? = null,
  onScoreAnyway: () -> Unit = onRetry,
  includeFixes: Boolean = true,
) {
  when {
    loadFailed && LocalComputerOffline.current -> Notice(stringResource(Res.string.offline_later))
    loadFailed -> Notice(stringResource(Res.string.ats_load_failed), onRetry)
    status == null -> LuminousReasoningStrip()
    else ->
      when (status.state) {
        AtsState.NO_RESUME -> Notice(stringResource(Res.string.ats_no_resume))
        AtsState.NO_DESCRIPTION -> Notice(stringResource(Res.string.ats_no_description))
        AtsState.QUEUED -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Notice(stringResource(Res.string.ats_queued))
            LuminousReasoningStrip()
          }
        }
        AtsState.FAILED -> Notice(stringResource(Res.string.ats_failed), onRetry)
        AtsState.SKIPPED ->
          Notice(
            stringResource(Res.string.ats_skipped),
            onScoreAnyway,
            stringResource(Res.string.ats_score_anyway),
          )
        AtsState.READY ->
          status.review?.let {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Review(it, includeFixes = includeFixes)
              if (includeFixes && (onImprove != null || onInterviewPrep != null)) {
                AtsActionButtons(onImprove = onImprove, onInterviewPrep = onInterviewPrep)
              }
            }
          } ?: LuminousReasoningStrip()
      }
  }
}

@Preview(name = "ATS Light", widthDp = 480, showBackground = true)
@Composable
private fun AtsSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsSection(
        status = AtsStatus(AtsState.READY, SampleData.review),
        loadFailed = false,
        onRetry = {},
        onImprove = {},
        onInterviewPrep = {},
      )
    }
  }
}

@Preview(
  name = "ATS Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AtsSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsSection(
        status = AtsStatus(AtsState.READY, SampleData.review),
        loadFailed = false,
        onRetry = {},
        onImprove = {},
        onInterviewPrep = {},
      )
    }
  }
}

@Composable
private fun Notice(
  text: String,
  onRetry: (() -> Unit)? = null,
  action: String = stringResource(Res.string.ats_retry),
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (onRetry != null) {
      FilledTonalButton(onClick = onRetry, shapes = ButtonDefaults.shapes()) { Text(action) }
    }
  }
}

@Composable
private fun Review(review: AtsReview, includeFixes: Boolean = true) {
  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    AtsBentoSummary(review)
    if (review.assessment.isNotBlank()) {
      AssessmentBullets(review.assessment)
    }
    if (review.disqualifiers.isNotEmpty()) {
      SelectionContainer {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              stringResource(Res.string.ats_disqualifiers_title),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
            review.disqualifiers.forEach {
              Text("• $it", style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
    Scores(review)
    Keywords(review.keywords)
    SelectionContainer { FitGapsSection(review.gaps) }
    if (includeFixes && (review.formatting.isNotEmpty() || review.fixes.isNotEmpty())) {
      FixesBody(review)
    }
  }
}

@Composable
private fun CollapsibleAtsCard(
  title: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  var expanded by rememberSaveable(title) { mutableStateOf(false) }
  val animate = animationsEnabled()
  val chevronRotation by
    animateFloatAsState(
      targetValue = if (expanded) 180f else 0f,
      animationSpec = if (animate) AppMotion.effectsSpec() else snap(),
    )
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button) { expanded = !expanded }
            .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f).semantics { heading() },
        )
        Icon(
          vectorResource(Res.drawable.ic_keyboard_arrow_down_filled),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp).rotate(chevronRotation),
        )
      }
      AnimatedVisibility(
        visible = expanded,
        enter =
          if (animate) expandVertically(AppMotion.containerSpec()) + fadeIn(AppMotion.effectsSpec())
          else fadeIn(snap()),
        exit =
          if (animate) shrinkVertically(AppMotion.effectsSpec()) + fadeOut(AppMotion.effectsSpec())
          else fadeOut(snap()),
      ) {
        Column(
          modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          content = content,
        )
      }
    }
  }
}

@Composable
private fun Scores(review: AtsReview) {
  val s = review.scores
  val rows =
    listOf(
      Res.string.ats_score_keywords to s.keywords,
      Res.string.ats_score_experience to s.experience,
      Res.string.ats_score_achievements to s.achievements,
      Res.string.ats_score_formatting to s.formatting,
      Res.string.ats_score_education to s.education,
      Res.string.ats_score_trajectory to s.trajectory,
    )
  CollapsibleAtsCard(stringResource(Res.string.ats_scores_title)) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      // On a narrow or large-text screen a label column would leave no room for the bar.
      val stacked = maxWidth < 420.dp || LocalDensity.current.fontScale > 1.25f
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { (label, value) -> ScoreRow(stringResource(label), value, stacked) }
      }
    }
  }
}

@Composable
private fun ScoreRow(label: String, value: Double, stacked: Boolean) {
  val score = stringResource(Res.string.ats_score_value, oneDecimal(value))
  if (stacked) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(score, style = MaterialTheme.typography.labelLarge)
      }
      LinearProgressIndicator(
        progress = { (value / 10).toFloat() },
        modifier = Modifier.fillMaxWidth(),
        drawStopIndicator = {},
      )
    }
  } else {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        label,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.weight(0.45f),
      )
      LinearProgressIndicator(
        progress = { (value / 10).toFloat() },
        modifier = Modifier.weight(0.55f),
        drawStopIndicator = {},
      )
      Spacer(Modifier.width(12.dp))
      Text(score, style = MaterialTheme.typography.labelLarge)
    }
  }
}

@Composable
private fun Keywords(keywords: List<AtsKeyword>) {
  val found = keywords.count { it.match != KeywordMatch.MISSING }
  CollapsibleAtsCard(stringResource(Res.string.ats_keywords_title, found, keywords.size)) {
    for (category in KeywordCategory.entries) {
      // Matched (green) first, partial next, missing (red) at the end.
      val items =
        keywords
          .filter { it.category == category }
          .sortedWith(
            compareBy<AtsKeyword> {
                when (it.match) {
                  KeywordMatch.EXACT -> 0
                  KeywordMatch.PARTIAL -> 1
                  KeywordMatch.MISSING -> 2
                }
              }
              .thenBy { if (it.priority == KeywordPriority.REQUIRED) 0 else 1 }
          )
      if (items.isEmpty()) continue
      Text(
        stringResource(category.label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items.forEach { KeywordChip(it) }
      }
    }
  }
}

@Composable
private fun KeywordChip(keyword: AtsKeyword) {
  val colors = MaterialTheme.colorScheme
  val container: Color
  val content: Color
  val icon: ImageVector
  val description: String
  val label: String
  when (keyword.match) {
    KeywordMatch.EXACT -> {
      container = colors.tertiaryContainer
      content = colors.onTertiaryContainer
      icon = vectorResource(Res.drawable.ic_check_filled)
      description = stringResource(Res.string.ats_keyword_exact, keyword.term, keyword.count)
      label = keyword.term
    }
    KeywordMatch.PARTIAL -> {
      container = colors.primaryContainer
      content = colors.onPrimaryContainer
      icon = vectorResource(Res.drawable.ic_remove_filled)
      val synonym = keyword.matchedAs.orEmpty()
      description = stringResource(Res.string.ats_keyword_partial, keyword.term, synonym)
      label = stringResource(Res.string.ats_keyword_partial_label, keyword.term, synonym)
    }
    KeywordMatch.MISSING -> {
      container = colors.errorContainer
      content = colors.onErrorContainer
      icon = vectorResource(Res.drawable.ic_close_filled)
      description = stringResource(Res.string.ats_keyword_missing, keyword.term)
      label = keyword.term
    }
  }
  Surface(
    shape = MaterialTheme.shapes.small,
    color = container,
    contentColor = content,
    modifier = Modifier.clearAndSetSemantics { contentDescription = description },
  ) {
    Row(
      Modifier.padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text(label, style = MaterialTheme.typography.labelLarge)
    }
  }
}

val KeywordCategory.label: StringResource
  get() =
    when (this) {
      KeywordCategory.HARD_SKILL -> Res.string.ats_category_hard_skill
      KeywordCategory.SOFT_SKILL -> Res.string.ats_category_soft_skill
      KeywordCategory.EXPERIENCE -> Res.string.ats_category_experience
      KeywordCategory.ROLE -> Res.string.ats_category_role
    }
