package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyCheckbox
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.improve_blanks
import io.github.raghavsatyadev.jobfinder.resources.improve_gains
import io.github.raghavsatyadev.jobfinder.resources.improve_new
import io.github.raghavsatyadev.jobfinder.resources.improve_new_numbers
import io.github.raghavsatyadev.jobfinder.resources.improve_new_skills
import io.github.raghavsatyadev.jobfinder.resources.improve_now
import io.github.raghavsatyadev.jobfinder.resources.improve_section_experience
import io.github.raghavsatyadev.jobfinder.resources.improve_section_other
import io.github.raghavsatyadev.jobfinder.resources.improve_section_projects
import io.github.raghavsatyadev.jobfinder.resources.improve_section_skills
import io.github.raghavsatyadev.jobfinder.resources.improve_section_summary
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeEdit
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeSection
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** One edit: tick to keep it, what it replaces and what it says now, and what to check. */
@Composable
internal fun EditCard(edit: ResumeEdit, taken: Boolean, onToggle: () -> Unit) {
  GlassPanel(
    shape = MaterialTheme.shapes.medium,
    hue = if (taken) EnergyHue.Emerald else null,
    glow = { if (taken) 0.22f else 0f },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      EnergyCheckbox(checked = taken, onCheckedChange = { onToggle() }, hue = EnergyHue.Emerald)
      SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(edit.section.label) + " · " + edit.reason,
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            stringResource(Res.string.improve_now, edit.before),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            stringResource(Res.string.improve_new, edit.after),
            style = MaterialTheme.typography.bodyMedium,
          )
          if (edit.gains.isNotEmpty()) {
            Text(
              stringResource(Res.string.improve_gains, edit.gains.joinToString(", ")),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Check(edit.newSkills, Res.string.improve_new_skills)
          Check(edit.newNumbers, Res.string.improve_new_numbers)
          Check(edit.blanks, Res.string.improve_blanks)
        }
      }
    }
  }
}

@Composable
private fun Check(items: List<String>, text: StringResource) {
  if (items.isEmpty()) return
  Text(
    stringResource(text, items.joinToString(", ")),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.error,
  )
}

@Composable
internal fun Muted(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

private val ResumeSection.label: StringResource
  get() =
    when (this) {
      ResumeSection.SUMMARY -> Res.string.improve_section_summary
      ResumeSection.EXPERIENCE -> Res.string.improve_section_experience
      ResumeSection.SKILLS -> Res.string.improve_section_skills
      ResumeSection.PROJECTS -> Res.string.improve_section_projects
      ResumeSection.OTHER -> Res.string.improve_section_other
    }
