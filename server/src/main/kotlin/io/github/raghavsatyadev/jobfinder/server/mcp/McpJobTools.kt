package io.github.raghavsatyadev.jobfinder.server.mcp

import io.github.raghavsatyadev.jobfinder.shared.model.ApplyMethod
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobSort
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.model.WorkMode
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** Read tools for browsing, searching and inspecting stored jobs. */
internal object McpJobTools {
  private const val DEFAULT_LIMIT = 20
  private const val MAX_LIMIT = 50

  private val STATUSES = JobStatus.entries.map { it.wire }
  private val SORTS = JobSort.entries.map { it.wire }
  private val WORK_MODES = WorkMode.entries.map { it.wire }
  private val LABELS = JobLabel.entries.map { it.wire }
  private val APPLY_METHODS = ApplyMethod.entries.map { it.wire }

  fun tools(d: McpDependencies): List<McpTool> = buildList {
    add(
      McpTool(
        "list_jobs",
        "Lists one page of stored jobs without full descriptions (use get_job for a job's full description). Paginated with limit (1–$MAX_LIMIT, default $DEFAULT_LIMIT) and after (nextPageToken from the previous page).",
        McpSchema.obj(*filterSchema()),
        readOnly = true,
      ) {
        pageJobs(d, it, query = null)
      }
    )
    add(
      McpTool(
        "search_jobs",
        "Searches stored jobs by keywords across job title and company name (English stemming). Returns one paginated page without full descriptions (use get_job for the full description).",
        McpSchema.obj(
          "query" to McpSchema.string("Keywords to match against job title and company name."),
          *filterSchema(),
          required = listOf("query"),
        ),
        readOnly = true,
      ) {
        pageJobs(d, it, query = it.str("query"))
      }
    )
    add(
      McpTool(
        "get_job",
        "Gets one job in full, including its full description, ATS score summary, tags, translation (if any) and user notes.",
        McpSchema.obj(
          "id" to McpSchema.integer("Job id from list_jobs or search_jobs."),
          required = listOf("id"),
        ),
        readOnly = true,
      ) {
        jobDetail(d, it.long("id"))
      }
    )
  }

  private fun filterSchema(): Array<Pair<String, JsonObject>> =
    arrayOf(
      "status" to
        McpSchema.string(
          "Job list to read (default \"new\"). Ignored when starred is true.",
          STATUSES,
        ),
      "sort" to
        McpSchema.string(
          "Sort order (default \"latest\"): latest, oldest, ats (highest match first), ats_lowest.",
          SORTS,
        ),
      "starred" to
        McpSchema.boolean(
          "When true, lists starred jobs across new, applied, archived and filtered-out lists."
        ),
      "work_modes" to McpSchema.strings("Filter by work mode: ${WORK_MODES.joinToString(", ")}."),
      "labels" to McpSchema.strings("Filter by label: ${LABELS.joinToString(", ")}."),
      "apply_methods" to
        McpSchema.strings("Filter by apply method: ${APPLY_METHODS.joinToString(", ")}."),
      "search_ids" to
        McpSchema.integers("Filter to specific saved search ids (from list_job_searches)."),
      "limit" to McpSchema.integer("Page size from 1 to $MAX_LIMIT (default $DEFAULT_LIMIT)."),
      "after" to
        McpSchema.string("Cursor from the previous page's nextPageToken to fetch the next page."),
    )

  private suspend fun pageJobs(d: McpDependencies, args: JsonObject, query: String?): JsonObject {
    val limit = args.optInt("limit") ?: DEFAULT_LIMIT
    if (limit !in 1..MAX_LIMIT) {
      throw McpToolError("limit must be between 1 and $MAX_LIMIT.")
    }
    val starred = args.optBool("starred") ?: false
    val status = args.optStr("status")?.let(::parseStatus) ?: JobStatus.NEW
    val sort = args.optStr("sort")?.let(::parseSort) ?: JobSort.LATEST
    val workModes = args.optStrings("work_modes").orEmpty().map(::parseWorkMode)
    val labels = args.optStrings("labels").orEmpty().map(::parseLabel)
    val applyMethods = args.optStrings("apply_methods").orEmpty().map(::parseApplyMethod)
    val linkIds = args.optLongs("search_ids").orEmpty()
    val after = args.optStr("after")?.trim()?.ifEmpty { null }

    val filter =
      JobFilter(
        search = query,
        linkIds = linkIds,
        labels = labels,
        workModes = workModes,
        applyMethods = applyMethods,
        sort = sort,
        starred = starred,
      )
    val page = d.jobs.listJobs(status, filter, limit = limit, after = after)
    val counts = d.jobs.countJobs(filter, status = if (starred) null else status)
    val total = if (starred) JobFilter.STARRED_STATUSES.sumOf { counts[it] } else counts[status]
    val sites = d.sites.listSites().associateBy { it.id }

    return buildJsonObject {
      putJsonArray("jobs") {
        page.jobs.forEach { job ->
          add(
            buildJsonObject {
              putSummary(job, sites[job.siteId]?.name)
            }
          )
        }
      }
      put("count", page.jobs.size)
      put("total", total)
      put("hasMore", page.nextPageToken != null)
      if (page.nextPageToken != null) put("nextPageToken", page.nextPageToken)
    }
  }

  private suspend fun jobDetail(d: McpDependencies, id: Long): JsonObject {
    val job = d.jobs.getJob(id) ?: throw McpToolError("No job $id.")
    val board = d.sites.listSites().firstOrNull { it.id == job.siteId }?.name
    val searchTitle = job.linkId?.let { d.links.getLink(it)?.title }
    val notes = d.notes()?.listNotes(id).orEmpty()

    return buildJsonObject {
      putSummary(job, board)
      if (searchTitle != null) put("searchTitle", searchTitle)
      if (job.tags.isNotEmpty()) {
        putJsonArray("tags") { job.tags.forEach { add(JsonPrimitive(it)) } }
      }
      put("description", job.description)
      job.translation?.let { tr ->
        putJsonObject("translation") {
          put("from", tr.from)
          put("to", tr.to)
          put("title", tr.title)
          if (tr.description != null) put("description", tr.description)
        }
      }
      if (notes.isNotEmpty()) {
        putJsonArray("notes") {
          notes.forEach { n ->
            add(
              buildJsonObject {
                put("id", n.id)
                put("text", n.text)
                put("createdAt", iso(n.createdAt))
              }
            )
          }
        }
      }
    }
  }

  private fun JsonObjectBuilder.putSummary(job: Job, board: String?) {
    put("id", job.id)
    put("title", job.title)
    put("company", job.companyName)
    if (job.location != null) put("location", job.location)
    if (job.salary != null) put("salary", job.salary)
    if (job.workMode != null) put("workMode", job.workMode!!.wire)
    put("applyMethod", job.applyMethod.wire)
    put("status", job.status.wire)
    if (job.labels.isNotEmpty()) {
      putJsonArray("labels") { job.labels.forEach { add(JsonPrimitive(it.wire)) } }
    }
    if (board != null) put("board", board)
    if (job.linkId != null) put("searchId", job.linkId)
    put("url", job.externalUrl)
    job.ats?.let { ats ->
      putJsonObject("ats") {
        put("overall", ats.overall)
        put("atsMatch", ats.atsMatch)
        put("shortlisted", ats.shortlisted)
      }
    }
    job.translation?.title?.let { put("translatedTitle", it) }
    if (job.excludeReason != null) put("excludeReason", job.excludeReason)
    put("createdAt", iso(job.createdAt))
    put("updatedAt", iso(job.updatedAt))
  }

  private fun parseStatus(raw: String): JobStatus =
    JobStatus.entries.firstOrNull { it.wire.equals(raw.trim(), ignoreCase = true) }
      ?: throw McpToolError("Unknown status \"$raw\". Use one of $STATUSES.")

  private fun parseSort(raw: String): JobSort =
    JobSort.fromWireOrNull(raw.trim().lowercase())
      ?: throw McpToolError("Unknown sort \"$raw\". Use one of $SORTS.")

  private fun parseWorkMode(raw: String): WorkMode =
    WorkMode.fromWireOrNull(raw.trim())
      ?: throw McpToolError("Unknown work_mode \"$raw\". Use one of $WORK_MODES.")

  private fun parseLabel(raw: String): JobLabel =
    JobLabel.entries.firstOrNull { it.wire.equals(raw.trim(), ignoreCase = true) }
      ?: throw McpToolError("Unknown label \"$raw\". Use one of $LABELS.")

  private fun parseApplyMethod(raw: String): ApplyMethod =
    ApplyMethod.entries.firstOrNull { it.wire.equals(raw.trim(), ignoreCase = true) }
      ?: throw McpToolError("Unknown apply_method \"$raw\". Use one of $APPLY_METHODS.")
}
