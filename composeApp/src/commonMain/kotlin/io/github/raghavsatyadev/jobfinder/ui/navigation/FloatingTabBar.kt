package io.github.raghavsatyadev.jobfinder.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyDockItem
import io.github.raghavsatyadev.appkit.energy.EnergyFloatingDock
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** The height of [FloatingTabBar], without the gap below it. */
val FloatingTabBarHeight = 68.dp

/** Per-tab semantic Energy hue used in both the phone floating dock and the desktop rail. */
fun TopLevel.energyHue(): EnergyHue =
  when (this) {
    TopLevel.Jobs -> EnergyHue.Cobalt
    TopLevel.Links -> EnergyHue.Emerald
    TopLevel.AiFilters -> EnergyHue.Violet
    TopLevel.Settings -> EnergyHue.Cobalt
  }

/**
 * The phone's navigation: a smoked/frost glass [EnergyFloatingDock] with equal-width labeled
 * squircle pill gliding smoothly between destinations.
 */
@Composable
fun FloatingTabBar(
  tabs: ImmutableList<TopLevel>,
  selected: TopLevel,
  onSelect: (TopLevel) -> Unit,
  modifier: Modifier = Modifier,
) {
  val items = tabs.map { tab ->
    val label = stringResource(tab.label)
    EnergyDockItem(
      label = label,
      hue = tab.energyHue(),
      icon = { isSelected ->
        Icon(
          vectorResource(if (isSelected) tab.selectedIcon else tab.icon),
          contentDescription = null,
        )
      },
    )
  }
  val selectedIndex = tabs.indexOf(selected).coerceAtLeast(0)
  EnergyFloatingDock(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { idx -> tabs.getOrNull(idx)?.let(onSelect) },
    showLabels = true,
    modifier = modifier.padding(horizontal = 16.dp),
  )
}

private val PREVIEW_TABS = TopLevel.entries.toImmutableList()

@Preview(name = "Tab Bar Light", widthDp = 412, showBackground = true)
@Composable
private fun FloatingTabBarLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(12.dp)) {
      FloatingTabBar(tabs = PREVIEW_TABS, selected = TopLevel.Jobs, onSelect = {})
    }
  }
}

@Preview(
  name = "Tab Bar Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun FloatingTabBarDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(12.dp)) {
      FloatingTabBar(tabs = PREVIEW_TABS, selected = TopLevel.Settings, onSelect = {})
    }
  }
}
