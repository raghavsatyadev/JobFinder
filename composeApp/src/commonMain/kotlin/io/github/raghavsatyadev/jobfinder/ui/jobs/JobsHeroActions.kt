package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_filter_list_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh
import io.github.raghavsatyadev.jobfinder.resources.ic_search_filled
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_refresh
import io.github.raghavsatyadev.jobfinder.resources.jobs_filters
import io.github.raghavsatyadev.jobfinder.resources.jobs_filters_active
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_search_toggle
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun HeroSubtitle(text: String, maxLines: Int, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HeroRefreshAction(state: JobsListUiState, onRefresh: () -> Unit) {
  val offline = LocalComputerOffline.current
  IconTooltip(stringResource(Res.string.jobs_action_refresh)) {
    FilledTonalIconButton(
      onClick = onRefresh,
      enabled = !offline && !state.refreshing,
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_refresh),
        contentDescription = stringResource(Res.string.jobs_action_refresh),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HeroSearchAction(showSearch: Boolean, onToggle: () -> Unit) {
  val searchLabel = stringResource(Res.string.jobs_hero_search_toggle)
  IconTooltip(searchLabel) {
    IconButton(
      onClick = onToggle,
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        vectorResource(
          if (showSearch) Res.drawable.ic_close_filled else Res.drawable.ic_search_filled
        ),
        contentDescription = searchLabel,
      )
    }
  }
}

/** "Filters", or "Filters, 2 active". */
@Composable
internal fun filterLabel(state: JobsListUiState): String =
  if (state.activeFilterCount > 0)
    stringResource(Res.string.jobs_filters_active, state.activeFilterCount)
  else stringResource(Res.string.jobs_filters)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HeroFilterAction(state: JobsListUiState, onOpenFilters: () -> Unit) {
  val filterLabel = filterLabel(state)
  IconTooltip(filterLabel) {
    IconButton(
      onClick = onOpenFilters,
      shapes = IconButtonDefaults.shapes(),
      modifier = Modifier.semantics { contentDescription = filterLabel },
    ) {
      BadgedBox(
        badge = {
          if (state.activeFilterCount > 0) Badge { Text("${state.activeFilterCount}") }
        }
      ) {
        Icon(vectorResource(Res.drawable.ic_filter_list_filled), contentDescription = null)
      }
    }
  }
}
