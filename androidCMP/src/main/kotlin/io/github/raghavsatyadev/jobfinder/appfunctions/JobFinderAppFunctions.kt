package io.github.raghavsatyadev.jobfinder.appfunctions

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobSort
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.remote.DesktopUnreachableException
import io.github.raghavsatyadev.jobfinder.shared.remote.NotPairedException
import io.github.raghavsatyadev.jobfinder.shared.repository.JobsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ScanRepository
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject

/**
 * The JobFinder actions that Android system agents such as Gemini can run without opening the app.
 * Each one is a thin wrapper over the shared repositories the jobs screen uses, so it reads and
 * changes the same jobs (on the paired computer, or the phone's offline copy).
 */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
  serviceName = "JobFinderAppFunctionService",
  appFunctionXmlFileName = "jobfinder_app_function_service",
)
abstract class JobFinderAppFunctions : AppFunctionService() {
  private val jobs: JobsRepository by inject()
  private val scan: ScanRepository by inject()

  /**
   * Lists the user's best-matching new jobs, highest match score first. Only jobs the user has not
   * acted on yet and that have a match score are included.
   *
   * @param limit How many jobs to return, from 1 to 20. 0 returns 5.
   * @return The jobs, best match first; empty when no new job has a match score yet.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun listTopJobMatches(limit: Int = 0): List<JobSummary> = call {
    jobs
      .listJobs(JobStatus.NEW, JobFilter(sort = JobSort.ATS), limit = PAGE)
      .jobs
      .filter { it.ats != null }
      .take(clampLimit(limit))
      .map { it.toSummary() }
  }

  /**
   * Lists the jobs the user has not acted on yet, most recently found first.
   *
   * @param foundAfter Only jobs found after this time, such as the time of the last check for new
   *   jobs. Null returns the newest jobs of any age.
   * @param limit How many jobs to return, from 1 to 20. 0 returns 10.
   * @return The jobs, most recently found first; empty when there are none.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun listNewJobs(foundAfter: Instant? = null, limit: Int = 0): List<JobSummary> = call {
    val after = foundAfter?.toEpochMilli() ?: Long.MIN_VALUE
    jobs
      .listJobs(JobStatus.NEW, JobFilter(sort = JobSort.LATEST), limit = PAGE)
      .jobs
      .filter { it.createdAt > after }
      .sortedByDescending { it.createdAt }
      .take(clampLimit(limit, default = 10))
      .map { it.toSummary() }
  }

  /**
   * Marks a job as applied, which moves it from the user's new jobs to their applied jobs.
   *
   * @param jobId The JobFinder ID of the job, from a job returned by another function.
   * @return The job after the change.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun markJobApplied(jobId: Long): JobSummary = call {
    requireJob(jobId)
    jobs.updateStatus(jobId, JobStatus.APPLIED)
    requireJob(jobId).toSummary()
  }

  /**
   * Stars or unstars a job. Starred jobs are kept in the user's Starred list to come back to.
   *
   * @param jobId The JobFinder ID of the job, from a job returned by another function.
   * @param starred True to star the job, false to remove its star.
   * @return The job after the change.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun setJobStarred(jobId: Long, starred: Boolean): JobSummary = call {
    val job = requireJob(jobId)
    val updated = jobs.updateLabels(jobId, job.labelsStarred(starred)) ?: throw notFound(jobId)
    updated.toSummary()
  }

  /**
   * Starts a check of every saved job search for new jobs. It runs in the background on the user's
   * computer and can take several minutes. Checks are limited to one every 4 hours so job sites do
   * not block the user, and only one runs at a time.
   *
   * @return Whether a check started and, if not, why and when the next one may start.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun refreshJobs(): RefreshResult = call {
    val started = scan.startScanAll()
    val state = scan.state.value
    val now = System.currentTimeMillis()
    RefreshResult(
      started = started,
      alreadyRunning = !started && state.scanning,
      nextAllowedAt = state.refreshAllowedAt?.takeIf { it > now }?.let(Instant::ofEpochMilli),
      lastFinishedAt = state.lastFinishedAt?.let(Instant::ofEpochMilli),
      lastNewJobs = state.lastNewJobs,
    )
  }

  private suspend fun requireJob(jobId: Long): Job {
    if (jobId <= 0) throw AppFunctionInvalidArgumentException("jobId must be a positive job ID.")
    return jobs.getJob(jobId)?.takeIf { it.status != JobStatus.DELETED } ?: throw notFound(jobId)
  }

  private fun notFound(jobId: Long) =
    AppFunctionElementNotFoundException("No job with ID $jobId in JobFinder.")

  /**
   * Runs [block] off the main thread and turns every failure into an [AppFunctionException] with a
   * plain message, so the agent can tell the user what went wrong.
   */
  private suspend fun <T> call(block: suspend () -> T): T =
    withContext(Dispatchers.IO) {
      try {
        block()
      } catch (e: CancellationException) {
        throw e
      } catch (e: AppFunctionException) {
        throw e
      } catch (e: NotPairedException) {
        throw AppFunctionAppUnknownException(
          "JobFinder is not paired with a computer yet. Open JobFinder to pair it."
        )
      } catch (e: DesktopUnreachableException) {
        throw AppFunctionAppUnknownException(
          "JobFinder can't reach the user's computer. It must be on and on the same Wi-Fi."
        )
      } catch (e: Exception) {
        throw AppFunctionAppUnknownException("JobFinder could not do this: ${e.message}")
      }
    }

  private fun clampLimit(limit: Int, default: Int = 5): Int =
    if (limit <= 0) default else limit.coerceAtMost(MAX_LIMIT)

  private companion object {
    const val MAX_LIMIT = 20

    /** Enough jobs to fill [MAX_LIMIT] after dropping unscored or older ones. */
    const val PAGE = 50
  }
}
