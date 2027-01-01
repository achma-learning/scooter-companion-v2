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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsMotorsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CULTURE_MOTO_GIVI_URL
import com.example.data.catalog.CULTURE_MOTO_MARRAKECH_MAPS_URL
import com.example.data.catalog.CULTURE_MOTO_NOLAN_JET_URL
import com.example.data.catalog.CultureMotoInfo
import com.example.data.catalog.GearSuggestion
import com.example.data.catalog.ScooterSpec
import com.example.data.catalog.SuggestionGroup
import com.example.data.dealers.MoroccoDealersRepository
import com.example.data.local.Expense
import com.example.data.local.ScooterProfile
import com.example.ui.i18n.GearSuggestionsLocalizer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.localized
import com.example.ui.i18n.pass3Strings
import com.example.ui.i18n.pass6Strings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusWarningAmber

@Composable
fun SuggestionsIntroCard() {
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expenses_suggestions_intro_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.TipsAndUpdates,
                    contentDescription = "Rider recommendations",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            val cf = LocalCareFormsStrings.current
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cf.recsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = cf.recsBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CultureMotoPartnerBannerCard(
    selectedSpec: ScooterSpec? = null,
    odometerKm: Double = 0.0,
    testTagPrefix: String = "culture_moto"
) {
    val context = LocalContext.current
    val p3 = pass3Strings
    var showContactSheet by remember { mutableStateOf(false) }

    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_givi_banner"),
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        onClick = { showContactSheet = true }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = p3.dealersBannerTitle,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = p3.dealersBannerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = p3.dealersBannerSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FilledTonalButton(
                onClick = { showContactSheet = true },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("${testTagPrefix}_book_rdv_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(p3.dealersBannerAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CULTURE_MOTO_GIVI_URL))
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("${testTagPrefix}_open_catalog_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(LocalCareFormsStrings.current.giviStore, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(MoroccoDealersRepository.ONLINE_POINTS_DE_VENTE_URL)
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("${testTagPrefix}_open_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(p3.dealersViewAllOnlineBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (showContactSheet) {
        CultureMotoContactSheet(
            selectedSpec = selectedSpec,
            odometerKm = odometerKm,
            onDismiss = { showContactSheet = false }
        )
    }
}

@Composable
fun HelmetBuyingGuideCard() {
    val context = LocalContext.current
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helmet_buying_guide_card"),
        containerColor = StatusOkGreen.copy(alpha = 0.09f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusOkGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Helmet buying checklist",
                        tint = StatusOkGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                val cf = LocalCareFormsStrings.current
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.helmetGuideTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = cf.helmetGuideSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = LocalCareFormsStrings.current.helmetGuideBullets,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CULTURE_MOTO_NOLAN_JET_URL))
                    runCatching { context.startActivity(intent) }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("helmet_guide_open_nolan_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(LocalCareFormsStrings.current.browseNolanBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun IntercomBuyingGuideCard() {
    val cf = LocalCareFormsStrings.current
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("intercom_buying_guide_card"),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HeadsetMic,
                        contentDescription = "Intercom buying guide",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.intercomGuideTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = cf.intercomGuideSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = cf.intercomGuideBullets,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = cf.intercomLawNote,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun SuggestionGroupFilterRow(
    selectedGroup: SuggestionGroup?,
    onSelectGroup: (SuggestionGroup?) -> Unit
) {
    val xs = LocalExtraStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedGroup == null,
            onClick = { onSelectGroup(null) },
            label = { Text(xs.all) },
            modifier = Modifier.testTag("suggestion_filter_all")
        )
        SuggestionGroup.entries.forEach { group ->
            FilterChip(
                selected = selectedGroup == group,
                onClick = {
                    onSelectGroup(if (selectedGroup == group) null else group)
                },
                label = { Text(group.localized(xs)) },
                modifier = Modifier.testTag("suggestion_filter_${group.name.lowercase()}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GearSuggestionCard(
    suggestion: GearSuggestion,
    profile: ScooterProfile,
    selectedSpec: ScooterSpec?,
    onLogPurchase: (Expense) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppStrings.current.language
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    val p6 = pass6Strings
    val locSuggestion = remember(suggestion.id, lang) { GearSuggestionsLocalizer.localize(suggestion, lang) }
    val isHighlighted = locSuggestion.isHighlighted
    val isMad = profile.currencyCode.equals("MAD", ignoreCase = true)
    val accentColor = when {
        locSuggestion.group == SuggestionGroup.HELMET -> StatusOkGreen
        locSuggestion.group == SuggestionGroup.INTERCOM -> MaterialTheme.colorScheme.tertiary
        locSuggestion.group == SuggestionGroup.OIL_CARE -> StatusWarningAmber
        locSuggestion.id == "top_case_33l" -> StatusWarningAmber
        isHighlighted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("suggestion_card_${suggestion.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) accentColor.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val matchedPartnerBrand = when {
                    suggestion.title.contains("GIVI", ignoreCase = true) -> "GIVI"
                    suggestion.title.contains("Nolan", ignoreCase = true) -> "NOLAN"
                    suggestion.title.contains("IPONE", ignoreCase = true) -> "IPONE"
                    suggestion.title.contains("LS2", ignoreCase = true) -> "LS2"
                    else -> null
                }
                if (matchedPartnerBrand != null) {
                    PartnerBrandBadge(
                        brandName = matchedPartnerBrand,
                        size = 44.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = suggestionIcon(suggestion.group),
                            contentDescription = suggestion.group.localized(xs),
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locSuggestion.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${locSuggestion.group.localized(xs)} • ${locSuggestion.priceUsdLabel} / ${locSuggestion.priceMadLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                locSuggestion.badge?.let { badge ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isHighlighted) accentColor.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (locSuggestion.group == SuggestionGroup.HELMET) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else if (locSuggestion.group == SuggestionGroup.INTERCOM) {
                                Icon(
                                    imageVector = Icons.Outlined.HeadsetMic,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else if (locSuggestion.id == "top_case_33l") {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isHighlighted) accentColor
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Text(
                text = locSuggestion.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Extra personalized tire size note when a scooter spec is selected
            if (locSuggestion.group == SuggestionGroup.TIRES && selectedSpec != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = cf.yourTireSizesFmt(selectedSpec.fullName, selectedSpec.frontTireSize, selectedSpec.rearTireSize),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Highlight tags + one-tap Log button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    locSuggestion.highlights.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    locSuggestion.storeUrl?.let { url ->
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("store_suggestion_${locSuggestion.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open ${locSuggestion.storeLabel ?: "Store"}",
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            val prefillAmount = if (isMad) locSuggestion.suggestedMad else locSuggestion.suggestedUsd
                            val draft = Expense(
                                id = 0L,
                                timestamp = System.currentTimeMillis(),
                                title = locSuggestion.title,
                                category = locSuggestion.expenseCategory.name,
                                amount = prefillAmount ?: 0.0,
                                odometerKm = profile.odometerKm.takeIf { it > 0.0 },
                                notes = locSuggestion.badge?.let { p6.recommendedBadgeNoteFmt(it) } ?: p6.recommendedGearNote
                            )
                            onLogPurchase(draft)
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("log_suggestion_${suggestion.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(cf.logBtn)
                    }
                }
            }
        }
    }
}

private fun suggestionIcon(group: SuggestionGroup): ImageVector = when (group) {
    SuggestionGroup.TOP_CASE -> Icons.Outlined.Inventory2
    SuggestionGroup.HELMET -> Icons.Outlined.SportsMotorsports
    SuggestionGroup.INTERCOM -> Icons.Outlined.HeadsetMic
    SuggestionGroup.GLOVES -> Icons.Outlined.Shield
    SuggestionGroup.JACKET -> Icons.Outlined.Checkroom
    SuggestionGroup.TIRES -> Icons.Outlined.DirectionsCar
    SuggestionGroup.OIL_CARE -> Icons.Outlined.OilBarrel
}
