package io.github.raghavsatyadev.jobfinder.server.service.ats

import io.github.raghavsatyadev.jobfinder.server.ai.AiUsageRecorder
import io.github.raghavsatyadev.jobfinder.server.ai.LlmClient
import io.github.raghavsatyadev.jobfinder.server.ai.LlmException
import io.github.raghavsatyadev.jobfinder.server.db.JobsDao
import io.github.raghavsatyadev.jobfinder.server.db.ResumeDao
import io.github.raghavsatyadev.jobfinder.server.db.toModel
import io.github.raghavsatyadev.jobfinder.server.scan.ServerEvents
import io.github.raghavsatyadev.jobfinder.server.service.notFound
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.AiTask
import io.github.raghavsatyadev.jobfinder.shared.model.AtsReview
import io.github.raghavsatyadev.jobfinder.shared.model.GapCategory
import io.github.raghavsatyadev.jobfinder.shared.model.GapScript
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrep
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepStatus
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.KeywordMatch
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import org.slf4j.LoggerFactory

/**
 * On-demand interview talking points and positive gap framing scripts for one job, written by the
 * AI from the resume, job description, and ATS review. Kept in memory per job until the resume
 * changes.
 */
class InterviewPrepService(
  private val resumes: ResumeDao,
  private val jobs: JobsDao,
  private val client: LlmClient,
  private val review: suspend (Long) -> AtsReview?,
  private val events: ServerEvents,
  private val usage: AiUsageRecorder = AiUsageRecorder.NONE,
  private val instructions: suspend () -> String = { INSTRUCTIONS },
  private val clock: () -> Long = System::currentTimeMillis,
) : InterviewPrepRepository {
  private val queue = Channel<Long>(Channel.UNLIMITED)
  private val queued = ConcurrentHashMap.newKeySet<Long>()
  private val plans = ConcurrentHashMap<Long, Pair<String, InterviewPrep?>>()
  private val json = Json { ignoreUnknownKeys = true }

  fun start(scope: CoroutineScope) {
    scope.launch {
      events.events.collect { if (it == ServerEvent.ResumeChanged) plans.clear() }
    }
    scope.launch {
      for (jobId in queue) {
        try {
          write(jobId)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          log.warn("Interview prep for job {} failed: {}", jobId, e.message)
          resumes.get()?.let { plans[jobId] = it.hash to null }
        } finally {
          queued.remove(jobId)
        }
        events.emit(ServerEvent.InterviewPrepReady(jobId))
      }
    }
  }

  override suspend fun requestPrep(jobId: Long, write: Boolean): InterviewPrepStatus {
    jobs.get(jobId) ?: notFound("Job")
    val hash = resumes.get()?.hash
    val stored = plans[jobId]?.takeIf { it.first == hash }
    return when {
      jobId in queued -> InterviewPrepStatus(InterviewPrepState.QUEUED, stored?.second)
      hash == null || review(jobId) == null -> InterviewPrepStatus(InterviewPrepState.NO_REVIEW)
      write -> {
        if (queued.add(jobId)) queue.trySend(jobId)
        InterviewPrepStatus(InterviewPrepState.QUEUED, stored?.second)
      }
      stored == null -> InterviewPrepStatus(InterviewPrepState.NONE)
      stored.second == null -> InterviewPrepStatus(InterviewPrepState.FAILED)
      else -> InterviewPrepStatus(InterviewPrepState.READY, stored.second)
    }
  }

  private suspend fun write(jobId: Long) {
    val resume = resumes.get() ?: return
    val job = jobs.get(jobId)?.toModel() ?: return
    val ats = review(jobId) ?: return
    val completion =
      client.chat(
        task = AiTask.TIPS,
        system = instructions() + "\n\n" + OUTPUT_RULES,
        user = userPrompt(resume.text, job, ats),
        schemaName = SCHEMA_NAME,
        schema = SCHEMA,
        maxTokens = MAX_TOKENS,
      )
    val answer =
      try {
        json.decodeFromString(Answer.serializer(), completion.content)
      } catch (e: Exception) {
        throw LlmException("Unreadable InterviewPrep: ${completion.content.take(200)}", e)
      }
    usage.record(completion.inputTokens, completion.outputTokens)
    val points = answer.talkingPoints.map(String::trim).filter(String::isNotEmpty).take(MAX_POINTS)
    val scripts =
      answer.gapScripts
        .mapNotNull { g ->
          val cat = CATEGORIES[g.category.lowercase()] ?: GapCategory.SKILL
          val gap = g.gap.trim()
          val framing = g.framing.trim()
          if (gap.isEmpty() || framing.isEmpty()) null else GapScript(cat, gap, framing)
        }
        .take(MAX_GAPS)
    val keywords =
      answer.keywordsToWeave.map(String::trim).filter(String::isNotEmpty).distinct().take(MAX_KW)
    if (points.isEmpty() && scripts.isEmpty()) throw LlmException("InterviewPrep was empty")
    plans[jobId] =
      resume.hash to
        InterviewPrep(
          jobId = jobId,
          talkingPoints = points,
          gapScripts = scripts,
          keywordsToWeave = keywords,
          createdAt = clock(),
        )
  }

  @Serializable
  private data class Answer(
    @SerialName("talking_points") val talkingPoints: List<String> = emptyList(),
    @SerialName("gap_scripts") val gapScripts: List<GapScriptAnswer> = emptyList(),
    @SerialName("keywords_to_weave") val keywordsToWeave: List<String> = emptyList(),
  )

  @Serializable
  private data class GapScriptAnswer(val category: String, val gap: String, val framing: String)

  companion object {
    private const val SCHEMA_NAME = "InterviewPrep"
    private const val MAX_TOKENS = 2_000
    private const val MAX_POINTS = 6
    private const val MAX_GAPS = 5
    private const val MAX_KW = 10
    private const val MAX_TEXT = 8_000
    private val log = LoggerFactory.getLogger("jobfinder.interview_prep")

    private val CATEGORIES =
      mapOf(
        "skill" to GapCategory.SKILL,
        "experience" to GapCategory.EXPERIENCE,
        "credential" to GapCategory.CREDENTIAL,
      )

    /** What the AI is told; the user can edit it. */
    val INSTRUCTIONS: String =
      """You prepare a job seeker for an interview on one specific role using only their resume, the job description, and the ATS fit review. Never invent experience, projects, or metrics not in the resume.
- talking_points: 3 to 6 concrete stories or points from the resume to lead with, tied directly to the job's top requirements.
- gap_scripts: for each major skill, experience, or credential gap, give a short, honest, positive 2-sentence script showing how to bridge it with adjacent or transferable experience from the resume.
- keywords_to_weave: up to 10 exact terms from the job description that the candidate can naturally use when discussing their real work."""

    private const val OUTPUT_RULES =
      "Reply with JSON only matching talking_points, gap_scripts (category, gap, framing), and keywords_to_weave."

    private fun userPrompt(resume: String, job: Job, review: AtsReview): String {
      val missing =
        review.keywords.filter { it.match == KeywordMatch.MISSING }.joinToString(", ") { it.term }
      val gaps = review.gaps.joinToString("\n") { "- [${it.category.name.lowercase()}] ${it.gap}" }
      return buildString {
        appendLine("JOB")
        appendLine("Title: ${job.title}")
        appendLine("Company: ${job.companyName}")
        appendLine("Description:")
        appendLine(job.description.orEmpty().take(MAX_TEXT))
        appendLine()
        appendLine("ATS SUMMARY")
        appendLine(
          "Overall: ${review.summary.overall}/10, Match: ${review.summary.atsMatch}%, Verdict: ${review.effectiveRecommendation.name.lowercase()}"
        )
        if (missing.isNotBlank()) appendLine("Missing keywords: $missing")
        if (gaps.isNotBlank()) {
          appendLine("Identified gaps:")
          appendLine(gaps)
        }
        appendLine()
        appendLine("RESUME")
        append(resume.take(MAX_TEXT))
      }
    }

    private val SCHEMA: JsonObject = buildJsonObject {
      put("type", "object")
      putJsonObject("properties") {
        putJsonObject("talking_points") {
          put("type", "array")
          putJsonObject("items") { put("type", "string") }
        }
        putJsonObject("gap_scripts") {
          put("type", "array")
          putJsonObject("items") {
            put("type", "object")
            putJsonObject("properties") {
              putJsonObject("category") {
                put("type", "string")
                putJsonArray("enum") { CATEGORIES.keys.forEach { add(it) } }
              }
              putJsonObject("gap") { put("type", "string") }
              putJsonObject("framing") { put("type", "string") }
            }
            put("required", required("category", "gap", "framing"))
            put("additionalProperties", false)
          }
        }
        putJsonObject("keywords_to_weave") {
          put("type", "array")
          putJsonObject("items") { put("type", "string") }
        }
      }
      put("required", required("talking_points", "gap_scripts", "keywords_to_weave"))
      put("additionalProperties", false)
    }

    private fun required(vararg names: String) = buildJsonArray {
      names.forEach { add(JsonPrimitive(it)) }
    }
  }
}
