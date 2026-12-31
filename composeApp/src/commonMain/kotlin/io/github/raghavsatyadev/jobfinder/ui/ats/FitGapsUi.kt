package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_gap_credential
import io.github.raghavsatyadev.jobfinder.resources.ats_gap_experience
import io.github.raghavsatyadev.jobfinder.resources.ats_gap_skill
import io.github.raghavsatyadev.jobfinder.resources.ats_gaps_title
import io.github.raghavsatyadev.jobfinder.resources.ats_verdict_maybe
import io.github.raghavsatyadev.jobfinder.resources.ats_verdict_probably_not
import io.github.raghavsatyadev.jobfinder.resources.ats_verdict_yes
import io.github.raghavsatyadev.jobfinder.shared.model.FitGap
import io.github.raghavsatyadev.jobfinder.shared.model.FitRecommendation
import io.github.raghavsatyadev.jobfinder.shared.model.GapCategory
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val FitRecommendation.label: StringResource
  get() =
    when (this) {
      FitRecommendation.YES -> Res.string.ats_verdict_yes
      FitRecommendation.MAYBE -> Res.string.ats_verdict_maybe
      FitRecommendation.PROBABLY_NOT -> Res.string.ats_verdict_probably_not
    }

internal val FitRecommendation.tone: StatusTone
  get() =
    when (this) {
      FitRecommendation.YES -> StatusTone.Positive
      FitRecommendation.MAYBE -> StatusTone.Neutral
      FitRecommendation.PROBABLY_NOT -> StatusTone.Negative
    }

internal val GapCategory.label: StringResource
  get() =
    when (this) {
      GapCategory.SKILL -> Res.string.ats_gap_skill
      GapCategory.EXPERIENCE -> Res.string.ats_gap_experience
      GapCategory.CREDENTIAL -> Res.string.ats_gap_credential
    }

/** Categorized gaps with one-line advice on how to address each in an interview. */
@Composable
internal fun FitGapsSection(gaps: List<FitGap>, modifier: Modifier = Modifier) {
  if (gaps.isEmpty()) return
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      stringResource(Res.string.ats_gaps_title),
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.semantics { heading() },
    )
    gaps.forEach { gap ->
      GlassPanel(
        shape = MaterialTheme.shapes.medium,
        hue = EnergyHue.Gold,
        glow = { 0.16f },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            stringResource(gap.category.label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            gap.gap,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
          )
          Text(
            gap.interviewFraming,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private val sampleGaps =
  listOf(
    FitGap(
      category = GapCategory.SKILL,
      gap = "GraphQL client experience not listed",
      interviewFraming =
        "Highlight REST + Ktor typed schemas and how quickly you onboarded onto new API layers.",
    ),
    FitGap(
      category = GapCategory.EXPERIENCE,
      gap = "Payments domain experience",
      interviewFraming =
        "Point to high-reliability offline sync and transactional state handling in production apps.",
    ),
  )

@Preview(name = "Fit Gaps Light", widthDp = 420, showBackground = true)
@Composable
private fun FitGapsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { FitGapsSection(sampleGaps) }
  }
}

@Preview(
  name = "Fit Gaps Dark",
  widthDp = 420,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun FitGapsDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { FitGapsSection(sampleGaps) }
  }
}
