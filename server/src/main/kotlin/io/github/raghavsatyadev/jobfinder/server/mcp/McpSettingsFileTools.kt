package io.github.raghavsatyadev.jobfinder.server.mcp

import io.github.raghavsatyadev.jobfinder.shared.backup.BackupFiles
import io.github.raghavsatyadev.jobfinder.shared.backup.BackupFormatException
import io.github.raghavsatyadev.jobfinder.shared.model.BackupApiKey
import io.github.raghavsatyadev.jobfinder.shared.model.SettingsBackup
import io.github.raghavsatyadev.jobfinder.shared.model.SettingsPart
import java.io.File
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/**
 * Every setting as one plain JSON file an agent can read and edit, published as
 * `docs/settings.schema.json` (see `docs/agent-settings.md`). Unlike the locked backups, the file
 * is not encrypted: with `include_api_keys` it holds the online API keys in plain text. The file's
 * contents never pass through MCP, only its path.
 */
internal object McpSettingsFileTools {
  private const val SCHEMA_URL =
    "https://raw.githubusercontent.com/raghavsatyadev/JobFinder/master/docs/settings.schema.json"

  private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    encodeDefaults = true
  }

  fun tools(d: McpDependencies): List<McpTool> = buildList {
    add(
      McpTool(
        "export_settings_json",
        "Writes every setting (searches, AI filter, scanner, resume, port and network, AI model and routing, edited AI instructions, job page layout) to a new plain JSON file an agent can read and edit, then load with import_settings_json. Not encrypted: with include_api_keys (default true) it holds the online API keys in plain text, so keep the file private.",
        McpSchema.obj(
          "path" to McpSchema.string("Absolute path of a new .json file; its folder must exist."),
          "include_api_keys" to
            McpSchema.boolean("Put the online API keys in the file. Default true."),
          required = listOf("path"),
        ),
      ) {
        val file = File(it.str("path"))
        if (!file.isAbsolute) throw McpToolError("Give an absolute path.")
        if (file.exists()) throw McpToolError("${file.path} already exists; choose a new name.")
        if (file.parentFile?.isDirectory != true) throw McpToolError("No folder ${file.parent}.")
        val backup = backups(d).exportSettings(SettingsPart.entries.toSet())
        val keys = if (it.optBool("include_api_keys") != false) d.keys.backupKeys() else emptyList()
        val tree = buildJsonObject {
          put("\$schema", SCHEMA_URL)
          json.encodeToJsonElement(SettingsBackup.serializer(), backup).jsonObject.forEach { (k, v)
            ->
            put(k, v)
          }
          put(
            "note",
            "JobFinder settings in plain JSON. apiKeys holds secrets: keep this file private.",
          )
          put("apiKeys", json.encodeToJsonElement(ListSerializer(BackupApiKey.serializer()), keys))
        }
        withContext(Dispatchers.IO) {
          file.writeText(json.encodeToString(JsonObject.serializer(), tree))
        }
        buildJsonObject {
          put("saved", file.path)
          put("parts", mcpJson(backup.parts.map { p -> p.name.lowercase() }))
          put("apiKeys", keys.size)
        }
      }
    )
    add(
      McpTool(
        "import_settings_json",
        "Loads a plain settings JSON file (as export_settings_json writes it, or edited by hand). Only the parts present in the file change, the port and network too when the file has \"server\"; a part left out or null stays as it is. A part with a bad value is listed in errors and skipped; the rest still apply. Unknown keys are listed in ignored. Its apiKeys are added to this computer's key store (keys already here are skipped). Ask the user first.",
        McpSchema.obj(
          "path" to McpSchema.string("Absolute path of the JSON file."),
          required = listOf("path"),
        ),
        destructive = true,
      ) {
        val file = File(it.str("path"))
        if (!file.isFile) throw McpToolError("No file at ${file.path}.")
        val bytes = withContext(Dispatchers.IO) { file.readBytes() }
        val read = withContext(Dispatchers.Default) { readFile(bytes) }
        val errors = read.errors.toMutableList()
        val applied = mutableListOf<String>()
        var searchesAdded = 0
        if (read.backup.parts.isEmpty() && read.keys.isEmpty() && errors.isEmpty()) {
          throw McpToolError("The file has no settings.")
        }
        // Each part on its own, so one bad value doesn't block (or half-apply) the rest.
        for (part in read.backup.parts) {
          runCatching { backups(d).importSettings(read.backup, setOf(part)) }
            .onSuccess { s ->
              applied += part.name.lowercase()
              searchesAdded += s.searchesAdded
            }
            .onFailure { e ->
              if (e is CancellationException) throw e
              errors += "${part.name.lowercase()}: ${e.message}"
            }
        }
        val restored = if (read.keys.isEmpty()) 0 else d.keys.restoreKeys(read.keys)
        buildJsonObject {
          put("ok", errors.isEmpty())
          put("applied", mcpJson(applied))
          put("ignored", mcpJson(read.ignored))
          put("errors", mcpJson(errors))
          put("searchesAdded", searchesAdded)
          put("apiKeysRestored", restored)
        }
      }
    )
  }

  private class ReadFile(
    val backup: SettingsBackup,
    val keys: List<BackupApiKey>,
    val ignored: List<String>,
    val errors: List<String>,
  )

  private val HEADER_KEYS =
    setOf("\$schema", "formatVersion", "kind", "appVersion", "exportedAt", "note", "apiKeys")

  /** Decodes [bytes], dropping each part whose value doesn't fit and reporting it in errors. */
  private fun readFile(bytes: ByteArray): ReadFile {
    val tree =
      try {
        json.parseToJsonElement(bytes.decodeToString()).jsonObject
      } catch (e: Exception) {
        throw McpToolError("Not a valid settings file: ${e.message}")
      }
    fun decode(map: Map<String, JsonElement>) =
      BackupFiles.decodeSettings(
        json.encodeToString(JsonObject.serializer(), JsonObject(map)).encodeToByteArray()
      )
    val header = tree.filterKeys { it in HEADER_KEYS && it != "apiKeys" }
    try {
      decode(header)
    } catch (e: BackupFormatException) {
      throw McpToolError(e.message ?: "Not a JobFinder settings file.")
    } catch (e: Exception) {
      throw McpToolError("Not a valid settings file: ${e.message}")
    }
    val known =
      SettingsBackup.serializer().descriptor.let { s ->
        (0 until s.elementsCount).map(s::getElementName).toSet()
      }
    val errors = mutableListOf<String>()
    val kept =
      tree
        .filterKeys { it in known && it !in HEADER_KEYS }
        .filter { (key, value) ->
          val trial = header + (key to value)
          runCatching { decode(trial) }
            .onFailure { e ->
              // The backup reader hides the reason; the plain decoder names the bad field.
              val why =
                runCatching {
                  json.decodeFromJsonElement(SettingsBackup.serializer(), JsonObject(trial))
                }
                  .exceptionOrNull()
                  ?.message ?: e.message
              errors += "$key: ${why?.lineSequence()?.firstOrNull()}"
            }
            .isSuccess
        }
    val keys =
      tree["apiKeys"]?.let { k ->
        runCatching {
          json.decodeFromJsonElement(ListSerializer(BackupApiKey.serializer()), k)
        }
          .onFailure { errors += "apiKeys: ${it.message?.lineSequence()?.firstOrNull()}" }
          .getOrNull()
      } ?: emptyList()
    val ignored = (tree.keys - known - HEADER_KEYS).toList()
    return ReadFile(decode(header + kept), keys, ignored, errors)
  }

  private fun backups(d: McpDependencies) =
    d.backups() ?: throw McpToolError("Settings files aren't available in this app.")
}
