package io.github.raghavsatyadev.jobfinder.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A positive framing script for one gap when asked about it in an interview. */
@Serializable
data class GapScript(
  val category: GapCategory,
  val gap: String,
  val framing: String,
)

/** On-demand interview talking points and positive gap framing for one job. */
@Serializable
data class InterviewPrep(
  val jobId: Long,
  val talkingPoints: List<String>,
  val gapScripts: List<GapScript> = emptyList(),
  val keywordsToWeave: List<String> = emptyList(),
  val createdAt: Long,
)

@Serializable
enum class InterviewPrepState {
  /** Not asked for yet. */
  @SerialName("none") NONE,
  /** The job needs an ATS review first. */
  @SerialName("no_review") NO_REVIEW,
  /** Waiting for the AI model; an `InterviewPrepReady` event follows. */
  @SerialName("queued") QUEUED,
  @SerialName("ready") READY,
  /** The model gave no usable answer; asking again retries. */
  @SerialName("failed") FAILED,
}

/**
 * Where one job's interview prep stands; [prep] is set when [state] is `READY` (or `QUEUED` during
 * refresh).
 */
@Serializable
data class InterviewPrepStatus(val state: InterviewPrepState, val prep: InterviewPrep? = null)
