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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyBar
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.aurora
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
import io.github.raghavsatyadev.jobfinder.shared.model.FitRecommendation
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordMatch
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordPriority
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

/** The match each job's summary last showed, so a new review counts from the old figure. */
private val lastShownMatch = mutableMapOf<Long, Int>()

/**
 * Borealis Bento summary for an [AtsReview]: a luminous aurora hero verdict glass tile paired with
 * a 2-up semantic Bento stat strip (Cobalt coverage + Emerald/Coral signals).
 */
@Composable
internal fun AtsBentoSummary(review: AtsReview, modifier: Modifier = Modifier) {
  val summary = review.summary
  val verdict = review.effectiveRecommendation
  val verdictHue =
    when (verdict) {
      FitRecommendation.YES -> EnergyHue.Emerald
      FitRecommendation.MAYBE -> EnergyHue.Gold
      FitRecommendation.PROBABLY_NOT -> EnergyHue.Coral
    }
  val required = review.keywords.filter { it.priority == KeywordPriority.REQUIRED }
  val requiredHit = required.count { it.match != KeywordMatch.MISSING }
  val preferred = review.keywords.filter { it.priority == KeywordPriority.PREFERRED }
  val preferredHit = preferred.count { it.match != KeywordMatch.MISSING }
  val hasBlockers = review.disqualifiers.isNotEmpty()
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
  val auroraTime = remember { mutableFloatStateOf(0f) }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    GlassPanel(
      shape = MaterialTheme.shapes.large,
      hue = verdictHue,
      glow = { 0.42f },
      modifier =
        Modifier.fillMaxWidth()
          .aurora(hue = { verdictHue }, shape = AuroraShape.ARC, time = auroraTime),
    ) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          Box(Modifier.padding(end = 8.dp)) {
            EnergyBadge(hue = verdictHue) { Text(stringResource(verdict.label)) }
          }
          Text(
            stringResource(Res.string.ats_overall, oneDecimal(summary.overall)),
            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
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

    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      GlassPanel(
        shape = MaterialTheme.shapes.large,
        hue = EnergyHue.Cobalt,
        glow = { 0.28f },
        modifier = Modifier.weight(1.15f).fillMaxHeight(),
      ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(Res.string.ats_bento_coverage_title),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            stringResource(Res.string.ats_match, shownMatch),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
          )
          EnergyBar(
            progress = { (shownMatch / 100f).coerceIn(0f, 1f) },
            hue = EnergyHue.Cobalt,
            thickness = 8.dp,
            modifier = Modifier.fillMaxWidth(),
          )
          Text(
            stringResource(Res.string.ats_bento_required_count, requiredHit, required.size),
            style = MaterialTheme.typography.labelMedium,
          )
          if (preferred.isNotEmpty()) {
            Text(
              stringResource(Res.string.ats_bento_preferred_count, preferredHit, preferred.size),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      val signalHue = if (hasBlockers) EnergyHue.Coral else EnergyHue.Emerald
      GlassPanel(
        shape = MaterialTheme.shapes.large,
        hue = signalHue,
        glow = { 0.28f },
        modifier = Modifier.weight(0.85f).fillMaxHeight(),
      ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(Res.string.ats_bento_signals_title),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
