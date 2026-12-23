package io.github.raghavsatyadev.jobfinder.cache

import io.github.raghavsatyadev.jobfinder.shared.api.ApiJson
import io.github.raghavsatyadev.jobfinder.shared.model.Job

/**
 * A job imported from an offline backup: [job] has its assigned negative id, [backupId] its id in
 * the backup.
 */
data class ImportedJob(val job: Job, val backupId: Long)

/**
 * Keeps [jobs] from an imported backup under unused negative ids, skipping those the computer's
 * copy already has (by their id on the job board), and records [file] to send to the computer. A
 * job imported before is refreshed under its id (keeping its status and labels), so importing again
 * brings what an older app left out. Returns the jobs kept, paired with their original backup ids.
 */
suspend fun PhoneCache.keepImport(
  computer: String,
  file: String,
  jobs: List<Job>,
): List<ImportedJob> {
  val existing = dao.allJobs(computer).map { ApiJson.decodeFromString(Job.serializer(), it) }
  val known = existing.associateBy { it.externalId }
  val usedIds = existing.mapTo(mutableSetOf()) { it.id }
  var nextNegativeId = (usedIds.minOrNull()?.coerceAtMost(0L) ?: 0L) - 1L
  val seen = mutableSetOf<String>()
  val added = jobs.mapNotNull { job ->
    if (!seen.add(job.externalId)) return@mapNotNull null
    val kept = known[job.externalId]
    when {
      kept == null -> {
        val preferred = -job.id
        val assignedId =
          if (preferred < 0L && preferred !in usedIds) preferred
          else {
            while (nextNegativeId in usedIds) nextNegativeId--
            nextNegativeId--
          }
        usedIds += assignedId
        ImportedJob(job.copy(id = assignedId), job.id)
      }
      // What the user changed here stays.
      kept.id < 0 ->
        ImportedJob(job.copy(id = kept.id, status = kept.status, labels = kept.labels), job.id)
      else -> null
    }
  }
  storeJobs(computer, added.map { it.job })
  dao.addImport(PendingImport(0, computer, file, added.size, clock()))
  return added
}

suspend fun PhoneCache.imports(computer: String): List<PendingImport> = dao.imports(computer)

/** The ids of the jobs kept from [computer] itself (imported ones left out), by external id. */
suspend fun PhoneCache.computerJobIds(computer: String): Map<String, Long> =
  dao
    .allJobs(computer)
    .map { ApiJson.decodeFromString(Job.serializer(), it) }
    .filter { it.id > 0 }
    .associate { it.externalId to it.id }

/** Every job the copy keeps from [computer], with descriptions; imported ones left out. */
suspend fun PhoneCache.computerJobs(computer: String): List<Job> =
  dao.computerJobs(computer).map { it.toJob() }

/** [pending] reached the computer: its jobs come from the computer from now on. */
suspend fun PhoneCache.importSent(pending: PendingImport) {
  dao.deleteImport(pending.id)
  if (dao.imports(pending.computer).isEmpty()) dao.deleteImportedJobs(pending.computer)
}
