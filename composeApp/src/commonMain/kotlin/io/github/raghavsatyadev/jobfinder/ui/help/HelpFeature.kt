@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.help_faq_title
import io.github.raghavsatyadev.jobfinder.resources.help_guide_add_computer
import io.github.raghavsatyadev.jobfinder.resources.help_guide_check_connection
import io.github.raghavsatyadev.jobfinder.resources.help_guides_title
import io.github.raghavsatyadev.jobfinder.resources.help_no_results
import io.github.raghavsatyadev.jobfinder.resources.help_setup_open
import io.github.raghavsatyadev.jobfinder.resources.help_shortcuts_title
import io.github.raghavsatyadev.jobfinder.resources.help_title
import io.github.raghavsatyadev.jobfinder.resources.ic_arrow_back_filled
import io.github.raghavsatyadev.jobfinder.resources.nav_back
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.scrollBottom
import io.github.raghavsatyadev.jobfinder.ui.platform.ConnectionDoctor
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin

/**
 * How the app works: the illustrated guides, questions and answers, and the keyboard shortcuts. The
 * guide for the device the app runs on comes first, with buttons that work there.
 */
@Composable
fun HelpScreen(onBack: (() -> Unit)? = null) {
  val koin = getKoin()
  val setup = remember(koin) { koin.getOrNull<SetupAssistant>() }
  val pairing = remember(koin) { koin.getOrNull<PhonePairing>() }
  val doctor = remember(koin) { koin.getOrNull<ConnectionDoctor>() }
  // Not "has pairing": in sample mode the phone has no pairing either.
  val desktop = remember(koin) { koin.getOrNull<DesktopFeatures>() }
  val actions =
    remember(setup, pairing, doctor) {
      GuideActions(
        openSetup = setup?.let { GuideAction(Res.string.help_setup_open) { it.show(true) } },
        addComputer =
          pairing?.let {
            GuideAction(Res.string.help_guide_add_computer) { it.showPairingScreen(true) }
          },
        checkConnection =
          doctor?.let { GuideAction(Res.string.help_guide_check_connection) { it.show(true) } },
      )
    }
  HelpContent(
    if (desktop == null) GuideDevice.PHONE else GuideDevice.COMPUTER,
    actions,
    onBack = onBack,
  )
}

/**
 * The help page. A search keeps only the guides, answers and shortcuts that contain every word of
 * it, opened; [onBack] adds a back arrow (Help opens from Settings).
 */
@Composable
fun HelpContent(
  device: GuideDevice,
  actions: GuideActions,
  /** A guide to open at once, when Help opens for it; otherwise everything starts closed. */
  firstOpen: GuideId? = null,
  onBack: (() -> Unit)? = null,
  initialQuery: String = "",
) {
  // Everything starts closed: the headings are the overview.
  var open by rememberSaveable { mutableStateOf(-1) }
  var openGuide by rememberSaveable { mutableStateOf<GuideId?>(firstOpen) }
  var query by rememberSaveable { mutableStateOf(initialQuery) }
  val searching = query.isNotBlank()
  Scaffold(
    topBar = {
      // Nothing here flies back into the Help button: the bar and the guides fade at once on close.
      TopAppBar(
        title = { Text(stringResource(Res.string.help_title)) },
        modifier = Modifier.detailBodyFade(),
        navigationIcon = {
          if (onBack != null) {
            IconTooltip(stringResource(Res.string.nav_back)) {
              IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                Icon(
                  vectorResource(Res.drawable.ic_arrow_back_filled),
                  contentDescription = stringResource(Res.string.nav_back),
                )
              }
            }
          }
        },
      )
    },
    contentWindowInsets = screenInsets(),
  ) { padding ->
    Box(
      Modifier.fillMaxSize()
        .paddingAbove(padding)
        .detailBodyFade()
        .verticalScroll(rememberScrollState())
    ) {
      Column(
        Modifier.align(Alignment.TopCenter)
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + scrollBottom()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        HelpSearchField(query, onChange = { query = it })
        val guides = matchingGuides(device, query)
        val faqs = FAQS.withIndex().filter { (_, faq) -> faqMatches(query, faq) }
        val shortcuts = SHORTCUTS.filter {
          helpMatches(query, it.keys) || helpMatches(query, it.action)
        }
        if (guides.isNotEmpty()) {
          SectionTitle(stringResource(Res.string.help_guides_title))
          Guides(
            device,
            actions,
            openGuide,
            onToggle = { openGuide = if (openGuide == it) null else it },
            shown = guides,
            expandAll = searching,
          )
        }
        if (faqs.isNotEmpty()) {
          SectionTitle(stringResource(Res.string.help_faq_title))
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
          ) {
            faqs.forEachIndexed { position, (index, faq) ->
              if (position > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
              // While searching every match shows its answer.
              FaqItem(faq, expanded = searching || open == index) {
                open = if (open == index) -1 else index
              }
            }
          }
        }
        if (shortcuts.isNotEmpty()) {
          SectionTitle(stringResource(Res.string.help_shortcuts_title))
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              shortcuts.forEach { ShortcutRow(it) }
            }
          }
        }
        if (guides.isEmpty() && faqs.isEmpty() && shortcuts.isEmpty()) {
          Text(
            stringResource(Res.string.help_no_results, query.trim()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
          )
        }
      }
    }
  }
}

@Preview(name = "Phone Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions =
        GuideActions(
          addComputer = GuideAction(Res.string.help_guide_add_computer) {},
          checkConnection = GuideAction(Res.string.help_guide_check_connection) {},
        ),
      firstOpen = GuideId.PHONE,
      onBack = {},
    )
  }
}

@Preview(
  name = "Phone Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun HelpPhoneDarkPreview() {
  PreviewHost(darkTheme = true) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions =
        GuideActions(
          addComputer = GuideAction(Res.string.help_guide_add_computer) {},
          checkConnection = GuideAction(Res.string.help_guide_check_connection) {},
        ),
      firstOpen = GuideId.PHONE,
      onBack = {},
    )
  }
}

@Preview(name = "Computer", widthDp = 840, heightDp = 960, showBackground = true)
@Composable
private fun HelpComputerLightPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.COMPUTER,
      actions = GuideActions(openSetup = GuideAction(Res.string.help_setup_open) {}),
      firstOpen = GuideId.COMPUTER,
    )
  }
}

@Preview(name = "Search Match", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpSearchPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions = GuideActions(),
      onBack = {},
      initialQuery = "wifi",
    )
  }
}

@Preview(name = "Search Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpSearchEmptyPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions = GuideActions(),
      onBack = {},
      initialQuery = "zebra",
    )
  }
}
