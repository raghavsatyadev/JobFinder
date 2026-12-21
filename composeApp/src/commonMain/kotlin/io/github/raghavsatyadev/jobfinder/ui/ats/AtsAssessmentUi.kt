package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_check_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.vectorResource

private val SENTENCE_SPLIT = Regex("""(?<=[.!?])\s+(?=[A-Z])""")
private val SEMICOLON_SPLIT = Regex(""";\s+""")

private val RISK_PATTERNS =
  Regex(
    """\b(risk|risks|gap|gaps|missing|lack|lacks|lacking|concern|concerns|weak|weakness|""" +
      """overqualified|unfocused|may raise|red flag|absent|however|although|unfortunately|""" +
      """drawback|downside|no mention|without|doesn't|does not|limited|below|short of|""" +
      """falls short|mismatch|screened out|disqualif\w*|not listed|not explicitly|unclear|""" +
      """outdated|inconsistent|penalty|hurt|hurts|flagged|unlikely)\b""",
    RegexOption.IGNORE_CASE,
  )

internal data class AssessmentSplit(val positive: List<String>, val risks: List<String>)

/**
 * Splits a prose ATS assessment into scannable bullet points without rewriting words, placing
 * positive points (green) first and risk/concern points (red) at the end.
 */
internal fun splitAssessment(assessment: String): AssessmentSplit {
  val trimmed = assessment.trim()
  if (trimmed.isEmpty()) return AssessmentSplit(emptyList(), emptyList())
  val rawPoints =
    trimmed.lines().flatMap { line ->
      val cleaned = line.trim().removePrefix("•").removePrefix("-").removePrefix("*").trim()
      if (cleaned.isEmpty()) emptyList()
      else
        SENTENCE_SPLIT.split(cleaned).flatMap { sentence ->
          val s = sentence.trim()
          if (s.length > 100 && SEMICOLON_SPLIT.containsMatchIn(s)) {
            SEMICOLON_SPLIT.split(s).map { it.trim() }.filter { it.isNotEmpty() }
          } else {
            listOf(s).filter { it.isNotEmpty() }
          }
        }
    }
  val positive = mutableListOf<String>()
  val risks = mutableListOf<String>()
  for (point in rawPoints) {
    if (RISK_PATTERNS.containsMatchIn(point)) {
      risks += point
    } else {
      positive += point
    }
  }
  return AssessmentSplit(positive = positive, risks = risks)
}

/** Renders the ATS assessment as scannable green (strengths) and red (risks) bullet cards. */
@Composable
internal fun AssessmentBullets(assessment: String, modifier: Modifier = Modifier) {
  val split = remember(assessment) { splitAssessment(assessment) }
  if (split.positive.isEmpty() && split.risks.isEmpty()) return
  val colors = MaterialTheme.colorScheme
  SelectionContainer(modifier = modifier.fillMaxWidth()) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (split.positive.isNotEmpty()) {
        BulletCard(
          points = split.positive,
          containerColor = colors.tertiaryContainer.copy(alpha = 0.45f),
          contentColor = colors.onTertiaryContainer,
          icon = vectorResource(Res.drawable.ic_check_filled),
          iconTint = colors.tertiary,
        )
      }
      if (split.risks.isNotEmpty()) {
        BulletCard(
          points = split.risks,
          containerColor = colors.errorContainer.copy(alpha = 0.50f),
          contentColor = colors.onErrorContainer,
          icon = vectorResource(Res.drawable.ic_close_filled),
          iconTint = colors.error,
        )
      }
    }
  }
}

@Composable
private fun BulletCard(
  points: List<String>,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector,
  iconTint: Color,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    contentColor = contentColor,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      points.forEach { point ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.padding(top = 2.dp).size(16.dp),
          )
          Text(point, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Preview(name = "Assessment Bullets Dark", widthDp = 412, showBackground = true)
@Composable
private fun AssessmentBulletsPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    AssessmentBullets(
      assessment =
        "This resume is a near-perfect keyword match for the job: Kotlin, Jetpack Compose, Clean Architecture, MVVM/MVI, Hilt, and Room are all present. The 10-year experience exceeds the 3+ year requirement. The main risk is trajectory: a 2-year gap may raise eyebrows; the resume also leans heavily into AI tooling that could appear unfocused.",
      modifier = Modifier.padding(16.dp),
    )
  }
}
