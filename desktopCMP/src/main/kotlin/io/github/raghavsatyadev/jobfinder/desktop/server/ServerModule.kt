package io.github.raghavsatyadev.jobfinder.desktop.server

import io.github.raghavsatyadev.jobfinder.desktop.mcp.McpDesktopTools
import io.github.raghavsatyadev.jobfinder.desktop.secrets.DesktopDeviceBackupKeys
import io.github.raghavsatyadev.jobfinder.desktop.secrets.DpapiSecretStore
import io.github.raghavsatyadev.jobfinder.server.ai.AiService
import io.github.raghavsatyadev.jobfinder.server.ai.JobReports
import io.github.raghavsatyadev.jobfinder.server.ai.LlmClient
import io.github.raghavsatyadev.jobfinder.server.ai.PromptBook
import io.github.raghavsatyadev.jobfinder.server.ai.SecretStore
import io.github.raghavsatyadev.jobfinder.server.db.ServerDatabase
import io.github.raghavsatyadev.jobfinder.server.db.ServerDatabaseFactory
import io.github.raghavsatyadev.jobfinder.server.forms.FormAnswersService
import io.github.raghavsatyadev.jobfinder.server.http.ApiDependencies
import io.github.raghavsatyadev.jobfinder.server.http.ApiServerHost
import io.github.raghavsatyadev.jobfinder.server.http.PairedPhones
import io.github.raghavsatyadev.jobfinder.server.http.PairingRequests
import io.github.raghavsatyadev.jobfinder.server.http.RestoreRequests
import io.github.raghavsatyadev.jobfinder.server.http.ServerIdentity
import io.github.raghavsatyadev.jobfinder.server.mcp.JobFinderMcp
import io.github.raghavsatyadev.jobfinder.server.mcp.McpDependencies
import io.github.raghavsatyadev.jobfinder.server.mcp.McpServerHost
import io.github.raghavsatyadev.jobfinder.server.mcp.McpSetupStep
import io.github.raghavsatyadev.jobfinder.server.nativehost.FormMessages
import io.github.raghavsatyadev.jobfinder.server.nativehost.JobUrlLookup
import io.github.raghavsatyadev.jobfinder.server.nativehost.NativeHostLink
import io.github.raghavsatyadev.jobfinder.server.parsing.JobPageParsers
import io.github.raghavsatyadev.jobfinder.server.parsing.custom.OllamaCustomJobsParser
import io.github.raghavsatyadev.jobfinder.server.repository.LocalJobsRepository
import io.github.raghavsatyadev.jobfinder.server.repository.LocalLinksRepository
import io.github.raghavsatyadev.jobfinder.server.repository.LocalMatchingRepository
import io.github.raghavsatyadev.jobfinder.server.repository.LocalNotesRepository
import io.github.raghavsatyadev.jobfinder.server.repository.LocalSettingsRepository
import io.github.raghavsatyadev.jobfinder.server.repository.LocalSitesRepository
import io.github.raghavsatyadev.jobfinder.server.scan.BrowserPool
import io.github.raghavsatyadev.jobfinder.server.scan.JobScanner
import io.github.raghavsatyadev.jobfinder.server.scan.PageScraper
import io.github.raghavsatyadev.jobfinder.server.scan.Scanner
import io.github.raghavsatyadev.jobfinder.server.scan.ServerEvents
import io.github.raghavsatyadev.jobfinder.server.scan.UnavailableScanner
import io.github.raghavsatyadev.jobfinder.server.service.AdvancedMatchingFilter
import io.github.raghavsatyadev.jobfinder.server.service.AiWorkPause
import io.github.raghavsatyadev.jobfinder.server.service.BackupService
import io.github.raghavsatyadev.jobfinder.server.service.CustomBoards
import io.github.raghavsatyadev.jobfinder.server.service.JobIngestService
import io.github.raghavsatyadev.jobfinder.server.service.JobRetention
import io.github.raghavsatyadev.jobfinder.server.service.JobsCsvExporter
import io.github.raghavsatyadev.jobfinder.server.service.LinkService
import io.github.raghavsatyadev.jobfinder.server.service.MergedJobCheck
import io.github.raghavsatyadev.jobfinder.server.service.NewJobsRecheck
import io.github.raghavsatyadev.jobfinder.server.service.NoteFiles
import io.github.raghavsatyadev.jobfinder.server.service.OllamaJobCheck
import io.github.raghavsatyadev.jobfinder.server.service.ats.AtsService
import io.github.raghavsatyadev.jobfinder.server.service.ats.InterviewPrepService
import io.github.raghavsatyadev.jobfinder.server.service.ats.OllamaAtsModel
import io.github.raghavsatyadev.jobfinder.server.service.ats.ResumeImproveService
import io.github.raghavsatyadev.jobfinder.server.service.ghost.CareersMatcher
import io.github.raghavsatyadev.jobfinder.server.service.ghost.CareersReader
import io.github.raghavsatyadev.jobfinder.server.service.ghost.GhostService
import io.github.raghavsatyadev.jobfinder.server.service.insights.InsightsService
import io.github.raghavsatyadev.jobfinder.server.service.insights.ScraperInsightPages
import io.github.raghavsatyadev.jobfinder.server.service.resume.ResumePdfService
import io.github.raghavsatyadev.jobfinder.server.service.tips.TipsFacts
import io.github.raghavsatyadev.jobfinder.server.service.tips.TipsService
import io.github.raghavsatyadev.jobfinder.server.service.translate.AiJobTranslator
import io.github.raghavsatyadev.jobfinder.server.service.translate.TranslationService
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.backup.DeviceBackupKeys
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.BackupRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.FormAnswersRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.GhostRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.InsightsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.JobReportRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.JobsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.LinksRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.MatchingRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.NotesRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumeImproveRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumePdfRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SettingsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.SitesRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.TipsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.TranslationRepository
import io.github.raghavsatyadev.jobfinder.ui.help.helpMarkdown
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import java.io.File
import java.nio.file.Path
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * The embedded server in the desktop Koin graph. The UI gets the shared repository interfaces bound
 * to the in-process implementations (no HTTP round trip); [ApiServerHost] serves the same objects
 * to paired phones.
 *
 * @param dataDir `%LOCALAPPDATA%\jobfinder-data`.
 */
fun serverModule(dataDir: File) = module {
  single<ServerDatabase> { ServerDatabaseFactory.create(databasePath(dataDir)) } onClose
    {
      it?.close()
    }
  single {
    LocalJobsRepository(
      get<ServerDatabase>().jobsDao(),
      atsSummary = { get<AtsService>().summary(it) },
      translation = { get<TranslationService>().translation(it) },
    )
  } bind JobsRepository::class
  single { LocalLinksRepository(get<ServerDatabase>().linksDao()) } bind LinksRepository::class
  single { LocalSitesRepository(get<ServerDatabase>().sitesDao()) } bind SitesRepository::class
  single { LocalNotesRepository(get<ServerDatabase>().notesDao()) } bind NotesRepository::class
  single { LocalMatchingRepository(get<ServerDatabase>().advancedMatchingDao()) } bind
    MatchingRepository::class
  // The UI's SettingsRepository is bound in desktopUiModule (it also restarts the API server).
  single {
    val events = get<ServerEvents>()
    LocalSettingsRepository(get<ServerDatabase>().settingsDao()) {
      events.emit(ServerEvent.DetailLayoutChanged)
    }
  }

  single { ServerEvents() }
  // The scan pipeline needs the browser pool, which only the running app binds (desktopModule).
  single<Scanner> { getOrNull<JobScanner>() ?: UnavailableScanner() }
  // API keys sit in DPAPI files next to the database, never in it.
  single<SecretStore> { DpapiSecretStore.forThisComputer(dataDir.resolve(SECRETS_DIR).toPath()) }
  // Locks the backups saved without a password; kept like the API keys.
  single<DeviceBackupKeys> {
    DesktopDeviceBackupKeys(
      get(),
      dataDir.resolve(SECRETS_DIR).resolve(DesktopDeviceBackupKeys.NAME).toPath(),
    )
  }
  includes(aiServerModule(dataDir))
  single {
    JobPageParsers(
      customParser =
        OllamaCustomJobsParser(
          get(),
          get(),
          preferences = { get<MatchingRepository>().getConfig().prompt.ifBlank { null } },
          listInstructions = { get<PromptBook>().instructions(PromptId.PARSE_LIST) },
          descriptionInstructions = {
            get<PromptBook>().instructions(PromptId.PARSE_DESCRIPTION)
          },
        )
    )
  }
  single {
    // The ATS review rides in the filter's request when both go to the same online model.
    AdvancedMatchingFilter(
      get(),
      MergedJobCheck(
        get(),
        OllamaJobCheck(get(), get()) { get<PromptBook>().instructions(PromptId.MATCHING) },
        riders = { listOf(get<AtsService>()) },
        usage = get(),
      ),
      instructions = { get<PromptBook>().instructions(PromptId.MATCHING) },
    )
  }
  single { JobIngestService(get(), get(), get()) }
  // "Shouldn't be in New": the AI's second look at a job the user reported.
  single {
    val db = get<ServerDatabase>()
    JobReports(
      db.jobsDao(),
      db.advancedMatchingDao(),
      get(),
      get(),
      get(),
      usage = get(),
      instructions = { get<PromptBook>().instructions(PromptId.MATCHING) },
    )
  } bind JobReportRepository::class
  single { CustomBoards(get()) }
  single {
    JobRetention(
      get<ServerDatabase>().jobsDao(),
      scannerSettings = { get<LocalSettingsRepository>().getScannerSettings() },
    )
  }
  single {
    LinkService(
      get(),
      get(),
      get(),
      getOrNull<BrowserPool>()?.let { PageScraper(it) },
      customBoards = get(),
    )
  }
  single(ATS_SCOPE) { CoroutineScope(SupervisorJob() + Dispatchers.Default) } onClose
    {
      it?.cancel()
    }
  single { AiWorkPause(get<LocalSettingsRepository>().scannerSettings, get(ATS_SCOPE)) }
  // Checks again the jobs in New the current AI filter has not answered for.
  single {
    NewJobsRecheck(get<ServerDatabase>().jobsDao(), get(), get<Scanner>(), get(), pause = get())
  }
  // The MCP server for AI agents on this computer.
  single {
    val koin = getKoin()
    McpServerHost(
      JobFinderMcp.server(
        McpDependencies(
          jobs = get(),
          links = get(),
          sites = get(),
          linkService = get(),
          matching = get(),
          settings = get(),
          scanner = get(),
          keys = get(),
          prompts = getOrNull(),
          ats = getOrNull(),
          resumeText = { get<ServerDatabase>().resumeDao().get()?.text },
          appHelp = { helpMarkdown() },
          setupSteps = {
            koin.getOrNull<SetupAssistant>()?.steps?.value.orEmpty().map {
              McpSetupStep(
                it.kind.name.lowercase(),
                it.state.name.lowercase(),
                it.problem?.name?.lowercase(),
                it.kind.optional,
              )
            }
          },
          appVersion = System.getProperty(APP_VERSION_PROPERTY).orEmpty(),
          // The UI's settings move the API server when the port changes; tests have none.
          serverSettings = {
            koin.getOrNull<SettingsRepository>() ?: koin.get<LocalSettingsRepository>()
          },
          ai = { koin.getOrNull<AiService>() },
          resumePdf = { koin.getOrNull<ResumePdfRepository>() },
          formAnswers = { koin.getOrNull<FormAnswersRepository>() },
          backups = { koin.getOrNull<BackupRepository>() },
          notes = { koin.getOrNull<NotesRepository>() },
          automaticBackups = { koin.getOrNull<BackupService>()?.automaticBackups().orEmpty() },
          deviceKeys = { koin.getOrNull<DeviceBackupKeys>() },
          // Bound only in the app, not in the server-only module.
          desktopTools = koin.getOrNull<McpDesktopTools>()?.tools().orEmpty(),
        )
      ),
      get(),
    )
  } onClose
    {
      it?.stop()
    }
  // Scores jobs against the resume in the background, on the same model client as matching.
  single {
    val db = get<ServerDatabase>()
    AtsService(
        db.resumeDao(),
        db.atsReviewsDao(),
        db.jobsDao(),
        OllamaAtsModel(get(), get()) { get<PromptBook>().instructions(PromptId.ATS_REVIEW) },
        get(),
        pause = get(),
        filterKey = { get<AdvancedMatchingFilter>().key() },
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind AtsRepository::class
  // Company ratings and salary, read in the scan browsers one page at a time.
  single {
    val db = get<ServerDatabase>()
    InsightsService(
        db.insightsDao(),
        db.jobsDao(),
        getOrNull<BrowserPool>()?.let { ScraperInsightPages(PageScraper(it)) },
        get(),
        aiPause = get(),
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind InsightsRepository::class
  // Whether the company's own careers site lists each job, from the hosts' public job lists.
  single {
    val db = get<ServerDatabase>()
    GhostService(
        db.ghostDao(),
        db.jobsDao(),
        CareersReader(LlmClient.defaultHttpClient()),
        CareersMatcher(get(), get()) { get<PromptBook>().instructions(PromptId.GHOST_MATCH) },
        get(),
        aiPause = get(),
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind GhostRepository::class
  // Negotiation tips, written by the AI when the user asks.
  single {
    TipsService(
        get<ServerDatabase>().tipsDao(),
        get<ServerDatabase>().jobsDao(),
        get(),
        facts = { jobId ->
          TipsFacts(
            review = runCatching { get<AtsRepository>().requestReview(jobId).review }.getOrNull(),
            insights =
              runCatching { get<InsightsRepository>().requestInsights(jobId).insights }.getOrNull(),
            ghost =
              runCatching { get<GhostRepository>().requestGhostCheck(jobId).check }.getOrNull(),
          )
        },
        events = get(),
        usage = get(),
        instructions = { get<PromptBook>().instructions(PromptId.NEGOTIATION_TIPS) },
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind TipsRepository::class
  // Jobs in another language, translated into the user's language.
  single {
    val settings = get<LocalSettingsRepository>()
    TranslationService(
        get<ServerDatabase>().translationsDao(),
        get<ServerDatabase>().jobsDao(),
        AiJobTranslator(get(), get()),
        get(),
        target = { settings.getScannerSettings().translateTo },
        targetChanges = settings.scannerSettings.map { it.translateTo }.distinctUntilChanged(),
        pause = get(),
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind TranslationRepository::class
  // Resume fix plans for one job, written by the AI when the user asks; the resume goes where
  // ATS work is routed.
  single {
    ResumeImproveService(
        get<ServerDatabase>().resumeDao(),
        get<ServerDatabase>().jobsDao(),
        get(),
        review = { get<AtsService>().storedReview(it) },
        events = get(),
        usage = get(),
        instructions = { get<PromptBook>().instructions(PromptId.RESUME_IMPROVE) },
        knownElsewhere = { get<ResumePdfService>().linkedInText() },
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind ResumeImproveRepository::class
  single {
    InterviewPrepService(
        get<ServerDatabase>().resumeDao(),
        get<ServerDatabase>().jobsDao(),
        get(),
        review = { get<AtsService>().storedReview(it) },
        events = get(),
        usage = get(),
        instructions = { get<PromptBook>().instructions(PromptId.INTERVIEW_PREP) },
      )
      .also { it.start(get(ATS_SCOPE)) }
  } bind InterviewPrepRepository::class
  // Resume PDFs, general and per job, from the resume and the LinkedIn data; no AI.
  single {
    ResumePdfService(
      get<ServerDatabase>().resumeProfileDao(),
      get<ServerDatabase>().resumeDao(),
      get<ServerDatabase>().jobsDao(),
      review = { get<AtsService>().storedReview(it) },
      improve = get(),
    )
  } bind ResumePdfRepository::class
  single { JobsCsvExporter(get(), get()) }
  single { NoteFiles(dataDir.resolve(NOTES_DIR).toPath()) }
  single {
    BackupService(
      db = get(),
      // The UI's settings restart the API server when the port changes; tests have none.
      settings = { getOrNull<SettingsRepository>() ?: get<LocalSettingsRepository>() },
      matching = get(),
      noteFiles = get(),
      events = get(),
      backupDir = dataDir.resolve(BACKUP_DIR).toPath(),
      appVersion = System.getProperty(APP_VERSION_PROPERTY).orEmpty(),
      restoreResume = { get<AtsService>().restoreResume(it) },
      jobsCsv = { get<JobsCsvExporter>().export() },
      deviceKeys = get(),
      afterImport = {
        get<AtsService>().retryFailed()
        // The scan pipeline is bound only in the app, not in the server-only module.
        getOrNull<JobScanner>()?.resumeProcessing()
      },
    )
  } bind BackupRepository::class
  single { ServerIdentity.load(dataDir.resolve(SERVER_ID_FILE).toPath()) }
  single { PairingRequests(token = { get<LocalSettingsRepository>().pairingToken() }) }
  single { PairedPhones(dataDir.resolve(PHONE_PAIRED_FILE).toPath()) }
  single { RestoreRequests() }
  single {
    ApiDependencies(
      jobs = get(),
      links = get(),
      sites = get(),
      notes = get(),
      matching = get(),
      settings = get(),
      linkService = get(),
      scanner = get(),
      events = get(),
      csv = get(),
      noteFiles = get(),
      identity = get(),
      pairingRequests = get(),
      phones = get(),
      ats = get(),
      insights = get(),
      prompts = get(),
      ghost = get(),
      tips = get(),
      translation = get(),
      improve = get(),
      interviewPrep = get(),
      resumePdf = get(),
      backup = get(),
      restoreRequests = get(),
      reports = get(),
    )
  }
  single { ApiServerHost.forApi(get()) }
  single { JobUrlLookup(get<ServerDatabase>().jobsDao()) { get<AtsService>().summary(it) } }
  // Application form answers from the browser extension: desktop only, never served to the phone.
  single {
    val db = get<ServerDatabase>()
    FormAnswersService(db.formAnswersDao(), db.jobsDao(), db.resumeDao(), get(), get())
  } bind FormAnswersRepository::class
  // The browser extension's native host connects here; EmbeddedServer starts and stops it.
  single {
    NativeHostLink(
      connectionFile = dataDir.resolve(NativeHostLink.CONNECTION_FILE).toPath(),
      appVersion = System.getProperty(APP_VERSION_PROPERTY).orEmpty(),
      jobs = get(),
      forms = FormMessages(get()),
      probePort = get<McpServerHost>().healthPort,
    )
  }
}

/** The database in the data folder, for [ServerDatabaseFactory]. */
fun databasePath(dataDir: File): Path = dataDir.resolve(DB_FILE).toPath()

/** Background work of the ATS scorer and the company insights reader. */
private val ATS_SCOPE = named("atsScope")
private const val DB_FILE = "jobfinder.db"
private const val NOTES_DIR = "notes"
private const val SECRETS_DIR = "secrets"

/** The OpenCode child's own (empty) config folder, so the user's global config stays out. */
/** Partial downloads of models added from a link; empty once Ollama has them. */
private const val BACKUP_DIR = "backups"
/** Set by the installer's launcher; empty when run from the build. */
private const val APP_VERSION_PROPERTY = "jpackage.app-version"
private const val SERVER_ID_FILE = "server-id"
private const val PHONE_PAIRED_FILE = "phone-paired"
