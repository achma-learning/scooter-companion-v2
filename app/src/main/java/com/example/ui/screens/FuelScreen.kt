package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FuelLog
import com.example.ui.components.EmptyGarageState
import com.example.ui.components.Formatters
import com.example.ui.components.LiveFuelPriceCard
import com.example.ui.components.MetricTile
import com.example.ui.components.ScooterCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.viewmodel.FuelLogDisplay
import com.example.ui.viewmodel.ScooterUiState

@Composable
fun FuelScreen(
    uiState: ScooterUiState,
    onAddFuel: () -> Unit,
    onEditFuel: (FuelLog) -> Unit,
    onDeleteFuel: (Long) -> Unit,
    onChangeCountry: () -> Unit,
    onChangeCurrency: () -> Unit,
    onRefreshFuelPrice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val xs = LocalExtraStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                val s = LocalAppStrings.current
                Text(
                    text = s.fuelTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.fuelSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live Fuel / Essence Price Banner
        item {
            LiveFuelPriceCard(
                uiState = uiState,
                onChangeCountry = onChangeCountry,
                onChangeCurrency = onChangeCurrency,
                onRefresh = onRefreshFuelPrice
            )
        }

        // Summary KPI Row
        item {
            val s = LocalAppStrings.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = s.avgBurn,
                    value = Formatters.consumption(
                        uiState.avgConsumptionPer100,
                        profile.distanceUnit,
                        profile.volumeUnit
                    ),
                    icon = Icons.Rounded.Speed,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = s.totalFuel,
                    value = Formatters.currency(uiState.totalFuelSpend, profile.currencySymbol),
                    subtitle = Formatters.volume(uiState.totalLiters, profile.volumeUnit),
                    icon = Icons.Rounded.Payments,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (uiState.avgPricePerLiter != null) {
            item {
                ScooterCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Opacity,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = xs.avgPricePerFmt(profile.volumeUnit),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = Formatters.currency(uiState.avgPricePerLiter, profile.currencySymbol),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (uiState.fuelLogs.isEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                EmptyGarageState(
                    title = xs.fuelEmptyTitle,
                    body = xs.fuelEmptyBody,
                    actionLabel = xs.fuelEmptyAction,
                    onAction = onAddFuel,
                    actionTag = "empty_log_fuel_button"
                )
            }
        } else {
            items(uiState.fuelLogs, key = { it.log.id }) { display ->
                FuelLogCard(
                    display = display,
                    currencySymbol = profile.currencySymbol,
                    distanceUnit = profile.distanceUnit,
                    volumeUnit = profile.volumeUnit,
                    onClick = { onEditFuel(display.log) },
                    onDelete = { onDeleteFuel(display.log.id) }
                )
            }
        }
    }
}

@Composable
private fun FuelLogCard(
    display: FuelLogDisplay,
    currencySymbol: String,
    distanceUnit: String,
    volumeUnit: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val log = display.log
    val xs = LocalExtraStrings.current
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fuel_log_card_${log.id}"),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (log.isFullTank) Icons.Rounded.LocalGasStation else Icons.Outlined.LocalGasStation,
                        contentDescription = "Fuel fill-up",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.station.ifBlank { xs.fuelFillUpFallback },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${Formatters.date(log.timestamp)} • ${Formatters.odometer(log.odometerKm, distanceUnit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.currency(log.totalCost, currencySymbol),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = Formatters.volume(log.liters, volumeUnit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniInfoBadge(
                        text = if (log.isFullTank) xs.fullTankBadge else xs.partialTankBadge
                    )
                    MiniInfoBadge(
                        text = "${Formatters.currency(log.pricePerLiter, currencySymbol)}/$volumeUnit"
                    )
                    if (display.consumptionPer100 != null) {
                        MiniInfoBadge(
                            text = Formatters.consumption(display.consumptionPer100, distanceUnit, volumeUnit),
                            highlighted = true
                        )
                    } else if (display.distanceSincePrevious != null) {
                        MiniInfoBadge(
                            text = "+${display.distanceSincePrevious.toInt()} $distanceUnit"
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_fuel_${log.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete fuel log",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (log.notes.isNotBlank()) {
                Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniInfoBadge(
    text: String,
    highlighted: Boolean = false
) {
    Surface(
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}
