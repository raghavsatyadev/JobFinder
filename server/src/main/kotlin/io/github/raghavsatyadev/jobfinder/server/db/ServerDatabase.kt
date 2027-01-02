package io.github.raghavsatyadev.jobfinder.server.db

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import io.github.raghavsatyadev.appkit.database.DatabaseKeyStoreException
import io.github.raghavsatyadev.appkit.database.EncryptedDatabaseDriver
import io.github.raghavsatyadev.appkit.database.encryptedDatabaseAvailable
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlinx.coroutines.Dispatchers

/** The desktop app's SQLite database (Room 3, SQLite with FTS5 and JSON1). */
@Database(
  entities =
    [
      SiteEntity::class,
      LinkEntity::class,
      JobEntity::class,
      JobFtsEntity::class,
      NoteEntity::class,
      AdvancedMatchingEntity::class,
      SettingsEntity::class,
      HtmlDumpEntity::class,
      AiUsageDailyEntity::class,
      ResumeEntity::class,
      AtsReviewEntity::class,
      CompanyRatingsEntity::class,
      CompanySalaryEntity::class,
      AiPromptEntity::class,
      GhostCheckEntity::class,
      CareersBoardEntity::class,
      NegotiationTipsEntity::class,
      AiKeyEntity::class,
      AiKeyUsageEntity::class,
      FormAnswerEntity::class,
      ResumeProfileEntity::class,
      JobTranslationEntity::class,
    ],
  version = 17,
  autoMigrations =
    [
      AutoMigration(from = 1, to = 2),
      AutoMigration(from = 2, to = 3),
      AutoMigration(from = 3, to = 4),
      AutoMigration(from = 4, to = 5),
      AutoMigration(from = 5, to = 6),
      AutoMigration(from = 6, to = 7),
      AutoMigration(from = 7, to = 8),
      AutoMigration(from = 8, to = 9),
      AutoMigration(from = 9, to = 10),
      AutoMigration(from = 10, to = 11),
      AutoMigration(from = 11, to = 12),
      AutoMigration(from = 12, to = 13, spec = AppModelRename::class),
      AutoMigration(from = 13, to = 14),
      AutoMigration(from = 14, to = 15),
      AutoMigration(from = 15, to = 16),
      AutoMigration(from = 16, to = 17),
    ],
)
@ColumnTypeConverters(JsonColumnConverters::class)
abstract class ServerDatabase : RoomDatabase() {
  abstract fun sitesDao(): SitesDao

  abstract fun linksDao(): LinksDao

  abstract fun jobsDao(): JobsDao

  abstract fun notesDao(): NotesDao

  abstract fun advancedMatchingDao(): AdvancedMatchingDao

  abstract fun settingsDao(): SettingsDao

  abstract fun aiKeysDao(): AiKeysDao

  abstract fun htmlDumpsDao(): HtmlDumpsDao

  abstract fun aiUsageDao(): AiUsageDao

  abstract fun resumeDao(): ResumeDao

  abstract fun atsReviewsDao(): AtsReviewsDao

  abstract fun insightsDao(): InsightsDao

  abstract fun aiPromptsDao(): AiPromptsDao

  abstract fun ghostDao(): GhostDao

  abstract fun tipsDao(): TipsDao

  abstract fun formAnswersDao(): FormAnswersDao

  abstract fun resumeProfileDao(): ResumeProfileDao

  abstract fun translationsDao(): TranslationsDao
}

/** v13: the app's local model is `jobfinder-qwen`, renamed from `first2apply-qwen`. */
class AppModelRename : AutoMigrationSpec {
  override suspend fun onPostMigrate(connection: SQLiteConnection) {
    connection.execSQL(
      "UPDATE settings SET ai_model = replace(ai_model, 'first2apply-qwen', 'jobfinder-qwen')"
    )
  }
}

/** Opens [ServerDatabase]. A new database gets the job boards from [SiteSeed]. */
object ServerDatabaseFactory {
  // Users' data opens only with these names: never change them.
  private const val KEY_ENTROPY = "io.github.raghavsatyadev.jobfinder"
  private const val KEY_FOLDER = "secrets"
  private const val KEY_FILE = "database-key.dpapi"

  /**
   * `%LOCALAPPDATA%\jobfinder-data`, `~/Library/Application Support/JobFinder` on macOS, or
   * `~/.jobfinder-data` elsewhere (matching `AppPaths.default()`).
   */
  fun defaultDataDir(): Path {
    val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
    if (localAppData != null) return Path.of(localAppData, "jobfinder-data")
    val home = System.getProperty("user.home")
    if (isMac) return Path.of(home, "Library", "Application Support", "JobFinder")
    return Path.of(home, ".jobfinder-data")
  }

  /** `%LOCALAPPDATA%\jobfinder-data\jobfinder.db`. */
  fun defaultPath(): Path = defaultDataDir().resolve("jobfinder.db")

  /**
   * Opens (and creates, with parent folders) the encrypted database [path] names.
   *
   * On Windows (DPAPI), macOS (login Keychain) and Linux (Secret Service keyring over D-Bus) the
   * data is kept encrypted in [encryptedFile] beside [path], and an unencrypted database at [path]
   * is moved there first. Fails closed with [DatabaseKeyStoreException] if the system key store is
   * unavailable, locked, or missing the key (never falling back to an unencrypted database).
   */
  fun create(path: Path = defaultPath()): ServerDatabase {
    val plain = path.toAbsolutePath()
    prepare(plain)
    return open(encryptedFile(plain), drivers.getValue(plain))
  }

  /**
   * Loads (or creates) the key of the database [path] names from the system key store, migrating an
   * older unencrypted database at [path] if present, so [create] then opens without prompting
   * twice. Throws [DatabaseKeyStoreException] when the system key store is unavailable or locked or
   * existing encrypted data cannot be read now; a later call tries again. Blocks: call it off the
   * main thread.
   */
  @Synchronized
  fun prepare(path: Path = defaultPath()) {
    val plain = path.toAbsolutePath()
    if (drivers.containsKey(plain)) return
    plain.parent.createDirectories()
    if (!encryptedDatabaseAvailable) {
      throw DatabaseKeyStoreException(
        DatabaseKeyStoreException.Reason.UNAVAILABLE,
        "No usable system key store for the encrypted database",
      )
    }
    val encrypted = encryptedFile(plain)
    val driver = encryptedDriver(plain)
    driver.prepare(encrypted.toString())
    drivers[plain] = driver
  }

  /**
   * After [prepare] failed with [DatabaseKeyStoreException.Reason.KEY_MISSING]: moves the encrypted
   * data aside and starts an empty database. Only call this after the user agreed.
   */
  @Synchronized
  fun startEmpty(path: Path = defaultPath()) {
    val plain = path.toAbsolutePath()
    plain.parent.createDirectories()
    if (!encryptedDatabaseAvailable) {
      throw DatabaseKeyStoreException(
        DatabaseKeyStoreException.Reason.UNAVAILABLE,
        "No usable system key store for the encrypted database",
      )
    }
    val driver = encryptedDriver(plain)
    driver.startEmpty(encryptedFile(plain).toString())
    drivers[plain] = driver
  }

  private val isMac =
    System.getProperty("os.name").orEmpty().let {
      it.startsWith("Mac", ignoreCase = true) || it.startsWith("Darwin", ignoreCase = true)
    }

  /** The prepared [EncryptedDatabaseDriver] for each plain database path. */
  private val drivers = ConcurrentHashMap<Path, EncryptedDatabaseDriver>()

  private fun encryptedDriver(plain: Path) =
    EncryptedDatabaseDriver(
      appId = KEY_ENTROPY,
      plainFile = plain.toFile(),
      keyDir = plain.resolveSibling(KEY_FOLDER).toFile(),
      keyFileName = KEY_FILE,
    )

  /** `jobfinder-encrypted.db` for `jobfinder.db`. */
  private fun encryptedFile(plain: Path): Path =
    plain.resolveSibling("${plain.nameWithoutExtension}-encrypted.db")

  /**
   * Copies the database [path] names, whichever file holds it, with its key into the folder [to],
   * for a dev tool that must leave the running app alone. Returns the path to pass to [create].
   */
  fun copyTo(path: Path, to: Path): Path {
    val plain = path.toAbsolutePath()
    to.resolve(KEY_FOLDER).createDirectories()
    for (file in listOf(plain, encryptedFile(plain))) {
      for (suffix in listOf("", "-wal", "-shm")) {
        val from = file.resolveSibling("${file.name}$suffix")
        if (from.exists()) from.copyTo(to.resolve(from.name))
      }
    }
    val key = plain.resolveSibling(KEY_FOLDER).resolve(KEY_FILE)
    if (key.exists()) key.copyTo(to.resolve(KEY_FOLDER).resolve(KEY_FILE))
    return to.resolve(plain.name)
  }

  /** A private in-memory database, for tests. */
  fun inMemory(): ServerDatabase =
    Room.inMemoryDatabaseBuilder<ServerDatabase> { ServerDatabase_Impl() }
      .configure(BundledSQLiteDriver())

  private fun open(file: Path, driver: SQLiteDriver): ServerDatabase =
    Room.databaseBuilder<ServerDatabase>(file.toString()) { ServerDatabase_Impl() }
      .configure(driver)

  private fun RoomDatabase.Builder<ServerDatabase>.configure(driver: SQLiteDriver): ServerDatabase =
    setDriver(driver).setQueryCoroutineContext(Dispatchers.IO).addCallback(SeedCallback).build()

  private object SeedCallback : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) {
      SiteSeed.insert(connection, SiteSeed.load())
    }
  }
}
