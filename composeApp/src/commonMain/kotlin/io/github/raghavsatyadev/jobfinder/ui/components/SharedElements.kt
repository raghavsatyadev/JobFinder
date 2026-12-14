package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.nav3.rememberSeekableSharedContentState
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled

/** The [SharedTransitionScope] around the nav host, or null outside it (previews). */
// The nav host provides both scopes; the cards and screens that share bounds sit several layers
// down, and a parameter would have to pass through every screen in between.
@Suppress("CompositionLocalAllowlist")
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The visibility scope of the nav entry this content is in, or null outside the nav host. */
@Suppress("CompositionLocalAllowlist")
val LocalEntryVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/** The corner radius of a card, which a container transform starts from and ends on. */
val CardCorner: Dp = 24.dp

/** The corner radius of a FAB, which the screen it opens grows from. */
val FabCorner: Dp = 16.dp

/** The corner radius of a round icon button, which the Help screen grows from. */
val HelpButtonCorner: Dp = 24.dp

/** The shared key of the add-search screen opened from the Searches FAB. */
const val ADD_LINK_KEY = "add-link"

/** The Help screen, opened from the Help button in Settings. */
const val HELP_KEY = "help"

/** A settings section: its row in the menu and its own page. */
fun settingsSectionKey(name: String): String = "settings-$name"

/** The container of job [jobId]: its card in the list and its detail pane. */
fun jobContainerKey(jobId: Long): String = "job-$jobId"

/** The pieces of a job card that fly on their own into the detail: title, company, logo, status. */
fun jobTitleKey(jobId: Long): String = "job-$jobId-title"

fun jobCompanyKey(jobId: Long): String = "job-$jobId-company"

fun jobLogoKey(jobId: Long): String = "job-$jobId-logo"

fun jobMetaKey(jobId: Long): String = "job-$jobId-meta"

fun jobAtsKey(jobId: Long): String = "job-$jobId-ats"

/**
 * A container transform: the small side (a card, a FAB) and the screen it opens mark their
 * containers with the same [key], and the screen grows out of the small side.
 *
 * Each side keeps its own final layout, clipped by the moving bounds, so text never reflows
 * mid-flight (remeasuring a screen to every in-between size is what makes a transform judder). The
 * bounds move on [AppMotion.screenTransformSpec], a 260 ms emphasized tween that never overshoots
 * and that predictive back can seek. A [fullScreen] side rounds its corners from [corner] to square
 * as it opens, so nothing snaps at the end, and is clipped to that shape over an opaque backdrop.
 *
 * Does nothing outside the nav host or with motion reduced, where the screens just fade.
 */
@Composable
fun Modifier.sharedContainer(
  key: String,
  fullScreen: Boolean = false,
  corner: Dp = CardCorner,
): Modifier {
  val transition = LocalSharedTransitionScope.current ?: return this
  val visibility = LocalEntryVisibilityScope.current ?: return this
  if (!animationsEnabled()) return this
  val spec = AppMotion.screenTransformSpec<Rect>()
  val cornerSpec = AppMotion.screenTransformSpec<Dp>()
  // Closing mirrors opening: the screen stays opaque while it shrinks and fades only at the end,
  // where the small side fades back in. On open the small side fades out fast and the screen fades
  // in, so the two are never both clearly visible at once.
  // Every fade is a fixed tween, not a spring, so predictive back seeks it to the same frame for
  // the
  // same finger position.
  val enter =
    if (fullScreen) fadeIn(tween(FULL_SCREEN_ENTER_MILLIS))
    else fadeIn(tween(LATE_FADE_MILLIS, delayMillis = LATE_FADE_DELAY_MILLIS))
  val exit =
    if (fullScreen) fadeOut(tween(LATE_FADE_MILLIS, delayMillis = LATE_FADE_DELAY_MILLIS))
    else fadeOut(tween(CARD_EXIT_MILLIS))
  val animatedCorner by
    visibility.transition.animateDp(transitionSpec = { cornerSpec }, label = "container corner") {
      if (fullScreen && it == EnterExitState.Visible) 0.dp else corner
    }
  // Not named `shape`: GraphicsLayerScope.shape would shadow it inside graphicsLayer {}.
  val containerShape = RoundedCornerShape(animatedCorner)
  val backdrop = MaterialTheme.colorScheme.background
  return with(transition) {
    val sharedState = rememberSeekableSharedContentState(key = key)
    this@sharedContainer.sharedBounds(
        sharedContentState = sharedState,
        animatedVisibilityScope = visibility,
        enter = enter,
        exit = exit,
        boundsTransform = BoundsTransform { _, _ -> spec },
        resizeMode =
          SharedTransitionScope.ResizeMode.scaleToBounds(
            ContentScale.FillWidth,
            Alignment.TopCenter,
          ),
        clipInOverlayDuringTransition = OverlayClip(containerShape),
      )
      // Each side keeps its own final layout (no reflow) and the moving bounds clip it. Unlike a
      // scaled container, the pieces inside stay where they are drawn, so they fly true.
      .skipToLookaheadSize()
      // A screen shrinking back into its card stays opaque and rounded: no list showing through
      // its corners or behind a transparent body while predictive back scrubs it.
      // Clipped only while it is actually transforming with rounded corners; at rest (or with no
      // matching side) it draws unclipped, so nothing pays for a clip layer it does not need.
      .then(
        if (fullScreen) {
          Modifier.graphicsLayer {
              val shouldClip = sharedState.isMatchFound && animatedCorner > 0.dp
              shape = containerShape
              clip = shouldClip
            }
            .background(backdrop)
        } else {
          Modifier
        }
      )
  }
}

/**
 * A piece of content, such as a job title, that travels from where it sits on one screen to where
 * it sits on the next, on top of the container transform around it. Both sides use the same [key].
 *
 * One copy moves, never two crossfading: the arriving side is drawn in the moving bounds, scaled
 * from [scaleFrom] (the other side's size over this one's, such as 16 sp / 24 sp for a title that
 * grows) to its own size, from its top start corner. So the text starts exactly as big as the one
 * it replaces and grows or shrinks into place. Does nothing outside the nav host or with motion
 * reduced.
 */
@Composable
fun Modifier.sharedContent(key: String, scaleFrom: Float = 1f): Modifier {
  val transition = LocalSharedTransitionScope.current ?: return this
  val visibility = LocalEntryVisibilityScope.current ?: return this
  if (!animationsEnabled()) return this
  val spec = AppMotion.screenTransformSpec<Rect>()
  val progressSpec = AppMotion.screenTransformSpec<Float>()
  val progress by
    visibility.transition.animateFloat(transitionSpec = { progressSpec }, label = "piece scale") {
      if (it == EnterExitState.Visible) 1f else 0f
    }
  return with(transition) {
    val state = rememberSeekableSharedContentState(key = key)
    this@sharedContent.sharedElement(
        sharedContentState = state,
        animatedVisibilityScope = visibility,
        boundsTransform = BoundsTransform { _, _ -> spec },
        // Not clipped to the growing or shrinking container: a piece that flies ahead of it, or is
        // drawn bigger than its bounds on the way, would lose its edges.
        clipInOverlayDuringTransition = NoClip,
      )
      // Measured at its final size, not the moving bounds': text would wrap and a logo lose its
      // shape at the in-between sizes. The scale below does the resizing.
      .skipToLookaheadSize()
      .graphicsLayer {
        // Only a piece that is flying: the other cards of a list that leaves keep their size.
        if (!state.isMatchFound) return@graphicsLayer
        val scale = scaleFrom + (1f - scaleFrom) * progress
        scaleX = scale
        scaleY = scale
        transformOrigin = TransformOrigin(0f, 0f)
      }
  }
}

/**
 * The part of an opened screen that does not fly (a job's source line, its actions and sections).
 * It fades in with the screen, but on the way back it fades out at once, in a short fixed tween, so
 * nothing but the flying pieces is left inside the container while it shrinks into its card: a
 * predictive back swipe never shows body text crammed against the shrinking edge, and the fade
 * tracks the finger. Does nothing outside the nav host or with motion reduced.
 */
@Composable
fun Modifier.detailBodyFade(): Modifier {
  LocalSharedTransitionScope.current ?: return this
  val visibility = LocalEntryVisibilityScope.current ?: return this
  if (!animationsEnabled()) return this
  return with(visibility) {
    this@detailBodyFade.animateEnterExit(
      enter = fadeIn(tween(FULL_SCREEN_ENTER_MILLIS)),
      exit = fadeOut(tween(CHROME_FADE_MILLIS)),
    )
  }
}

/** How long the closing screen holds before it fades, and how long the fade takes. */
private const val LATE_FADE_DELAY_MILLIS = 120
private const val LATE_FADE_MILLIS = 90

/** The fade of an opening screen, and of the card it leaves behind. */
private const val FULL_SCREEN_ENTER_MILLIS = 150
private const val CARD_EXIT_MILLIS = 80

/** How fast a closing screen's body fades, leaving only the flying pieces. */
private const val CHROME_FADE_MILLIS = 70

/** No clip in the overlay: a flying piece is drawn whole. */
private object NoClip : SharedTransitionScope.OverlayClip {
  override fun getClipPath(
    sharedContentState: SharedTransitionScope.SharedContentState,
    bounds: Rect,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Path? = null
}
