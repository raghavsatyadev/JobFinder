package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuEngine
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuMode
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuStatus
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class FastGpuUiState(
  val loading: Boolean = true,
  val status: FastGpuStatus = FastGpuStatus(),
  val selected: FastGpuMode = FastGpuMode.STANDARD,
  val progress: FastGpuProgress? = null,
  val notice: String? = null,
  val error: String? = null,
) {
  val busy: Boolean
    get() =
      progress != null && progress !is FastGpuProgress.Ready && progress !is FastGpuProgress.Failed

  val needsAction: Boolean
    get() = selected != status.activeMode || (selected != FastGpuMode.STANDARD && !status.running)
}

sealed interface FastGpuEvent {
  data class Select(val mode: FastGpuMode) : FastGpuEvent

  data object Apply : FastGpuEvent

  data object Stop : FastGpuEvent

  data object Cancel : FastGpuEvent

  data object Refresh : FastGpuEvent
}

/** Settings -> AI model -> Speed up local AI (desktop with supported NVIDIA GPU). */
class FastGpuViewModel(private val engine: FastGpuEngine) : ViewModel() {
  private val _state = MutableStateFlow(FastGpuUiState())
  val state: StateFlow<FastGpuUiState> = _state.asStateFlow()

  private var work: Job? = null

  init {
    refresh(syncSelected = true)
  }

  fun onEvent(event: FastGpuEvent, onAiSettingsChanged: () -> Unit = {}) {
    when (event) {
      is FastGpuEvent.Select ->
        _state.update { it.copy(selected = event.mode, notice = null, error = null) }
      FastGpuEvent.Apply -> apply(onAiSettingsChanged)
      FastGpuEvent.Stop -> stop()
      FastGpuEvent.Cancel -> cancel()
      FastGpuEvent.Refresh -> refresh(syncSelected = false)
    }
  }

  private fun refresh(syncSelected: Boolean) {
    viewModelScope.launch {
      val s = runCatching { engine.status() }.getOrDefault(FastGpuStatus())
      _state.update { cur ->
        cur.copy(
          loading = false,
          status = s,
          selected = if (syncSelected) s.activeMode else cur.selected,
        )
      }
    }
  }

  private fun apply(onAiSettingsChanged: () -> Unit) {
    val mode = _state.value.selected
    if (_state.value.busy) return
    work?.cancel()
    work = viewModelScope.launch {
      _state.update { it.copy(progress = FastGpuProgress.Starting, notice = null, error = null) }
      try {
        engine.activate(mode).collect { p ->
          when (p) {
            is FastGpuProgress.Ready -> {
              _state.update { it.copy(progress = p, error = null) }
              refresh(syncSelected = true)
              onAiSettingsChanged()
            }
            is FastGpuProgress.Failed -> _state.update { it.copy(progress = p, error = p.reason) }
            else -> _state.update { it.copy(progress = p) }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _state.update {
          it.copy(
            progress = FastGpuProgress.Failed(e.message ?: "Setup failed"),
            error = e.message ?: "Setup failed",
          )
        }
      }
    }
  }

  private fun stop() {
    if (_state.value.busy) return
    viewModelScope.launch {
      runCatching { engine.stop() }
      refresh(syncSelected = false)
    }
  }

  private fun cancel() {
    work?.cancel()
    work = null
    _state.update { it.copy(progress = null, error = null) }
    refresh(syncSelected = false)
  }
}
