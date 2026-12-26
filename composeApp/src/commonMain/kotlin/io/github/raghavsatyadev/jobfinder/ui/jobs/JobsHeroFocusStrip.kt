package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.flyTarget
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_applied
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_matches
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_saved
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Top Matches / Saved / Applied, plus the secondary view on show. The Applied chip is where an
 * applied job's token lands ([AppliedFlight]); its count rolls up once the token arrives.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HeroFocusStrip(state: JobsListUiState, onSelect: (JobStatus?) -> Unit) {
  val newCount = state.counts[JobStatus.NEW] ?: 0
  val appliedCount = state.counts[JobStatus.APPLIED] ?: 0
  val isSecondaryView =
    !state.starred && state.status != JobStatus.NEW && state.status != JobStatus.APPLIED
  // The counts load after the screen, so the first real figure is shown as is, not rolled up.
  val countsReady = state.counts.isNotEmpty() || (!state.loading && !state.failed)
  var seeded by remember { mutableStateOf(false) }
  val applied = remember { Animatable(appliedCount.toFloat()) }
  val animate = animationsEnabled()
  // Held while a token flies, so the figure changes when it lands.
  val landed = LocalAppliedFlights.current.inAir == 0
  LaunchedEffect(countsReady, appliedCount, landed, animate) {
    if (!countsReady) return@LaunchedEffect
    if (!seeded || !animate) {
      applied.snapTo(appliedCount.toFloat())
      seeded = true
    } else if (landed) {
      applied.animateTo(
        appliedCount.toFloat(),
        spring(stiffness = Spring.StiffnessLow, visibilityThreshold = 0.5f),
      )
    }
  }
  val shownApplied = if (seeded) applied.value.roundToInt() else appliedCount

  FlowRow(
    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    val matchesBase = stringResource(Res.string.jobs_hero_tab_matches)
    val savedBase = stringResource(Res.string.jobs_hero_tab_saved)
    val appliedBase = stringResource(Res.string.jobs_hero_tab_applied)
    HeroFocusChip(
      selected = !state.starred && state.status == JobStatus.NEW,
      label = if (newCount > 0) "$matchesBase ($newCount)" else matchesBase,
      onClick = { onSelect(JobStatus.NEW) },
    )
    HeroFocusChip(
      selected = state.starred,
      label = if (state.starredCount > 0) "$savedBase (${state.starredCount})" else savedBase,
      onClick = { onSelect(null) },
    )
    HeroFocusChip(
      selected = !state.starred && state.status == JobStatus.APPLIED,
      label = if (shownApplied > 0) "$appliedBase ($shownApplied)" else appliedBase,
      onClick = { onSelect(JobStatus.APPLIED) },
      modifier = Modifier.flyTarget(AppliedFlight.TARGET),
    )
    if (isSecondaryView) {
      val secondaryCount = state.counts[state.status] ?: 0
      val base = stringResource(state.status.label)
      HeroFocusChip(
        selected = true,
        label = if (secondaryCount > 0) "$base ($secondaryCount)" else base,
        onClick = { onSelect(JobStatus.NEW) },
        closable = true,
      )
    }
  }
}

@Composable
private fun HeroFocusChip(
  selected: Boolean,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  closable: Boolean = false,
) {
  val colors = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color = if (selected) colors.secondaryContainer else colors.surface.copy(alpha = 0f),
    contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
    border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
    modifier =
      modifier.heightIn(min = 32.dp).semantics {
        this.selected = selected
        role = Role.Tab
      },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        label,
        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
        maxLines = 1,
      )
      if (closable) {
        Spacer(Modifier.width(6.dp))
        Icon(vectorResource(Res.drawable.ic_close_filled), null, Modifier.size(16.dp))
      }
    }
  }
}

@Preview(name = "Focus strip Light", widthDp = 412, showBackground = true)
@Composable
private fun HeroFocusStripLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    HeroFocusStrip(JobsPreviewData.list(JobStatus.APPLIED), onSelect = {})
  }
}

@Preview(
  name = "Focus strip Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun HeroFocusStripDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    HeroFocusStrip(JobsPreviewData.list(JobStatus.ARCHIVED), onSelect = {})
  }
}
