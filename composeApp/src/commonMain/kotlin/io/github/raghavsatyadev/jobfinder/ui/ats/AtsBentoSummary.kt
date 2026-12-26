package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_blockers_count
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_coverage_title
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_gaps_count
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_no_blockers
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_no_gaps
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_preferred_count
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_required_count
import io.github.raghavsatyadev.jobfinder.resources.ats_bento_signals_title
import io.github.raghavsatyadev.jobfinder.resources.ats_match
import io.github.raghavsatyadev.jobfinder.resources.ats_overall
import io.github.raghavsatyadev.jobfinder.shared.model.AtsReview
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordMatch
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordPriority
import io.github.raghavsatyadev.jobfinder.ui.components.luminousLayeredBackdrop
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

/** The match each job's summary last showed, so a new review counts from the old figure. */
private val lastShownMatch = mutableMapOf<Long, Int>()

/**
 * Intent-adaptive Bento summary for an [AtsReview]: a luminous hero verdict tile paired with a 2-up
 * semantic Bento stat strip (required/preferred coverage + gaps/blockers).
 */
@Composable
internal fun AtsBentoSummary(review: AtsReview, modifier: Modifier = Modifier) {
  val summary = review.summary
  val verdict = review.effectiveRecommendation
  val required = review.keywords.filter { it.priority == KeywordPriority.REQUIRED }
  val requiredHit = required.count { it.match != KeywordMatch.MISSING }
  val preferred = review.keywords.filter { it.priority == KeywordPriority.PREFERRED }
  val preferredHit = preferred.count { it.match != KeywordMatch.MISSING }
  val hasBlockers = review.disqualifiers.isNotEmpty()
  // The match this job showed last stays still; a new review after a resume change rolls from it,
  // even when the review card was gone while the new review was written.
  val firstMatch = remember(review.jobId) { lastShownMatch[review.jobId] ?: summary.atsMatch }
  SideEffect { lastShownMatch[review.jobId] = summary.atsMatch }
  val enabled = animationsEnabled()
  val anim = remember(review.jobId) { Animatable(firstMatch.toFloat()) }
  LaunchedEffect(anim, summary.atsMatch, enabled) {
    if (!enabled) {
      anim.snapTo(summary.atsMatch.toFloat())
    } else {
      anim.animateTo(
        targetValue = summary.atsMatch.toFloat(),
        animationSpec =
          spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
      )
    }
  }
  val shownMatch = anim.value.roundToInt()

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // Hero verdict tile with translucent "1 + 1 = 3" hue-shifted layering
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .luminousLayeredBackdrop()
          .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          Box(Modifier.padding(end = 8.dp)) {
            StatusPill(stringResource(verdict.label), verdict.tone)
          }
          Text(
            stringResource(Res.string.ats_overall, oneDecimal(summary.overall)),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        if (!review.rationale.isNullOrBlank()) {
          Text(
            review.rationale.orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    // 2-up semantic Bento stat strip (indigo coverage tile + warm ochre / error signals tile)
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1.15f).fillMaxHeight(),
      ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(Res.string.ats_bento_coverage_title),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            stringResource(Res.string.ats_match, shownMatch),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
          )
          LinearProgressIndicator(
            progress = { (shownMatch / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            drawStopIndicator = {},
          )
          Text(
            stringResource(Res.string.ats_bento_required_count, requiredHit, required.size),
            style = MaterialTheme.typography.labelMedium,
          )
          if (preferred.isNotEmpty()) {
            Text(
              stringResource(Res.string.ats_bento_preferred_count, preferredHit, preferred.size),
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }

      val signalContainer =
        if (hasBlockers) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
      val signalContent =
        if (hasBlockers) MaterialTheme.colorScheme.onErrorContainer
        else MaterialTheme.colorScheme.onTertiaryContainer

      Surface(
        shape = MaterialTheme.shapes.large,
        color = signalContainer,
        contentColor = signalContent,
        modifier = Modifier.weight(0.85f).fillMaxHeight(),
      ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(Res.string.ats_bento_signals_title),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            if (review.gaps.isEmpty()) stringResource(Res.string.ats_bento_no_gaps)
            else stringResource(Res.string.ats_bento_gaps_count, review.gaps.size),
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
          )
          Text(
            if (hasBlockers)
              stringResource(Res.string.ats_bento_blockers_count, review.disqualifiers.size)
            else stringResource(Res.string.ats_bento_no_blockers),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

@Preview(name = "ATS Bento Light", widthDp = 420, showBackground = true)
@Composable
private fun AtsBentoLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { AtsBentoSummary(SampleData.review) }
  }
}

@Preview(
  name = "ATS Bento Dark",
  widthDp = 420,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AtsBentoDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { AtsBentoSummary(SampleData.review) }
  }
}
