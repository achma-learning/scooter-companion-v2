package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ElectricScooter
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ScooterSpec
import com.example.ui.i18n.CycloEssentialsSection
import com.example.ui.i18n.pass6Strings
import com.example.ui.theme.StatusOkGreen

/**
 * Interactive, 100% trilingual (FR default, AR RTL, EN) practical checklist card
 * tailored for Moroccan <=50cc thermal and <4 kW electric cyclomoteur owners:
 * 1. Permis AM & NARSA paperwork
 * 2. Cyclomoteur Insurance & Road Readiness (ECE 22.06, CE jacket, Michelin City Grip 2)
 * 3. 50cc Break-In (Rodage), Cold-Start & Urban Dust Care (Casablanca / Marrakech + IPONE 4T oils)
 */
@Composable
fun MoroccoCyclomoteurEssentialsCard(
    selectedSpec: ScooterSpec?,
    modifier: Modifier = Modifier
) {
    val p6 = pass6Strings
    val sections = p6.cycloSections
    val totalItems = sections.sumOf { it.items.size }
    var checkedKeys by rememberSaveable { mutableStateOf(setOf<String>()) }
    var expandedSectionId by rememberSaveable { mutableStateOf<String?>(sections.firstOrNull()?.id) }

    val completedCount = checkedKeys.size.coerceAtMost(totalItems)
    val allDone = totalItems > 0 && completedCount == totalItems
    val accent = if (allDone) StatusOkGreen else MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("morocco_cyclomoteur_essentials_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (selectedSpec?.isElectric == true) Icons.Outlined.ElectricScooter else Icons.Outlined.VerifiedUser,
                        contentDescription = p6.cycloCardTitle,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = p6.cycloBadgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = p6.cycloCardTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = p6.cycloCardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Progress bar & quick reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = p6.cycloProgressFmt(completedCount, totalItems),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                if (completedCount > 0) {
                    TextButton(
                        onClick = { checkedKeys = emptySet() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("cyclo_reset_button")
                    ) {
                        Text(p6.cycloResetBtn)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { if (totalItems > 0) completedCount.toFloat() / totalItems.toFloat() else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            // Context-aware callout: EV <4 kW vs 50cc 4T IPONE oils
            val isEv = selectedSpec?.isElectric == true
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (isEv) "cyclo_ev_tip_banner" else "cyclo_thermal_oil_banner")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isEv) Icons.Outlined.ElectricScooter else Icons.Outlined.OilBarrel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isEv) p6.cycloEvSpecificTipTitle else p6.cycloThermalOilTipTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isEv) p6.cycloEvSpecificTipBody else p6.cycloThermalOilTipBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Expandable 3-section practical checklists
            sections.forEach { section ->
                val isExpanded = expandedSectionId == section.id
                val sectionDone = section.items.indices.count { "${section.id}_$it" in checkedKeys }
                CycloSectionAccordion(
                    section = section,
                    icon = sectionIcon(section.id),
                    isExpanded = isExpanded,
                    doneCount = sectionDone,
                    checkedKeys = checkedKeys,
                    onToggleExpand = {
                        expandedSectionId = if (isExpanded) null else section.id
                    },
                    onToggleItem = { key ->
                        checkedKeys = if (key in checkedKeys) checkedKeys - key else checkedKeys + key
                    }
                )
            }
        }
    }
}

@Composable
private fun CycloSectionAccordion(
    section: CycloEssentialsSection,
    icon: ImageVector,
    isExpanded: Boolean,
    doneCount: Int,
    checkedKeys: Set<String>,
    onToggleExpand: () -> Unit,
    onToggleItem: (String) -> Unit
) {
    val allSectionDone = doneCount == section.items.size && section.items.isNotEmpty()
    val badgeTint = if (allSectionDone) StatusOkGreen else MaterialTheme.colorScheme.primary

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(role = Role.Button, onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("cyclo_section_${section.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (allSectionDone) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeTint.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "$doneCount/${section.items.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeTint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = section.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = section.title,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                    section.items.forEachIndexed { idx, label ->
                        val key = "${section.id}_$idx"
                        val isChecked = key in checkedKeys
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Checkbox) { onToggleItem(key) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("cyclo_item_$key"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isChecked) StatusOkGreen else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sectionIcon(id: String): ImageVector = when (id) {
    "narsa" -> Icons.Outlined.Badge
    "road_readiness" -> Icons.Outlined.VerifiedUser
    else -> Icons.Outlined.BuildCircle
}
