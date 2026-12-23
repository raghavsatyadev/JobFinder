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
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlinx.coroutines.Dispatchers
import org.slf4j.LoggerFactory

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

  /** `%LOCALAPPDATA%\jobfinder` (`~/.local/share/jobfinder` off Windows). */
  fun defaultDataDir(): Path {
    val base =
      System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }?.let { Path.of(it) }
        ?: Path.of(System.getProperty("user.home"), ".local", "share")
    return base.resolve("jobfinder")
  }

  /** `%LOCALAPPDATA%\jobfinder\jobfinder.db`. */
  fun defaultPath(): Path = defaultDataDir().resolve("jobfinder.db")

  private val log = LoggerFactory.getLogger(ServerDatabaseFactory::class.java)

  /**
   * Opens (and creates, with parent folders) the database [path] names.
   *
   * On Windows (DPAPI) and Linux (Secret Service keyring over D-Bus) the data is kept encrypted in
   * [encryptedFile] beside [path], and an unencrypted database at [path] is moved there first. On
   * Linux [prepare] decides that; without an earlier call it runs here, and can throw.
   */
  fun create(path: Path = defaultPath()): ServerDatabase {
    val plain = path.toAbsolutePath()
    plain.parent.createDirectories()
    val encrypted = encryptedFile(plain)
    if (isLinux) {
      prepare(plain)
      val driver = linuxDrivers.getValue(plain)
      return open(if (driver is EncryptedDatabaseDriver) encrypted else plain, driver)
    }
    if (!encryptedDatabaseAvailable && !encrypted.exists()) {
      return open(plain, BundledSQLiteDriver())
    }
    return open(encrypted, encryptedDriver(plain))
  }

  /**
   * On Linux, reads the key of the database [path] names from the system keyring, which may ask the
   * user to unlock it, so [create] then opens without asking. Throws [DatabaseKeyStoreException]
   * when existing encrypted data cannot be read now; a later call tries again. Does nothing on
   * other systems. Blocks: call it off the main thread.
   *
   * Data that was never encrypted stays usable: with no working keyring it is opened unencrypted,
   * and the next start tries to encrypt it again.
   */
  @Synchronized
  fun prepare(path: Path = defaultPath()) {
    val plain = path.toAbsolutePath()
    if (!isLinux || linuxDrivers.containsKey(plain)) return
    plain.parent.createDirectories()
    val encrypted = encryptedFile(plain)
    val encryptedBefore = encrypted.exists() || hasUnreadableDatabase(plain)
    linuxDrivers[plain] =
      if (!encryptedBefore && !encryptedDatabaseAvailable) {
        log.info("No usable system keyring; keeping the database unencrypted")
        BundledSQLiteDriver()
      } else {
        val driver = encryptedDriver(plain)
        try {
          driver.prepare(encrypted.toString())
          driver
        } catch (e: DatabaseKeyStoreException) {
          if (encryptedBefore) throw e
          log.warn("The keyring did not take a key; keeping the database unencrypted for now", e)
          BundledSQLiteDriver()
        }
      }
  }

  /**
   * After [prepare] failed with [DatabaseKeyStoreException.Reason.KEY_MISSING]: moves the encrypted
   * data aside and starts an empty database. Only call this after the user agreed.
   */
  @Synchronized
  fun startEmpty(path: Path = defaultPath()) {
    val plain = path.toAbsolutePath()
    val driver = encryptedDriver(plain)
    driver.startEmpty(encryptedFile(plain).toString())
    linuxDrivers[plain] = driver
  }

  private val isLinux = System.getProperty("os.name").orEmpty().startsWith("Linux")

  /** The driver [prepare] chose for each unencrypted path. */
  private val linuxDrivers = ConcurrentHashMap<Path, SQLiteDriver>()

  private fun encryptedDriver(plain: Path) =
    EncryptedDatabaseDriver(
      appId = KEY_ENTROPY,
      plainFile = plain.toFile(),
      keyDir = plain.resolveSibling(KEY_FOLDER).toFile(),
      keyFileName = KEY_FILE,
    )

  /** True when an encrypted database was moved aside: this data must not become plain again. */
  private fun hasUnreadableDatabase(plain: Path): Boolean {
    val folder = plain.resolveSibling(KEY_FOLDER).resolve("unreadable_database")
    return folder.isDirectory() && folder.listDirectoryEntries().isNotEmpty()
  }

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
