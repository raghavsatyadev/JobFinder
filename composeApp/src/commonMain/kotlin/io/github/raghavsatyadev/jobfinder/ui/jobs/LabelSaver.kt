package io.github.raghavsatyadev.jobfinder.ui.jobs

import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.repository.JobsRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Serializes label edits for one job, coalescing rapid taps and running on [scope] (typically
 * `APP_SCOPE`) so leaving the detail screen never drops the user's last label choice.
 */
internal class LabelSaver(
  private val jobId: Long,
  private val jobs: JobsRepository,
  private val changes: JobChanges,
  private val scope: CoroutineScope,
  private val onRollback: (target: List<JobLabel>, previous: List<JobLabel>) -> Unit,
  private val onFailed: () -> Unit,
) {
  private data class SyncState(
    val confirmed: List<JobLabel>,
    val inFlight: List<JobLabel>,
    val desired: List<JobLabel>? = null,
  )

  private val sync = MutableStateFlow<SyncState?>(null)

  /** The latest labels requested by the user while a save is in flight, or `null` when idle. */
  val pending: List<JobLabel>?
    get() = sync.value?.let { it.desired ?: it.inFlight }

  fun save(current: List<JobLabel>, labels: List<JobLabel>) {
    var shouldLaunch = false
    sync.update { state ->
      if (state == null) {
        shouldLaunch = true
        SyncState(confirmed = current, inFlight = labels)
      } else {
        shouldLaunch = false
        state.copy(desired = labels)
      }
    }
    if (shouldLaunch) launch()
  }

  private fun launch() {
    scope.launch {
      while (true) {
        val target = sync.value?.inFlight ?: break
        try {
          val updated = jobs.updateLabels(jobId, target)
          val serverLabels = updated?.labels ?: target
          var nextPending: List<JobLabel>? = null
          var done = false
          sync.update { state ->
            when {
              state == null -> {
                done = true
                null
              }
              state.desired != null -> {
                nextPending = state.desired
                done = false
                SyncState(confirmed = serverLabels, inFlight = state.desired)
              }
              else -> {
                nextPending = null
                done = true
                null
              }
            }
          }
          if (updated != null) {
            val published = nextPending?.let { updated.copy(labels = it) } ?: updated
            changes.publish(JobChange.Updated(published))
          }
          if (done) break
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          var rollback: List<JobLabel>? = null
          var done = false
          sync.update { state ->
            when {
              state == null -> {
                done = true
                null
              }
              state.desired != null -> {
                rollback = null
                done = false
                SyncState(confirmed = state.confirmed, inFlight = state.desired)
              }
              else -> {
                rollback = state.confirmed
                done = true
                null
              }
            }
          }
          if (done) {
            rollback?.let { onRollback(target, it) }
            onFailed()
            break
          }
        }
      }
    }
  }
}
