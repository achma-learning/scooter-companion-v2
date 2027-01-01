package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.MaintenanceGuideItem
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.MaintenanceLocalizer
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.EvolutionMilestoneNode
import com.example.ui.viewmodel.MilestoneState
import com.example.ui.viewmodel.PersonalizedCareItem
import com.example.ui.viewmodel.ScooterUiState

@Composable
fun PersonalizedCareSummaryCard(
    uiState: ScooterUiState,
    onUpdateOdometer: () -> Unit,
    onPickPurchaseDate: () -> Unit,
    onMarkItemDone: (MaintenanceGuideItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val cf = LocalCareFormsStrings.current
    val xs = LocalExtraStrings.current
    val items = uiState.personalizedCareItems
    val dueNow = items.filter { it.state == MilestoneState.DUE_NOW }
    val dueSoon = items.filter { it.state == MilestoneState.DUE_SOON }
    val okCount = items.count { it.state == MilestoneState.UPCOMING || it.state == MilestoneState.DONE }

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("personalized_care_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.personalizedCareTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    val lang = LocalAppStrings.current.language
                    Text(
                        text = buildString {
                            append("${cf.odometerBtn}: ${Formatters.odometer(profile.odometerKm, profile.distanceUnit)}")
                            val date = profile.purchaseDateMillis
                            val ageDays = uiState.scooterAgeDays
                            if (date != null && ageDays != null) {
                                append(" • ${cf.inServicePrefix} ${Formatters.date(date)} (${MaintenanceLocalizer.formatShortDays(ageDays, lang)})")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick counts row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CareCountPill(
                    count = dueNow.size,
                    label = xs.dueNow,
                    tint = StatusOverdueRed,
                    modifier = Modifier.weight(1f)
                )
                CareCountPill(
                    count = dueSoon.size,
                    label = xs.dueSoon,
                    tint = StatusWarningAmber,
                    modifier = Modifier.weight(1f)
                )
                CareCountPill(
                    count = okCount,
                    label = xs.onTrack,
                    tint = StatusOkGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Personalization quick chips when odometer or purchase date needs updating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onUpdateOdometer,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guide_update_odometer_button")
                ) {
                    Icon(Icons.Outlined.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(cf.odometerBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onPickPurchaseDate,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guide_purchase_date_button")
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (profile.purchaseDateMillis == null) cf.startDateBtn else cf.inServiceBtn,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Show top urgent/due-soon items directly
            val highlightItems = (dueNow + dueSoon).take(5)
            if (highlightItems.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Text(
                    text = if (dueNow.isNotEmpty()) cf.needsAttentionNow else cf.comingUpNext,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (dueNow.isNotEmpty()) StatusOverdueRed else StatusWarningAmber
                )
                highlightItems.forEach { item ->
                    PersonalizedItemRow(
                        item = item,
                        distanceUnit = profile.distanceUnit,
                        onMarkDone = { onMarkItemDone(item.guideItem) }
                    )
                }
                val remainingCount = (dueNow.size + dueSoon.size) - highlightItems.size
                if (remainingCount > 0) {
                    Text(
                        text = cf.moreItemsBelowFmt(remainingCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusOkGreen.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusOkGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (profile.odometerKm <= 0.0 && profile.purchaseDateMillis == null) {
                                cf.setOdoAndDateHint
                            } else {
                                cf.allUpToDateHint
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CareCountPill(
    count: Int,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PersonalizedItemRow(
    item: PersonalizedCareItem,
    distanceUnit: String,
    onMarkDone: () -> Unit
) {
    val lang = LocalAppStrings.current.language
    val accent = when (item.state) {
        MilestoneState.DUE_NOW -> StatusOverdueRed
        MilestoneState.DUE_SOON -> StatusWarningAmber
        else -> StatusOkGreen
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.state == MilestoneState.DUE_NOW) Icons.Rounded.PriorityHigh else Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = MaintenanceLocalizer.localizeTaskTitle(item.guideItem.title, lang),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = MaintenanceLocalizer.localizeTriggerSummary(item, distanceUnit, lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            TextButton(
                onClick = onMarkDone,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("guide_done_${item.guideItem.title.lowercase().replace(' ', '_')}")
            ) {
                Text(LocalExtraStrings.current.done)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareEvolutionTreeCard(
    nodes: List<EvolutionMilestoneNode>,
    modelName: String,
    distanceUnit: String,
    scooterAgeDays: Int? = null,
    modifier: Modifier = Modifier
) {
    if (nodes.isEmpty()) return

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("care_evolution_tree_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountTree,
                        contentDescription = "Care evolution tree",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                val cf = LocalCareFormsStrings.current
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.careTreeTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = cf.careTreeSubFmt(modelName, distanceUnit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                nodes.forEachIndexed { index, node ->
                    val isFirst = index == 0
                    val isLast = index == nodes.lastIndex
                    EvolutionTreeNodeRow(
                        node = node,
                        distanceUnit = distanceUnit,
                        scooterAgeDays = scooterAgeDays,
                        isFirst = isFirst,
                        isLast = isLast
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvolutionTreeNodeRow(
    node: EvolutionMilestoneNode,
    distanceUnit: String,
    scooterAgeDays: Int?,
    isFirst: Boolean,
    isLast: Boolean
) {
    val lang = LocalAppStrings.current.language
    val locNode = MaintenanceLocalizer.localizeEvolutionNode(
        node = node,
        distanceUnit = distanceUnit,
        scooterAgeDays = scooterAgeDays,
        lang = lang
    )
    val nodeColor = when {
        node.isCurrentMarker -> MaterialTheme.colorScheme.primary
        node.state == MilestoneState.DONE -> StatusOkGreen
        node.state == MilestoneState.DUE_NOW -> StatusOverdueRed
        node.state == MilestoneState.DUE_SOON -> StatusWarningAmber
        else -> MaterialTheme.colorScheme.outline
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Left vertical trunk + milestone circle
        Column(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(
                        if (isFirst) MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
            Box(
                modifier = Modifier
                    .size(if (node.isCurrentMarker) 28.dp else 22.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            node.isCurrentMarker -> MaterialTheme.colorScheme.primary
                            node.state == MilestoneState.DONE -> StatusOkGreen
                            node.state == MilestoneState.DUE_NOW -> StatusOverdueRed
                            node.state == MilestoneState.DUE_SOON -> StatusWarningAmber.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .border(
                        width = if (node.state == MilestoneState.DUE_SOON) 2.dp else 0.dp,
                        color = if (node.state == MilestoneState.DUE_SOON) StatusWarningAmber else nodeColor.copy(alpha = 0f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    node.isCurrentMarker -> Icon(
                        imageVector = Icons.Rounded.TwoWheeler,
                        contentDescription = "Current odometer",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    node.state == MilestoneState.DONE -> Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Passed milestone",
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(14.dp)
                    )
                    node.state == MilestoneState.DUE_NOW -> Icon(
                        imageVector = Icons.Rounded.PriorityHigh,
                        contentDescription = "Due now",
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(14.dp)
                    )
                    else -> Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(nodeColor)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(
                        if (isLast) MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }

        Spacer(Modifier.width(10.dp))

        // Right branch card
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp)
        ) {
            if (node.isCurrentMarker) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = locNode.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        locNode.timeHint?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (node.state) {
                        MilestoneState.DUE_NOW -> StatusOverdueRed.copy(alpha = 0.08f)
                        MilestoneState.DUE_SOON -> StatusWarningAmber.copy(alpha = 0.09f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = locNode.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (node.state == MilestoneState.DUE_NOW) StatusOverdueRed
                                else MaterialTheme.colorScheme.onSurface
                            )
                            val xs = LocalExtraStrings.current
                            val badgeText = buildString {
                                when (node.state) {
                                    MilestoneState.DONE -> append(xs.passed)
                                    MilestoneState.DUE_NOW -> append(xs.dueNow)
                                    MilestoneState.DUE_SOON -> append(xs.next)
                                    MilestoneState.UPCOMING -> append(xs.planned)
                                }
                                locNode.timeHint?.let { append(" • $it") }
                            }
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = nodeColor
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            locNode.items.forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
