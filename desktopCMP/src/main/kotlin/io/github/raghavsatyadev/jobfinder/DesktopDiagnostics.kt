package io.github.raghavsatyadev.jobfinder

import io.github.raghavsatyadev.appkit.diagnostics.DesktopDiagnosticsPlatform
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsConfig
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager

/**
 * Local, opt-in crash and bug reports for the windowed app; nothing is kept until the user opts in.
 */
internal fun initDiagnostics() {
  // jpackage sets the version in the installed app; a Gradle run has none.
  val version = System.getProperty("jpackage.app-version") ?: "dev"
  DiagnosticsManager.initialize(
    DiagnosticsConfig("JobFinder", version, "raghavsatyadev/JobFinder"),
    DesktopDiagnosticsPlatform("JobFinder"),
  )
}
