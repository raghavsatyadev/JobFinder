package io.github.raghavsatyadev.jobfinder.desktop.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import java.lang.management.ManagementFactory
import java.util.concurrent.atomic.AtomicBoolean
import org.slf4j.LoggerFactory

/** Logs how long the JVM took from its start to the first frame of the app's content, once. */
object StartupLog {
  private val log = LoggerFactory.getLogger("jobfinder.startup")
  private val logged = AtomicBoolean(false)

  /** Call from the first composed content; later calls do nothing. */
  fun firstContentDrawn() {
    if (!logged.compareAndSet(false, true)) return
    val started =
      runCatching { ManagementFactory.getRuntimeMXBean().startTime }.getOrNull() ?: return
    log.info(
      "Startup: first content drawn {} ms after JVM start",
      System.currentTimeMillis() - started,
    )
  }
}

/** Put this next to the app's root content: logs once the first frame has been drawn. */
@Composable
fun LogStartupTime() {
  LaunchedEffect(Unit) {
    withFrameNanos {}
    StartupLog.firstContentDrawn()
  }
}
