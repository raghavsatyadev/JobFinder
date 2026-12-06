@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.help_a_apply
import io.github.raghavsatyadev.jobfinder.resources.help_a_away
import io.github.raghavsatyadev.jobfinder.resources.help_a_desktop
import io.github.raghavsatyadev.jobfinder.resources.help_a_filter
import io.github.raghavsatyadev.jobfinder.resources.help_a_free_ai
import io.github.raghavsatyadev.jobfinder.resources.help_a_key_gemini
import io.github.raghavsatyadev.jobfinder.resources.help_a_key_groq
import io.github.raghavsatyadev.jobfinder.resources.help_a_key_nvidia
import io.github.raghavsatyadev.jobfinder.resources.help_a_key_openrouter
import io.github.raghavsatyadev.jobfinder.resources.help_a_keyboard
import io.github.raghavsatyadev.jobfinder.resources.help_a_resume_pdf
import io.github.raghavsatyadev.jobfinder.resources.help_a_sleep
import io.github.raghavsatyadev.jobfinder.resources.help_collapse
import io.github.raghavsatyadev.jobfinder.resources.help_expand
import io.github.raghavsatyadev.jobfinder.resources.help_faq_title
import io.github.raghavsatyadev.jobfinder.resources.help_guides_title
import io.github.raghavsatyadev.jobfinder.resources.help_q_apply
import io.github.raghavsatyadev.jobfinder.resources.help_q_away
import io.github.raghavsatyadev.jobfinder.resources.help_q_desktop
import io.github.raghavsatyadev.jobfinder.resources.help_q_filter
import io.github.raghavsatyadev.jobfinder.resources.help_q_free_ai
import io.github.raghavsatyadev.jobfinder.resources.help_q_key_gemini
import io.github.raghavsatyadev.jobfinder.resources.help_q_key_groq
import io.github.raghavsatyadev.jobfinder.resources.help_q_key_nvidia
import io.github.raghavsatyadev.jobfinder.resources.help_q_key_openrouter
import io.github.raghavsatyadev.jobfinder.resources.help_q_keyboard
import io.github.raghavsatyadev.jobfinder.resources.help_q_resume_pdf
import io.github.raghavsatyadev.jobfinder.resources.help_q_sleep
import io.github.raghavsatyadev.jobfinder.resources.help_search
import io.github.raghavsatyadev.jobfinder.resources.help_search_clear
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_archive
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_archive_keys
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_delete
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_delete_keys
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_select
import io.github.raghavsatyadev.jobfinder.resources.help_shortcut_select_keys
import io.github.raghavsatyadev.jobfinder.resources.help_shortcuts_title
import io.github.raghavsatyadev.jobfinder.resources.help_title
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_expand_more_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_search_filled
import io.github.raghavsatyadev.jobfinder.ui.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal data class Faq(val question: StringResource, val answer: StringResource)

internal data class Shortcut(val keys: StringResource, val action: StringResource)

internal val FAQS: ImmutableList<Faq> =
  persistentListOf(
    Faq(Res.string.help_q_desktop, Res.string.help_a_desktop),
    Faq(Res.string.help_q_apply, Res.string.help_a_apply),
    Faq(Res.string.help_q_filter, Res.string.help_a_filter),
    Faq(Res.string.help_q_sleep, Res.string.help_a_sleep),
    Faq(Res.string.help_q_away, Res.string.help_a_away),
    Faq(Res.string.help_q_keyboard, Res.string.help_a_keyboard),
    Faq(Res.string.help_q_free_ai, Res.string.help_a_free_ai),
    Faq(Res.string.help_q_resume_pdf, Res.string.help_a_resume_pdf),
    Faq(Res.string.help_q_key_nvidia, Res.string.help_a_key_nvidia),
    Faq(Res.string.help_q_key_groq, Res.string.help_a_key_groq),
    Faq(Res.string.help_q_key_openrouter, Res.string.help_a_key_openrouter),
    Faq(Res.string.help_q_key_gemini, Res.string.help_a_key_gemini),
  )

internal val SHORTCUTS: ImmutableList<Shortcut> =
  persistentListOf(
    Shortcut(Res.string.help_shortcut_select_keys, Res.string.help_shortcut_select),
    Shortcut(Res.string.help_shortcut_archive_keys, Res.string.help_shortcut_archive),
    Shortcut(Res.string.help_shortcut_delete_keys, Res.string.help_shortcut_delete),
  )

/**
 * The app's Help as Markdown: the guides, the questions and answers and the shortcuts, in the app's
 * language. AI agents read it through the MCP server.
 */
suspend fun helpMarkdown(): String = buildString {
  append("# ").append(getString(Res.string.help_title)).append("\n\n")
  append("## ").append(getString(Res.string.help_guides_title)).append("\n\n")
  append(guidesMarkdown())
  append("## ").append(getString(Res.string.help_faq_title)).append("\n\n")
  for (faq in FAQS) {
    append("### ").append(getString(faq.question)).append("\n\n")
    append(getString(faq.answer)).append("\n\n")
  }
  append("## ").append(getString(Res.string.help_shortcuts_title)).append("\n\n")
  for (shortcut in SHORTCUTS) {
    append("- ").append(getString(shortcut.keys)).append(": ").append(getString(shortcut.action))
    append('\n')
  }
}

/** A pill search field with a clear button. */
@Composable
internal fun HelpSearchField(query: String, onChange: (String) -> Unit) {
  OutlinedTextField(
    value = query,
    onValueChange = onChange,
    placeholder = { Text(stringResource(Res.string.help_search)) },
    leadingIcon = {
      Icon(vectorResource(Res.drawable.ic_search_filled), contentDescription = null)
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconTooltip(stringResource(Res.string.help_search_clear)) {
          IconButton(onClick = { onChange("") }, shapes = IconButtonDefaults.shapes()) {
            Icon(
              vectorResource(Res.drawable.ic_close_filled),
              stringResource(Res.string.help_search_clear),
            )
          }
        }
      }
    },
    singleLine = true,
    shape = CircleShape,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    modifier = Modifier.fillMaxWidth(),
  )
}

/** Lower case without punctuation, so "wifi" finds "Wi-Fi" and "set up" finds "set-up". */
private fun plain(text: String): String =
  text.lowercase().filter { it.isLetterOrDigit() || it == ' ' }

private fun words(query: String): List<String> =
  query.lowercase().split(' ').map { plain(it) }.filter { it.isNotEmpty() }

private fun containsAll(text: String, words: List<String>): Boolean {
  val value = plain(text.replace('-', ' '))
  val joined = value.replace(" ", "")
  return words.all { value.contains(it) || joined.contains(it) }
}

/** Whether [text] contains every word of [query], ignoring case; any text for a blank one. */
@Composable
internal fun helpMatches(query: String, text: StringResource): Boolean {
  val words = words(query)
  if (words.isEmpty()) return true
  return containsAll(stringResource(text), words)
}

/** Question and answer together, so a word from each still matches. */
@Composable
internal fun faqMatches(query: String, faq: Faq): Boolean {
  val words = words(query)
  if (words.isEmpty()) return true
  val text = stringResource(faq.question) + " " + stringResource(faq.answer)
  return containsAll(text, words)
}

@Composable
internal fun SectionTitle(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
  )
}

@Composable
internal fun FaqItem(faq: Faq, expanded: Boolean, onToggle: () -> Unit) {
  val animate = animationsEnabled()
  val motion = MaterialTheme.motionScheme
  val rotation by
    animateFloatAsState(
      if (expanded) 180f else 0f,
      if (animate) motion.fastSpatialSpec() else snap(),
      label = "faq-chevron",
    )
  val state = stringResource(if (expanded) Res.string.help_collapse else Res.string.help_expand)
  Column {
    Row(
      Modifier.fillMaxWidth()
        .clickable(role = Role.Button, onClick = onToggle)
        .semantics { stateDescription = state }
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        stringResource(faq.question),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.weight(1f),
      )
      Icon(
        vectorResource(Res.drawable.ic_expand_more_filled),
        contentDescription = null,
        modifier = Modifier.graphicsLayer { rotationZ = rotation },
      )
    }
    AnimatedVisibility(
      visible = expanded,
      enter =
        if (animate)
          expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec())
        else expandVertically(snap()),
      exit =
        if (animate) shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        else shrinkVertically(snap()),
    ) {
      Column(
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          stringResource(faq.answer),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (faq.question == Res.string.help_q_keyboard) {
          SHORTCUTS.forEach { ShortcutRow(it) }
        }
      }
    }
  }
}

@Composable
internal fun ShortcutRow(shortcut: Shortcut) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.secondaryContainer,
      contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      shape = MaterialTheme.shapes.small,
    ) {
      Text(
        stringResource(shortcut.keys),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }
    Text(stringResource(shortcut.action), style = MaterialTheme.typography.bodyMedium)
  }
}
