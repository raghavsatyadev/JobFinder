package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.jobfinder.shared.model.FormAnswer
import io.github.raghavsatyadev.jobfinder.shared.repository.FormAnswersRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class FormAnswersUiState(
  /** `null` until loaded. */
  val answers: List<FormAnswer>? = null,
  val query: String = "",
  /** How many matching answers are listed; "Show more" adds a page. */
  val shown: Int = FORM_ANSWERS_PAGE,
  val loadFailed: Boolean = false,
  val changeFailed: Boolean = false,
  /** The answer in the edit dialog and its text there. */
  val editing: FormAnswer? = null,
  val draft: String = "",
  val confirmDelete: FormAnswer? = null,
  val confirmDeleteAll: Boolean = false,
)

sealed interface FormAnswersEvent {
  data object Load : FormAnswersEvent

  data class Query(val text: String) : FormAnswersEvent

  data object ShowMore : FormAnswersEvent

  data class Edit(val answer: FormAnswer) : FormAnswersEvent

  data class Draft(val text: String) : FormAnswersEvent

  data object SaveEdit : FormAnswersEvent

  data object CancelEdit : FormAnswersEvent

  data class AskDelete(val answer: FormAnswer) : FormAnswersEvent

  data object ConfirmDelete : FormAnswersEvent

  data object CancelDelete : FormAnswersEvent

  data object AskDeleteAll : FormAnswersEvent

  data object ConfirmDeleteAll : FormAnswersEvent
}

/** Settings → Form answers: the answers the browser extension saved, to read, edit and delete. */
class FormAnswersViewModel(private val repository: FormAnswersRepository) : ViewModel() {
  private val _state = MutableStateFlow(FormAnswersUiState())
  val state: StateFlow<FormAnswersUiState> = _state.asStateFlow()

  fun onEvent(event: FormAnswersEvent) {
    when (event) {
      FormAnswersEvent.Load -> load()
      is FormAnswersEvent.Query ->
        _state.update { it.copy(query = event.text, shown = FORM_ANSWERS_PAGE) }
      FormAnswersEvent.ShowMore -> _state.update { it.copy(shown = it.shown + FORM_ANSWERS_PAGE) }
      is FormAnswersEvent.Edit ->
        _state.update { it.copy(editing = event.answer, draft = event.answer.value) }
      is FormAnswersEvent.Draft -> _state.update { it.copy(draft = event.text) }
      FormAnswersEvent.CancelEdit -> _state.update { it.copy(editing = null, draft = "") }
      FormAnswersEvent.SaveEdit -> saveEdit()
      is FormAnswersEvent.AskDelete -> _state.update { it.copy(confirmDelete = event.answer) }
      FormAnswersEvent.CancelDelete ->
        _state.update { it.copy(confirmDelete = null, confirmDeleteAll = false) }
      FormAnswersEvent.AskDeleteAll -> _state.update { it.copy(confirmDeleteAll = true) }
      FormAnswersEvent.ConfirmDeleteAll -> deleteAll()
      FormAnswersEvent.ConfirmDelete -> delete()
    }
  }

  private fun load() {
    _state.update { it.copy(loadFailed = false) }
    change(onFail = { it.copy(loadFailed = true) }) {
      val answers = repository.listAnswers()
      _state.update { it.copy(answers = answers) }
    }
  }

  private fun saveEdit() {
    val editing = _state.value.editing ?: return
    val text = _state.value.draft.trim()
    _state.update { it.copy(editing = null, draft = "") }
    if (text.isEmpty() || text == editing.value) return
    change {
      val saved = repository.updateAnswer(editing.id, text)
      _state.update { s ->
        s.copy(answers = s.answers?.map { if (it.id == saved.id) saved else it })
      }
    }
  }

  private fun delete() {
    val answer = _state.value.confirmDelete ?: return
    _state.update { it.copy(confirmDelete = null) }
    change {
      repository.deleteAnswer(answer.id)
      _state.update { s ->
        s.copy(answers = s.answers?.filterNot { it.id == answer.id })
      }
    }
  }

  private fun deleteAll() {
    _state.update { it.copy(confirmDeleteAll = false) }
    change {
      repository.deleteAllAnswers()
      _state.update { it.copy(answers = emptyList(), query = "") }
    }
  }

  private fun change(
    onFail: (FormAnswersUiState) -> FormAnswersUiState = { it.copy(changeFailed = true) },
    work: suspend () -> Unit,
  ) {
    _state.update { it.copy(changeFailed = false) }
    viewModelScope.launch {
      try {
        work()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        _state.update(onFail)
      }
    }
  }
}
