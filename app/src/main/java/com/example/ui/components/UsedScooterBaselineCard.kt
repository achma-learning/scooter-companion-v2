package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.MaintenanceLocalizer
import com.example.ui.i18n.garageStrings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.ScooterUiState
import com.example.ui.viewmodel.UsedBaselineItem

/**
 * Smart post-purchase inspection & maintenance reset card shown in Care -> Tasks
 * when the owner marked their scooter as "Used".
 */
@Composable
fun UsedScooterBaselineCard(
    uiState: ScooterUiState,
    onMarkItemChecked: (UsedBaselineItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = uiState.usedBaselineChecklist
    if (items.isEmpty()) return

    val xs = LocalExtraStrings.current
    val profile = uiState.profile
    val doneCount = uiState.usedBaselineCompletedCount
    val totalCount = items.size
    val allDone = doneCount == totalCount
    val accent = if (allDone) StatusOkGreen else StatusWarningAmber

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("used_scooter_baseline_card"),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Rounded.CheckCircle else Icons.Outlined.VerifiedUser,
                        contentDescription = "Used scooter baseline checklist",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (allDone) xs.usedChecklistComplete else xs.usedChecklistTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val meta = buildString {
                        append(xs.usedResetChecksFmt(doneCount, totalCount))
                        profile.odometerAtPurchaseKm?.takeIf { it > 0.0 }?.let { buyKm ->
                            append(" • ${xs.boughtAtPrefix} ${Formatters.odometer(buyKm, profile.distanceUnit)}")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            if (!allDone) {
                Text(
                    text = xs.usedChecklistBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val lang = LocalAppStrings.current.language
                        items.forEachIndexed { idx, item ->
                            val (locTitle, locReason) = MaintenanceLocalizer.localizeUsedBaseline(item, lang)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isChecked) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = if (item.isChecked) "Checked" else "Pending",
                                    tint = if (item.isChecked) StatusOkGreen else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = locTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = locReason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (!item.isChecked) {
                                    FilledTonalButton(
                                        onClick = { onMarkItemChecked(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("used_baseline_done_${item.id}")
                                    ) {
                                        Text(xs.done)
                                    }
                                }
                            }
                            if (idx < items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = xs.usedChecklistDoneBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Total Cost of Ownership summary uniting Scooter Purchase Price + Fuel + Maintenance/Expenses + Insurance.
 */
@Composable
fun TotalOwnershipCostCard(
    uiState: ScooterUiState,
    onEditPurchaseDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xs = LocalExtraStrings.current
    val profile = uiState.profile
    val symbol = profile.currencySymbol
    val purchasePrice = profile.purchasePrice

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("total_ownership_cost_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = "Total ownership cost",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = xs.tcoTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val conditionLabel = if (profile.isUsed) xs.usedScooter else xs.newScooter
                        val distOwned = uiState.distanceOwnedKm
                        Text(
                            text = if (distOwned != null && distOwned > 0.0) {
                                "$conditionLabel • ${Formatters.odometer(distOwned, profile.distanceUnit)} ${xs.riddenSuffix}"
                            } else conditionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onEditPurchaseDetails,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tco_edit_purchase_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(if (purchasePrice == null) xs.addPrice else xs.edit)
                }
            }

            Text(
                text = Formatters.currency(uiState.totalOwnershipCost, symbol),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                OwnershipBreakdownRow(
                    label = xs.purchasePriceFmt(if (profile.isUsed) xs.usedCondition else xs.newCondition),
                    value = purchasePrice?.let { Formatters.currency(it, symbol) } ?: xs.notSet
                )
                OwnershipBreakdownRow(
                    label = xs.fuelLabel,
                    value = Formatters.currency(uiState.totalFuelSpend, symbol)
                )
                if (uiState.totalServiceSpend > 0.0) {
                    OwnershipBreakdownRow(
                        label = garageStrings.logbookTitle,
                        value = Formatters.currency(uiState.totalServiceSpend, symbol)
                    )
                }
                OwnershipBreakdownRow(
                    label = xs.maintenanceGearOther,
                    value = Formatters.currency(uiState.totalExpenseSpend, symbol)
                )
                OwnershipBreakdownRow(
                    label = xs.insuranceLabel,
                    value = Formatters.currency(uiState.totalInsuranceSpend, symbol)
                )
            }
        }
    }
}

@Composable
private fun OwnershipBreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
