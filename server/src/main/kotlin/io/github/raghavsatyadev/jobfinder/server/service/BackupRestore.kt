package io.github.raghavsatyadev.jobfinder.server.service

import androidx.room3.withWriteTransaction
import io.github.raghavsatyadev.jobfinder.server.db.AiUsageDailyEntity
import io.github.raghavsatyadev.jobfinder.server.db.AtsReviewEntity
import io.github.raghavsatyadev.jobfinder.server.db.CompanyRatingsEntity
import io.github.raghavsatyadev.jobfinder.server.db.CompanySalaryEntity
import io.github.raghavsatyadev.jobfinder.server.db.FormAnswerEntity
import io.github.raghavsatyadev.jobfinder.server.db.JobEntity
import io.github.raghavsatyadev.jobfinder.server.db.LinkEntity
import io.github.raghavsatyadev.jobfinder.server.db.NoteEntity
import io.github.raghavsatyadev.jobfinder.shared.backup.FullBackup
import io.github.raghavsatyadev.jobfinder.shared.model.BackupAiUsage
import io.github.raghavsatyadev.jobfinder.shared.model.BackupAtsReview
import io.github.raghavsatyadev.jobfinder.shared.model.BackupCompanyRatings
import io.github.raghavsatyadev.jobfinder.shared.model.BackupCompanySalary
import io.github.raghavsatyadev.jobfinder.shared.model.BackupFormAnswer
import io.github.raghavsatyadev.jobfinder.shared.model.BackupJob
import io.github.raghavsatyadev.jobfinder.shared.model.BackupLink
import io.github.raghavsatyadev.jobfinder.shared.model.BackupNote
import io.github.raghavsatyadev.jobfinder.shared.model.ImportSummary
import io.github.raghavsatyadev.jobfinder.shared.model.SettingsPart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

private val REPLACE_SETTINGS_PARTS =
  setOf(
    SettingsPart.MATCHING,
    SettingsPart.SCANNER,
    SettingsPart.RESUME,
    SettingsPart.AI,
    SettingsPart.PROMPTS,
    SettingsPart.DETAIL_LAYOUT,
  )

/**
 * Replaces the database and settings with [backup]. Applies settings (including the resume) before
 * the transaction so restored reviews are not dropped, and rolls settings back to their pre-restore
 * values if the database transaction throws.
 */
internal suspend fun BackupService.replaceBackup(backup: FullBackup): ImportSummary {
  val savedBefore = write(BackupService.BEFORE_PREFIX, full())
  val data = backup.data
  val siteIds = siteMap(data)
  val previousSettings = settingsBackup(REPLACE_SETTINGS_PARTS)
  val previousReviews = db.atsReviewsDao().listAll()
  val notes = mutableListOf<Pair<Long, BackupNote>>()
  var jobs = 0
  var applied: Set<SettingsPart> = emptySet()
  try {
    // The resume first: a different one would drop the reviews put back below.
    applied = applySettings(backup.settings.only(REPLACE_SETTINGS_PARTS))
    db.withWriteTransaction<Unit> {
      db.notesDao().deleteAll()
      db.atsReviewsDao().deleteAll()
      // Kept by job id: the restored jobs may reuse ids, so old translations would show on them.
      db.translationsDao().deleteAll()
      db.jobsDao().deleteAll()
      db.linksDao().deleteAll()
      db.insightsDao().deleteRatings()
      db.insightsDao().deleteSalaries()
      db.aiUsageDao().deleteAll()
      val links = data.links.mapNotNull { l -> siteIds[l.siteId]?.let { l.toEntity(l.id, it) } }
      db.linksDao().insertAll(links)
      val linkIds = links.map { it.id }.toSet()
      val kept =
        data.jobs.mapNotNull { j ->
          siteIds[j.siteId]?.let { j.toEntity(j.id, it, j.linkId?.takeIf { l -> l in linkIds }) }
        }
      db.jobsDao().insertAll(kept)
      jobs = kept.size
      val jobIds = kept.map { it.id }.toSet()
      for (note in data.notes) {
        if (note.jobId !in jobIds) continue
        db
          .notesDao()
          .insert(
            NoteEntity(
              id = note.id,
              jobId = note.jobId,
              text = note.text,
              createdAt = note.createdAt,
            )
          )
        notes += note.id to note
      }
      db
        .atsReviewsDao()
        .insertAll(data.atsReviews.filter { it.jobId in jobIds }.map { it.toEntity(it.jobId) })
      data.companyRatings.forEach { db.insightsDao().upsertRatings(it.toEntity()) }
      data.companySalaries.forEach { db.insightsDao().upsertSalary(it.toEntity()) }
      db.aiUsageDao().insertAll(data.aiUsage.map { it.toEntity() })
      // A backup without answers (the phone's) keeps the ones here, unlinked from replaced jobs.
      if (data.formAnswers.isNotEmpty()) {
        db.formAnswersDao().deleteAll()
        db
          .formAnswersDao()
          .insertAll(data.formAnswers.map { it.toEntity(it.jobId?.takeIf { j -> j in jobIds }) })
      }
    }
  } catch (e: Throwable) {
    withContext(NonCancellable) {
      suspend fun rollback(step: suspend () -> Unit) {
        try {
          step()
        } catch (rollbackError: Throwable) {
          e.addSuppressed(rollbackError)
        }
      }
      for (part in REPLACE_SETTINGS_PARTS) {
        rollback { applySettings(previousSettings.only(setOf(part))) }
      }
      if (previousSettings.resume == null) rollback { db.resumeDao().delete() }
      if (previousSettings.resumeProfile == null) rollback { db.resumeProfileDao().deleteAll() }
      if (previousReviews.isNotEmpty()) {
        rollback { db.atsReviewsDao().insertAll(previousReviews) }
      }
    }
    throw e
  }
  restoreFiles(notes, backup.files)
  return ImportSummary(
    searchesAdded = data.links.size,
    jobsAdded = jobs,
    notesAdded = notes.size,
    settings = applied.toList(),
    replaced = true,
    savedBefore = savedBefore.toString(),
  )
}

internal fun LinkEntity.toBackup() =
  BackupLink(id, url, title, siteId, createdAt, scrapeFailureCount, lastScrapedAt)

internal fun BackupLink.toEntity(id: Long, siteId: Long) =
  LinkEntity(id, url, title, siteId, createdAt, scrapeFailureCount, lastScrapedAt)

internal fun JobEntity.toBackup() =
  BackupJob(
    id,
    externalId,
    externalUrl,
    siteId,
    linkId,
    title,
    companyName,
    companyLogo,
    location,
    salary,
    jobType,
    tags,
    description,
    status,
    labels,
    excludeReason,
    createdAt,
    updatedAt,
  )

internal fun BackupJob.toEntity(id: Long, siteId: Long, linkId: Long?) =
  JobEntity(
    id,
    externalId,
    externalUrl,
    siteId,
    linkId,
    title,
    companyName,
    companyLogo,
    location,
    salary,
    jobType,
    tags,
    description,
    status,
    labels,
    excludeReason,
    createdAt,
    updatedAt,
  )

internal fun AtsReviewEntity.toBackup() =
  BackupAtsReview(jobId, resumeHash, overall, atsMatch, shortlisted, failed, review, createdAt)

internal fun BackupAtsReview.toEntity(jobId: Long) =
  AtsReviewEntity(jobId, resumeHash, overall, atsMatch, shortlisted, failed, review, createdAt)

internal fun CompanyRatingsEntity.toBackup() =
  BackupCompanyRatings(companyKey, ratings, ambitionBoxSlug, failed, fetchedAt)

internal fun BackupCompanyRatings.toEntity() =
  CompanyRatingsEntity(companyKey, ratings, ambitionBoxSlug, failed, fetchedAt)

internal fun CompanySalaryEntity.toBackup() =
  BackupCompanySalary(companyKey, titleKey, salary, fetchedAt)

internal fun BackupCompanySalary.toEntity() =
  CompanySalaryEntity(companyKey, titleKey, salary, fetchedAt)

internal fun AiUsageDailyEntity.toBackup() =
  BackupAiUsage(usageDate, inputTokens, outputTokens, updatedAt)

internal fun BackupAiUsage.toEntity() =
  AiUsageDailyEntity(date, inputTokens, outputTokens, updatedAt)

internal fun FormAnswerEntity.toBackup() =
  BackupFormAnswer(
    jobId,
    site,
    url,
    label,
    name,
    elementId,
    placeholder,
    ariaLabel,
    inputType,
    questionKey,
    value,
    createdAt,
    updatedAt,
  )

internal fun BackupFormAnswer.toEntity(jobId: Long?) =
  FormAnswerEntity(
    jobId = jobId,
    site = site,
    url = url,
    label = label,
    name = name,
    elementId = elementId,
    placeholder = placeholder,
    ariaLabel = ariaLabel,
    inputType = inputType,
    questionKey = questionKey,
    value = value,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )
