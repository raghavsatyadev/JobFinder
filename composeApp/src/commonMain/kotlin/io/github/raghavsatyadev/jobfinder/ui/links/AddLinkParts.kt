@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.links

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_warning_amber_filled
import io.github.raghavsatyadev.jobfinder.resources.links_add_another
import io.github.raghavsatyadev.jobfinder.resources.links_add_done
import io.github.raghavsatyadev.jobfinder.resources.links_add_done_jobs
import io.github.raghavsatyadev.jobfinder.resources.links_add_done_no_jobs
import io.github.raghavsatyadev.jobfinder.resources.links_add_done_parse_failed
import io.github.raghavsatyadev.jobfinder.resources.links_add_done_title
import io.github.raghavsatyadev.jobfinder.resources.links_add_save
import io.github.raghavsatyadev.jobfinder.resources.links_add_save_anyway
import io.github.raghavsatyadev.jobfinder.resources.links_add_saving
import io.github.raghavsatyadev.jobfinder.shared.api.CreateLinkResponse
import io.github.raghavsatyadev.jobfinder.ui.components.DriftingShape
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** A warning block: the page showed no job list. */
@Composable
internal fun Notice(title: String, text: String) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
    shape = MaterialTheme.shapes.large,
    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
  ) {
    Row(Modifier.padding(16.dp)) {
      Icon(vectorResource(Res.drawable.ic_warning_amber_filled), contentDescription = null)
      Spacer(Modifier.width(12.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

/** The screen's one action: full width and medium height. */
@Composable
internal fun SaveButton(saving: Boolean, anyway: Boolean, onClick: () -> Unit) {
  val height = ButtonDefaults.MediumContainerHeight
  Button(
    onClick = onClick,
    enabled = !saving,
    shapes = ButtonDefaults.shapesFor(height),
    contentPadding = ButtonDefaults.contentPaddingFor(height),
    modifier = Modifier.fillMaxWidth().heightIn(min = height),
  ) {
    if (saving) {
      LoadingIndicator(Modifier.size(24.dp))
      Spacer(Modifier.width(12.dp))
    }
    Text(
      stringResource(
        when {
          saving -> Res.string.links_add_saving
          anyway -> Res.string.links_add_save_anyway
          else -> Res.string.links_add_save
        }
      ),
      style = ButtonDefaults.textStyleFor(height),
    )
  }
}

/** The hero moment of the screen: the search is saved, with the jobs found on its page. */
@Composable
internal fun Created(created: CreateLinkResponse, onDone: () -> Unit, onAddAnother: () -> Unit) {
  Column(
    Modifier.fillMaxWidth().padding(top = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      DriftingShape(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialShapes.Sunny,
        size = 160.dp,
      )
      Icon(
        vectorResource(Res.drawable.ic_check_circle_filled),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(56.dp),
      )
    }
    Text(
      stringResource(Res.string.links_add_done_title),
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
    Text(
      created.link.title,
      style = MaterialTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
    )
    val count = created.newJobIds.size
    Text(
      when {
        created.parseFailed -> stringResource(Res.string.links_add_done_parse_failed)
        count == 0 -> stringResource(Res.string.links_add_done_no_jobs)
        else -> pluralStringResource(Res.plurals.links_add_done_jobs, count, count)
      },
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      OutlinedButton(onClick = onAddAnother, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.links_add_another))
      }
      Button(onClick = onDone, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.links_add_done))
      }
    }
  }
}
