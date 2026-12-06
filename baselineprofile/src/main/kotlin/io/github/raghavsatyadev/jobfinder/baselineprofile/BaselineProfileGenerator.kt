package io.github.raghavsatyadev.jobfinder.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Writes androidCMP/src/<variant>/generated/baselineProfiles via generateBaselineProfile. One
 * startup profile, three critical user journeys and the notification entry point. Every run is in
 * sample mode (in-memory jobs, no computer, no network).
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
  @get:Rule val rule = BaselineProfileRule()

  /** Startup profile: cold start on the pairing screen, then into the app through sample mode. */
  @Test
  fun startup() =
    rule.collect(
      packageName = targetPackage,
      includeInStartupProfile = true,
      maxIterations = 5,
      stableIterations = 3,
    ) {
      startInSampleMode()
    }

  @Test fun jobsListAndDetail() = journey { jobsListAndDetailJourney() }

  @Test fun searches() = journey { searchesJourney() }

  @Test fun aiFiltersAndSettings() = journey { aiFiltersAndSettingsJourney() }

  /** Entry point: the new-jobs notification opens the jobs list on a cold process. */
  @Test fun notificationEntry() = journey { openJobsFromNotification() }

  private fun journey(block: MacrobenchmarkScope.() -> Unit) =
    rule.collect(
      packageName = targetPackage,
      includeInStartupProfile = false,
      maxIterations = 5,
      stableIterations = 3,
    ) {
      startInSampleMode()
      block()
    }
}
