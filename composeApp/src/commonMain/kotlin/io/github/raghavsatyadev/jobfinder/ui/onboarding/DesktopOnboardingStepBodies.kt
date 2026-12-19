@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_content_copy_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_file_upload
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_wifi_off_filled
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_address_label
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_check
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_connected
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_copied
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_copy_address
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_copy_code
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_offline
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_choose
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_empty
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_remove
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_replace
import io.github.raghavsatyadev.jobfinder.resources.settings_resume_flags_none
import io.github.raghavsatyadev.jobfinder.resources.settings_resume_formats
import io.github.raghavsatyadev.jobfinder.resources.settings_resume_info
import io.github.raghavsatyadev.jobfinder.resources.settings_resume_info_pages
import io.github.raghavsatyadev.jobfinder.resources.settings_resume_uploading
import io.github.raghavsatyadev.jobfinder.resources.setup_qr_description
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeFlag
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
import io.github.raghavsatyadev.jobfinder.ui.ats.text
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.jobs.relativeTime
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** Inline resume upload and parsed audit result for Desktop onboarding. */
@Composable
internal fun ResumeImportStepBody(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val resume = live.resumeInfo

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Surface(
      color = if (resume != null) colors.surfaceContainerHigh else colors.surfaceContainer,
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (resume == null) {
          Text(
            text = stringResource(Res.string.onboarding_resume_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
          )
        } else {
          ParsedResumeDetails(resume = resume, now = live.nowMillis)
        }
      }
    }

    if (live.resumeUploading) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(Res.string.settings_resume_uploading),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
        WavyProgress()
      }
    }

    live.resumeError?.let { error ->
      Text(text = error, style = MaterialTheme.typography.bodyMedium, color = colors.error)
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (live.canPickResume) {
        if (resume == null) {
          Button(
            onClick = actions.onPickResume,
            enabled = !live.resumeUploading,
            shapes = ButtonDefaults.shapes(),
          ) {
            Icon(
              vectorResource(Res.drawable.ic_file_upload),
              null,
              Modifier.size(ButtonDefaults.IconSize),
            )
            Text(
              stringResource(Res.string.onboarding_resume_choose),
              Modifier.padding(start = ButtonDefaults.IconSpacing),
            )
          }
        } else {
          FilledTonalButton(
            onClick = actions.onPickResume,
            enabled = !live.resumeUploading,
            shapes = ButtonDefaults.shapes(),
          ) {
            Icon(
              vectorResource(Res.drawable.ic_file_upload),
              null,
              Modifier.size(ButtonDefaults.IconSize),
            )
            Text(
              stringResource(Res.string.onboarding_resume_replace),
              Modifier.padding(start = ButtonDefaults.IconSpacing),
            )
          }
        }
      }
      if (resume != null) {
        var confirmRemove by remember { mutableStateOf(false) }
        if (confirmRemove) {
          AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(Res.string.onboarding_resume_remove) + "?") },
            text = { Text("This removes your saved resume and clears cached ATS reviews.") },
            confirmButton = {
              TextButton(
                onClick = {
                  confirmRemove = false
                  actions.onRemoveResume()
                }
              ) {
                Text(stringResource(Res.string.onboarding_resume_remove), color = colors.error)
              }
            },
            dismissButton = {
              TextButton(onClick = { confirmRemove = false }) { Text("Cancel") }
            },
          )
        }
        OutlinedButton(
          onClick = { confirmRemove = true },
          enabled = !live.resumeUploading,
          shapes = ButtonDefaults.shapes(),
        ) {
          Icon(
            vectorResource(Res.drawable.ic_delete_outline),
            null,
            Modifier.size(ButtonDefaults.IconSize),
          )
          Text(
            stringResource(Res.string.onboarding_resume_remove),
            Modifier.padding(start = ButtonDefaults.IconSpacing),
          )
        }
      }
    }

    if (live.canPickResume) {
      Text(
        text = stringResource(Res.string.settings_resume_formats),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ParsedResumeDetails(resume: ResumeInfo, now: Long) {
  val colors = MaterialTheme.colorScheme
  val added = if (now > 0L) relativeTime(resume.uploadedAt, now) else "just now"
  val pages = resume.pages
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      vectorResource(Res.drawable.ic_check_circle_filled),
      contentDescription = null,
      tint = colors.primary,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text =
        if (pages != null) {
          stringResource(
            Res.string.settings_resume_info_pages,
            resume.fileName,
            pages,
            resume.words,
            added,
          )
        } else {
          stringResource(Res.string.settings_resume_info, resume.fileName, resume.words, added)
        },
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
    )
  }
  if (resume.flags.isEmpty()) {
    Text(
      text = stringResource(Res.string.settings_resume_flags_none),
      style = MaterialTheme.typography.bodyMedium,
      color = colors.onSurfaceVariant,
    )
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      resume.flags.forEach { flag ->
        Text(
          text = "• ${stringResource(flag.text)}",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
      }
    }
  }
}

/** Inline QR code and pairing address for Desktop onboarding (optional). */
@Composable
internal fun DesktopPhoneLinkStepBody(
  live: JobFinderOnboardingLiveState,
  answers: OnboardingAnswers,
  onUpdateAnswers: ((OnboardingAnswers) -> OnboardingAnswers) -> Unit,
  actions: JobFinderOnboardingActions,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current
  val copiedTarget = answers.text(JobFinderOnboardingKeys.TEXT_COPIED_TARGET)
  val pairing = live.desktopPairing

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    if (live.desktopPhonePaired) {
      Surface(
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(vectorResource(Res.drawable.ic_check_circle_filled), null, Modifier.size(20.dp))
          Text(
            text = stringResource(Res.string.onboarding_desktop_pair_connected),
            style = MaterialTheme.typography.titleSmall,
          )
        }
      }
    }

    if (pairing != null) {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        val painter = rememberQrCodePainter(pairing.pairingCode)
        // Dark modules on white in both themes so phone scanners read reliably.
        Box(
          Modifier.size(196.dp).background(Color.White, MaterialTheme.shapes.medium).padding(10.dp)
        ) {
          Image(
            painter = painter,
            contentDescription = stringResource(Res.string.setup_qr_description),
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = stringResource(Res.string.onboarding_desktop_pair_address_label),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
          )
          SelectionContainer {
            Text(text = pairing.baseUrl, style = MaterialTheme.typography.titleMedium)
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalButton(
              onClick = {
                clipboard.setText(AnnotatedString(pairing.baseUrl))
                onUpdateAnswers {
                  it.withText(JobFinderOnboardingKeys.TEXT_COPIED_TARGET, "address")
                }
              },
              shapes = ButtonDefaults.shapes(),
            ) {
              Icon(
                vectorResource(Res.drawable.ic_content_copy_filled),
                null,
                Modifier.size(ButtonDefaults.IconSize),
              )
              Text(
                stringResource(
                  if (copiedTarget == "address") Res.string.onboarding_desktop_pair_copied
                  else Res.string.onboarding_desktop_pair_copy_address
                ),
                Modifier.padding(start = ButtonDefaults.IconSpacing),
              )
            }
            OutlinedButton(
              onClick = {
                clipboard.setText(AnnotatedString(pairing.pairingCode))
                onUpdateAnswers { it.withText(JobFinderOnboardingKeys.TEXT_COPIED_TARGET, "code") }
              },
              shapes = ButtonDefaults.shapes(),
            ) {
              Text(
                stringResource(
                  if (copiedTarget == "code") Res.string.onboarding_desktop_pair_copied
                  else Res.string.onboarding_desktop_pair_copy_code
                )
              )
            }
          }
        }
      }
    } else {
      Surface(
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              vectorResource(Res.drawable.ic_wifi_off_filled),
              contentDescription = null,
              tint = colors.error,
            )
            Text(
              text = stringResource(Res.string.onboarding_desktop_pair_offline),
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          }
          OutlinedButton(
            onClick = actions.onCheckDesktopServer,
            shapes = ButtonDefaults.shapes(),
          ) {
            Icon(
              vectorResource(Res.drawable.ic_refresh_filled),
              null,
              Modifier.size(ButtonDefaults.IconSize),
            )
            Text(
              stringResource(Res.string.onboarding_desktop_pair_check),
              Modifier.padding(start = ButtonDefaults.IconSpacing),
            )
          }
        }
      }
    }
  }
}

@Preview(name = "Resume Step Light", widthDp = 440, showBackground = true)
@Composable
private fun ResumeImportStepLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    ResumeImportStepBody(
      live =
        JobFinderOnboardingLiveState(
          resumeInfo = SampleData.resume.copy(flags = listOf(ResumeFlag.NO_SKILLS_SECTION)),
          nowMillis = SampleData.NOW,
        ),
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(
  name = "Resume Step Dark",
  widthDp = 440,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ResumeImportStepDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    ResumeImportStepBody(
      live = JobFinderOnboardingLiveState(resumeInfo = null),
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(name = "Desktop Phone Link Light", widthDp = 520, showBackground = true)
@Composable
private fun DesktopPhoneLinkLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    DesktopPhoneLinkStepBody(
      live =
        JobFinderOnboardingLiveState(
          desktopPairing =
            PairingInfo(
              baseUrl = "http://192.168.1.20:47821",
              pairingCode = """{"url":"http://192.168.1.20:47821","token":"demo"}""",
            ),
          setupSteps = listOf(SetupStep(SetupStepKind.PHONE, SetupStepState.DONE)),
        ),
      answers = OnboardingAnswers(),
      onUpdateAnswers = {},
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(
  name = "Desktop Phone Link Dark",
  widthDp = 520,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun DesktopPhoneLinkDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    DesktopPhoneLinkStepBody(
      live = JobFinderOnboardingLiveState(desktopPairing = null),
      answers = OnboardingAnswers(),
      onUpdateAnswers = {},
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}
