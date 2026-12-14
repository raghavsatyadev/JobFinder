package io.github.raghavsatyadev.jobfinder.update

import android.content.Context
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.appkit.updater.GitHubReleasesClient
import io.github.raghavsatyadev.appkit.updater.android.AndroidGitHubUpdater
import io.github.raghavsatyadev.jobfinder.BuildConfig
import io.github.raghavsatyadev.jobfinder.pairing.CurrentActivity
import org.koin.core.module.Module

/**
 * Dev builds update themselves from GitHub Releases through AppKit's installer
 * (`:updater-android-installer`, a DevImplementation dependency only). The Prod (Google Play)
 * source set binds nothing, so no update UI shows and GitHub is never called there.
 */
internal fun Module.bindSelfUpdater() {
  single<AppUpdates> {
    val activities = get<CurrentActivity>()
    AndroidGitHubUpdater(
      context = get<Context>(),
      client =
        GitHubReleasesClient(
          owner = "raghavsatyadev",
          repo = "JobFinder",
          userAgent = "JobFinder/${BuildConfig.VERSION_NAME}",
        ),
      currentVersion = BuildConfig.VERSION_NAME,
      currentActivity = { activities.current },
    )
  }
}
