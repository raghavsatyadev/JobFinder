package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementState
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementStatus
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumeImproveRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ScanRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The fix plan for one job and the edits the user keeps ticked. */
@Immutable
data class ResumeImproveUiState(
  val status: ImprovementStatus? = null,
  val loadFailed: Boolean = false,
  /** Ticked edits; those that need checking start unticked. */
  val taken: Set<Int> = emptySet(),
  /** The changed text is being fetched. */
  val working: Boolean = false,
  val done: ImproveDone? = null,
)

enum class ImproveDone {
  COPIED,
  SAVED,
  FAILED,
}

sealed interface ResumeImproveEvent {
  data object Write : ResumeImproveEvent

  data class Toggle(val id: Int) : ResumeImproveEvent
}

/**
 * The resume fix plan for [jobId]: asks the computer for one when there is none yet, waits for its
 * `ImprovementReady` event, and fetches the resume's text with the ticked edits applied.
 */
class ResumeImproveViewModel(
  private val jobId: Long,
  private val repository: ResumeImproveRepository,
  scan: ScanRepository,
) : ViewModel() {
  private val _state = MutableStateFlow(ResumeImproveUiState())
  val state: StateFlow<ResumeImproveUiState> = _state.asStateFlow()

  init {
    viewModelScope.launch { load(write = false, firstTime = true) }
    viewModelScope.launch {
      scan.events.collect { event ->
        if (event is ServerEvent.ImprovementReady && event.jobId == jobId) load(write = false)
      }
    }
  }

  fun onEvent(event: ResumeImproveEvent) {
    when (event) {
      ResumeImproveEvent.Write -> viewModelScope.launch { load(write = true) }
      is ResumeImproveEvent.Toggle ->
        _state.update { s ->
          s.copy(taken = if (event.id in s.taken) s.taken - event.id else s.taken + event.id)
        }
    }
  }

  /** The changed resume text, or `null` when it could not be fetched. */
  suspend fun improvedText(): String? {
    _state.update { it.copy(working = true, done = null) }
    return try {
      repository.improvedResume(jobId, _state.value.taken.sorted()).text
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      null
    } finally {
      _state.update { it.copy(working = false) }
    }
  }

  fun finished(done: ImproveDone?) = _state.update { it.copy(done = done) }

  private suspend fun load(write: Boolean, firstTime: Boolean = false) {
    _state.update { it.copy(loadFailed = false) }
    try {
      var status = repository.requestImprovement(jobId, write)
      // Opening the dialog is the ask: write one when there is none yet.
      if (firstTime && status.state == ImprovementState.NONE) {
        status = repository.requestImprovement(jobId, write = true)
      }
      val fresh = status.improvement?.createdAt != _state.value.status?.improvement?.createdAt
      _state.update { s ->
        s.copy(
          status = status,
          taken =
            if (fresh) {
              status.improvement?.edits?.filterNot { it.needsCheck }?.map { it.id }?.toSet()
                ?: emptySet()
            } else s.taken,
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      _state.update { it.copy(loadFailed = true) }
    }
  }
}
