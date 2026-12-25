package io.github.raghavsatyadev.jobfinder

import android.app.Application
import com.russhwolf.settings.SharedPreferencesSettings
import io.github.raghavsatyadev.appkit.diagnostics.AndroidDiagnosticsPlatform
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsConfig
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.jobfinder.cache.PhoneSync
import io.github.raghavsatyadev.jobfinder.client.APP_SCOPE
import io.github.raghavsatyadev.jobfinder.client.clientModule
import io.github.raghavsatyadev.jobfinder.pairing.AddressKeeper
import io.github.raghavsatyadev.jobfinder.pairing.CurrentActivity
import io.github.raghavsatyadev.jobfinder.ui.onboarding.closeUnfinishedSetupGuide
import io.github.raghavsatyadev.jobfinder.ui.onboarding.useOnboardingSettings
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleMode
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

class JobFinderApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    // Commit onboarding writes synchronously so sample mode's immediate exit() never drops them.
    useOnboardingSettings(
      SharedPreferencesSettings(
        getSharedPreferences("${packageName}_preferences", MODE_PRIVATE),
        commit = true,
      )
    )
    val sample = AndroidSampleMode(this)
    // Choosing sample jobs inside the setup guide restarts the process, which can drop the guide's
    // still-pending "done" write. Being in sample mode means the guide is behind the user.
    if (sample.active) closeUnfinishedSetupGuide()
    // Early, so an opted-in crash in the start-up below is kept. Sample mode never prompts, nor do
    // the profile and benchmark builds, whose UI journeys the dialog would block.
    val automated = listOf("benchmark", "nonMinified").any { BuildConfig.BUILD_TYPE.startsWith(it) }
    DiagnosticsManager.initialize(
      DiagnosticsConfig("JobFinder", BuildConfig.VERSION_NAME, "raghavsatyadev/JobFinder"),
      AndroidDiagnosticsPlatform(this),
      promptOnFirstRun = !sample.active && !automated,
    )
    // Sample mode leaves out the computer client: no pairing, no sync, no LAN discovery.
    val data = if (sample.active) sampleModule() else clientModule()
    initKoin(
      config = { androidContext(this@JobFinderApplication) },
      extraModules = listOf(data, androidModule(), module { single<SampleMode> { sample } }),
    )
    registerActivityLifecycleCallbacks(get<CurrentActivity>())
    if (sample.active) return
    get<NewJobsNotifier>().start()
    get<PhoneSync>().start()
    get<AddressKeeper>().start(get(APP_SCOPE))
  }
}
