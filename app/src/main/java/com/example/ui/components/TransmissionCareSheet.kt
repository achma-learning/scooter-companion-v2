package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CULTURE_MOTO_MARRAKECH_MAPS_URL
import com.example.data.catalog.GearOilRecommendation
import com.example.data.catalog.ScooterSpec
import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.data.local.ScooterProfile
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusWarningAmber

/**
 * Dedicated Transmission Gear Oil Care guide page (shown as a full-height sheet)
 * exclusively when the active scooter defines a [GearOilRecommendation] (Kymco Agility 50 4T).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransmissionCareSheet(
    spec: ScooterSpec,
    recommendation: GearOilRecommendation,
    profile: ScooterProfile,
    onDismiss: () -> Unit,
    onMarkTransmissionDone: () -> Unit,
    onLogOilExpense: (Expense) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val cf = LocalCareFormsStrings.current
    val isMad = profile.currencyCode.equals("MAD", ignoreCase = true)
    var showContactSheet by remember { mutableStateOf(false) }

    val steps = listOf(
        "Place the scooter on its main stand on level ground. After stopping the engine, wait 2–3 minutes so the oil settles.",
        "Put a drain pan beneath the rear gearbox, remove the check/filler bolt first, then remove the lower drain bolt.",
        "Let the old gear oil drain completely. Reinstall and securely tighten the drain bolt.",
        "Squeeze in about ${recommendation.changeVolumeMl} ml of ${recommendation.productName} through the check-bolt hole until the oil reaches the lower edge of the hole.",
        "Reinstall and tighten the check bolt securely, wipe off any residue with a clean rag, and inspect for leaks."
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BrandLogoMark(
                    brand = spec.brand,
                    size = 44.dp,
                    circular = false
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.transmissionOilCareTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${spec.fullName} (${profile.year}) • Gearbox / Final Drive",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Recommended Product Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transmission_care_product_card")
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
                        PartnerBrandBadge(
                            brandName = recommendation.brandName,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = StatusOkGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cf.agilityRecBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusOkGreen
                                )
                            }
                            Text(
                                text = recommendation.productName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${recommendation.retailerName} • SKU ${recommendation.sku}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Key specs pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransmissionStatBox(
                            label = cf.changeStat,
                            value = "${recommendation.changeVolumeMl} ml",
                            modifier = Modifier.weight(1f)
                        )
                        TransmissionStatBox(
                            label = cf.fullCapStat,
                            value = "${recommendation.fullVolumeMl} ml",
                            modifier = Modifier.weight(1f)
                        )
                        TransmissionStatBox(
                            label = cf.refPriceStat,
                            value = "${recommendation.approxPriceMad.toInt()} MAD",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "${recommendation.viscosity} • ${recommendation.standardNote}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Leftover / do not overfill warning
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusWarningAmber.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = StatusWarningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            val tubesNeeded = ((recommendation.changeVolumeMl + recommendation.bottleVolumeMl - 1) / recommendation.bottleVolumeMl).coerceAtLeast(1)
                            val totalBoughtMl = tubesNeeded * recommendation.bottleVolumeMl
                            val leftoverMl = totalBoughtMl - recommendation.changeVolumeMl
                            val warningText = if (tubesNeeded == 1) {
                                "Do not squeeze the entire ${recommendation.bottleVolumeMl} ml tube in. Fill only ${recommendation.changeVolumeMl} ml to the lower edge of the check-bolt hole (~$leftoverMl ml stays left over)."
                            } else {
                                "Requires $tubesNeeded× ${recommendation.bottleVolumeMl} ml tubes ($totalBoughtMl ml total). Fill only ${recommendation.changeVolumeMl} ml to the lower edge of the check-bolt hole (~$leftoverMl ml stays left over)."
                            }
                            Text(
                                text = warningText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(recommendation.productUrl))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("transmission_open_store_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text("Culture Moto", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                val draft = Expense(
                                    id = 0L,
                                    timestamp = System.currentTimeMillis(),
                                    title = recommendation.productName,
                                    category = ExpenseCategory.PARTS.name,
                                    amount = if (isMad) recommendation.approxPriceMad else 0.0,
                                    odometerKm = profile.odometerKm.takeIf { it > 0.0 },
                                    notes = "SKU ${recommendation.sku} • ${recommendation.changeVolumeMl} ml gearbox change"
                                )
                                onDismiss()
                                onLogOilExpense(draft)
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("transmission_log_expense_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(cf.logExpenseBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showContactSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("transmission_book_rdv_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(cf.bookRdvBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CULTURE_MOTO_MARRAKECH_MAPS_URL))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("transmission_open_maps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(cf.marrakechMap, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Compatibility verification note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = recommendation.compatibilityNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Schedule comparison card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = cf.changeScheduleTitle,
                        style = MaterialTheme.typography.titleSmall
                    )
                    ScheduleComparisonRow(
                        source = "Driver's Manual (p.33)",
                        detail = "First 300 km, then every 5,000 km • SAE 90"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ScheduleComparisonRow(
                        source = "Maroc Passport (Warranty)",
                        detail = "300 km, 1,000 km, then every 2,000 km • 80W-90"
                    )
                }
            }

            // Step-by-step guide
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = cf.howToChangeGearOil,
                        style = MaterialTheme.typography.titleSmall
                    )
                    steps.forEachIndexed { idx, stepText ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onMarkTransmissionDone()
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("transmission_mark_done_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(cf.markGearOilChanged)
            }
        }
    }

    if (showContactSheet) {
        CultureMotoContactSheet(
            selectedSpec = spec,
            odometerKm = profile.odometerKm,
            onDismiss = { showContactSheet = false }
        )
    }
}

@Composable
private fun TransmissionStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScheduleComparisonRow(source: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = source,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.55f)
        )
    }
}
