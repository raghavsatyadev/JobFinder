package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_applied
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_archived
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_archived_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_deleted
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_deleted_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_failed
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_refresh_running
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_refresh_started
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_refresh_wait
import io.github.raghavsatyadev.jobfinder.resources.jobs_msg_restored
import io.github.raghavsatyadev.jobfinder.resources.jobs_wait_hours
import io.github.raghavsatyadev.jobfinder.resources.jobs_wait_minutes
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobSort
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Link
import io.github.raghavsatyadev.jobfinder.shared.model.ScanState
import io.github.raghavsatyadev.jobfinder.shared.model.Site
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.getString

/**
 * The job feed: one status tab (or the Starred tab), its jobs page by page, the filters and the tab
 * counts.
 */
@Immutable
data class JobsListUiState(
  val status: JobStatus = JobStatus.NEW,
  /** The Starred tab is open: starred jobs of every status; [status] is the tab to go back to. */
  val starred: Boolean = false,
  val counts: ImmutableMap<JobStatus, Int> = persistentMapOf(),
  val starredCount: Int = 0,
  /** `null` until the first page arrives, so the empty state never flashes. */
  val jobs: ImmutableList<Job>? = null,
  val loading: Boolean = true,
  val loadingMore: Boolean = false,
  /** A pull-to-refresh reload is running. */
  val refreshing: Boolean = false,
  /** The last load failed. With [jobs] present the old jobs stay on screen, drawn as stale. */
  val failed: Boolean = false,
  val nextPageToken: String? = null,
  val searchText: String = "",
  /** The sheet's filters; the search text is kept apart in [searchText]. */
  val filter: JobFilter = JobFilter(),
  val sites: ImmutableList<Site> = persistentListOf(),
  val links: ImmutableList<Link> = persistentListOf(),
  val scan: ScanState = ScanState(),
) {
  /** How many of the sheet's filter groups are in use, for the filter button badge. */
  val activeFilterCount: Int
    get() =
      listOf(
          filter.siteIds,
          filter.linkIds,
          filter.labels,
          filter.workModes,
          filter.applyMethods,
        )
        .count { it.isNotEmpty() }

  val isFiltered: Boolean
    get() = activeFilterCount > 0 || searchText.isNotBlank()

  /** Old jobs shown while a reload runs or after it failed. */
  val isStale: Boolean
    get() = jobs != null && (failed || (loading && !loadingMore))
}

sealed interface JobsListEvent {
  data class SelectTab(val status: JobStatus) : JobsListEvent

  data object SelectStarred : JobsListEvent

  /** Stars the job, or takes its star away. */
  data class ToggleStar(val jobId: Long) : JobsListEvent

  data class Search(val text: String) : JobsListEvent

  data class ApplyFilter(val filter: JobFilter) : JobsListEvent

  data object ClearFilters : JobsListEvent

  data class SetSort(val sort: JobSort) : JobsListEvent

  data object LoadMore : JobsListEvent

  /** Reloads the tab and its counts, and asks the computer to scan every saved search. */
  data object Refresh : JobsListEvent

  /** Reloads the tab and its counts after a failed load; scans nothing. */
  data object Reload : JobsListEvent

  data object ArchiveAll : JobsListEvent

  data object DeleteAll : JobsListEvent

  data class ChangeStatus(val jobId: Long, val to: JobStatus) : JobsListEvent
}

/** A one-shot message for the snackbar. */
sealed interface JobsMessage {
  data class StatusChanged(val to: JobStatus) : JobsMessage

  data class ArchivedAll(val count: Int) : JobsMessage

  data class DeletedAll(val count: Int) : JobsMessage

  data object Failed : JobsMessage

  /** Refresh started a scan of every saved search. */
  data object RefreshStarted : JobsMessage

  /** Refresh found a scan already running. */
  data object RefreshRunning : JobsMessage

  /** Refresh is blocked for [waitMillis] more so job sites do not block the user's IP address. */
  data class RefreshCooldown(val waitMillis: Long) : JobsMessage
}

/** How long typing pauses before the search runs. */
internal const val SEARCH_DEBOUNCE_MILLIS = 300L

/** How long a Refresh shows its spinner at least. */
internal const val MIN_REFRESH_MILLIS = 600L

/** The snackbar text of a message, or `null` when it needs none. */
internal suspend fun JobsMessage.text(): String? =
  when (this) {
    is JobsMessage.StatusChanged ->
      when (to) {
        JobStatus.ARCHIVED -> getString(Res.string.jobs_msg_archived)
        JobStatus.APPLIED -> getString(Res.string.jobs_msg_applied)
        JobStatus.DELETED -> getString(Res.string.jobs_msg_deleted)
        JobStatus.NEW -> getString(Res.string.jobs_msg_restored)
        else -> null
      }
    is JobsMessage.ArchivedAll -> getString(Res.string.jobs_msg_archived_all, count)
    is JobsMessage.DeletedAll -> getString(Res.string.jobs_msg_deleted_all, count)
    JobsMessage.Failed -> getString(Res.string.jobs_msg_failed)
    JobsMessage.RefreshStarted -> getString(Res.string.jobs_msg_refresh_started)
    JobsMessage.RefreshRunning -> getString(Res.string.jobs_msg_refresh_running)
    is JobsMessage.RefreshCooldown ->
      getString(Res.string.jobs_msg_refresh_wait, waitText(waitMillis))
  }

/** "3 h 20 min" or "20 min", rounded up to the minute. */
private suspend fun waitText(millis: Long): String {
  val minutes = ((millis + 59_999) / 60_000).toInt()
  return if (minutes >= 60) getString(Res.string.jobs_wait_hours, minutes / 60, minutes % 60)
  else getString(Res.string.jobs_wait_minutes, minutes)
}
