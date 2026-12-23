package io.github.raghavsatyadev.jobfinder.cache

import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobCounts
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobPage
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.remote.DesktopUnreachableException
import io.github.raghavsatyadev.jobfinder.shared.repository.JobsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

/**
 * Jobs from the phone's copy ([PhoneCache]) once it holds every job of the computer, kept in step
 * by [PhoneSync]; until then, and for a job without its description, from the computer. A status or
 * label change made offline shows at once and reaches the computer once it is back.
 */
class OfflineJobsRepository(
  private val remote: JobsRepository,
  private val cache: PhoneCache,
  /** Asks for a sync in the background (at most every so often). */
  private val requestSync: () -> Unit = {},
  /** One sync now; `false` when the computer could not be reached. */
  private val syncNow: suspend () -> Boolean = { false },
  /** Serializes online status/label writes per change with [PhoneSync.sendPending]. */
  private val pendingLocks: KeyedMutex = KeyedMutex(),
  /** Captures the active computer and an endpoint-bound repository for a single write. */
  private val target: () -> SyncTarget? = {
    cache.computer()?.let { SyncTarget(it, remote, NoopLinks, NoopSites) }
  },
  /** Runs writes so leaving the screen cancels only the caller's wait, not the local save/queue. */
  private val scope: CoroutineScope? = null,
) : JobsRepository {
  override suspend fun listJobs(
    status: JobStatus,
    filter: JobFilter,
    limit: Int,
    after: String?,
  ): JobPage {
    val computer = cache.computer() ?: return remote.listJobs(status, filter, limit, after)
    if (cache.listsFromCopy(computer)) {
      requestSync()
      return cache.page(computer, status, filter, limit, after)
    }
    return try {
      cache
        .busyWith { remote.listJobs(status, filter, limit, after) }
        .also { if (cache.computer() == computer) cache.storeJobs(computer, it.jobs) }
    } catch (e: DesktopUnreachableException) {
      if (cache.computer() != computer || !cache.hasJobs(computer)) throw e
      cache.page(computer, status, filter, limit, after)
    }
  }

  override suspend fun countJobs(filter: JobFilter, status: JobStatus?): JobCounts {
    val computer = cache.computer() ?: return remote.countJobs(filter, status)
    if (cache.listsFromCopy(computer)) return cache.counts(computer, filter, status)
    return try {
      cache.busyWith { remote.countJobs(filter, status) }
    } catch (e: DesktopUnreachableException) {
      if (cache.computer() != computer || !cache.hasJobs(computer)) throw e
      cache.counts(computer, filter, status)
    }
  }

  /** The kept job at once when it has its description (or the computer is away). */
  override suspend fun getJob(id: Long): Job? =
    if (id < 0) cache.computer()?.let { cache.job(it, id) }
    else
      cache.readThrough(
        key = "job:$id",
        fromCache = { computer ->
          cache.job(computer, id)?.takeIf { it.description != null || !cache.online() }
        },
        remote = { remote.getJob(id) },
        save = { computer, job -> job?.let { cache.storeJobs(computer, listOf(it)) } },
        fallback = { computer -> cache.job(computer, id) },
      )

  override suspend fun updateStatus(id: Long, status: JobStatus) {
    val bound = target() ?: return remote.updateStatus(id, status)
    val computer = bound.computer
    // An imported job the computer does not have yet: changed on the phone only.
    if (id < 0) {
      withContext(NonCancellable) { cache.setStatus(computer, id, status) }
      return
    }
    runWrite {
      pendingLocks.withLock("$computer:$id:${PendingChange.STATUS}") {
        var done = false
        if (cache.online() && cache.computer() == computer) {
          try {
            bound.jobs.updateStatus(id, status)
            withContext(NonCancellable) {
              cache.setStatus(computer, id, status)
              cache.clearPending(computer, id, PendingChange.STATUS)
            }
            done = true
          } catch (_: DesktopUnreachableException) {
            // Kept for later below.
          }
        }
        if (!done) {
          withContext(NonCancellable) {
            cache.setStatus(computer, id, status) ?: throw DesktopUnreachableException(NoCopy(id))
            cache.clearPending(computer, id, PendingChange.STATUS)
            cache.queueStatus(computer, id, status)
          }
        }
      }
    }
  }

  override suspend fun updateLabels(id: Long, labels: List<JobLabel>): Job? {
    val bound = target() ?: return remote.updateLabels(id, labels)
    val computer = bound.computer
    if (id < 0) return withContext(NonCancellable) { cache.setLabels(computer, id, labels) }
    return runWrite {
      pendingLocks.withLock("$computer:$id:${PendingChange.LABELS}") {
        var done = false
        var saved: Job? = null
        if (cache.online() && cache.computer() == computer) {
          try {
            val updated = bound.jobs.updateLabels(id, labels)
            withContext(NonCancellable) {
              updated?.let { cache.storeJobs(computer, listOf(it)) }
              cache.markWritten(computer, id)
              cache.clearPending(computer, id, PendingChange.LABELS)
            }
            saved = updated
            done = true
          } catch (_: DesktopUnreachableException) {
            // Kept for later below.
          }
        }
        if (done) saved
        else
          withContext(NonCancellable) {
            val job =
              cache.setLabels(computer, id, labels) ?: throw DesktopUnreachableException(NoCopy(id))
            cache.clearPending(computer, id, PendingChange.LABELS)
            cache.queueLabels(computer, id, labels)
            job
          }
      }
    }
  }

  private suspend fun <T> runWrite(block: suspend () -> T): T =
    if (scope != null) scope.async { block() }.await() else block()

  /** Needs the computer; the copy follows at once. */
  override suspend fun changeAllStatuses(from: JobStatus, to: JobStatus): Int =
    remote.changeAllStatuses(from, to).also { syncNow() }

  private class NoCopy(id: Long) : IllegalStateException("Job $id is not kept on the phone")

  private object NoopLinks : io.github.raghavsatyadev.jobfinder.shared.repository.LinksRepository {
    override suspend fun listLinks() =
      emptyList<io.github.raghavsatyadev.jobfinder.shared.model.Link>()

    override suspend fun getLink(id: Long) = null

    override suspend fun updateLink(id: Long, title: String, url: String) = null

    override suspend fun deleteLink(id: Long) = Unit
  }

  private object NoopSites : io.github.raghavsatyadev.jobfinder.shared.repository.SitesRepository {
    override suspend fun listSites() =
      emptyList<io.github.raghavsatyadev.jobfinder.shared.model.Site>()
  }
}
