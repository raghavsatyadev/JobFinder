@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.FlyToTargetState
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_send_filled
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.vectorResource

/** Where the "applied" flight starts (Mark applied) and lands (the Applied chip). */
internal object AppliedFlight {
  const val SOURCE = "jobfinder.applied.source"
  const val TARGET = "jobfinder.applied.target"

  /** Under AppKit's 600 ms cap: the token is small and the hop is short. */
  const val MAX_MILLIS = 520
}

/**
 * Applied flights still in the air. The Applied count waits until they land before it counts up, so
 * the number changes where the token arrives.
 */
@Stable
class AppliedFlights {
  var inAir by mutableIntStateOf(0)
    private set

  /**
   * Flies the applied token from [from] (root coordinates, read when Mark applied was tapped: the
   * button is gone once the job is applied) to the Applied chip. Call it only after the status was
   * saved. Without [fly], a start point or a chip on screen nothing flies and the count just
   * changes.
   */
  internal fun launch(fly: FlyToTargetState?, from: Offset?) {
    if (fly == null || from == null) return
    inAir++
    fly.launchFrom(
      sourceInRoot = from,
      targetKey = AppliedFlight.TARGET,
      maxDurationMillis = AppliedFlight.MAX_MILLIS,
      onLand = { inAir = (inAir - 1).coerceAtLeast(0) },
    ) {
      AppliedToken()
    }
  }
}

/** The app's [AppliedFlights]; the app shell provides one next to its `FlyToTargetHost`. */
@Suppress("CompositionLocalAllowlist")
val LocalAppliedFlights = staticCompositionLocalOf { AppliedFlights() }

/** The applied status badge (its shape and icon) as a token: no input, so taps pass through. */
@Composable
internal fun AppliedToken(modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colorScheme
  Box(
    modifier =
      modifier
        .size(36.dp)
        .background(colors.tertiaryContainer, MaterialShapes.Cookie9Sided.toShape()),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      vectorResource(Res.drawable.ic_send_filled),
      contentDescription = null,
      tint = colors.onTertiaryContainer,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Preview(name = "Applied token Light", showBackground = true)
@Composable
private fun AppliedTokenLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) { AppliedToken() }
}

@Preview(
  name = "Applied token Dark",
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AppliedTokenDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) { AppliedToken() }
}
