@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergySnackbarHost
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete_all
import io.github.raghavsatyadev.jobfinder.resources.jobs_archive_all_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_archive_all_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_all_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_all_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_title
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.shared.model.ScanState
import io.github.raghavsatyadev.jobfinder.shared.model.WorkMode
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.components.ErrorState
import io.github.raghavsatyadev.jobfinder.ui.components.LoadingState
import io.github.raghavsatyadev.jobfinder.ui.components.LocalScrollBars
import io.github.raghavsatyadev.jobfinder.ui.components.ScrollBars
import io.github.raghavsatyadev.jobfinder.ui.components.icon
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun JobsListScreen(
  selectedJobId: Long?,
  onOpenJob: (Job) -> Unit,
  viewModel: JobsListViewModel = koinViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val snackbar = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message -> message.text()?.let { snackbar.showSnackbar(it) } }
  }
  val clock = koinInject<JobsClock>()
  val koin = getKoin()
  val canPull = remember(koin) { koin.getOrNull<DesktopFeatures>() == null }
  JobsListContent(
    state = state,
    selectedJobId = selectedJobId,
    now = clock.now(),
    canPull = canPull,
    snackbar = snackbar,
    onEvent = viewModel::onEvent,
    onOpenJob = onOpenJob,
  )
}

/** The job feed drawn from [state]; [JobsListScreen] feeds it from its ViewModel. */
@Composable
fun JobsListContent(
  state: JobsListUiState,
  selectedJobId: Long?,
  now: Long,
  snackbar: SnackbarHostState = remember { SnackbarHostState() },
  onEvent: (JobsListEvent) -> Unit = {},
  onOpenJob: (Job) -> Unit = {},
  canPull: Boolean = true,
) {
  var showFilters by rememberSaveable { mutableStateOf(false) }
  var confirmBulk by remember { mutableStateOf<JobStatus?>(null) }
  var pendingDelete by remember { mutableStateOf<Job?>(null) }
  var searchFocused by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val focus = remember { FocusRequester() }
  val scope = rememberCoroutineScope()
  val jobs = state.jobs.orEmpty()

  fun open(job: Job) {
    onOpenJob(job)
    focus.requestFocus()
  }

  // Keyboard, as in the old app: arrows move the selection, Ctrl/Cmd+A archives the selected job
  // and Ctrl/Cmd+D asks to delete it, Left/Right switch tabs. Ignored while typing a search.
  fun onKey(event: KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyDown || searchFocused) return false
    val index = jobs.indexOfFirst { it.id == selectedJobId }
    val selected = jobs.getOrNull(index)
    val command = event.isCtrlPressed || event.isMetaPressed
    return when {
      event.key == Key.DirectionDown && !command -> {
        val next = jobs.getOrNull(if (index < 0) 0 else index + 1) ?: return true
        open(next)
        scope.launch { listState.ensureVisible(jobs.indexOf(next)) }
        true
      }
      event.key == Key.DirectionUp && !command -> {
        val previous = jobs.getOrNull(index - 1) ?: return true
        open(previous)
        scope.launch { listState.ensureVisible(index - 1) }
        true
      }
      event.key == Key.DirectionLeft || event.key == Key.DirectionRight -> {
        val tab = FeedTabs.indexOf(state.openTab)
        val step = if (event.key == Key.DirectionLeft) -1 else 1
        onEvent(FeedTabs[(tab + step + FeedTabs.size) % FeedTabs.size].select())
        true
      }
      command && event.key == Key.A -> {
        if (selected != null && selected.status != JobStatus.ARCHIVED) {
          (jobs.getOrNull(index + 1) ?: jobs.getOrNull(index - 1))?.let(::open)
          onEvent(JobsListEvent.ChangeStatus(selected.id, JobStatus.ARCHIVED))
        }
        selected != null
      }
      command && event.key == Key.D -> {
        if (selected != null) pendingDelete = selected
        selected != null
      }
      else -> false
    }
  }

  LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

  // New search results start at the top. The list otherwise stays on the job it was showing, which
  // hides better matches above it.
  val currentJobs by rememberUpdatedState(state.jobs)
  var shownSearch by remember { mutableStateOf(state.searchText) }
  LaunchedEffect(state.searchText) {
    if (state.searchText == shownSearch) return@LaunchedEffect
    shownSearch = state.searchText
    withTimeoutOrNull(SEARCH_RESULTS_WAIT_MS) { snapshotFlow { currentJobs }.drop(1).first() }
      ?: return@LaunchedEffect
    listState.requestScrollToItem(0)
  }

  // Scrolling down hides the search, the tabs and the floating tab bar; scrolling up shows them.
  val bars = LocalScrollBars.current ?: remember { ScrollBars() }
  DisposableEffect(bars) { onDispose { bars.visible = true } }
  val atTop by remember {
    derivedStateOf {
      listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
    }
  }
  // Kept while typing a search, and at the top of the list, where there is nothing to make room
  // for.
  val showHeader = bars.visible || searchFocused || atTop
  val animate = animationsEnabled()
  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = screenInsets(),
    snackbarHost = { EnergySnackbarHost(snackbar) },
    modifier = Modifier.onPreviewKeyEvent(::onKey).focusRequester(focus).focusable(),
  ) { padding ->
    Column(Modifier.fillMaxSize().paddingAbove(padding).nestedScroll(bars.connection)) {
      AnimatedVisibility(
        visible = showHeader,
        enter = if (animate) expandVertically() + fadeIn() else EnterTransition.None,
        exit = if (animate) shrinkVertically() + fadeOut() else ExitTransition.None,
      ) {
        JobsHeroHeader(
          state = state,
          onEvent = onEvent,
          onOpenFilters = { showFilters = true },
          onConfirmBulk = { confirmBulk = it },
          onSearchFocus = { searchFocused = it },
        )
      }
      ScanProgress(state)
      val pull = rememberPullToRefreshState()
      // A mouse wheel past the top starts a pull it never lets go of: the computer has no pull to
      // refresh (it lists new jobs itself).
      PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = { onEvent(JobsListEvent.Refresh) },
        state = pull,
        enabled = canPull,
        indicator = {
          // The computer has no pull, but its menu's Refresh still shows the spinner.
          if (canPull || state.refreshing) {
            PullToRefreshDefaults.LoadingIndicator(
              state = pull,
              isRefreshing = state.refreshing,
              modifier = Modifier.align(Alignment.TopCenter),
            )
          }
        },
        modifier = Modifier.fillMaxSize(),
      ) {
        val list = state.jobs
        var newHadJobs by remember { mutableStateOf(false) }
        var caughtUp by remember { mutableStateOf<Int?>(null) }
        LaunchedEffect(state.status, state.isFiltered, list?.size) {
          when {
            state.status != JobStatus.NEW || state.isFiltered -> {
              newHadJobs = false
              caughtUp = null
            }
            !list.isNullOrEmpty() -> {
              newHadJobs = true
              caughtUp = null
            }
            list != null && newHadJobs -> {
              newHadJobs = false
              caughtUp = (caughtUp ?: 0) + 1
            }
          }
        }
        when {
          list == null && state.failed ->
            ErrorState(
              stringResource(Res.string.common_error_generic),
              onRetry = { onEvent(JobsListEvent.Reload) },
            )
          list == null -> LoadingState()
          list.isEmpty() && !state.loading -> EmptyJobs(state, onEvent, caughtUp)
          list.isEmpty() -> LoadingState()
          else ->
            JobList(
              state = state,
              jobs = list,
              selectedJobId = selectedJobId,
              now = now,
              listState = listState,
              onOpen = ::open,
              onArchive = { onEvent(JobsListEvent.ChangeStatus(it.id, JobStatus.ARCHIVED)) },
              onDelete = { pendingDelete = it },
              onStar = { onEvent(JobsListEvent.ToggleStar(it.id)) },
              onLoadMore = { onEvent(JobsListEvent.LoadMore) },
            )
        }
      }
    }
  }

  if (showFilters) {
    JobFilterSheet(
      filter = state.filter,
      sites = state.sites,
      links = state.links,
      onApply = { onEvent(JobsListEvent.ApplyFilter(it)) },
      onDismiss = { showFilters = false },
    )
  }

  confirmBulk?.let { to ->
    val tab = stringResource(state.status.label)
    val delete = to == JobStatus.DELETED
    ConfirmDialog(
      icon =
        if (delete) vectorResource(Res.drawable.ic_delete_outline)
        else vectorResource(Res.drawable.ic_archive),
      title =
        stringResource(
          if (delete) Res.string.jobs_delete_all_title else Res.string.jobs_archive_all_title,
          tab,
        ),
      text =
        stringResource(
          if (delete) Res.string.jobs_delete_all_text else Res.string.jobs_archive_all_text
        ),
      confirmLabel =
        stringResource(
          if (delete) Res.string.jobs_action_delete_all else Res.string.jobs_action_archive_all
        ),
      onConfirm = {
        confirmBulk = null
        onEvent(if (delete) JobsListEvent.DeleteAll else JobsListEvent.ArchiveAll)
      },
      onDismiss = { confirmBulk = null },
    )
  }

  pendingDelete?.let { job ->
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_outline),
      title = stringResource(Res.string.jobs_delete_title),
      text = stringResource(Res.string.jobs_delete_text),
      confirmLabel = stringResource(Res.string.jobs_action_delete),
      onConfirm = {
        pendingDelete = null
        if (job.id == selectedJobId) {
          val index = jobs.indexOfFirst { it.id == job.id }
          (jobs.getOrNull(index + 1) ?: jobs.getOrNull(index - 1))?.let(::open)
        }
        onEvent(JobsListEvent.ChangeStatus(job.id, JobStatus.DELETED))
      },
      onDismiss = { pendingDelete = null },
    )
  }
}

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListLightPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(state = JobsPreviewData.list(), selectedJobId = null, now = JobsPreviewData.NOW)
  }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobsListDarkPreview() {
  PreviewHost(darkTheme = true) {
    JobsListContent(state = JobsPreviewData.list(), selectedJobId = null, now = JobsPreviewData.NOW)
  }
}

@Preview(name = "Two-Pane Wide", widthDp = 1120, heightDp = 760, showBackground = true)
@Composable
private fun JobsListWideLightPreview() {
  PreviewHost(darkTheme = false) {
    Row(Modifier.fillMaxSize()) {
      Box(Modifier.weight(0.45f).fillMaxHeight()) {
        JobsListContent(
          state = JobsPreviewData.list(),
          selectedJobId = 1L,
          now = JobsPreviewData.NOW,
          canPull = false,
        )
      }
      Box(
        Modifier.fillMaxHeight()
          .width(1.dp)
          .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
      )
      Box(Modifier.weight(0.55f).fillMaxHeight()) {
        JobDetailContent(state = JobsPreviewData.detail(1L), now = JobsPreviewData.NOW)
      }
    }
  }
}

@Preview(name = "Scanning", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListScanningPreview() {
  val scan = ScanState(scanning = true, startedAt = SampleData.NOW, linksTotal = 3, linksDone = 1)
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.list(scan = scan),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListEmptyPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.empty(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Empty Filtered", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListEmptyFilteredPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.empty().copy(filter = JobFilter(workModes = listOf(WorkMode.REMOTE))),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListLoadingPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.loading(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListErrorPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.error(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

/** Longer than a search takes; after this, a change to the list has another cause. */
private const val SEARCH_RESULTS_WAIT_MS = 5_000L

private suspend fun LazyListState.ensureVisible(index: Int) {
  if (index < 0) return
  val visible = layoutInfo.visibleItemsInfo
  val first = visible.firstOrNull()?.index ?: 0
  val last = visible.lastOrNull()?.index ?: 0
  if (index <= first || index >= last) animateScrollToItem(index)
}
