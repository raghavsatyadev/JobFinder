package io.github.raghavsatyadev.jobfinder.cache

import io.github.raghavsatyadev.jobfinder.shared.api.CreateLinkResponse
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.AdvancedMatchingConfig
import io.github.raghavsatyadev.jobfinder.shared.model.AiPrompt
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.AtsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.DetailLayout
import io.github.raghavsatyadev.jobfinder.shared.model.GhostStatus
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsState
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.Link
import io.github.raghavsatyadev.jobfinder.shared.model.Note
import io.github.raghavsatyadev.jobfinder.shared.model.PromptEdit
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.model.PromptTrial
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.shared.model.ServerSettings
import io.github.raghavsatyadev.jobfinder.shared.model.Site
import io.github.raghavsatyadev.jobfinder.shared.model.TipsState
import io.github.raghavsatyadev.jobfinder.shared.model.TipsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.TranslationState
import io.github.raghavsatyadev.jobfinder.shared.model.TranslationStatus
import io.github.raghavsatyadev.jobfinder.shared.remote.DesktopUnreachableException
import io.github.raghavsatyadev.jobfinder.shared.repository.AiPromptsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.GhostRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.InsightsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.LinksRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.MatchingRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.NotesRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ScanRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SettingsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SitesRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.TipsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.TranslationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable

/** Saved searches; the list is kept, changes need the computer. */
class OfflineLinksRepository(private val remote: LinksRepository, private val cache: PhoneCache) :
  LinksRepository {
  override suspend fun listLinks(): List<Link> =
    cache.answer(PhoneCache.LINKS, LINK_LIST) { remote.listLinks() }

  override suspend fun getLink(id: Long): Link? =
    cache.kept(PhoneCache.LINKS, LINK_LIST)?.firstOrNull { it.id == id }
      ?: cache.busyWith { remote.getLink(id) }

  override suspend fun updateLink(id: Long, title: String, url: String): Link? =
    remote.updateLink(id, title, url).also { cache.drop(PhoneCache.LINKS) }

  override suspend fun deleteLink(id: Long) {
    remote.deleteLink(id)
    cache.drop(PhoneCache.LINKS)
  }

  private companion object {
    val LINK_LIST = ListSerializer(Link.serializer())
  }
}

class OfflineSitesRepository(private val remote: SitesRepository, private val cache: PhoneCache) :
  SitesRepository {
  override suspend fun listSites(): List<Site> =
    cache.answer(PhoneCache.SITES, ListSerializer(Site.serializer())) { remote.listSites() }
}

/** Notes are kept to read offline; writing one needs the computer. */
class OfflineNotesRepository(private val remote: NotesRepository, private val cache: PhoneCache) :
  NotesRepository {
  override suspend fun listNotes(jobId: Long): List<Note> =
    cache.answer("${PhoneCache.NOTES}$jobId", ListSerializer(Note.serializer())) {
      remote.listNotes(jobId)
    }

  override suspend fun createNote(jobId: Long, text: String, files: List<String>): Note =
    remote.createNote(jobId, text, files).also { cache.drop("${PhoneCache.NOTES}$jobId") }

  override suspend fun updateNote(id: Long, text: String): Note? =
    remote.updateNote(id, text).also { dropNotes(it) }

  override suspend fun addFileToNote(id: Long, file: String): Note? =
    remote.addFileToNote(id, file).also { dropNotes(it) }

  override suspend fun deleteNote(id: Long) {
    remote.deleteNote(id)
    cache.dropAll(PhoneCache.NOTES)
  }

  private suspend fun dropNotes(note: Note?) {
    if (note != null) cache.drop("${PhoneCache.NOTES}${note.jobId}")
    else cache.dropAll(PhoneCache.NOTES)
  }
}

class OfflineMatchingRepository(
  private val remote: MatchingRepository,
  private val cache: PhoneCache,
  /** Serializes online writes with [PhoneSync.sendEdits] for the same key. */
  private val editLocks: KeyedMutex = KeyedMutex(),
  /** Captures the active computer and an endpoint-bound repository for a single write. */
  private val target: () -> Pair<String, MatchingRepository>? = {
    cache.computer()?.let { it to remote }
  },
  private val scope: CoroutineScope? = null,
) : MatchingRepository {
  override suspend fun getConfig(): AdvancedMatchingConfig =
    cache.queuedEdit(PhoneCache.MATCHING, CONFIG)
      ?: cache.answer(PhoneCache.MATCHING, CONFIG) { remote.getConfig() }

  /** Offline the change is kept on the phone and sent once the computer is back. */
  override suspend fun updateConfig(config: AdvancedMatchingConfig): AdvancedMatchingConfig {
    val (computer, boundRemote) = target() ?: return remote.updateConfig(config)
    val write: suspend () -> AdvancedMatchingConfig = {
      editLocks.withLock("$computer:${PhoneCache.MATCHING}") {
        var saved: AdvancedMatchingConfig? = null
        if (cache.online() && cache.computer() == computer) {
          try {
            val updated = boundRemote.updateConfig(config)
            withContext(NonCancellable) {
              cache.keepFor(computer, PhoneCache.MATCHING, CONFIG, updated)
              cache.dropEditFor(computer, PhoneCache.MATCHING)
            }
            saved = updated
          } catch (_: DesktopUnreachableException) {
            // Kept for later below.
          }
        }
        saved
          ?: withContext(NonCancellable) {
            cache.keepFor(computer, PhoneCache.MATCHING, CONFIG, config)
            cache.queueEditFor(computer, PhoneCache.MATCHING, CONFIG, config)
            config
          }
      }
    }
    return if (scope != null) scope.async { write() }.await() else write()
  }

  private companion object {
    val CONFIG = AdvancedMatchingConfig.serializer()
  }
}

/**
 * The AI instructions from the phone's copy, with the edits made offline on top; offline an edit is
 * kept on the phone and sent once the computer is back.
 */
class OfflineAiPromptsRepository(
  private val remote: AiPromptsRepository,
  private val cache: PhoneCache,
  /** Serializes online writes with [PhoneSync.sendEdits] for the same prompt key. */
  private val editLocks: KeyedMutex = KeyedMutex(),
  /** Captures the active computer and an endpoint-bound repository for a single write. */
  private val target: () -> Pair<String, AiPromptsRepository>? = {
    cache.computer()?.let { it to remote }
  },
  private val scope: CoroutineScope? = null,
) : AiPromptsRepository {
  override suspend fun listPrompts(): List<AiPrompt> =
    cache.answer(PhoneCache.PROMPTS, PROMPTS) { remote.listPrompts() }.map { it.withQueuedEdit() }

  override suspend fun savePrompt(id: PromptId, text: String): AiPrompt = write(id, text)

  override suspend fun resetPrompt(id: PromptId): AiPrompt = write(id, null)

  /** Needs the computer: its AI runs it. */
  override suspend fun tryPrompt(id: PromptId, text: String): PromptTrial =
    remote.tryPrompt(id, text)

  /** Saves [text], or resets with `null`. */
  private suspend fun write(id: PromptId, text: String?): AiPrompt {
    val bound = target()
    if (bound == null) {
      return if (text == null) remote.resetPrompt(id) else remote.savePrompt(id, text)
    }
    val (computer, boundRemote) = bound
    val editKey = PhoneCache.promptEdit(id)
    val run: suspend () -> AiPrompt = {
      editLocks.withLock("$computer:$editKey") {
        var saved: AiPrompt? = null
        if (cache.online() && cache.computer() == computer) {
          try {
            val updated =
              if (text == null) boundRemote.resetPrompt(id) else boundRemote.savePrompt(id, text)
            withContext(NonCancellable) {
              keepPromptFor(computer, updated)
              cache.dropEditFor(computer, editKey)
            }
            saved = updated
          } catch (_: DesktopUnreachableException) {
            // Kept for later below.
          }
        }
        saved
          ?: withContext(NonCancellable) {
            val kept =
              cache.keptFor(computer, PhoneCache.PROMPTS, PROMPTS)?.firstOrNull { it.id == id }
                ?: throw DesktopUnreachableException(
                  IllegalStateException("No AI instructions kept")
                )
            val local = kept.copy(text = text ?: kept.defaultText)
            keepPromptFor(computer, local)
            cache.queueEditFor(computer, editKey, PromptEdit.serializer(), PromptEdit(text))
            local
          }
      }
    }
    return if (scope != null) scope.async { run() }.await() else run()
  }

  private suspend fun keepPromptFor(computer: String, prompt: AiPrompt) {
    val kept = cache.keptFor(computer, PhoneCache.PROMPTS, PROMPTS) ?: return
    cache.keepFor(
      computer,
      PhoneCache.PROMPTS,
      PROMPTS,
      kept.map { if (it.id == prompt.id) prompt else it },
    )
  }

  private suspend fun AiPrompt.withQueuedEdit(): AiPrompt =
    cache.queuedEdit(PhoneCache.promptEdit(id), PromptEdit.serializer())?.let {
      copy(text = it.text ?: defaultText)
    } ?: this

  private companion object {
    val PROMPTS = ListSerializer(AiPrompt.serializer())
  }
}

class OfflineSettingsRepository(
  private val remote: SettingsRepository,
  private val cache: PhoneCache,
) : SettingsRepository {
  override suspend fun getScannerSettings(): ScannerSettings =
    cache.answer(PhoneCache.SCANNER, ScannerSettings.serializer()) { remote.getScannerSettings() }

  override suspend fun updateScannerSettings(settings: ScannerSettings): ScannerSettings =
    remote.updateScannerSettings(settings).also {
      cache.keep(PhoneCache.SCANNER, ScannerSettings.serializer(), it)
    }

  override suspend fun getServerSettings(): ServerSettings =
    cache.answer(PhoneCache.SERVER, ServerSettings.serializer()) { remote.getServerSettings() }

  override suspend fun updateServerSettings(settings: ServerSettings): ServerSettings =
    remote.updateServerSettings(settings).also {
      cache.keep(PhoneCache.SERVER, ServerSettings.serializer(), it)
    }

  override suspend fun getDetailLayout(): DetailLayout =
    cache.answer(PhoneCache.DETAIL_LAYOUT, DetailLayout.serializer()) { remote.getDetailLayout() }

  override suspend fun updateDetailLayout(layout: DetailLayout): DetailLayout =
    remote.updateDetailLayout(layout).also {
      cache.keep(PhoneCache.DETAIL_LAYOUT, DetailLayout.serializer(), it)
    }
}

/** The resume and finished reviews are kept; a review still to do needs the computer. */
class OfflineAtsRepository(private val remote: AtsRepository, private val cache: PhoneCache) :
  AtsRepository {
  override suspend fun getResume(): ResumeInfo? =
    cache.answer(PhoneCache.RESUME, ResumeInfo.serializer().nullable) { remote.getResume() }

  override suspend fun uploadResume(fileName: String, bytes: ByteArray): ResumeInfo =
    remote.uploadResume(fileName, bytes).also {
      cache.keep(PhoneCache.RESUME, ResumeInfo.serializer().nullable, it)
      cache.dropAll(PhoneCache.REVIEWS)
    }

  override suspend fun deleteResume() {
    remote.deleteResume()
    cache.keep(PhoneCache.RESUME, ResumeInfo.serializer().nullable, null)
    cache.dropAll(PhoneCache.REVIEWS)
  }

  override suspend fun requestReview(jobId: Long, anyway: Boolean): AtsStatus {
    // An imported job the computer doesn't have yet: only the review from the backup.
    if (jobId < 0) {
      return cache.kept("${PhoneCache.REVIEWS}$jobId", AtsStatus.serializer())
        ?: AtsStatus(AtsState.QUEUED)
    }
    val status =
      cache.answerIf(
        "${PhoneCache.REVIEWS}$jobId",
        AtsStatus.serializer(),
        { it.state == AtsState.READY },
      ) {
        remote.requestReview(jobId, anyway)
      }
    val score = status.review?.summary
    if (score != null) cache.computer()?.let { cache.setScore(it, jobId, score) }
    return status
  }
}

/** Company ratings and salaries already read are kept. */
class OfflineInsightsRepository(
  private val remote: InsightsRepository,
  private val cache: PhoneCache,
) : InsightsRepository {
  override suspend fun requestInsights(jobId: Long, retry: Boolean): InsightsStatus {
    val key = "${PhoneCache.INSIGHTS}$jobId"
    // An imported job the computer doesn't have yet: only what the backup had.
    if (jobId < 0) {
      return cache.kept(key, InsightsStatus.serializer())
        ?: InsightsStatus(InsightsState.UNAVAILABLE)
    }
    // Trying again asks the computer, not the copy.
    if (retry) cache.drop(key)
    return cache.answerIf(key, InsightsStatus.serializer(), { it.state == InsightsState.READY }) {
      remote.requestInsights(jobId, retry)
    }
  }
}

class OfflineTipsRepository(private val remote: TipsRepository, private val cache: PhoneCache) :
  TipsRepository {
  override suspend fun requestTips(jobId: Long, write: Boolean): TipsStatus {
    val key = "${PhoneCache.TIPS}$jobId"
    if (jobId < 0)
      return cache.kept(key, TipsStatus.serializer()) ?: TipsStatus(TipsState.UNAVAILABLE)
    if (write) cache.drop(key)
    return cache.answerIf(key, TipsStatus.serializer(), { it.state == TipsState.READY }) {
      remote.requestTips(jobId, write)
    }
  }
}

class OfflineTranslationRepository(
  private val remote: TranslationRepository,
  private val cache: PhoneCache,
) : TranslationRepository {
  override suspend fun requestTranslation(jobId: Long, retry: Boolean): TranslationStatus {
    val key = "${PhoneCache.TRANSLATION}$jobId"
    if (jobId < 0) {
      return cache.kept(key, TranslationStatus.serializer())
        ?: TranslationStatus(TranslationState.UNAVAILABLE)
    }
    if (retry) cache.drop(key)
    return cache.answerIf(key, TranslationStatus.serializer(), { it.state.kept }) {
      remote.requestTranslation(jobId, retry)
    }
  }

  /** A translation, or knowing none is needed, holds until the job changes. */
  private val TranslationState.kept: Boolean
    get() = this == TranslationState.READY || this == TranslationState.SAME
}

class OfflineGhostRepository(private val remote: GhostRepository, private val cache: PhoneCache) :
  GhostRepository {
  override suspend fun requestGhostCheck(jobId: Long, retry: Boolean): GhostStatus {
    val key = "${PhoneCache.GHOST}$jobId"
    if (jobId < 0) {
      return cache.kept(key, GhostStatus.serializer()) ?: GhostStatus(InsightsState.UNAVAILABLE)
    }
    if (retry) cache.drop(key)
    return cache.answerIf(key, GhostStatus.serializer(), { it.state == InsightsState.READY }) {
      remote.requestGhostCheck(jobId, retry)
    }
  }
}

/**
 * The computer's scans and events. Each event first drops what it says changed from the copy; after
 * each sync comes a quiet [ServerEvent.NewJobs] with no ids, so open lists reload, and
 * [ServerEvent.CopyRefreshed] when something shown from the copy had changed.
 */
class SyncedScanRepository(
  private val remote: ScanRepository,
  sync: PhoneSync,
  private val cache: PhoneCache,
) : ScanRepository by remote {
  override val events: Flow<ServerEvent> =
    merge(
      remote.events.onEach { cache.forget(it) },
      sync.synced,
      cache.refreshed.map { ServerEvent.CopyRefreshed },
    )

  override suspend fun createLink(
    title: String,
    url: String,
    force: Boolean,
    siteName: String?,
  ): CreateLinkResponse =
    remote.createLink(title, url, force, siteName).also { cache.drop(PhoneCache.LINKS) }

  override suspend fun scanJob(jobId: Long): Job =
    remote.scanJob(jobId).also { job -> cache.computer()?.let { cache.storeJobs(it, listOf(job)) } }
}
