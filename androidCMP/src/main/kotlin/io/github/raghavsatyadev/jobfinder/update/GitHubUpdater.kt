package io.github.raghavsatyadev.jobfinder.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import io.github.raghavsatyadev.jobfinder.BuildConfig
import io.github.raghavsatyadev.jobfinder.pairing.CurrentActivity
import io.github.raghavsatyadev.jobfinder.ui.platform.AppUpdateState
import io.github.raghavsatyadev.jobfinder.ui.platform.AppUpdates
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.contentLength
import io.ktor.utils.io.readAvailable
import java.io.File
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private const val LATEST_RELEASE_URL =
  "https://api.github.com/repos/raghavsatyadev/JobFinder/releases/latest"
private const val PREFS = "self_update"
private const val LAST_CHECK = "last_check_ms"
private const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L
private const val UPDATES_DIR = "updates"
private const val APK_MIME = "application/vnd.android.package-archive"
private const val TAG = "SelfUpdate"

/**
 * [AppUpdates] from GitHub Releases: compares the latest published release's tag with
 * [BuildConfig.VERSION_NAME], downloads its APK to the cache and opens the system installer. Bound
 * only when [BuildConfig.SELF_UPDATE_ENABLED]; the Play Store build never creates it.
 */
internal class GitHubUpdater(
  private val context: Context,
  private val activities: CurrentActivity,
) : AppUpdates {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
  private val json = Json { ignoreUnknownKeys = true }
  private val client by lazy {
    HttpClient(OkHttp) {
      expectSuccess = true
      install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = 60_000
      }
    }
  }
  private val _state = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
  override val state: StateFlow<AppUpdateState> = _state.asStateFlow()
  override val currentVersion: String = BuildConfig.VERSION_NAME

  /** The newer release last found, which [install] downloads. */
  private var offer: GitHubRelease? = null
  private var job: Job? = null
  private var checkedThisSession = false

  /** The user asked for the running check, so "up to date" and failures show too. */
  @Volatile private var showResult = false

  override fun check(manual: Boolean) {
    val busy = job?.isActive == true
    // A download in progress is never swapped for a check.
    if (busy && _state.value is AppUpdateState.Downloading) return
    if (manual) {
      showResult = true
      _state.value = AppUpdateState.Checking
    }
    if (busy) return
    if (!manual) {
      // Once per app session, and at most once a day.
      if (checkedThisSession) return
      checkedThisSession = true
      val last = prefs.getLong(LAST_CHECK, 0L)
      if (System.currentTimeMillis() - last < CHECK_INTERVAL_MS) return
    }
    job = scope.launch {
      val release = runCatching { latestRelease() }.onFailure { rethrowCancel(it) }
      val latest = release.getOrNull()
      if (latest != null) prefs.edit().putLong(LAST_CHECK, System.currentTimeMillis()).apply()
      val newer = latest?.takeIf {
        !it.draft &&
          !it.prerelease &&
          it.apk != null &&
          ReleaseVersion.isNewer(it.tagName, currentVersion)
      }
      offer = newer
      val manual = showResult
      showResult = false
      _state.value =
        when {
          newer != null ->
            AppUpdateState.Available(ReleaseVersion.clean(newer.tagName), newer.body.orEmpty())
          !manual -> AppUpdateState.Idle
          latest == null -> AppUpdateState.Failed
          latest.apk == null && ReleaseVersion.isNewer(latest.tagName, currentVersion) ->
            AppUpdateState.Failed
          else -> AppUpdateState.UpToDate(currentVersion)
        }
    }
  }

  override fun install() {
    val release = offer ?: return
    if (job?.isActive == true) return
    val version = ReleaseVersion.clean(release.tagName)
    job = scope.launch {
      val apk = apkFile(version)
      if (!apk.exists()) {
        _state.value = AppUpdateState.Downloading(version, null)
        val downloaded = runCatching {
          download(release, apk, version)
        }
          .onFailure { rethrowCancel(it) }
        if (downloaded.isFailure) {
          apk.delete()
          _state.value = AppUpdateState.Failed
          return@launch
        }
      }
      withContext(Dispatchers.Main) { openInstaller(apk, version) }
    }
  }

  override fun dismiss() {
    showResult = false
    job?.cancel()
    job = null
    _state.value = AppUpdateState.Idle
  }

  private suspend fun latestRelease(): GitHubRelease {
    val text =
      client
        .get(LATEST_RELEASE_URL) {
          header(HttpHeaders.Accept, "application/vnd.github+json")
          header(HttpHeaders.UserAgent, "JobFinder-Android/$currentVersion")
        }
        .bodyAsText()
    return json.decodeFromString(GitHubRelease.serializer(), text)
  }

  /**
   * Streams the release's APK into [target], through a `.part` file: a cut-off one is never kept.
   */
  private suspend fun download(release: GitHubRelease, target: File, version: String) {
    val asset = requireNotNull(release.apk)
    val dir = requireNotNull(target.parentFile)
    // Older downloads are of no use once this one is here.
    dir.listFiles()?.forEach { it.delete() }
    dir.mkdirs()
    val part = File(dir, "${target.name}.part")
    client
      .prepareGet(asset.downloadUrl) { header(HttpHeaders.UserAgent, "JobFinder-Android") }
      .execute { response ->
        val total = response.contentLength() ?: asset.size.takeIf { it > 0 }
        val channel = response.bodyAsChannel()
        val buffer = ByteArray(64 * 1024)
        var done = 0L
        withContext(Dispatchers.IO) {
          part.outputStream().use { out ->
            while (true) {
              val read = channel.readAvailable(buffer, 0, buffer.size)
              if (read < 0) break
              out.write(buffer, 0, read)
              done += read
              val progress = total?.let { (done.toFloat() / it).coerceIn(0f, 1f) }
              _state.value = AppUpdateState.Downloading(version, progress)
            }
          }
        }
      }
    if (asset.size > 0 && part.length() != asset.size) error("Incomplete APK download")
    if (!part.renameTo(target)) error("Could not keep the APK")
  }

  /** Hands the APK to the system installer, or first asks the user to allow installs from us. */
  private fun openInstaller(apk: File, version: String) {
    val packages = context.packageManager
    if (!packages.canRequestPackageInstalls()) {
      val settings = Uri.parse("package:${context.packageName}")
      val opened = start(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, settings))
      _state.value = if (opened) AppUpdateState.NeedsPermission(version) else AppUpdateState.Failed
      return
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
    val opened =
      start(
        Intent(Intent.ACTION_VIEW)
          .setDataAndType(uri, APK_MIME)
          .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      )
    _state.value = if (opened) AppUpdateState.Idle else AppUpdateState.Failed
  }

  /** Starts [intent] from the activity in front, or as a new task; `false` if nothing opened. */
  private fun start(intent: Intent): Boolean {
    val activity = activities.current
    return runCatching {
      if (activity != null) {
        activity.startActivity(intent)
      } else {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
      }
    }
      .onFailure { Log.w(TAG, "start ${intent.action}", it) }
      .isSuccess
  }

  /** A real cancel (the user closed the dialog) ends the job quietly; other errors are logged. */
  private fun CoroutineScope.rethrowCancel(error: Throwable) {
    if (error is CancellationException) ensureActive()
    Log.w(TAG, "update", error)
  }

  private fun apkFile(version: String): File =
    File(File(context.cacheDir, UPDATES_DIR), "JobFinder-v$version.apk")
}
