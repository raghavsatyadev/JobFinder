package io.github.raghavsatyadev.jobfinder.ui.navigation

import io.github.raghavsatyadev.jobfinder.shared.model.Job
import kotlinx.serialization.Serializable

/** Marker interface for JobFinder's type-safe `@Serializable` navigation destinations. */
sealed interface JobFinderRoute

/** The job feed with its status tabs. The list pane of the jobs list-detail layout. */
@Serializable data object JobsRoute : JobFinderRoute

/**
 * One job, in the detail pane. [preview] is the list's copy of the job, shown at once so the
 * container transform completes on its first frame; the screen then loads the full job.
 */
@Serializable data class JobDetailRoute(val jobId: Long, val preview: Job? = null) : JobFinderRoute

/** Saved searches (the old "links"). */
@Serializable data object LinksRoute : JobFinderRoute

/** The add-search screen, opened from the Searches FAB. */
@Serializable data object AddLinkRoute : JobFinderRoute

/** The advanced-matching prompt and company blacklist. */
@Serializable data object AiFiltersRoute : JobFinderRoute

@Serializable data object SettingsRoute : JobFinderRoute

/** One settings section on its own page; [section] is a `SettingsSection` name. */
@Serializable data class SettingsSectionRoute(val section: String) : JobFinderRoute

@Serializable data object HelpRoute : JobFinderRoute
