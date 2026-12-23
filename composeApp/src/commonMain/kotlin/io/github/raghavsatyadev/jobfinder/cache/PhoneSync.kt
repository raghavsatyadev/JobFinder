@file:OptIn(ExperimentalAtomicApi::class)

package io.github.raghavsatyadev.jobfinder.cache

import io.github.raghavsatyadev.jobfinder.shared.api.ApiErrorCode
import io.github.raghavsatyadev.jobfinder.shared.api.ApiFailure
import io.github.raghavsatyadev.jobfinder.shared.api.ApiJson
import io.github.raghavsatyadev.jobfinder.shared.api.JobQueryParams
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.AdvancedMatchingConfig
import io.github.raghavsatyadev.jobfinder.shared.model.AiPrompt
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.AtsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.ImportMode
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Link
import io.github.raghavsatyadev.jobfinder.shared.model.PromptEdit
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.shared.model.Site
import io.github.raghavsatyadev.jobfinder.shared.remote.DesktopUnreachableException
import io.github.raghavsatyadev.jobfinder.shared.repository.AiPromptsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.BackupRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.JobsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.LinksRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.MatchingRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SettingsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SitesRepository
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable

/** Per-key mutual exclusion so one slow network call never blocks writes for unrelated items. */
class KeyedMutex {
  private val guard = Mutex()
  private val entries = mutableMapOf<String, Entry>()

  private class Entry(val mutex: Mutex = Mutex(), var waiters: Int = 0)

  suspend fun <T> withLock(key: String, block: suspend () -> T): T {
    val entry = guard.withLock { entries.getOrPut(key) { Entry() }.also { it.waiters++ } }
    try {
      return entry.mutex.withLock { block() }
    } finally {
      withContext(NonCancellable) {
        guard.withLock {
          entry.waiters--
          if (entry.waiters == 0) entries.remove(key)
        }
      }
    }
  }
}

/** The remote repositories bound to one computer's endpoint for a single sync. */
class SyncTarget(
  val computer: String,
  val jobs: JobsRepository,
  val links: LinksRepository,
  val sites: SitesRepository,
  val backups: BackupRepository? = null,
  val settings: SettingsRepository? = null,
  val matching: MatchingRepository? = null,
  val ats: AtsRepository? = null,
  val prompts: AiPromptsRepository? = null,
)

/**
 * Keeps the phone's copy ([PhoneCache]) in step with the computer. Each time the event stream
 * opens, and whenever the computer's jobs change (a scan, an import): sends the changes made
 * offline and the backups imported on the phone, then copies every job in the four tabs, the sites
 * and the searches, then the descriptions and ATS reviews of new and applied jobs the phone has not
 * read yet. Each sync binds to one computer's endpoint via [target] so switching computers mid-sync
 * never mixes data.
 */
class PhoneSync(
  private val target: () -> SyncTarget?,
  private val cache: PhoneCache,
  private val connected: StateFlow<Boolean>,
  private val events: Flow<ServerEvent>,
  /** The saved computers' keys: the copy of one the user forgets is dropped. */
  private val computers: Flow<Set<String>>,
  private val scope: CoroutineScope,
  private val log: (String, Throwable?) -> Unit = { _, _ -> },
  private val importFiles: ImportFiles? = null,
  private val clock: () -> Long = { Clock.System.now().toEpochMilliseconds() },
  /** Serializes [sendPending] per change with online writes in [OfflineJobsRepository]. */
  val pendingLocks: KeyedMutex = KeyedMutex(),
  /**
   * Serializes [sendEdits] per edit key with online AI writes in [OfflineMatchingRepository] and
   * [OfflineAiPromptsRepository].
   */
  val editLocks: KeyedMutex = KeyedMutex(),
) {
  /** When the last sync started, for [requestSync]. */
  private val lastSync = AtomicLong(0)

  private val lock = Mutex()
  private val _synced = MutableSharedFlow<ServerEvent>(extraBufferCapacity = 1)

  /** A [ServerEvent.NewJobs] with no ids after each sync that changed the copy. */
  val synced: Flow<ServerEvent> = _synced.asSharedFlow()

  fun start() {
    scope.launch {
      var before: Set<String>? = null
      computers.collect { now ->
        before?.minus(now)?.forEach { cache.forget(it) }
        before = now
      }
    }
    scope.launch { connected.collectLatest { if (it) syncNow() } }
    scope.launch {
      // From the computer only (not [synced]): no ids means its jobs changed in bulk (an import).
      events.filterIsInstance<ServerEvent.NewJobs>().collect { syncNow() }
    }
  }

  /**
   * A sync in the background while the computer is in reach, unless one started in the last
   * [FRESH_MS]: screens showing the copy call it on each read.
   */
  fun requestSync() {
    if (!connected.value) return
    val now = clock()
    val last = lastSync.load()
    if (now - last < FRESH_MS || !lastSync.compareAndSet(last, now)) return
    scope.launch { syncNow() }
  }

  /** One sync; returns `false` when the computer could not be reached or answered with an error. */
  suspend fun syncNow(): Boolean = lock.withLock {
    val current = target() ?: return@withLock false
    lastSync.store(clock())
    try {
      cache.busyWith { copy(current) }
      if (cache.computer() != current.computer) return@withLock false
      readDescriptions(current)
      readReviews(current)
      true
    } catch (e: CancellationException) {
      throw e
    } catch (e: DesktopUnreachableException) {
      false
    } catch (e: ApiFailure) {
      log("Phone sync failed", e)
      false
    }
  }

  private suspend fun copy(target: SyncTarget) {
    val computer = target.computer
    sendPending(target)
    if (cache.computer() != computer) return
    sendEdits(target)
    if (cache.computer() != computer) return
    sendImports(target)
    if (cache.computer() != computer) return
    val sites = target.sites.listSites()
    if (cache.computer() != computer) return
    cache.keepFor(computer, PhoneCache.SITES, ListSerializer(Site.serializer()), sites)
    val links = target.links.listLinks()
    if (cache.computer() != computer) return
    cache.keepFor(computer, PhoneCache.LINKS, ListSerializer(Link.serializer()), links)
    target.settings?.let {
      val value = it.getScannerSettings()
      if (cache.computer() != computer) return
      cache.keepFor(computer, PhoneCache.SCANNER, ScannerSettings.serializer(), value)
    }
    target.matching?.let {
      val value = it.getConfig()
      if (cache.computer() != computer) return
      cache.keepFor(computer, PhoneCache.MATCHING, AdvancedMatchingConfig.serializer(), value)
    }
    target.ats?.let {
      val value = it.getResume()
      if (cache.computer() != computer) return
      cache.keepFor(computer, PhoneCache.RESUME, ResumeInfo.serializer().nullable, value)
    }
    target.prompts?.let {
      val value = it.listPrompts()
      if (cache.computer() != computer) return
      cache.keepFor(computer, PhoneCache.PROMPTS, ListSerializer(AiPrompt.serializer()), value)
    }
    for (status in TABS) {
      val since = cache.writeMarker()
      val fetched = all(target, status)
      if (cache.computer() != computer) return
      cache.replaceStatus(computer, status, fetched, writtenSince = since)
    }
    if (cache.computer() != computer) return
    cache.markSynced(computer)
    _synced.tryEmit(ServerEvent.NewJobs(emptyList()))
  }

  /** Sends the changes made offline, oldest first; `true` when any was sent. */
  private suspend fun sendPending(target: SyncTarget): Boolean {
    val computer = target.computer
    var sent = false
    for (change in cache.pending(computer)) {
      if (cache.computer() != computer) return sent
      val sentOne =
        pendingLocks.withLock("$computer:${change.jobId}:${change.kind}") {
          if (cache.computer() != computer) return@withLock false
          // Re-check under the lock: an online write may have superseded or cleared this row.
          if (!cache.hasPending(change.id)) return@withLock false
          try {
            when (change.kind) {
              PendingChange.STATUS ->
                JobStatus.entries
                  .firstOrNull { it.wire == change.value }
                  ?.let { target.jobs.updateStatus(change.jobId, it) }
              PendingChange.LABELS ->
                target.jobs.updateLabels(
                  change.jobId,
                  ApiJson.decodeFromString(ListSerializer(JobLabel.serializer()), change.value),
                )
            }
          } catch (e: ApiFailure) {
            // The job is gone or the change is invalid: drop it so later changes can sync.
            if (
              e is DesktopUnreachableException ||
                (e.code != ApiErrorCode.NOT_FOUND && e.code != ApiErrorCode.BAD_REQUEST)
            ) {
              throw e
            }
          }
          withContext(NonCancellable) { cache.done(change) }
          true
        }
      if (sentOne) sent = true
    }
    return sent
  }

  /** Sends the settings changed offline: AI filters and AI instructions. */
  private suspend fun sendEdits(target: SyncTarget) {
    val computer = target.computer
    for (queued in cache.queuedEdits(computer)) {
      if (cache.computer() != computer) return
      editLocks.withLock("$computer:${queued.key}") {
        if (cache.computer() != computer) return@withLock
        // Re-read under the lock: an online write may have cleared or replaced this edit.
        val edit = cache.queuedEditFor(computer, queued.key) ?: return@withLock
        try {
          when {
            edit.key == PhoneCache.MATCHING ->
              target.matching?.updateConfig(
                ApiJson.decodeFromString(AdvancedMatchingConfig.serializer(), edit.json)
              )
            edit.key.startsWith(PhoneCache.PROMPT_EDIT) -> {
              val id = PromptId.fromWire(edit.key.removePrefix(PhoneCache.PROMPT_EDIT))
              val text = ApiJson.decodeFromString(PromptEdit.serializer(), edit.json).text
              if (id != null) {
                target.prompts?.let {
                  if (text == null) it.resetPrompt(id) else it.savePrompt(id, text)
                }
              }
            }
          }
        } catch (e: ApiFailure) {
          // Drop only changes the computer permanently refuses; retry temporary errors later.
          if (
            e is DesktopUnreachableException ||
              (e.code != ApiErrorCode.BAD_REQUEST && e.code != ApiErrorCode.NOT_FOUND)
          ) {
            throw e
          }
          log("A change made offline was refused by the computer", e)
        }
        withContext(NonCancellable) { cache.editSent(edit) }
      }
    }
  }

  /** Merges each backup imported on the phone into the computer, oldest first. */
  private suspend fun sendImports(target: SyncTarget) {
    val computer = target.computer
    val backups = target.backups ?: return
    val files = importFiles ?: return
    for (pending in cache.imports(computer)) {
      if (cache.computer() != computer) return
      val bytes = files.read(pending.file)
      if (bytes != null) {
        try {
          backups.importFull(bytes, ImportMode.MERGE)
        } catch (e: ApiFailure) {
          // A file the computer refuses would be refused again: dropped, the rest goes on.
          if (e is DesktopUnreachableException || e.code != ApiErrorCode.BAD_REQUEST) throw e
          log("An imported backup was refused by the computer", e)
        }
      }
      withContext(NonCancellable) {
        cache.importSent(pending)
        files.delete(pending.file)
      }
    }
  }

  private suspend fun all(target: SyncTarget, status: JobStatus): List<Job> {
    val all = mutableListOf<Job>()
    var after: String? = null
    do {
      if (cache.computer() != target.computer) return all
      val page = target.jobs.listJobs(status, JobFilter(), JobQueryParams.MAX_LIMIT, after)
      all += page.jobs
      after = page.nextPageToken
    } while (after != null)
    return all
  }

  private suspend fun readDescriptions(target: SyncTarget) {
    val computer = target.computer
    for (id in cache.withoutDescription(computer, READ_AHEAD, DESCRIPTIONS)) {
      if (!connected.value || cache.computer() != computer) return
      val job = target.jobs.getJob(id)
      if (cache.computer() != computer) return
      job?.let { cache.storeJobs(computer, listOf(it)) }
    }
  }

  /**
   * Reads the full review of each scored job whose kept one is missing or shows another score. A
   * scored job's review is already stored on the computer, so asking for it queues no AI work.
   */
  private suspend fun readReviews(target: SyncTarget) {
    val computer = target.computer
    val reviews = target.ats ?: return
    for (status in READ_AHEAD) {
      for (job in cache.page(computer, status, JobFilter(), REVIEWS, null).jobs) {
        val score = job.ats ?: continue
        if (job.id < 0) continue
        val key = "${PhoneCache.REVIEWS}${job.id}"
        if (cache.keptFor(computer, key, AtsStatus.serializer())?.review?.summary == score) continue
        if (!connected.value || cache.computer() != computer) return
        val answer = reviews.requestReview(job.id)
        // The user may have switched to another computer meanwhile.
        if (cache.computer() != computer) return
        if (answer.state == AtsState.READY) {
          cache.keepFor(computer, key, AtsStatus.serializer(), answer)
        }
      }
    }
  }

  private companion object {
    val TABS =
      listOf(
        JobStatus.NEW,
        JobStatus.APPLIED,
        JobStatus.ARCHIVED,
        JobStatus.EXCLUDED_BY_ADVANCED_MATCHING,
      )

    /** Descriptions read ahead for offline reading. */
    val READ_AHEAD = listOf(JobStatus.NEW, JobStatus.APPLIED)
    const val DESCRIPTIONS = 300

    /** Newest jobs per tab whose reviews are read ahead. */
    const val REVIEWS = 300

    /** A sync this recent is fresh enough for [requestSync]. */
    const val FRESH_MS = 60_000L
  }
}
