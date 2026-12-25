package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_clear_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_filter_alt_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_filter_list_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_more_vert_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_radio_button_checked_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_radio_button_unchecked_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh
import io.github.raghavsatyadev.jobfinder.resources.ic_search_filled
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_refresh
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_subtitle_count
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_subtitle_jobs
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_applied
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_matches
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_tab_saved
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_view_archived
import io.github.raghavsatyadev.jobfinder.resources.jobs_hero_view_excluded
import io.github.raghavsatyadev.jobfinder.resources.jobs_more_actions
import io.github.raghavsatyadev.jobfinder.resources.jobs_search_clear
import io.github.raghavsatyadev.jobfinder.resources.jobs_search_hint
import io.github.raghavsatyadev.jobfinder.resources.jobs_sort_ats
import io.github.raghavsatyadev.jobfinder.resources.jobs_sort_ats_lowest
import io.github.raghavsatyadev.jobfinder.resources.jobs_sort_latest
import io.github.raghavsatyadev.jobfinder.resources.jobs_sort_oldest
import io.github.raghavsatyadev.jobfinder.shared.model.JobSort
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.ThemeToggleButton
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** Below this Refresh and Filters move into the overflow menu, so the title keeps its room. */
private val HERO_ONE_ROW_MIN_WIDTH = 480.dp

/**
 * Calm, hero-focused header for the Home screen: keeps Today's Top Matched Jobs + 1-tap Refresh &
 * Search front and center, while tucking Sort, Archived/Filtered views, and bulk actions cleanly
 * into the overflow menu and filter sheet.
 */
@Composable
internal fun JobsHeroHeader(
  state: JobsListUiState,
  onEvent: (JobsListEvent) -> Unit,
  onOpenFilters: () -> Unit,
  onConfirmBulk: (JobStatus) -> Unit,
  onSearchFocus: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchExpanded by rememberSaveable { mutableStateOf(state.searchText.isNotEmpty()) }
  val showSearch = searchExpanded || state.searchText.isNotEmpty()
  // True only from the tap that opens the search, so a restored search never pops the keyboard up.
  var focusSearch by remember { mutableStateOf(false) }
  val searchFocus = remember { FocusRequester() }

  fun closeSearch() {
    searchExpanded = false
    if (state.searchText.isNotEmpty()) onEvent(JobsListEvent.Search(""))
    onSearchFocus(false)
  }

  // Back closes an open search before it leaves the screen. Previews have no back dispatcher.
  if (LocalNavigationEventDispatcherOwner.current != null) {
    NavigationBackHandler(
      state = rememberNavigationEventState(NavigationEventInfo.None),
      isBackEnabled = showSearch,
      onBackCompleted = ::closeSearch,
    )
  }

  val heroTitle =
    when {
      state.starred -> stringResource(Res.string.jobs_hero_tab_saved)
      state.status == JobStatus.NEW -> stringResource(Res.string.jobs_hero_title)
      else -> stringResource(state.status.label)
    }

  // The count under the title belongs to the list on show, not always to the new jobs.
  val viewCount = if (state.starred) state.starredCount else state.counts[state.status] ?: 0
  val countText =
    if (!state.starred && state.status == JobStatus.NEW) {
      stringResource(Res.string.jobs_hero_subtitle_count, viewCount)
    } else {
      pluralStringResource(Res.plurals.jobs_hero_subtitle_jobs, viewCount, viewCount)
    }

  Column(
    modifier =
      modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      val narrow = maxWidth < HERO_ONE_ROW_MIN_WIDTH
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = heroTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
          )
          HeroSubtitle(countText, maxLines = if (narrow) 2 else 1)
        }
        if (!narrow) HeroRefreshAction(state, onRefresh = { onEvent(JobsListEvent.Refresh) })
        HeroSearchAction(
          showSearch = showSearch,
          onToggle = {
            if (showSearch) {
              closeSearch()
            } else {
              searchExpanded = true
              focusSearch = true
            }
          },
        )
        if (!narrow) HeroFilterAction(state, onOpenFilters)
        ThemeToggleButton()
        HeroOverflowMenu(
          state = state,
          onEvent = onEvent,
          onConfirmBulk = onConfirmBulk,
          onOpenFilters = onOpenFilters.takeIf { narrow },
        )
      }
    }

    // Expandable Search bar (on-demand so the hero feed stays calm)
    AnimatedVisibility(
      visible = showSearch,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      LaunchedEffect(Unit) {
        if (focusSearch) {
          focusSearch = false
          searchFocus.requestFocus()
        }
      }
      OutlinedTextField(
        value = state.searchText,
        onValueChange = { onEvent(JobsListEvent.Search(it)) },
        placeholder = { Text(stringResource(Res.string.jobs_search_hint), maxLines = 1) },
        leadingIcon = {
          Icon(vectorResource(Res.drawable.ic_search_filled), contentDescription = null)
        },
        trailingIcon =
          if (state.searchText.isNotEmpty()) {
            {
              IconTooltip(stringResource(Res.string.jobs_search_clear)) {
                IconButton(onClick = { onEvent(JobsListEvent.Search("")) }) {
                  Icon(
                    vectorResource(Res.drawable.ic_clear_filled),
                    contentDescription = stringResource(Res.string.jobs_search_clear),
                  )
                }
              }
            }
          } else null,
        singleLine = true,
        shape = CircleShape,
        modifier =
          Modifier.fillMaxWidth().padding(end = 8.dp).focusRequester(searchFocus).onFocusChanged {
            onSearchFocus(it.isFocused)
          },
      )
    }

    // Row 2: Focused 3-chip primary workflow strip (Top Matches / Saved / Applied)
    HeroFocusStrip(state = state, onSelect = { onEvent(it.select()) })
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroFocusStrip(state: JobsListUiState, onSelect: (JobStatus?) -> Unit) {
  val newCount = state.counts[JobStatus.NEW] ?: 0
  val appliedCount = state.counts[JobStatus.APPLIED] ?: 0
  val isSecondaryView =
    !state.starred && state.status != JobStatus.NEW && state.status != JobStatus.APPLIED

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
      label = if (appliedCount > 0) "$appliedBase ($appliedCount)" else appliedBase,
      onClick = { onSelect(JobStatus.APPLIED) },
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
      Modifier.heightIn(min = 32.dp).semantics {
        this.selected = selected
        role = Role.Tab
      },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
      if (closable) {
        Spacer(Modifier.width(6.dp))
        Icon(vectorResource(Res.drawable.ic_close_filled), null, Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun HeroOverflowMenu(
  state: JobsListUiState,
  onEvent: (JobsListEvent) -> Unit,
  onConfirmBulk: (JobStatus) -> Unit,
  /** Set on narrow screens, where Refresh and Filters live in this menu. */
  onOpenFilters: (() -> Unit)? = null,
) {
  var open by remember { mutableStateOf(false) }
  val online = !LocalComputerOffline.current
  val archivedCount = state.counts[JobStatus.ARCHIVED] ?: 0
  val excludedCount = state.counts[JobStatus.EXCLUDED_BY_ADVANCED_MATCHING] ?: 0

  val sorts =
    listOf(
      JobSort.LATEST to Res.string.jobs_sort_latest,
      JobSort.OLDEST to Res.string.jobs_sort_oldest,
      JobSort.ATS to Res.string.jobs_sort_ats,
      JobSort.ATS_LOWEST to Res.string.jobs_sort_ats_lowest,
    )

  Box {
    IconTooltip(stringResource(Res.string.jobs_more_actions)) {
      IconButton(onClick = { open = true }, shapes = IconButtonDefaults.shapes()) {
        BadgedBox(badge = { if (onOpenFilters != null && state.activeFilterCount > 0) Badge() }) {
          Icon(
            vectorResource(Res.drawable.ic_more_vert_filled),
            contentDescription = stringResource(Res.string.jobs_more_actions),
          )
        }
      }
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      if (onOpenFilters != null) {
        DropdownMenuItem(
          text = { Text(stringResource(Res.string.jobs_action_refresh)) },
          leadingIcon = { Icon(vectorResource(Res.drawable.ic_refresh), null) },
          enabled = online && !state.refreshing,
          onClick = {
            open = false
            onEvent(JobsListEvent.Refresh)
          },
        )
        DropdownMenuItem(
          text = { Text(filterLabel(state)) },
          leadingIcon = { Icon(vectorResource(Res.drawable.ic_filter_list_filled), null) },
          onClick = {
            open = false
            onOpenFilters()
          },
        )
        HorizontalDivider()
      }

      // Secondary views tucked away cleanly
      DropdownMenuItem(
        text = { Text(stringResource(Res.string.jobs_hero_view_archived, archivedCount)) },
        leadingIcon = { Icon(vectorResource(Res.drawable.ic_archive), null) },
        onClick = {
          open = false
          onEvent(JobsListEvent.SelectTab(JobStatus.ARCHIVED))
        },
      )
      DropdownMenuItem(
        text = { Text(stringResource(Res.string.jobs_hero_view_excluded, excludedCount)) },
        leadingIcon = { Icon(vectorResource(Res.drawable.ic_filter_alt_filled), null) },
        onClick = {
          open = false
          onEvent(JobsListEvent.SelectTab(JobStatus.EXCLUDED_BY_ADVANCED_MATCHING))
        },
      )

      HorizontalDivider()

      // Sort options
      sorts.forEach { (choice, labelRes) ->
        val selected = state.filter.sort == choice
        DropdownMenuItem(
          text = { Text(stringResource(labelRes)) },
          leadingIcon = {
            Icon(
              vectorResource(
                if (selected) Res.drawable.ic_radio_button_checked_filled
                else Res.drawable.ic_radio_button_unchecked_filled
              ),
              contentDescription = null,
              tint =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          onClick = {
            open = false
            onEvent(JobsListEvent.SetSort(choice))
          },
        )
      }

      if (!state.starred) {
        HorizontalDivider()
        if (state.status != JobStatus.ARCHIVED) {
          DropdownMenuItem(
            text = { Text(stringResource(Res.string.jobs_action_archive_all)) },
            leadingIcon = { Icon(vectorResource(Res.drawable.ic_archive), null) },
            enabled = online && (state.counts[state.status] ?: 0) > 0,
            onClick = {
              open = false
              onConfirmBulk(JobStatus.ARCHIVED)
            },
          )
        }
        DropdownMenuItem(
          text = {
            Text(
              stringResource(Res.string.jobs_action_delete_all),
              color = MaterialTheme.colorScheme.error,
            )
          },
          leadingIcon = {
            Icon(
              vectorResource(Res.drawable.ic_delete_outline),
              null,
              tint = MaterialTheme.colorScheme.error,
            )
          },
          enabled = online && (state.counts[state.status] ?: 0) > 0,
          onClick = {
            open = false
            onConfirmBulk(JobStatus.DELETED)
          },
        )
      }
    }
  }
}

@Preview(name = "Hero Header Light", widthDp = 412, showBackground = true)
@Composable
private fun JobsHeroHeaderLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    JobsHeroHeader(
      state = JobsPreviewData.list(),
      onEvent = {},
      onOpenFilters = {},
      onConfirmBulk = {},
      onSearchFocus = {},
    )
  }
}

@Preview(
  name = "Hero Header Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobsHeroHeaderDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    JobsHeroHeader(
      state = JobsPreviewData.list(),
      onEvent = {},
      onOpenFilters = {},
      onConfirmBulk = {},
      onSearchFocus = {},
    )
  }
}
