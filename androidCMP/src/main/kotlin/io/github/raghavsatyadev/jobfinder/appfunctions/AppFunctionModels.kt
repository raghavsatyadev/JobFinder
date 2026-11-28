package io.github.raghavsatyadev.jobfinder.appfunctions

import android.net.Uri
import androidx.appfunctions.AppFunctionSerializable
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import java.time.Instant

/** A job posting that JobFinder found on a job site, without its full description. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class JobSummary(
  /** The JobFinder ID of the job. Pass it to functions that change a job. */
  val jobId: Long,
  /** The job title, as the job site shows it. */
  val title: String,
  /** The name of the hiring company. */
  val companyName: String,
  /** Where the job is based, or null when the job site does not say. */
  val location: String?,
  /** The salary text from the job site, or null when it does not say. */
  val salary: String?,
  /**
   * How well the user's resume matches the job, from 0 to 10 (higher is better), or null when the
   * job has not been scored yet.
   */
  val matchScore: Double?,
  /**
   * Where the job is in the user's search: "new" (not acted on yet), "applied", "archived",
   * "filtered_out" (hidden by the user's filters) or "processing" (still being read).
   */
  val status: String,
  /** True when the user starred the job to come back to it. */
  val starred: Boolean,
  /** The web address of the job posting on the job site. */
  val postingUrl: Uri,
  /** When JobFinder found the job. */
  val foundAt: Instant,
)

/** What happened when JobFinder was asked to check every saved job search for new jobs. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class RefreshResult(
  /** True when a new check of every saved job search started now. */
  val started: Boolean,
  /** True when a check is already running, so no new one started. */
  val alreadyRunning: Boolean,
  /**
   * When the next check may start, or null when it may start now. Checks are limited to one every 4
   * hours so job sites do not block the user.
   */
  val nextAllowedAt: Instant?,
  /** When the last finished check ended, or null when none has finished yet. */
  val lastFinishedAt: Instant?,
  /** How many new jobs the last finished check found. */
  val lastNewJobs: Int,
)

internal fun Job.toSummary(): JobSummary =
  JobSummary(
    jobId = id,
    title = title,
    companyName = companyName,
    location = location,
    salary = salary,
    matchScore = ats?.overall,
    status = status.agentName,
    starred = starred,
    postingUrl = Uri.parse(externalUrl),
    foundAt = Instant.ofEpochMilli(createdAt),
  )

private val JobStatus.agentName: String
  get() =
    when (this) {
      JobStatus.NEW -> "new"
      JobStatus.APPLIED -> "applied"
      JobStatus.ARCHIVED -> "archived"
      JobStatus.DELETED -> "deleted"
      JobStatus.PROCESSING -> "processing"
      JobStatus.EXCLUDED_BY_ADVANCED_MATCHING -> "filtered_out"
    }
