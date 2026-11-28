package io.github.raghavsatyadev.jobfinder.shared.model

import kotlinx.serialization.Serializable

/** Why a model source no longer does its work. Busy or out of quota for now is never a problem. */
@Serializable
enum class AiProblemKind {
  /** The site refused the key (HTTP 401 or 403): wrong, revoked or expired there. */
  KEY_REFUSED,
  /** The key's expiry date has passed; the work skips it. */
  KEY_EXPIRED,
  /** Several calls in a row failed (no answer, an error, a CLI that stopped working). */
  FAILING,
}

/**
 * A model source that keeps failing: an added key ([routeId] is its id), a CLI
 * ([AiRoute.OPEN_CODE_ID], [AiRoute.AGY_ID]) or this computer ([LOCAL_ID]). A failing one is paused
 * for all work until [pausedUntil]; it clears at the next answer or when the pause ends.
 */
@Serializable
data class AiProblem(
  val routeId: String,
  /** The key's label or the site's name, e.g. "Groq". */
  val name: String,
  val kind: AiProblemKind,
  /** What went wrong, in plain words, without the key. */
  val detail: String = "",
  /** When the problem began. */
  val since: Long = 0,
  /** Failed calls in a row. */
  val failures: Int = 1,
  /** Until when (epoch ms) no work tries it; 0 while it is still tried. */
  val pausedUntil: Long = 0,
  /** Paused during an earlier run of the app: already warned about. */
  val carriedOver: Boolean = false,
) {
  companion object {
    /** The route id of the main AI choice, usually this computer. */
    const val LOCAL_ID = "local"
  }
}
