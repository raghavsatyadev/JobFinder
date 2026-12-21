package io.github.raghavsatyadev.jobfinder.ui.jobs

/**
 * Tidies a job description's Markdown, as boards give it, for reading without altering any content:
 * each paragraph apart, bold or standalone colon lines as headings, metadata fields grouped
 * cleanly, run-together headings ("Job Description:Role Purpose", "Solution Design-Lead...",
 * "Implementation:Collaborate...") split cleanly, stray punctuation dropped, editorial dividers
 * between major sections, and bullets of any kind normalized into one list.
 */
object DescriptionFormat {
  private val METADATA_LABELS =
    "(?:Preferred|Work|Office) Location|(?:Total|Relevant|Minimum|Work|Required) Experience|" +
      "(?:Key|Technical|Primary|Secondary|Core|Soft|Good to Have|Must Have) Skills|" +
      "(?:Minimum|Preferred|Required|Educational) Qualifications?|" +
      "Job Title|Job Location|Location|Job Type|Employment Type|" +
      "Department|Salary|Experience|Shift|Work Mode|Workplace|Reports To|Job ID|Req ID|" +
      "Mandatory Skills|Required Skills|Preferred Skills|Skills|Qualification|Qualifications|" +
      "Education|Role|Designation|Package|CTC|Notice Period|Industry|Functional Area|" +
      "Company|Category|Team|Duration|Openings|Vacancies"

  private val ALL_LABELS = "$METADATA_LABELS|Job Description|Description"

  private val MULTI_LABEL = Regex("""(?<![\w])($ALL_LABELS)\s*:""", RegexOption.IGNORE_CASE)

  /** Words that tie a label to the text before it: "About the Role:" is not a `Role:` field. */
  private val JOINING_WORDS =
    setOf("a", "about", "an", "and", "for", "in", "my", "of", "or", "our", "the", "their", "this") +
      setOf("to", "with", "your", "&")

  /** `**Text:**`, `__Text__`, `***Text***` alone on a line. */
  private val EMPHASIS_LINE = Regex("""^(\*{1,3}|_{1,3})\s*([^*_].{0,70}?)\s*:?\s*\1\s*:?$""")

  /**
   * Plain standalone heading ending with `:` (e.g. `Job description:`, `Key Responsibilities:`).
   */
  private val STANDALONE_COLON_HEADING = Regex("""^([A-Z][A-Za-z0-9 /&(),'’\-]{1,58}):$""")

  private val BULLET = Regex("""^\s*([•·▪◦●○■□➢➤►❖✔✓→»›–]|-|\*|\+)\s+""")
  private val NUMBERED = Regex("""^\s*\d{1,2}[.)]\s+""")
  private val EMPHASIS_MARKS = Regex("""\*{1,3}|(?<!\w)_{1,3}|_{1,3}(?!\w)""")
  /** Zero-width joiners stay: emoji and Indic scripts need them. */
  private val INVISIBLE_CHARS = Regex("""[\u200B\uFEFF]""")

  /** `**Label:**value`, whose closing marks Markdown shows as plain asterisks without a space. */
  private val TIGHT_BOLD_LABEL = Regex("""^(\s*(?:[-*•]\s+)?\*\*[^*]+:\*\*)(?=\w)""")

  /** A short `**Label:** value` or `**Label**: value` line. */
  private val FIELD = Regex("""^\*\*[^*]{1,35}(?::\*\*|\*\*:)\s+\S.{0,160}$""")

  /** Decorative punctuation-only lines scraped from boards (e.g. a lone `.` or `•`). */
  private val STRAY_PUNCTUATION = Regex("""^[\s.•·▪◦●○■□➢➤►❖✔✓→»›–—\-_*,;:]+$""")

  /** A `| a | b |` table row; the rows of a table stay on adjacent lines. */
  private val TABLE_ROW = Regex("""^\|.*\|$""")

  /** Single-line metadata like `Mandatory Skills: Android Platform Development`. */
  private val SINGLE_METADATA_FIELD =
    Regex("""^($METADATA_LABELS)\s*:\s*(\S.*)$""", RegexOption.IGNORE_CASE)

  /** Run-together `Job Description:Role Purpose` or `Implementation:Collaborate with...`. */
  private val TIGHT_COLON_HEADING =
    Regex("""^([A-Z][A-Za-z0-9 /&(),\-]{1,42}):([A-Z][A-Za-z].+)$""")

  /** Section intro with optional space (`Job Description: Role Purpose` or `Description: ...`). */
  private val SECTION_INTRO_COLON =
    Regex("""^(Job Description|Description)\s*:\s*(\S.*)$""", RegexOption.IGNORE_CASE)

  /**
   * Run-together `Gathering of requirements-Participate in...` or `Solution Design – Lead the...`.
   * Only an action verb after the dash splits, so compounds (`Back-End`, `Full-Time`) and ranges
   * (`Monday – Friday`) stay whole; a tight hyphen also needs a lowercase word after the verb.
   */
  private const val ACTION_VERBS =
    "Act|Adhere|Analy[sz]e|Apply|Assess|Assist|Attend|Automate|Build|Collaborate|Communicate|" +
      "Conduct|Configure|Contribute|Coordinate|Create|Debug|Define|Deliver|Deploy|Design|" +
      "Develop|Document|Drive|Engage|Ensure|Establish|Estimate|Evaluate|Execute|Facilitate|" +
      "Follow|Gather|Guide|Handle|Help|Identify|Implement|Improve|Integrate|Interact|" +
      "Investigate|Lead|Liaise|Maintain|Manage|Mentor|Migrate|Monitor|Optimi[sz]e|Oversee|Own|" +
      "Participate|Partner|Perform|Plan|Prepare|Present|Propose|Provide|Recommend|Report|" +
      "Research|Resolve|Responsible|Review|Support|Take|Test|Track|Train|Translate|" +
      "Troubleshoot|Understand|Update|Use|Utili[sz]e|Validate|Verify|Work|Write"
  private val DASH_LEAD_IN =
    Regex(
      """^([A-Z][A-Za-z0-9 /&(),]{2,42})""" +
        """(?:-(?=(?:$ACTION_VERBS) [a-z])|\s*[–—]\s*|\s+-\s+)((?:$ACTION_VERBS)\b.{12,})$"""
    )

  /** First halves of compounds that end in a verb: `Self-Manage`, `Team-Lead`. */
  private val COMPOUND_STARTS =
    setOf("co", "cross", "multi", "non", "over", "pre", "project", "re", "self", "team", "tech")

  /** Spaced colon lead-in inside a responsibility line (`Implementation: Collaborate with...`). */
  private val SPACED_COLON_LEAD_IN =
    Regex("""^([A-Z][A-Za-z0-9 /&(),\-]{1,42}):\s+([A-Z].{20,})$""")

  private const val MAX_HEADING = 70

  fun tidy(markdown: String): String {
    val normalized =
      markdown.replace("\r\n", "\n").replace('\u00A0', ' ').replace(INVISIBLE_CHARS, "")
    val lines = mutableListOf<String>()
    for (raw in normalized.lines()) {
      val spaced = raw.trimEnd().replace(TIGHT_BOLD_LABEL, "$1 ")
      for (part in splitFields(spaced)) {
        lines += splitInlineHeading(part)
      }
    }
    val out = StringBuilder()
    var previous = Kind.BLANK
    var lastNonBlank = Kind.BLANK
    for (line in lines) {
      val trimmed = line.trim()
      val kind =
        when {
          trimmed.isEmpty() || STRAY_PUNCTUATION.matches(trimmed) -> Kind.BLANK
          trimmed.startsWith("#") -> Kind.HEADING
          BULLET.containsMatchIn(line) || NUMBERED.containsMatchIn(line) -> Kind.LIST
          TABLE_ROW.matches(trimmed) -> Kind.TABLE
          FIELD.matches(trimmed) -> Kind.FIELD
          else -> Kind.TEXT
        }
      if (kind == Kind.BLANK) {
        previous = Kind.BLANK
        continue
      }
      val text =
        when (kind) {
          Kind.LIST -> formatListItem(line, trimmed)
          Kind.TEXT -> heading(trimmed) ?: boldKnownField(trimmed) ?: boldLeadIn(trimmed) ?: trimmed
          else -> trimmed
        }
      if (text == "-") continue
      val isMajorHeading =
        text.startsWith("### ") || text.startsWith("## ") || text.startsWith("# ")
      val effectiveKind =
        when {
          text.startsWith("#") -> Kind.HEADING
          FIELD.matches(text) -> Kind.FIELD
          else -> kind
        }
      if (out.isNotEmpty()) {
        // Editorial divider before a major section heading that follows body/list/field content.
        val needsDivider =
          isMajorHeading && lastNonBlank != Kind.HEADING && lastNonBlank != Kind.BLANK
        out.append(
          when {
            needsDivider -> "\n\n---\n\n"
            effectiveKind == Kind.LIST && previous == Kind.LIST -> "\n"
            effectiveKind == Kind.TABLE && previous == Kind.TABLE -> "\n"
            effectiveKind == Kind.FIELD && previous == Kind.FIELD -> "  \n"
            else -> "\n\n"
          }
        )
      }
      out.append(text)
      previous = effectiveKind
      lastNonBlank = effectiveKind
    }
    return out.toString()
  }

  /** Normalizes bullet markers and bolds tight lead-ins inside bulleted items. */
  private fun formatListItem(rawLine: String, trimmed: String): String {
    if (NUMBERED.containsMatchIn(rawLine)) return trimmed
    val body = rawLine.replaceFirst(BULLET, "").trim()
    if (body.isEmpty() || STRAY_PUNCTUATION.matches(body)) return "-"
    val formatted = boldKnownField(body) ?: formatBulletLeadIn(body) ?: body
    return "- $formatted"
  }

  private fun formatBulletLeadIn(body: String): String? {
    if (body.startsWith("**")) return null
    TIGHT_COLON_HEADING.matchEntire(body)?.let { match ->
      val head = match.groupValues[1].trim()
      val rest = match.groupValues[2].trim()
      if (!isScheme(head)) return "**$head:** $rest"
    }
    DASH_LEAD_IN.matchEntire(body)?.let { match ->
      val head = match.groupValues[1].trim()
      val rest = match.groupValues[2].trim()
      if (isLeadInClause(head, rest)) return "**$head:** $rest"
    }
    return null
  }

  /**
   * Splits scraped run-together headings like `Job Description:Role Purpose`, `Gathering of
   * requirements-Participate in...`, or `Implementation:Collaborate with...` without altering any
   * words. Known metadata fields stay intact so `Mandatory Skills:Android...` becomes a field.
   */
  private fun splitInlineHeading(line: String): List<String> {
    val trimmed = line.trim()
    if (
      trimmed.isEmpty() ||
        trimmed.startsWith("#") ||
        trimmed.startsWith("**") ||
        BULLET.containsMatchIn(line) ||
        NUMBERED.containsMatchIn(line)
    ) {
      return listOf(line)
    }
    if (SINGLE_METADATA_FIELD.matches(trimmed)) return listOf(line)

    SECTION_INTRO_COLON.matchEntire(trimmed)?.let { match ->
      val head = match.groupValues[1].trim()
      val body = match.groupValues[2].trim()
      return if (body.length <= 40 && !body.contains('.')) {
        listOf("### $head", "#### $body")
      } else {
        listOf("### $head", body)
      }
    }

    TIGHT_COLON_HEADING.matchEntire(trimmed)?.let { match ->
      val head = match.groupValues[1].trim()
      val body = match.groupValues[2].trim()
      if (!isScheme(head)) {
        return when {
          body.length <= 40 -> listOf("**$head:** $body")
          else -> listOf("#### $head", body)
        }
      }
    }
    DASH_LEAD_IN.matchEntire(trimmed)?.let { match ->
      val head = match.groupValues[1].trim()
      val body = match.groupValues[2].trim()
      if (isLeadInClause(head, body)) {
        return listOf("#### $head", body)
      }
    }
    return listOf(line)
  }

  /** Formats single-line metadata like `Mandatory Skills: Android Platform Development`. */
  private fun boldKnownField(line: String): String? {
    val match = SINGLE_METADATA_FIELD.matchEntire(line) ?: return null
    val name = match.groupValues[1].trim()
    val value = match.groupValues[2].trim()
    if (value.isEmpty() || value.length > 160) return null
    return "**$name:** $value"
  }

  /** Highlights a short `Lead-in: Full sentence...` label without rewriting any text. */
  private fun boldLeadIn(line: String): String? {
    if (line.startsWith("**")) return null
    val match = SPACED_COLON_LEAD_IN.matchEntire(line) ?: return null
    val head = match.groupValues[1].trim()
    val body = match.groupValues[2].trim()
    if (isScheme(head) || head.split(' ').size > 5 || body.count { it == ' ' } < 3) return null
    return "**$head:** $body"
  }

  /** A short emphasised line or standalone `Heading:` line reads as a major section heading. */
  private fun heading(line: String): String? {
    EMPHASIS_LINE.matchEntire(line)?.let { match ->
      val text = match.groupValues[2].trim().trimEnd(':').trim()
      if (text.isNotEmpty() && text.length <= MAX_HEADING && !text.endsWith(".") && "**" !in text) {
        return "### $text"
      }
    }
    STANDALONE_COLON_HEADING.matchEntire(line)?.let { match ->
      val text = match.groupValues[1].trim()
      if (text.isNotEmpty() && text.split(' ').size <= 7 && !text.contains(':')) {
        return "### $text"
      }
    }
    return null
  }

  /** A line with two or more `Label:` fields becomes one line per field. */
  private fun splitFields(line: String): List<String> {
    if (line.trimStart().startsWith("#")) return listOf(line)
    val plain = line.replace(EMPHASIS_MARKS, "")
    val labels = MULTI_LABEL.findAll(plain).filter { startsField(plain, it.range.first) }.toList()
    if (labels.size < 2) return listOf(line)
    val parts = mutableListOf<String>()
    val before = plain.substring(0, labels.first().range.first).trim()
    if (before.isNotEmpty()) parts += before
    labels.forEachIndexed { i, label ->
      val end = labels.getOrNull(i + 1)?.range?.first ?: plain.length
      val value = plain.substring(label.range.last + 1, end).trim()
      val name = label.groupValues[1]
      parts += if (value.isEmpty()) "**$name:**" else "**$name:** $value"
    }
    return parts
  }

  /** A capitalized label that is not the end of a phrase ("About the Role:", "your team:"). */
  private fun startsField(line: String, start: Int): Boolean =
    line[start].isUpperCase() &&
      line.substring(0, start).trimEnd().substringAfterLast(' ').lowercase() !in JOINING_WORDS

  private fun isScheme(head: String): Boolean =
    head.equals("http", ignoreCase = true) || head.equals("https", ignoreCase = true)

  private fun isLeadInClause(head: String, body: String): Boolean =
    head.split(' ').size <= 6 &&
      head.substringAfterLast(' ').lowercase() !in COMPOUND_STARTS &&
      body.count { it == ' ' } >= 2

  private enum class Kind {
    BLANK,
    TEXT,
    LIST,
    TABLE,
    FIELD,
    HEADING,
  }
}
