package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.client.APP_SCOPE
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.ui.ats.InterviewPrepViewModel
import io.github.raghavsatyadev.jobfinder.ui.ats.ResumeImproveViewModel
import io.github.raghavsatyadev.jobfinder.ui.navigation.JobDetailRoute
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlin.time.Clock
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin bindings of the jobs feature. */
val jobsUiModule = module {
  single { JobChanges() }
  single<JobsClock> { JobsClock { Clock.System.now().toEpochMilliseconds() } }
  single<JobFilterStore> { SettingsJobFilterStore() }
  viewModel { JobsListViewModel(get(), get(), get(), get(), get(), get()) }
  viewModel { params -> ResumeImproveViewModel(params.get(), get(), get()) }
  viewModel { params -> InterviewPrepViewModel(params.get(), get(), get()) }
  viewModel { params ->
    val args = params.get<JobDetailArgs>()
    JobDetailViewModel(
      args.jobId,
      args.preview,
      get(),
      get(),
      get(),
      get(),
      get(),
      get(),
      get(),
      getOrNull(),
      getOrNull(),
      getOrNull(),
      getOrNull(),
      getOrNull(),
      getOrNull(),
      getOrNull(APP_SCOPE),
    )
  }
}

/**
 * The job feed: status tabs, filters and the job list. [onOpenJob] opens a job in the detail pane.
 */
@Composable
fun JobsListPane(selectedJobId: Long?, onOpenJob: (Job) -> Unit) {
  JobsListScreen(selectedJobId, onOpenJob)
}

/** One job in the detail pane. [onClose] leaves the detail (single-pane layouts). */
@Composable
fun JobDetailPane(route: JobDetailRoute, onClose: () -> Unit) {
  JobDetailView(route.jobId, route.preview, onClose)
}

/** The detail pane before a job is picked (two-pane layouts). */
@Composable
fun JobDetailPlaceholder() {
  JobDetailPlaceholderContent()
}

@Preview(name = "Placeholder Light", widthDp = 480, heightDp = 640, showBackground = true)
@Composable
private fun JobDetailPlaceholderLightPreview() {
  PreviewHost(darkTheme = false) { JobDetailPlaceholder() }
}

@Preview(
  name = "Placeholder Dark",
  widthDp = 480,
  heightDp = 640,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobDetailPlaceholderDarkPreview() {
  PreviewHost(darkTheme = true) { JobDetailPlaceholder() }
}
