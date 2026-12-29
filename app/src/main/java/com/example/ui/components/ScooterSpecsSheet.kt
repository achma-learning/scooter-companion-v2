package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.ScooterSpec
import com.example.ui.i18n.LocalCareFormsStrings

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
    onViewMaintenanceGuide: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cf = LocalCareFormsStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_scooter_specs_moto_1798487209440)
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
                    Text(
                        text = "${spec.engineCc}cc • ${spec.cooling} • ${spec.brand.country}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Blueprint scooter schematic image
            AsyncImage(
                model = R.drawable.img_scooter_specs_moto_1798487209440,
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
                SpecStatPill(
                    label = cf.specGuideLabel,
                    value = "${spec.maintenanceGuide.size}",
                    modifier = Modifier.weight(1f)
                )
            }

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
                    SpecsSheetRow(cf.specTank, "${spec.tankCapacityLiters} L")
                    if (spec.fuelRecommendation.isNotBlank()) {
                        SpecsSheetRow(cf.specFuelType, spec.fuelRecommendation)
                    }
                    SpecsSheetRow(cf.specEngineOilCap, spec.engineOilCapacity)
                    SpecsSheetRow(cf.specEngineOilSpec, spec.engineOilSpec)
                    SpecsSheetRow(cf.specGearOil, spec.gearOilSpec)
                    SpecsSheetRow(cf.specSparkPlug, spec.sparkPlug)
                    SpecsSheetRow(cf.specFrontTire, spec.frontTireSize)
                    SpecsSheetRow(cf.specRearTire, spec.rearTireSize)
                    SpecsSheetRow(cf.specTirePressure, spec.tirePressureNote)
                    if (spec.powerTorque.isNotBlank()) {
                        SpecsSheetRow(cf.specPowerTorque, spec.powerTorque)
                    }
                    if (spec.batterySpec.isNotBlank()) {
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
