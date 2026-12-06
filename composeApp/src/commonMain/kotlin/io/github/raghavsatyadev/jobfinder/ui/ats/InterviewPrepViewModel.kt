package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.jobfinder.shared.api.ServerEvent
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepStatus
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ScanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** State of [InterviewPrepDialog]: where the interview prep stands. */
data class InterviewPrepUiState(
  val loading: Boolean = true,
  val status: InterviewPrepStatus? = null,
  val loadFailed: Boolean = false,
)

sealed interface InterviewPrepEvent {
  data object Write : InterviewPrepEvent
}

/** Loads and requests on-demand interview prep for [jobId]. */
class InterviewPrepViewModel(
  private val jobId: Long,
  private val repository: InterviewPrepRepository,
  private val scans: ScanRepository,
) : ViewModel() {
  private val _state = MutableStateFlow(InterviewPrepUiState())
  val state: StateFlow<InterviewPrepUiState> = _state.asStateFlow()

  init {
    viewModelScope.launch { load(write = false) }
    viewModelScope.launch {
      scans.events.collect { event ->
        if (event is ServerEvent.InterviewPrepReady && event.jobId == jobId) load(write = false)
      }
    }
  }

  fun onEvent(event: InterviewPrepEvent) {
    when (event) {
      InterviewPrepEvent.Write -> viewModelScope.launch { load(write = true) }
    }
  }

  private suspend fun load(write: Boolean) {
    _state.update { it.copy(loadFailed = false) }
    try {
      var status = repository.requestPrep(jobId, write)
      if (!write && status.state == InterviewPrepState.NONE) {
        status = repository.requestPrep(jobId, write = true)
      }
      _state.update { it.copy(loading = false, status = status) }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      _state.update { it.copy(loading = false, loadFailed = true) }
    }
  }
}
