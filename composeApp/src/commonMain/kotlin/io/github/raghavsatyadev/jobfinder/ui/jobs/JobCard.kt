@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_archive
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_payments
import io.github.raghavsatyadev.jobfinder.resources.ic_place
import io.github.raghavsatyadev.jobfinder.resources.ic_star_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_star_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_work
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_archive_item
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete_item
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_star
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_star_item
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_unstar
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_unstar_item
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsPill
import io.github.raghavsatyadev.jobfinder.ui.components.CardCorner
import io.github.raghavsatyadev.jobfinder.ui.components.jobAtsKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobCompanyKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobContainerKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobLogoKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobMetaKey
import io.github.raghavsatyadev.jobfinder.ui.components.jobTitleKey
import io.github.raghavsatyadev.jobfinder.ui.components.label
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContent
import io.github.raghavsatyadev.jobfinder.ui.components.tone
import io.github.raghavsatyadev.jobfinder.ui.navigation.LocalSideBySide
import io.github.raghavsatyadev.jobfinder.ui.translate.TranslatedMark
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** Test tag on every job card; Android exposes it as the resource id for Maestro. */
const val JOB_CARD_TAG = "job_card"

internal fun StatusTone.toEnergyHue(): EnergyHue =
  when (this) {
    StatusTone.Positive -> EnergyHue.Emerald
    StatusTone.Negative -> EnergyHue.Coral
    StatusTone.Active -> EnergyHue.Cobalt
    StatusTone.Neutral -> EnergyHue.Gold
    StatusTone.Muted -> EnergyHue.Violet
  }

/**
 * One job in the feed: smoked/frost glass card with logo, title, company, where and how much,
 * luminous badges and when it was found. The card grows into the job detail; its title, company,
 * logo and meta line fly on their own.
 */
@Composable
internal fun JobCard(
  job: Job,
  siteName: String?,
  selected: Boolean,
  now: Long,
  onOpen: () -> Unit,
  onArchive: () -> Unit,
  onDelete: () -> Unit,
  onStar: () -> Unit = {},
  /** Shows the job's status, in the Starred tab where jobs of every status meet. */
  showStatus: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val sideBySide = LocalSideBySide.current
  val displayTitle = job.translation?.title ?: job.title
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val focused by interaction.collectIsFocusedAsState()
  val shape = RoundedCornerShape(CardCorner)
  val cardHue =
    when {
      selected -> EnergyHue.Cobalt
      job.starred -> EnergyHue.Gold
      else -> null
    }
  val focusModifier =
    when {
      focused -> Modifier.border(2.5.dp, colors.secondary, shape)
      selected -> Modifier.border(1.5.dp, colors.primary, shape)
      else -> Modifier
    }
  GlassPanel(
    onClick = onOpen,
    interactionSource = interaction,
    shape = shape,
    hue = cardHue,
    glow = {
      when {
        selected -> 0.50f
        hovered || focused -> 0.25f
        job.starred -> 0.16f
        else -> 0f
      }
    },
    modifier =
      modifier
        .sharedContainer(jobContainerKey(job.id))
        .fillMaxWidth()
        .then(focusModifier)
        .testTag(JOB_CARD_TAG)
        .semantics { if (sideBySide) this.selected = selected },
  ) {
    Column(Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 6.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        CompanyLogo(
          job,
          size = CardLogo,
          modifier = Modifier.sharedContent(jobLogoKey(job.id), DetailLogo / CardLogo),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
          val translation = job.translation
          Text(
            translation?.title ?: job.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.sharedContent(jobTitleKey(job.id), titleRatio(detail = true)),
          )
          if (translation != null) TranslatedMark(translation.from)
          Text(
            job.companyName,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.sharedContent(jobCompanyKey(job.id), companyRatio(detail = true)),
          )
        }
      }
      Spacer(Modifier.size(8.dp))
      JobMeta(job, Modifier.padding(end = 8.dp).sharedContent(jobMetaKey(job.id)))
      val ats = job.ats
      val labels = job.labels - JobLabel.STARRED
      if (labels.isNotEmpty() || ats != null || showStatus) {
        Spacer(Modifier.size(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (showStatus) {
            EnergyBadge(hue = job.status.tone.toEnergyHue()) {
              Text(stringResource(job.status.label))
            }
          }
          labels.forEach {
            EnergyBadge(hue = it.tone.toEnergyHue()) { Text(stringResource(it.label)) }
          }
          if (ats != null) AtsPill(ats, Modifier.sharedContent(jobAtsKey(job.id)))
        }
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 4.dp),
      ) {
        Text(
          listOfNotNull(siteName, relativeTime(job.updatedAt, now)).joinToString(" · "),
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        StarButton(job.starred, onStar, itemTitle = displayTitle)
        if (job.status != JobStatus.ARCHIVED) {
          IconTooltip(stringResource(Res.string.jobs_action_archive)) {
            EnergyIconButton(onClick = onArchive) {
              Icon(
                vectorResource(Res.drawable.ic_archive),
                stringResource(Res.string.jobs_action_archive_item, displayTitle),
              )
            }
          }
        }
        IconTooltip(stringResource(Res.string.jobs_action_delete)) {
          EnergyIconButton(onClick = onDelete) {
            Icon(
              vectorResource(Res.drawable.ic_delete_outline),
              stringResource(Res.string.jobs_action_delete_item, displayTitle),
            )
          }
        }
      }
    }
  }
}

/** Location, salary and work mode, wrapping a whole item at a time. */
@Composable
internal fun JobMeta(job: Job, modifier: Modifier = Modifier) {
  val items = buildList {
    job.location
      ?.takeIf { it.isNotBlank() }
      ?.let { add(vectorResource(Res.drawable.ic_place) to it) }
    job.salary
      ?.takeIf { it.isNotBlank() }
      ?.let { add(vectorResource(Res.drawable.ic_payments) to it) }
  }
  val workMode = job.workMode?.let { stringResource(it.label) }
  if (items.isEmpty() && workMode == null) return
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    items.forEach { (icon, text) -> MetaItem(icon, text) }
    workMode?.let { MetaItem(vectorResource(Res.drawable.ic_work), it) }
  }
}

@Composable
private fun MetaItem(icon: ImageVector, text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(4.dp))
    Text(text, style = MaterialTheme.typography.bodySmall)
  }
}

/**
 * The company logo when the board gave one, else the company's initial on a soft luminous cookie
 * shape. Decorative: the company name is always next to it.
 */
@Composable
internal fun CompanyLogo(job: Job, size: Dp, modifier: Modifier = Modifier) {
  val shape = MaterialShapes.Cookie9Sided.toShape()
  Box(modifier.size(size).clip(shape), contentAlignment = Alignment.Center) {
    val logo = job.companyLogo
    if (logo.isNullOrBlank()) {
      Monogram(job.companyName)
    } else {
      SubcomposeAsyncImage(
        model = logo,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        loading = { Monogram(job.companyName) },
        error = { Monogram(job.companyName) },
        modifier = Modifier.size(size),
      )
    }
  }
}

@Composable
private fun Monogram(name: String) {
  val dark = isDarkEnergy
  val bg = EnergyHue.Cobalt.core.copy(alpha = if (dark) 0.22f else 0.14f)
  val fg = if (dark) EnergyHue.Cobalt.darkInk else EnergyHue.Cobalt.ink
  Box(Modifier.fillMaxSize().background(bg), contentAlignment = Alignment.Center) {
    Text(
      name.trim().firstOrNull()?.uppercase() ?: "?",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = fg,
    )
  }
}

/** A small board logo next to the board name, when the board has one bundled. */
@Composable
internal fun SiteLogo(logoKey: String?, modifier: Modifier = Modifier) {
  val resource = siteLogo(logoKey) ?: return
  Image(
    painterResource(resource),
    contentDescription = null,
    modifier = modifier.size(20.dp).clip(RoundedCornerShape(4.dp)),
  )
}

/**
 * The logo's size on the card and in the detail; a logo flying between them scales by their ratio.
 */
internal val CardLogo = 48.dp
internal val DetailLogo = 64.dp

/** The title on the card (titleMedium) over the detail's (headlineSmall), or the inverse. */
@Composable
@ReadOnlyComposable
internal fun titleRatio(detail: Boolean): Float {
  val card = MaterialTheme.typography.titleMedium.fontSize.value
  val big = MaterialTheme.typography.headlineSmall.fontSize.value
  return if (detail) big / card else card / big
}

/** The company name on the card (bodyMedium) over the detail's (titleMedium), or the inverse. */
@Composable
@ReadOnlyComposable
internal fun companyRatio(detail: Boolean): Float {
  val card = MaterialTheme.typography.bodyMedium.fontSize.value
  val big = MaterialTheme.typography.titleMedium.fontSize.value
  return if (detail) big / card else card / big
}

/** Stars a job (it then shows in the Starred tab) or takes the star away. */
@Composable
internal fun StarButton(
  starred: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  itemTitle: String? = null,
) {
  val dark = isDarkEnergy
  val description =
    when {
      starred && itemTitle != null -> stringResource(Res.string.jobs_action_unstar_item, itemTitle)
      starred -> stringResource(Res.string.jobs_action_unstar)
      itemTitle != null -> stringResource(Res.string.jobs_action_star_item, itemTitle)
      else -> stringResource(Res.string.jobs_action_star)
    }
  IconTooltip(
    stringResource(if (starred) Res.string.jobs_action_unstar else Res.string.jobs_action_star),
    modifier = modifier,
  ) {
    EnergyIconButton(
      onClick = onClick,
      hue = if (starred) EnergyHue.Gold else EnergyHue.Cobalt,
    ) {
      if (starred) {
        Icon(
          vectorResource(Res.drawable.ic_star_filled),
          description,
          tint = if (dark) EnergyHue.Gold.darkInk else EnergyHue.Gold.ink,
        )
      } else {
        Icon(
          vectorResource(Res.drawable.ic_star_outline),
          description,
        )
      }
    }
  }
}
