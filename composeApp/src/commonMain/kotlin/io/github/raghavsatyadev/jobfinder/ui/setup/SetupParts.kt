package io.github.raghavsatyadev.jobfinder.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyChip
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_phone_android_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_travel_explore_filled
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_full
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_keys
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_online
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_pc
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_small
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_split
import io.github.raghavsatyadev.jobfinder.resources.setup_ai_title
import io.github.raghavsatyadev.jobfinder.resources.setup_fix_ai
import io.github.raghavsatyadev.jobfinder.resources.setup_fix_phone
import io.github.raghavsatyadev.jobfinder.resources.setup_page_ai
import io.github.raghavsatyadev.jobfinder.resources.setup_page_ai_intro
import io.github.raghavsatyadev.jobfinder.resources.setup_page_ai_title
import io.github.raghavsatyadev.jobfinder.resources.setup_page_done
import io.github.raghavsatyadev.jobfinder.resources.setup_page_of
import io.github.raghavsatyadev.jobfinder.resources.setup_page_phone
import io.github.raghavsatyadev.jobfinder.resources.setup_page_phone_intro
import io.github.raghavsatyadev.jobfinder.resources.setup_page_phone_title
import io.github.raghavsatyadev.jobfinder.resources.setup_page_searches
import io.github.raghavsatyadev.jobfinder.resources.setup_page_searches_intro
import io.github.raghavsatyadev.jobfinder.resources.setup_page_searches_title
import io.github.raghavsatyadev.jobfinder.shared.model.FreeAiCatalog
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelTier
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupPage
import io.github.raghavsatyadev.jobfinder.ui.settings.TierRow
import kotlin.math.round
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** One chip per page, with a check mark once its steps are done. */
@Composable
internal fun PageTabs(state: SetupUiState, onEvent: (SetupUiEvent) -> Unit) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    SetupPage.entries.forEach { page ->
      val done = state.pageDone(page)
      val name = stringResource(page.label)
      val described = stringResource(Res.string.setup_page_done, name)
      val chipHue =
        when (page) {
          SetupPage.AI -> EnergyHue.Violet
          SetupPage.SEARCHES -> EnergyHue.Emerald
          SetupPage.PHONE -> EnergyHue.Cobalt
        }
      EnergyChip(
        selected = page == state.page,
        onClick = { onEvent(SetupUiEvent.GoTo(page)) },
        hue = chipHue,
        label = { Text(name) },
        leadingIcon = {
          Icon(
            if (done) vectorResource(Res.drawable.ic_check_circle_filled) else page.icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = if (done) Modifier.semantics { contentDescription = described } else Modifier,
      )
    }
  }
}

@Composable
internal fun PageHeader(page: SetupPage, index: Int, count: Int) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      stringResource(Res.string.setup_page_of, index + 1, count),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      stringResource(page.title),
      style = MaterialTheme.typography.titleLarge,
      modifier = Modifier.semantics { heading() },
    )
    Text(
      stringResource(page.intro),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

internal val SetupPage.label: StringResource
  get() =
    when (this) {
      SetupPage.AI -> Res.string.setup_page_ai
      SetupPage.SEARCHES -> Res.string.setup_page_searches
      SetupPage.PHONE -> Res.string.setup_page_phone
    }

internal val SetupPage.title: StringResource
  get() =
    when (this) {
      SetupPage.AI -> Res.string.setup_page_ai_title
      SetupPage.SEARCHES -> Res.string.setup_page_searches_title
      SetupPage.PHONE -> Res.string.setup_page_phone_title
    }

internal val SetupPage.intro: StringResource
  get() =
    when (this) {
      SetupPage.AI -> Res.string.setup_page_ai_intro
      SetupPage.SEARCHES -> Res.string.setup_page_searches_intro
      SetupPage.PHONE -> Res.string.setup_page_phone_intro
    }

internal val SetupPage.icon: ImageVector
  @Composable
  get() =
    when (this) {
      SetupPage.AI -> vectorResource(Res.drawable.ic_auto_awesome_filled)
      SetupPage.SEARCHES -> vectorResource(Res.drawable.ic_travel_explore_filled)
      SetupPage.PHONE -> vectorResource(Res.drawable.ic_phone_android_filled)
    }

/** The page's button for its automatic steps; `null` when it has none. */
internal val SetupPage.fixLabel: StringResource?
  get() =
    when (this) {
      SetupPage.AI -> Res.string.setup_fix_ai
      SetupPage.PHONE -> Res.string.setup_fix_phone
      SetupPage.SEARCHES -> null
    }

/** Offline or online first, from this computer's memory and graphics card. */
@Composable
internal fun AiPathCard(profile: PcProfile) {
  val tier = profile.tier
  GlassPanel(
    hue = EnergyHue.Violet,
    glow = { 0.22f },
    shape = MaterialTheme.shapes.large,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        stringResource(Res.string.setup_ai_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
      )
      Text(
        stringResource(
          Res.string.setup_ai_pc,
          wholeGb(profile.ramGb),
          wholeGb(profile.vramGb),
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        stringResource(
          when (tier) {
            ModelTier.FULL -> Res.string.setup_ai_full
            ModelTier.SPLIT -> Res.string.setup_ai_split
            ModelTier.MEDIUM,
            ModelTier.SMALL -> Res.string.setup_ai_small
            ModelTier.ONLINE,
            ModelTier.UNKNOWN -> Res.string.setup_ai_online
          }
        ),
        style = MaterialTheme.typography.bodyLarge,
      )
      if (tier != ModelTier.FULL) {
        Text(
          stringResource(Res.string.setup_ai_keys),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FreeAiCatalog.TIERS.forEach { TierRow(it) }
      }
    }
  }
}

private fun wholeGb(gb: Double?): String = gb?.let { round(it).toLong().toString() } ?: "?"
