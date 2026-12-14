package io.github.raghavsatyadev.jobfinder.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The parts of GitHub's `releases/latest` answer the self-updater reads. */
@Serializable
internal data class GitHubRelease(
  @SerialName("tag_name") val tagName: String,
  val body: String? = null,
  val draft: Boolean = false,
  val prerelease: Boolean = false,
  val assets: List<GitHubAsset> = emptyList(),
) {
  /** The release's Android app, the first `.apk` asset. */
  val apk: GitHubAsset?
    get() = assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
}

@Serializable
internal data class GitHubAsset(
  val name: String,
  @SerialName("browser_download_url") val downloadUrl: String,
  val size: Long = 0,
)

/** Release tags ("v0.0.64") against the app's `versionName` ("0.0.63"), number by number. */
internal object ReleaseVersion {
  /** The tag without its leading "v". */
  fun clean(tag: String): String = tag.trim().removePrefix("v").removePrefix("V")

  /**
   * [candidate] is a later version than [current]; suffixes like "-beta" or "+build" are left out.
   */
  fun isNewer(candidate: String, current: String): Boolean {
    val a = numbers(candidate)
    val b = numbers(current)
    for (i in 0 until maxOf(a.size, b.size)) {
      val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
      if (diff != 0) return diff > 0
    }
    return false
  }

  private fun numbers(version: String): List<Int> =
    clean(version).substringBefore('-').substringBefore('+').split('.').map { part ->
      part.takeWhile(Char::isDigit).toIntOrNull() ?: 0
    }
}
