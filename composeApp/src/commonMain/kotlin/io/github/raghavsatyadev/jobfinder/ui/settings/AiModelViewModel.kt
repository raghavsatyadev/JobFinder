package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.LogLevel
import io.github.raghavsatyadev.jobfinder.shared.model.AiProvider
import io.github.raghavsatyadev.jobfinder.shared.model.AiSettings
import io.github.raghavsatyadev.jobfinder.ui.platform.AiChoice
import io.github.raghavsatyadev.jobfinder.ui.platform.AiChoiceState
import io.github.raghavsatyadev.jobfinder.ui.platform.AiTestResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the AI section last did, shown under its buttons. */
sealed interface AiNotice {
  data object Saved : AiNotice

  data object Works : AiNotice

  data object KeyMissing : AiNotice

  data object ModelBlank : AiNotice

  data object SaveFailed : AiNotice

  data class Failed(val reason: String) : AiNotice
}

@Immutable
data class AiUiState(
  val loading: Boolean = true,
  val saved: AiSettings = AiSettings(),
  val provider: AiProvider = AiProvider.OLLAMA,
  val model: String = AiProvider.OLLAMA.suggestedModel,
  val baseUrl: String = "",
  /** A key typed now; never the saved one, which the UI can't read. */
  val key: String = "",
  val keysSaved: Set<AiProvider> = emptySet(),
  val keysAvailable: Boolean = true,
  val testing: Boolean = false,
  val saving: Boolean = false,
  val notice: AiNotice? = null,
) {
  val keySaved: Boolean
    get() = provider in keysSaved

  val changed: Boolean
    get() = draft() != saved || key.isNotBlank()

  fun draft() =
    AiSettings(
      provider,
      model.trim(),
      baseUrl.trim().takeIf {
        (provider == AiProvider.CUSTOM || provider == AiProvider.OLLAMA) && it.isNotEmpty()
      },
    )
}

sealed interface AiUiEvent {
  data class SetProvider(val provider: AiProvider) : AiUiEvent

  data class SetModel(val model: String) : AiUiEvent

  data class SetBaseUrl(val url: String) : AiUiEvent

  data class SetKey(val key: String) : AiUiEvent

  data object RemoveKey : AiUiEvent

  data object Test : AiUiEvent

  data object Save : AiUiEvent

  data object Reload : AiUiEvent
}

/** Settings → AI model: local Ollama or an online provider with the user's own key. */
class AiModelViewModel(private val choice: AiChoice) : ViewModel() {
  private val _state = MutableStateFlow(AiUiState())
  val state: StateFlow<AiUiState> = _state.asStateFlow()

  init {
    viewModelScope.launch {
      try {
        show(choice.load())
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        _state.update { it.copy(loading = false) }
      }
    }
  }

  fun onEvent(event: AiUiEvent) {
    when (event) {
      is AiUiEvent.SetProvider -> pick(event.provider)
      is AiUiEvent.SetModel -> _state.update { it.copy(model = event.model, notice = null) }
      is AiUiEvent.SetBaseUrl -> _state.update { it.copy(baseUrl = event.url, notice = null) }
      is AiUiEvent.SetKey -> _state.update { it.copy(key = event.key, notice = null) }
      AiUiEvent.RemoveKey -> save(key = "")
      AiUiEvent.Test -> test()
      AiUiEvent.Save -> save(key = _state.value.key.takeIf { it.isNotBlank() })
      AiUiEvent.Reload -> reload()
    }
  }

  private fun reload() {
    viewModelScope.launch {
      try {
        show(choice.load())
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        DiagnosticsManager.log(LogLevel.WARN, "AiModel", "Could not reload AI model settings", e)
        _state.update { it.copy(loading = false, notice = AiNotice.Failed(e.message.orEmpty())) }
      }
    }
  }

  private fun show(loaded: AiChoiceState) {
    val saved = loaded.settings
    _state.update {
      it.copy(
        loading = false,
        saved = saved,
        provider = saved.provider,
        model = saved.model,
        baseUrl = saved.baseUrl.orEmpty(),
        key = "",
        keysSaved = loaded.keysSaved,
        keysAvailable = loaded.keysAvailable,
      )
    }
  }

  /** Another provider starts from its saved model, or the one it suggests. */
  private fun pick(provider: AiProvider) {
    _state.update {
      val saved = it.saved
      it.copy(
        provider = provider,
        model = if (saved.provider == provider) saved.model else provider.suggestedModel,
        baseUrl = if (saved.provider == provider) saved.baseUrl.orEmpty() else "",
        key = "",
        notice = null,
      )
    }
  }

  /** Why [state] can't be used yet, or `null`. */
  private fun problem(state: AiUiState): AiNotice? =
    when {
      state.model.isBlank() -> AiNotice.ModelBlank
      state.provider.needsKey && !state.keySaved && state.key.isBlank() -> AiNotice.KeyMissing
      else -> null
    }

  private fun test() {
    val now = _state.value
    if (now.testing) return
    problem(now)?.let { notice ->
      return _state.update { it.copy(notice = notice) }
    }
    _state.update { it.copy(testing = true, notice = null) }
    viewModelScope.launch {
      val notice =
        try {
          when (val result = choice.test(now.draft(), now.key.takeIf { it.isNotBlank() })) {
            AiTestResult.Ok -> AiNotice.Works
            AiTestResult.KeyMissing -> AiNotice.KeyMissing
            is AiTestResult.Failed -> AiNotice.Failed(result.reason)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          AiNotice.Failed(e.message.orEmpty())
        }
      _state.update { it.copy(testing = false, notice = notice) }
    }
  }

  private fun save(key: String?) {
    val now = _state.value
    if (now.saving) return
    if (key == null) {
      problem(now)?.let { notice ->
        return _state.update { it.copy(notice = notice) }
      }
    }
    _state.update { it.copy(saving = true, notice = null) }
    viewModelScope.launch {
      try {
        show(choice.save(now.draft(), key))
        _state.update { it.copy(saving = false, notice = AiNotice.Saved) }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        _state.update { it.copy(saving = false, notice = AiNotice.SaveFailed) }
      }
    }
  }
}
