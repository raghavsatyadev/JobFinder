package io.github.raghavsatyadev.jobfinder.baselineprofile

import android.content.Intent
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiObject2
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
  val sample = By.text("Try with sample jobs")
  if (device.wait(Until.hasObject(sample), 2_500) && onFresh(sample) { it.click() }) {
    // The process restarts: wait for the jobs list of the relaunched app.
    device.wait(Until.hasObject(By.res("job_card")), 15_000)
  }
  device.waitForIdle()
}

/** Leaves the first-run guide and turns down the logs prompt that opens shortly after it. */
private fun MacrobenchmarkScope.dismissFirstRun() {
  listOf("Skip", "Not now").forEach { label ->
    if (device.wait(Until.hasObject(By.text(label)), 4_000)) onFresh(By.text(label)) { it.click() }
    device.waitForIdle()
  }
}

/**
 * Cold start, then past the first-run screens and into sample mode when it is not on yet. Fails
 * when the jobs list still isn't there, so a blocked run never ships a profile without the main
 * screens.
 */
fun MacrobenchmarkScope.startInSampleMode() {
  coldStart()
  dismissFirstRun()
  enterSampleMode()
  check(device.wait(Until.hasObject(By.res("job_card")), 5_000)) { "The jobs list never appeared" }
}

/** The new-jobs notification's tap, sent straight to the activity: opens the jobs list. */
fun MacrobenchmarkScope.openJobsFromNotification() {
  pressHome()
  startActivityAndWait(Intent(ACTION_OPEN_JOBS).setClassName(packageName, MAIN_ACTIVITY))
  device.wait(Until.hasObject(By.res("job_card")), 5_000)
  device.waitForIdle()
}

/**
 * Taps a tab of the floating tab bar / rail. Only the selected tab shows its label; the others are
 * icons that carry it as their description, so no match means the tab is already open.
 */
fun MacrobenchmarkScope.openTab(label: String) {
  if (device.wait(Until.hasObject(By.desc(label)), 3_000)) onFresh(By.desc(label)) { it.click() }
  device.waitForIdle()
}

/**
 * Scrolls whatever list the screen has down and back up; falls back to raw swipes when none is
 * exposed.
 */
fun MacrobenchmarkScope.scrollScreen(repeats: Int = 2) {
  repeat(repeats) { scrollOnce(Direction.DOWN) }
  repeat(repeats) { scrollOnce(Direction.UP) }
}

private fun MacrobenchmarkScope.scrollOnce(direction: Direction) {
  val flung =
    onFresh(By.scrollable(true)) {
      it.setGestureMargin(device.displayWidth / 5)
      it.fling(direction)
    }
  if (!flung) {
    val x = device.displayWidth / 2
    val h = device.displayHeight
    val (from, to) = if (direction == Direction.DOWN) h * 3 / 4 to h / 4 else h / 4 to h * 3 / 4
    device.swipe(x, from, x, to, 20)
  }
  device.waitForIdle()
}

/**
 * Finds the object afresh for every try: a recomposition or screen transition between the find and
 * the gesture leaves a held UiObject2 stale. False when nothing matches.
 */
private fun MacrobenchmarkScope.onFresh(
  selector: BySelector,
  action: (UiObject2) -> Unit,
): Boolean {
  repeat(3) {
    val target = device.findObject(selector) ?: return false
    try {
      action(target)
      return true
    } catch (_: StaleObjectException) {
      device.waitForIdle()
    }
  }
  return false
}

/**
 * CUJ 1: the jobs list, scrolled, then a job opened (shared-element grow into its detail) and
 * closed.
 */
fun MacrobenchmarkScope.jobsListAndDetailJourney() {
  openTab("Jobs")
  device.wait(Until.hasObject(By.res("job_card")), 5_000)
  scrollScreen()
  if (onFresh(By.res("job_card")) { it.click() }) {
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
