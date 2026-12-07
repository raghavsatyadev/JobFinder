package io.github.raghavsatyadev.jobfinder.cache

import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter

/**
 * The filter as the computer applies it, near enough offline: every search word in the title or the
 * company (no stemming), and any of each chosen list.
 */
fun JobFilter.matches(job: Job): Boolean {
  val words = search?.lowercase()?.split(Regex("\\s+"))?.filter { it.isNotBlank() }.orEmpty()
  val text = "${job.title} ${job.companyName}".lowercase()
  return words.all { it in text } &&
    matchesSource(job.siteId, job.linkId) &&
    (labels.isEmpty() || job.labels.any { it in labels }) &&
    (workModes.isEmpty() || job.workMode?.let { it in workModes } == true) &&
    (applyMethods.isEmpty() || job.applyMethod in applyMethods) &&
    (!starred || job.starred)
}
