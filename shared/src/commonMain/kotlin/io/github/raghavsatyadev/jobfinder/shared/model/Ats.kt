package io.github.raghavsatyadev.jobfinder.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A formatting problem in the resume that applicant tracking systems or recruiters trip on. */
@Serializable
enum class ResumeFlag {
  @SerialName("too_short") TOO_SHORT,
  @SerialName("too_long") TOO_LONG,
  @SerialName("no_email") NO_EMAIL,
  @SerialName("no_phone") NO_PHONE,
  @SerialName("no_experience_section") NO_EXPERIENCE_SECTION,
  @SerialName("no_education_section") NO_EDUCATION_SECTION,
  @SerialName("no_skills_section") NO_SKILLS_SECTION,
  @SerialName("no_dates") NO_DATES,
  /** Icon fonts or glyphs that come out of text extraction as junk. */
  @SerialName("odd_characters") ODD_CHARACTERS,
  @SerialName("tables") TABLES,
  @SerialName("images") IMAGES,
  @SerialName("multi_column") MULTI_COLUMN,
}

/** The resume the ATS scores use. Only its text is kept, on the computer. */
@Serializable
data class ResumeInfo(
  val fileName: String,
  val uploadedAt: Long,
  /** `null` for formats without pages (DOCX, text). */
  val pages: Int? = null,
  val words: Int,
  val flags: List<ResumeFlag> = emptyList(),
)

@Serializable
enum class KeywordCategory {
  @SerialName("hard_skill") HARD_SKILL,
  @SerialName("soft_skill") SOFT_SKILL,
  @SerialName("experience") EXPERIENCE,
  @SerialName("role") ROLE,
}

/** How a job keyword shows up in the resume: exact 1.0, partial (a synonym) 0.5, missing 0. */
@Serializable
enum class KeywordMatch {
  @SerialName("exact") EXACT,
  @SerialName("partial") PARTIAL,
  @SerialName("missing") MISSING,
}

/** Whether the job treats a keyword as required or preferred; required carries more weight. */
@Serializable
enum class KeywordPriority {
  @SerialName("required") REQUIRED,
  @SerialName("preferred") PREFERRED,
}

/** Three-tier gut-check verdict on whether the role is worth applying to. */
@Serializable
enum class FitRecommendation {
  @SerialName("yes") YES,
  @SerialName("maybe") MAYBE,
  @SerialName("probably_not") PROBABLY_NOT,
}

/** Category of a mismatch between the job description and the resume. */
@Serializable
enum class GapCategory {
  @SerialName("skill") SKILL,
  @SerialName("experience") EXPERIENCE,
  @SerialName("credential") CREDENTIAL,
}

/** A categorized mismatch with one-line advice on how to frame it in an interview. */
@Serializable
data class FitGap(
  val category: GapCategory,
  val gap: String,
  val interviewFraming: String,
)

/** A keyword from the job description and how the resume covers it. */
@Serializable
data class AtsKeyword(
  val term: String,
  val category: KeywordCategory,
  val match: KeywordMatch,
  /** The synonym found, for a partial match. */
  val matchedAs: String? = null,
  /** How often the resume uses it; critical terms should appear 2 to 4 times. */
  val count: Int = 0,
  val priority: KeywordPriority = KeywordPriority.REQUIRED,
)

/** What a job card shows: the overall score out of 10, the keyword match and the verdict. */
@Serializable
data class AtsSummary(val overall: Double, val atsMatch: Int, val shortlisted: Boolean)

/** The parts of the overall score, each out of 10. */
@Serializable
data class AtsScores(
  val keywords: Double,
  val experience: Double,
  val achievements: Double,
  val formatting: Double,
  val education: Double,
  val trajectory: Double,
)

/** The full ATS review of the resume against one job. */
@Serializable
data class AtsReview(
  val jobId: Long,
  val summary: AtsSummary,
  val scores: AtsScores,
  val keywords: List<AtsKeyword>,
  val disqualifiers: List<String> = emptyList(),
  val assessment: String,
  val fixes: List<String> = emptyList(),
  val formatting: List<ResumeFlag> = emptyList(),
  val createdAt: Long,
  /** Three-tier gut-check verdict; `null` on older stored reviews. */
  val recommendation: FitRecommendation? = null,
  /** One-sentence gut-check rationale; `null` on older stored reviews. */
  val rationale: String? = null,
  /** Top categorized mismatches with one-line interview framing. */
  val gaps: List<FitGap> = emptyList(),
) {
  /** Resolved 3-tier verdict, falling back cleanly for stored reviews written before this field. */
  val effectiveRecommendation: FitRecommendation
    get() =
      recommendation
        ?: when {
          summary.shortlisted -> FitRecommendation.YES
          summary.atsMatch < 40 || disqualifiers.isNotEmpty() -> FitRecommendation.PROBABLY_NOT
          else -> FitRecommendation.MAYBE
        }
}

@Serializable
enum class AtsState {
  /** No resume uploaded yet. */
  @SerialName("no_resume") NO_RESUME,
  /** The job has no description to compare with. */
  @SerialName("no_description") NO_DESCRIPTION,
  /** Waiting for the AI model, or being scored now. */
  @SerialName("queued") QUEUED,
  @SerialName("ready") READY,
  /** The model gave no usable answer; asking again retries. */
  @SerialName("failed") FAILED,
  /** The AI filter moved the job to Filtered out: no review unless asked for anyway. */
  @SerialName("skipped") SKIPPED,
}

/** Where one job's ATS review stands; [review] is set when [state] is `READY`. */
@Serializable data class AtsStatus(val state: AtsState, val review: AtsReview? = null)
