package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import io.github.raghavsatyadev.appkit.motion.animateCountUp
import kotlin.math.roundToInt

/**
 * AppKit's count-up, rising from [from] rather than 0: the figure starts at [from], rolls to
 * [target], and rolls from the figure on screen whenever [target] changes. With animations off it
 * shows [target] at once. Pass [from] = [target] on the first frame to show a figure that only
 * rolls when it really changes.
 */
@Composable
fun animateCountFrom(from: Int, target: Int, start: Boolean = true): Int {
  val delta by animateCountUp(target - from, start = start)
  return from + delta.roundToInt()
}
