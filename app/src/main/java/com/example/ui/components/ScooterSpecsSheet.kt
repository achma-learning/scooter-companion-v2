package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.catalog.ScooterSpec
import com.example.data.packs.ActiveModelPack
import com.example.data.packs.ActiveModelPackState
import com.example.data.packs.ModelPackSource
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.pass3Strings

/**
 * Read-only specs sheet shown when tapping the Specs button on Home or Care.
 * Changing the active scooter model is intentionally kept in Settings only.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScooterSpecsSheet(
    spec: ScooterSpec,
    year: Int,
    onDismiss: () -> Unit,
    onViewMaintenanceGuide: () -> Unit,
    modelPackState: ActiveModelPackState = ActiveModelPackState(
        pack = ActiveModelPack.fromCatalogFallback(spec)
    ),
    onRefreshModelPack: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cf = LocalCareFormsStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(spec.blueprintRes)
    } else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with brand logo badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BrandLogoMark(
                    brand = spec.brand,
                    size = 46.dp,
                    circular = false
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${spec.fullName} ($year)",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val lang = com.example.ui.i18n.LocalAppStrings.current.language
                    Text(
                        text = "${spec.shortPowerLabel} • ${com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(spec.cooling, lang)} • ${com.example.ui.i18n.MaintenanceLocalizer.localizeCountry(spec.brand.country, lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (spec.isEfi || spec.isLiquidCooled || spec.isDualDiscAbs || spec.isTcs || spec.isHstc) {
                SpecTechBadgesRow(spec = spec)
            }

            // Blueprint scooter schematic image
            AsyncImage(
                model = spec.blueprintRes,
                contentDescription = "${spec.fullName} technical blueprint illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
            )

            // Quick chips row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (spec.isElectric) {
                    SpecStatPill(
                        label = cf.specMotor,
                        value = spec.shortPowerLabel,
                        modifier = Modifier.weight(1f)
                    )
                    SpecStatPill(
                        label = cf.specRangeShortLabel,
                        value = spec.estimatedRangeKm?.let { "~$it km" } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SpecStatPill(
                        label = cf.specEngine,
                        value = "${spec.engineCc} cc",
                        modifier = Modifier.weight(1f)
                    )
                    SpecStatPill(
                        label = cf.specTank,
                        value = "${spec.tankCapacityLiters} L",
                        modifier = Modifier.weight(1f)
                    )
                }
                SpecStatPill(
                    label = cf.specGuideLabel,
                    value = "${spec.maintenanceGuide.size}",
                    modifier = Modifier.weight(1f)
                )
            }

            // On-Demand Offline Model Pack card
            ModelPackStatusCard(
                modelPackState = modelPackState,
                onRefresh = onRefreshModelPack
            )

            // Detailed specs table
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (spec.sourceLabel.isNotBlank()) {
                        Text(
                            text = spec.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    val lang = com.example.ui.i18n.LocalAppStrings.current.language
                    if (spec.isElectric) {
                        SpecsSheetRow(cf.specMotor, "${spec.shortPowerLabel} • ${com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(spec.cooling, lang)}")
                        if (spec.batteryPackSummary.isNotBlank()) {
                            SpecsSheetRow(cf.specBatteryPack, spec.batteryPackSummary)
                        }
                        if (spec.batteryChemistry.isNotBlank()) {
                            SpecsSheetRow(cf.specBatteryChemistry, spec.batteryChemistry)
                        }
                        spec.estimatedRangeKm?.let { range ->
                            SpecsSheetRow(cf.specEstimatedRange, "~$range km")
                        }
                        if (spec.chargeTimeHours.isNotBlank()) {
                            SpecsSheetRow(cf.specChargeTime, spec.chargeTimeHours)
                        }
                        spec.maxSpeedKmh?.let { maxSpd ->
                            SpecsSheetRow(cf.specMaxSpeed, "$maxSpd km/h")
                        }
                        if (spec.fuelRecommendation.isNotBlank()) {
                            SpecsSheetRow(cf.specHomeChargeCost, spec.fuelRecommendation)
                        }
                        spec.estimatedOneeCostPer100KmMad?.let { per100 ->
                            val p3 = pass3Strings
                            SpecsSheetRow(
                                label = p3.evVsThermalTitle,
                                value = p3.evVsThermalFmt(
                                    String.format(java.util.Locale.US, "%.1f", per100),
                                    "36"
                                )
                            )
                        }
                    } else {
                        SpecsSheetRow(cf.specTank, "${spec.tankCapacityLiters} L")
                        if (spec.fuelRecommendation.isNotBlank()) {
                            SpecsSheetRow(cf.specFuelType, spec.fuelRecommendation)
                        }
                        SpecsSheetRow(cf.specEngineOilCap, spec.engineOilCapacity)
                        SpecsSheetRow(cf.specEngineOilSpec, spec.engineOilSpec)
                        SpecsSheetRow(cf.specGearOil, spec.gearOilSpec)
                        SpecsSheetRow(cf.specSparkPlug, spec.sparkPlug)
                    }
                    SpecsSheetRow(cf.specFrontTire, spec.frontTireSize)
                    SpecsSheetRow(cf.specRearTire, spec.rearTireSize)
                    SpecsSheetRow(cf.specTirePressure, spec.tirePressureNote)
                    if (spec.powerTorque.isNotBlank()) {
                        SpecsSheetRow(cf.specPowerTorque, spec.powerTorque)
                    }
                    if (!spec.isElectric && spec.batterySpec.isNotBlank()) {
                        SpecsSheetRow(cf.specBattery, spec.batterySpec)
                    }
                    if (spec.fuseSpec.isNotBlank()) {
                        SpecsSheetRow(cf.specFuse, spec.fuseSpec)
                    }
                    if (spec.dimensionsWeight.isNotBlank()) {
                        SpecsSheetRow(cf.specDimensions, spec.dimensionsWeight)
                    }
                    SpecsSheetRow(
                        label = cf.specBrakeFluid,
                        value = spec.brakeFluidSpec,
                        showDivider = spec.passportScheduleNote.isNotBlank() || spec.notes.isNotBlank()
                    )
                    if (spec.passportScheduleNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = spec.passportScheduleNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (spec.notes.isNotBlank()) {
                        Text(
                            text = spec.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Hint that switching models lives exclusively in Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = cf.specsChangeHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    onDismiss()
                    onViewMaintenanceGuide()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("specs_sheet_view_guide_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(cf.viewMaintGuideBtn)
            }
        }
    }
}

@Composable
fun ModelPackStatusCard(
    modelPackState: ActiveModelPackState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p3 = pass3Strings
    val context = LocalContext.current
    val pack = modelPackState.pack ?: return
    val isDownloaded = pack.source == ModelPackSource.DOWNLOADED_OFFLINE

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isDownloaded) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("model_pack_status_card")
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
                Icon(
                    imageVector = if (isDownloaded) Icons.Outlined.OfflinePin else Icons.Outlined.CloudDone,
                    contentDescription = p3.modelPackTitle,
                    tint = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = p3.modelPackTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            modelPackState.isSyncing -> p3.modelPackSyncing
                            isDownloaded -> "${p3.modelPackOfflineReady} • ${p3.modelPackVersionFmt(pack.version, pack.updatedAt)}"
                            else -> p3.modelPackCatalogFallback
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onRefresh,
                    enabled = !modelPackState.isSyncing,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("model_pack_refresh_button")
                ) {
                    if (modelPackState.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = p3.modelPackRefreshBtn,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(p3.modelPackRefreshBtn, maxLines = 1)
                    }
                }
            }

            if (pack.manualSummary.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = p3.modelPackSummaryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pack.manualSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pack.torqueSpecs.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = p3.modelPackTorqueLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    pack.torqueSpecs.forEach { t ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = t.part,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.48f)
                            )
                            Text(
                                text = t.value,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(0.52f)
                            )
                        }
                    }
                }
            }

            val firstOfficial = pack.officialUrls.firstOrNull()
            if (firstOfficial != null) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(firstOfficial.url))
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("model_pack_official_link_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = "${p3.modelPackManualLinkBtn} (${firstOfficial.label})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = p3.modelPackSingleCachedHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpecStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SpecsSheetRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.42f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.58f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        }
    }
}
