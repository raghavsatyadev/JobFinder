package io.github.raghavsatyadev.jobfinder.baselineprofile

import android.content.Intent
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

/** The app under test: the `benchmark` build passed in by the Gradle plugin. */
val targetPackage: String
  get() =
    InstrumentationRegistry.getArguments().getString("targetAppId")
      ?: error("targetAppId missing; run through the baselineprofile Gradle tasks")

/** Same value as MainActivity.ACTION_OPEN_JOBS: what tapping the new-jobs notification sends. */
private const val ACTION_OPEN_JOBS = "io.github.raghavsatyadev.jobfinder.OPEN_JOBS"
private const val MAIN_ACTIVITY = "io.github.raghavsatyadev.jobfinder.MainActivity"

/**
 * Cold start to the first frame of whatever the app opens on (the pairing screen on a fresh
 * install).
 */
fun MacrobenchmarkScope.coldStart() {
  pressHome()
  startActivityAndWait()
  device.wait(Until.hasObject(By.pkg(packageName).depth(0)), 5_000)
  device.waitForIdle()
}

/**
 * A fresh install opens on the pairing screen, which needs a computer. "Try with sample jobs"
 * switches to in-memory sample data and restarts the process; the choice is saved, so later
 * launches go straight to the app. Nothing here reaches a network.
 */
fun MacrobenchmarkScope.enterSampleMode() {
  val button = device.wait(Until.findObject(By.text("Try with sample jobs")), 2_500)
  if (button != null) {
    button.click()
    // The process restarts: wait for the tab bar of the relaunched app.
    device.wait(Until.hasObject(By.text("Searches")), 15_000)
  }
  device.waitForIdle()
}

/** Cold start, then into sample mode when it is not on yet. */
fun MacrobenchmarkScope.startInSampleMode() {
  coldStart()
  enterSampleMode()
}

/** The new-jobs notification's tap, sent straight to the activity: opens the jobs list. */
fun MacrobenchmarkScope.openJobsFromNotification() {
  pressHome()
  startActivityAndWait(Intent(ACTION_OPEN_JOBS).setClassName(packageName, MAIN_ACTIVITY))
  device.wait(Until.hasObject(By.res("job_card")), 5_000)
  device.waitForIdle()
}

/** Taps a tab of the floating tab bar / rail by its visible label. */
fun MacrobenchmarkScope.openTab(label: String) {
  device.wait(Until.findObject(By.text(label)), 3_000)?.click()
  device.waitForIdle()
}

/**
 * Scrolls whatever list the screen has down and back up; falls back to raw swipes when none is
 * exposed.
 */
fun MacrobenchmarkScope.scrollScreen(repeats: Int = 2) {
  val list = device.findObject(By.scrollable(true))
  if (list != null) {
    list.setGestureMargin(device.displayWidth / 5)
    repeat(repeats) {
      list.fling(Direction.DOWN)
      device.waitForIdle()
    }
    repeat(repeats) {
      list.fling(Direction.UP)
      device.waitForIdle()
    }
  } else {
    val x = device.displayWidth / 2
    val h = device.displayHeight
    repeat(repeats) {
      device.swipe(x, h * 3 / 4, x, h / 4, 20)
      device.waitForIdle()
    }
    repeat(repeats) {
      device.swipe(x, h / 4, x, h * 3 / 4, 20)
      device.waitForIdle()
    }
  }
}

/**
 * CUJ 1: the jobs list, scrolled, then a job opened (shared-element grow into its detail) and
 * closed.
 */
fun MacrobenchmarkScope.jobsListAndDetailJourney() {
  openTab("Jobs")
  device.wait(Until.hasObject(By.res("job_card")), 5_000)
  scrollScreen()
  device.findObject(By.res("job_card"))?.let {
    it.click()
    device.waitForIdle()
    scrollScreen(repeats = 1)
    device.pressBack()
    device.waitForIdle()
  }
}

/** CUJ 2: the saved searches (links) tab. */
fun MacrobenchmarkScope.searchesJourney() {
  openTab("Searches")
  scrollScreen()
  openTab("Jobs")
}

/** CUJ 3: AI filters, then Settings. */
fun MacrobenchmarkScope.aiFiltersAndSettingsJourney() {
  openTab("AI filters")
  scrollScreen()
  openTab("Settings")
  scrollScreen(repeats = 3)
  openTab("Jobs")
}
