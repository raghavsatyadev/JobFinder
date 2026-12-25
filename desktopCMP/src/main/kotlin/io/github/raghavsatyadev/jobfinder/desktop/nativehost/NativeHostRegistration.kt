package io.github.raghavsatyadev.jobfinder.desktop.nativehost

import io.github.raghavsatyadev.jobfinder.server.nativehost.NativeProtocol
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.slf4j.LoggerFactory

/**
 * Registers the installed production app as the extension's native host for Chrome and Edge, for
 * this user only. Windows: writes the host manifest into the data folder and points the `HKCU`
 * registry keys at it. macOS: writes the manifest into each browser's `NativeMessagingHosts`
 * folder, which is how a Mac browser finds it. Runs at every start (the install folder or version
 * may change) and skips dev variants, build folders, sample/scratch runs, and other systems.
 */
object NativeHostRegistration {
  private val log = LoggerFactory.getLogger(NativeHostRegistration::class.java)

  fun register(dataDir: File) {
    val os = System.getProperty("os.name").orEmpty()
    val mac = os.startsWith("Mac")
    val windows = os.startsWith("Windows")
    if (!windows && !mac) return
    val exe =
      resolveInstalledExe(
        osName = os,
        appPath = System.getProperty("jpackage.app-path"),
        processCommand = ProcessHandle.current().info().command().orElse(null),
        env = System.getenv(),
        userHome = System.getProperty("user.home").orEmpty(),
      ) ?: return
    registerForExe(exe = exe, dataDir = dataDir, mac = mac)
  }

  internal fun registerForExe(
    exe: File,
    dataDir: File,
    mac: Boolean,
    userHome: String = System.getProperty("user.home").orEmpty(),
    registryKeys: List<String> = REGISTRY_KEYS,
    runReg: (List<String>) -> Int = ::reg,
  ): Boolean {
    try {
      val body = manifest(exe)
      if (mac) {
        val support = File(userHome, "Library/Application Support")
        for (browser in MAC_BROWSER_DIRS) {
          // Only browsers that are set up for this user; the folder is theirs to create.
          val browserDir = support.resolve(browser).takeIf { it.isDirectory } ?: continue
          browserDir.resolve("NativeMessagingHosts/${NativeProtocol.HOST_NAME}.json").write(body)
        }
        return true
      }
      val manifest = dataDir.resolve(MANIFEST_DIR).resolve("${NativeProtocol.HOST_NAME}.json")
      manifest.write(body)
      var ok = true
      for (key in registryKeys) {
        val code =
          runReg(listOf("add", key, "/ve", "/t", "REG_SZ", "/d", manifest.absolutePath, "/f"))
        if (code != 0) {
          ok = false
          log.warn("reg add {} ended with {}", key, code)
        }
      }
      return ok
    } catch (e: Exception) {
      log.warn("The browser extension host could not be registered", e)
      return false
    }
  }

  /**
   * Returns the launcher to register when running from the installed production app, or `null` for
   * dev variants (`JobFinder [D]`), Gradle runs, build folders, or scratch `LOCALAPPDATA` runs.
   * From the MSIX (installed under `WindowsApps`, which browsers may not start), returns its app
   * alias, `jobfinder.exe`.
   */
  internal fun resolveInstalledExe(
    osName: String,
    appPath: String?,
    processCommand: String?,
    env: Map<String, String>,
    userHome: String,
    fileExists: (File) -> Boolean = { it.isFile },
    linkExists: (File) -> Boolean = { Files.exists(it.toPath(), LinkOption.NOFOLLOW_LINKS) },
  ): File? {
    val windows = osName.startsWith("Windows")
    val mac = osName.startsWith("Mac")
    if (!windows && !mac) return null
    val candidatePath =
      appPath?.takeIf { it.isNotBlank() }
        ?: processCommand?.takeIf {
          if (windows) it.endsWith(WINDOWS_EXE, ignoreCase = true) else it.endsWith("/$MAC_EXE")
        }
        ?: return null
    val exe = File(candidatePath)
    if (mac) {
      if (exe.name != MAC_EXE) return null
      val allowedRoots =
        listOf(File("/Applications/$MAC_APP"), File(userHome, "Applications/$MAC_APP"))
      val inInstallDir = allowedRoots.any { isInside(exe, it) }
      if (!inInstallDir || !fileExists(exe)) return null
      return exe
    }
    if (!exe.name.equals(WINDOWS_EXE, ignoreCase = true)) return null
    val normalized = exe.path.replace('/', '\\')
    if (normalized.contains("\\WindowsApps\\", ignoreCase = true)) {
      if (normalized.contains("[D]") || normalized.contains("debug", ignoreCase = true)) {
        return null
      }
      val localAppData = env["LOCALAPPDATA"]?.takeIf { it.isNotBlank() } ?: return null
      val alias = File(localAppData, "Microsoft/WindowsApps/$MSIX_ALIAS")
      if (linkExists(alias)) return alias
      log.warn("The app alias {} is missing; the browser extension can't start the app", alias)
      return null
    }
    val allowedDirs =
      listOfNotNull(
          env["LOCALAPPDATA"]?.takeIf { it.isNotBlank() }?.let { File(it, WINDOWS_APP_DIR) },
          env["ProgramFiles"]?.takeIf { it.isNotBlank() }?.let { File(it, WINDOWS_APP_DIR) },
        )
        .map { File(it, WINDOWS_EXE) }
    val matchesInstall = allowedDirs.any { samePath(exe, it) }
    if (!matchesInstall || !fileExists(exe)) return null
    return exe
  }

  private fun isInside(child: File, root: File): Boolean {
    val c = normalize(child)
    val r = normalize(root).trimEnd('/', '\\')
    return c.startsWith("$r/", ignoreCase = true) || c.startsWith("$r\\", ignoreCase = true)
  }

  private fun samePath(a: File, b: File): Boolean =
    normalize(a).equals(normalize(b), ignoreCase = true)

  private fun normalize(file: File): String = runCatching {
    file.canonicalPath
  }
    .getOrElse { file.absolutePath }
    .replace('/', '\\')

  private fun File.write(body: String) {
    parentFile.mkdirs()
    if (!isFile || readText() != body) writeText(body)
  }

  private fun manifest(exe: File): String = buildJsonObject {
    put("name", NativeProtocol.HOST_NAME)
    put("description", DESCRIPTION)
    put("path", exe.absolutePath)
    put("type", "stdio")
    put("allowed_origins", JsonArray(ALLOWED_ORIGINS.map { JsonPrimitive(it) }))
  }
    .toString()

  private fun reg(args: List<String>): Int {
    val process =
      ProcessBuilder(listOf("reg.exe") + args)
        .redirectErrorStream(true)
        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
        .start()
    if (!process.waitFor(REG_TIMEOUT_S, TimeUnit.SECONDS)) {
      process.destroyForcibly()
      return -1
    }
    return process.exitValue()
  }

  private const val MANIFEST_DIR = "native-messaging"
  private const val WINDOWS_APP_DIR = "JobFinder"
  private const val WINDOWS_EXE = "JobFinder.exe"
  private const val MAC_APP = "JobFinder.app"
  private const val MAC_EXE = "JobFinder"
  /** The MSIX manifest's `desktop:ExecutionAlias`. */
  private const val MSIX_ALIAS = "jobfinder.exe"
  private const val DESCRIPTION = "JobFinder native host"
  private const val REG_TIMEOUT_S = 10L
  /**
   * The JobFinder Helper extension ids the host accepts: Chrome Web Store (and unpacked dev), Edge
   * Add-ons.
   */
  private val ALLOWED_ORIGINS =
    listOf(
      "chrome-extension://cnleajglbkmfgfkfihheoacmojpklpop/",
      "chrome-extension://bhlgbhbkomplehemejkaipddkjcjjdol/",
    )
  /** Chrome's and Edge's folders under `~/Library/Application Support`. */
  private val MAC_BROWSER_DIRS = listOf("Google/Chrome", "Microsoft Edge")
  private val REGISTRY_KEYS =
    listOf(
      "HKCU\\Software\\Google\\Chrome\\NativeMessagingHosts\\${NativeProtocol.HOST_NAME}",
      "HKCU\\Software\\Microsoft\\Edge\\NativeMessagingHosts\\${NativeProtocol.HOST_NAME}",
    )
}
