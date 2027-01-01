package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.catalog.ScooterBrand
import com.example.data.catalog.ScooterSpec
import com.example.data.dealers.DealerFilterChip
import com.example.data.dealers.MoroccoDealer
import com.example.data.dealers.MoroccoDealersRepository
import com.example.ui.i18n.pass3Strings

/**
 * Searchable, filterable nationwide Morocco Points de Vente & Ateliers sheet
 * (76 official Culture Moto points & workshops across 26 cities).
 * Uses standard ACTION_DIAL and ACTION_VIEW intents (zero extra permissions).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CultureMotoContactSheet(
    selectedSpec: ScooterSpec? = null,
    odometerKm: Double = 0.0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val p3 = pass3Strings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val directory = remember(context) { MoroccoDealersRepository.load(context) }
    val prioritizeKymco = selectedSpec?.brand == ScooterBrand.KYMCO
    val prioritizeCfmoto = selectedSpec?.brand == ScooterBrand.CFMOTO

    var query by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<String?>(null) }
    var selectedChip by remember {
        mutableStateOf(
            when (selectedSpec?.brand) {
                ScooterBrand.YADEA -> DealerFilterChip.YADEA
                ScooterBrand.CFMOTO -> DealerFilterChip.CFMOTO
                else -> DealerFilterChip.ALL
            }
        )
    }

    val filteredDealers = remember(directory, query, selectedCity, selectedChip, prioritizeKymco, prioritizeCfmoto) {
        MoroccoDealersRepository.filterAndSort(
            dealers = directory.dealers,
            query = query,
            selectedCity = selectedCity,
            chip = selectedChip,
            prioritizeKymco = prioritizeKymco,
            prioritizeCfmoto = prioritizeCfmoto
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("culture_moto_rdv_header_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = p3.dealersTitle,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = p3.dealersTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = p3.dealersSubtitleFmt(directory.totalDealers, directory.cities.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Search box
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(p3.dealersSearchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dealers_search_input")
            )

            // Brand / Workshop filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val brandChips = listOf(
                    DealerFilterChip.ALL to p3.dealersFilterAll,
                    DealerFilterChip.KYMCO to "KYMCO",
                    DealerFilterChip.YADEA to "YADEA",
                    DealerFilterChip.CFMOTO to "CFMOTO",
                    DealerFilterChip.GIVI to "GIVI",
                    DealerFilterChip.WORKSHOP to p3.dealersFilterWorkshop
                )
                brandChips.forEach { (chip, label) ->
                    FilterChip(
                        selected = selectedChip == chip,
                        onClick = { selectedChip = chip },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("dealers_chip_${chip.name.lowercase()}")
                    )
                }
            }

            // City filter chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "city_all") {
                    FilterChip(
                        selected = selectedCity == null,
                        onClick = { selectedCity = null },
                        label = { Text(p3.dealersAllCities, maxLines = 1) },
                        modifier = Modifier.testTag("dealers_city_all")
                    )
                }
                items(directory.cities, key = { it }) { city ->
                    FilterChip(
                        selected = selectedCity == city,
                        onClick = { selectedCity = if (selectedCity == city) null else city },
                        label = { Text(city, maxLines = 1) },
                        modifier = Modifier.testTag("dealers_city_$city")
                    )
                }
            }

            if ((prioritizeKymco || prioritizeCfmoto) && selectedCity == null && query.isBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (prioritizeCfmoto) p3.dealersCfmotoPriorityNote else p3.dealersKymcoPriorityNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Results count
            Text(
                text = p3.dealersCountFmt(filteredDealers.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Scrollable dealers list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                if (filteredDealers.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = p3.dealersEmptyMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(
                        items = filteredDealers,
                        key = { "${it.city}_${it.name}_${it.address}" }
                    ) { dealer ->
                        MoroccoDealerCard(
                            dealer = dealer,
                            onCall = { dial ->
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dial"))
                                runCatching { context.startActivity(intent) }
                            },
                            onOpenUrl = { url ->
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                runCatching { context.startActivity(intent) }
                            }
                        )
                    }
                }
            }

            // Prominent online directory button
            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(MoroccoDealersRepository.ONLINE_POINTS_DE_VENTE_URL)
                    )
                    runCatching { context.startActivity(intent) }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dealers_view_all_online_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = p3.dealersViewAllOnlineBtn,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoroccoDealerCard(
    dealer: MoroccoDealer,
    onCall: (String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val p3 = pass3Strings
    val isFeatured = dealer.isShowroom || dealer.isWorkshop

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isFeatured) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isFeatured) 1.25.dp else 1.dp,
            color = if (isFeatured) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dealer.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${dealer.city} • ${dealer.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    dealer.primaryPhone?.let { phone ->
                        Text(
                            text = dealer.phones.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Badges row (Showroom, Workshop, Brands)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (dealer.isShowroom) {
                    DealerBadgeChip(
                        label = p3.dealersShowroomBadge,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                if (dealer.isWorkshop) {
                    DealerBadgeChip(
                        label = p3.dealersWorkshopBadge,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                dealer.brands.filterNot { it.equals("Workshop", ignoreCase = true) }.forEach { brand ->
                    DealerBadgeChip(
                        label = brand.uppercase(),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // 1-tap actions: Call, Maps, Waze (48.dp touch target height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                dealer.primaryDialNumber?.let { dial ->
                    FilledTonalButton(
                        onClick = { onCall(dial) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Call,
                            contentDescription = p3.dealersCallBtn,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(p3.dealersCallBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (dealer.mapsUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onOpenUrl(dealer.mapsUrl) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = p3.dealersMapsBtn,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(p3.dealersMapsBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (dealer.wazeUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onOpenUrl(dealer.wazeUrl) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Directions,
                            contentDescription = p3.dealersWazeBtn,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(p3.dealersWazeBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun DealerBadgeChip(
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}
