package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.jobfinder.shared.model.AtsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.DetailLayout
import io.github.raghavsatyadev.jobfinder.shared.model.GhostStatus
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobReportResult
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Note
import io.github.raghavsatyadev.jobfinder.shared.model.TipsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.TranslationStatus
import kotlinx.collections.immutable.ImmutableList

/** One job: its description, labels and notes. */
@Immutable
data class JobDetailUiState(
  val jobId: Long,
  /** The list's copy first (no description), then the full job. */
  val job: Job? = null,
  val loading: Boolean = true,
  val failed: Boolean = false,
  /** The job is gone (deleted elsewhere, or a stale link). */
  val notFound: Boolean = false,
  val descriptionLoading: Boolean = false,
  val descriptionFailed: Boolean = false,
  val siteName: String? = null,
  val siteLogoKey: String? = null,
  val linkTitle: String? = null,
  /** `null` until loaded. */
  val notes: ImmutableList<Note>? = null,
  /** A new note is being saved. */
  val addingNote: Boolean = false,
  /** The id of the note whose edit is being saved, or `null`. */
  val savingNoteId: Long? = null,
  /** Incremented each time adding a note succeeds, so the UI clears its draft only on success. */
  val noteAddedTick: Int = 0,
  /** Incremented each time editing a note succeeds, so the UI closes its editor only on success. */
  val noteEditedTick: Int = 0,
  /** The id of the note whose edit most recently succeeded. */
  val lastEditedNoteId: Long? = null,
  /** A status or label change is being saved. */
  val busy: Boolean = false,
  /** The ATS review, or why there is none; `null` until asked. */
  val ats: AtsStatus? = null,
  val atsFailed: Boolean = false,
  /** The company's ratings and salary; `null` until asked or without a computer to read them. */
  val insights: InsightsStatus? = null,
  val insightsFailed: Boolean = false,
  /** The ghost-job check; `null` until asked or without a computer to read careers sites. */
  val ghost: GhostStatus? = null,
  val ghostFailed: Boolean = false,
  /** Negotiation tips; `null` until asked or without a computer to write them. */
  val tips: TipsStatus? = null,
  val tipsFailed: Boolean = false,
  /** The translation into the user's language, or why there is none; `null` until asked. */
  val translation: TranslationStatus? = null,
  /** The user chose to see the job as posted. */
  val showOriginal: Boolean = false,
  /** The user's section order; the app's own until read. */
  val layout: DetailLayout = DetailLayout.DEFAULT,
  /** "Shouldn't be in New" can be asked (a computer that runs the AI is there). */
  val canReport: Boolean = false,
  /** The report dialog; `null` while closed. */
  val report: ReportUi? = null,
)

/** The "Shouldn't be in New" dialog: the note, then the AI's answer. */
@Immutable
data class ReportUi(
  val note: String = "",
  val checking: Boolean = false,
  val result: JobReportResult? = null,
  val failed: Boolean = false,
)

sealed interface JobDetailEvent {
  data object Retry : JobDetailEvent

  data class ChangeStatus(val to: JobStatus) : JobDetailEvent

  /** The old app allows one label per job; `null` clears it. */
  data class SetLabel(val label: JobLabel?) : JobDetailEvent

  data object ToggleStar : JobDetailEvent

  data object RefreshDescription : JobDetailEvent

  /** Ask for the ATS review again (after a failure). */
  data object RetryAts : JobDetailEvent

  /** Scores a filtered-out job's resume match after all. */
  data object ScoreAtsAnyway : JobDetailEvent

  /** Read the company's ratings and salary again (after a failure). */
  data object RetryInsights : JobDetailEvent

  /** Read the company's careers site again (after a failure). */
  data object RetryGhost : JobDetailEvent

  /** Ask the AI for negotiation tips (first time, or new ones). */
  data object WriteTips : JobDetailEvent

  /** Shows the job as posted, or its translation again. */
  data object ToggleOriginal : JobDetailEvent

  /** Ask for the translation again (after a failure). */
  data object RetryTranslation : JobDetailEvent

  data class AddNote(val text: String) : JobDetailEvent

  data class EditNote(val id: Long, val text: String) : JobDetailEvent

  data class DeleteNote(val id: Long) : JobDetailEvent

  /** Opens "Shouldn't be in New". */
  data object OpenReport : JobDetailEvent

  data class SetReportNote(val note: String) : JobDetailEvent

  /** Asks the AI to check the job again. */
  data object SendReport : JobDetailEvent

  data object CloseReport : JobDetailEvent

  /** The AI thinks the job fits; the user moves it to Filtered out anyway. */
  data object MoveAnyway : JobDetailEvent
}

sealed interface JobDetailEffect {
  data class Message(val message: JobsMessage) : JobDetailEffect

  /** The job was deleted: leave the detail. */
  data object Close : JobDetailEffect
}
