package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_scan_error
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_upload_error
import io.github.raghavsatyadev.jobfinder.shared.api.ApiFailure
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/** Pairing and resume state held across configuration changes during first setup. */
@Immutable
internal data class OnboardingSessionState(
  val pairingBusy: Boolean = false,
  val approvalCode: String? = null,
  val pairingError: String? = null,
  val resumeInfo: ResumeInfo? = null,
  val resumeUploading: Boolean = false,
  val resumeError: String? = null,
)

/**
 * Owns in-flight pairing requests and resume uploads during onboarding so rotating the phone does
 * not cancel an active approval code or file upload.
 */
internal class OnboardingSessionViewModel(
  private val pairing: PhonePairing?,
  private val ats: AtsRepository?,
  private val filePicker: FilePicker?,
) : ViewModel() {
  private val _state = MutableStateFlow(OnboardingSessionState())
  val state: StateFlow<OnboardingSessionState> = _state.asStateFlow()

  private var pairingJob: Job? = null
  private var resumeJob: Job? = null
  private var lastResumeAddress: String? = UNSET_ADDRESS

  fun onScreenEntered() {
    lastResumeAddress = UNSET_ADDRESS
    clearErrors()
  }

  fun refreshResumeIfNeeded(pairedAddress: String?) {
    val repo = ats ?: return
    if (pairedAddress == lastResumeAddress) return
    resumeJob?.cancel()
    resumeJob = viewModelScope.launch {
      try {
        val info = repo.getResume()
        lastResumeAddress = pairedAddress
        _state.update { it.copy(resumeInfo = info) }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        // Offline phone before pairing: ignore silently; leave lastResumeAddress unset to retry.
      }
    }
  }

  fun pairWithInput(raw: String) {
    val phone = pairing ?: return
    if (_state.value.pairingBusy || raw.isBlank()) return
    pairingJob?.cancel()
    pairingJob = viewModelScope.launch {
      _state.update { it.copy(pairingBusy = true, pairingError = null, approvalCode = null) }
      val error =
        try {
          if (raw.trimStart().startsWith("{")) {
            phone.pair(raw.trim())
          } else {
            phone.requestApproval(raw.trim()) { code ->
              _state.update { it.copy(approvalCode = code) }
            }
          }
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          PairingError.DESKTOP_DID_NOT_ANSWER
        }
      val message = error?.let { getString(it.messageResource) }
      _state.update { it.copy(pairingBusy = false, approvalCode = null, pairingError = message) }
    }
  }

  fun pairDiscovered(computer: FoundComputer) {
    val phone = pairing ?: return
    _state.update { it.copy(pairingError = null) }
    if (computer.savedKey != null) {
      phone.select(computer.savedKey)
    } else {
      pairWithInput(computer.address)
    }
  }

  fun scanQr() {
    val phone = pairing ?: return
    if (_state.value.pairingBusy) return
    viewModelScope.launch {
      _state.update { it.copy(pairingError = null) }
      val scanned =
        try {
          phone.scanCode()
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          val message = getString(Res.string.onboarding_phone_scan_error)
          _state.update { it.copy(pairingError = message) }
          null
        }
      if (!scanned.isNullOrBlank()) pairWithInput(scanned)
    }
  }

  fun clearErrors() {
    _state.update { it.copy(pairingError = null, resumeError = null) }
  }

  fun cancelPairing() {
    pairingJob?.cancel()
    pairingJob = null
    _state.update { it.copy(pairingBusy = false, approvalCode = null, pairingError = null) }
  }

  fun pickAndUploadResume() {
    val picker = filePicker ?: return
    val repo = ats ?: return
    if (_state.value.resumeUploading) return
    viewModelScope.launch {
      val picked =
        try {
          picker.pickResume()
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          null
        } ?: return@launch
      _state.update { it.copy(resumeUploading = true, resumeError = null) }
      try {
        val uploaded = repo.uploadResume(picked.name, picked.bytes)
        _state.update { it.copy(resumeInfo = uploaded, resumeUploading = false) }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        val message =
          (e as? ApiFailure)?.message ?: getString(Res.string.onboarding_resume_upload_error)
        _state.update { it.copy(resumeUploading = false, resumeError = message) }
      }
    }
  }

  fun removeResume() {
    val repo = ats ?: return
    if (_state.value.resumeUploading) return
    viewModelScope.launch {
      _state.update { it.copy(resumeError = null) }
      try {
        repo.deleteResume()
        _state.update { it.copy(resumeInfo = null) }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        val message = (e as? ApiFailure)?.message ?: getString(Res.string.common_error_generic)
        _state.update { it.copy(resumeError = message) }
      }
    }
  }

  private companion object {
    const val UNSET_ADDRESS = "\u0000"
  }
}
