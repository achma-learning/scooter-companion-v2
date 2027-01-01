package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ScooterSpec
import com.example.data.fuel.CountryCatalog
import com.example.data.packs.CommunityPackService
import com.example.data.packs.DownloadedCountryPack
import com.example.data.packs.DownloadedScooterPack
import com.example.data.packs.DrivingLicenceCatalog
import com.example.data.packs.PackFetchResult
import com.example.data.packs.PackStatus
import com.example.ui.i18n.LocalLicenceUiStrings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber
import kotlinx.coroutines.launch

private sealed interface PackFeedback {
    data object Idle : PackFeedback
    data object Checking : PackFeedback
    data class Success(val message: String) : PackFeedback
    data class Notice(val message: String) : PackFeedback
    data class Error(val message: String) : PackFeedback
}

@Composable
fun CountryGuidesCard(
    countryCode: String,
    selectedSpec: ScooterSpec?,
    onOpenMoroccoGuide: () -> Unit,
    onOpenInsuranceGuide: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ls = LocalLicenceUiStrings.current
    val scope = rememberCoroutineScope()
    val country = remember(countryCode) { CountryCatalog.countryByCode(countryCode) }

    var cacheVersion by remember { mutableIntStateOf(0) }
    var feedback by remember(countryCode, selectedSpec?.id) { mutableStateOf<PackFeedback>(PackFeedback.Idle) }
    var showDownloadedSheet by remember { mutableStateOf(false) }

    val status = remember(countryCode, cacheVersion) {
        CommunityPackService.statusForCountry(context, countryCode)
    }
    val cachedCountryPack: DownloadedCountryPack? = remember(countryCode, cacheVersion) {
        if (status == PackStatus.DOWNLOADED) {
            CommunityPackService.loadCachedCountryPack(context, countryCode)
        } else {
            null
        }
    }
    val cachedScooterPack: DownloadedScooterPack? = remember(selectedSpec?.id, cacheVersion) {
        selectedSpec?.let { CommunityPackService.loadCachedScooterPack(context, it.id) }
    }
    val totalCachedCount = remember(cacheVersion) {
        CommunityPackService.listCachedPackCount(context)
    }
    val recommendedCat = remember(selectedSpec?.id, countryCode) {
        if (countryCode.equals(DrivingLicenceCatalog.BUNDLED_COUNTRY_CODE, ignoreCase = true)) {
            DrivingLicenceCatalog.recommendedCategoryForSpec(
                engineCc = selectedSpec?.engineCc,
                isElectric = selectedSpec?.isElectric == true,
                motorPowerKw = selectedSpec?.motorPowerKw
            )
        } else {
            null
        }
    }

    LaunchedEffect(countryCode) {
        // Keep status synchronized when country changes.
        cacheVersion++
    }

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("country_guides_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = country.flag, style = MaterialTheme.typography.headlineSmall)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ls.cardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${country.name} (${country.code})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val (badgeLabel, badgeColor) = when (status) {
                    PackStatus.BUNDLED -> ls.badgeBundled to StatusOkGreen
                    PackStatus.DOWNLOADED -> ls.badgeDownloaded to MaterialTheme.colorScheme.primary
                    PackStatus.NOT_BUNDLED -> ls.badgeOnDemand to StatusWarningAmber
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = when (status) {
                    PackStatus.BUNDLED -> ls.cardSubBundledMa
                    PackStatus.DOWNLOADED -> cachedCountryPack?.let { ls.packVersionFmt(it.version) } ?: ls.cardSubDownloaded
                    PackStatus.NOT_BUNDLED -> ls.cardSubNotBundled
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Primary action buttons depending on country status
            when (status) {
                PackStatus.BUNDLED -> {
                    Button(
                        onClick = onOpenMoroccoGuide,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_driving_licence_guide_button")
                    ) {
                        Icon(Icons.Outlined.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = if (recommendedCat != null) {
                                "${ls.openLicenceGuideBtn} • ${ls.requiredPermisBadgeFmt(recommendedCat)}"
                            } else {
                                ls.openLicenceGuideBtn
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (onOpenInsuranceGuide != null) {
                        FilledTonalButton(
                            onClick = onOpenInsuranceGuide,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("country_card_open_insurance_button")
                        ) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(ls.openInsuranceGuideBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                PackStatus.DOWNLOADED -> {
                    Button(
                        onClick = { showDownloadedSheet = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_downloaded_country_pack_button")
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(ls.openLicenceGuideBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenMoroccoGuide,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(ls.previewMoroccoGuideBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                PackStatus.NOT_BUNDLED -> {
                    Button(
                        onClick = {
                            if (feedback !is PackFeedback.Checking) {
                                feedback = PackFeedback.Checking
                                scope.launch {
                                    feedback = when (
                                        val res = CommunityPackService.fetchCountryPack(
                                            context = context,
                                            countryCode = country.code,
                                            countryName = country.name
                                        )
                                    ) {
                                        is PackFetchResult.Success -> {
                                            cacheVersion++
                                            PackFeedback.Success(ls.packDownloadedFmt(res.data.countryName, res.data.version))
                                        }
                                        is PackFetchResult.NotPublishedYet -> {
                                            PackFeedback.Notice(ls.packNotPublishedFmt(res.packLabel))
                                        }
                                        is PackFetchResult.NetworkError -> {
                                            PackFeedback.Error(ls.packNetworkErrorFmt(res.message))
                                        }
                                    }
                                }
                            }
                        },
                        enabled = feedback !is PackFeedback.Checking,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("download_country_pack_button")
                    ) {
                        if (feedback is PackFeedback.Checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.size(8.dp))
                        Text(
                            if (feedback is PackFeedback.Checking) ls.checkingPack else ls.downloadCountryPackBtn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenMoroccoGuide,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("preview_morocco_guide_button")
                        ) {
                            Text(ls.previewMoroccoGuideBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(CommunityPackService.CONTRIBUTE_PACKS_URL))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contribute_country_pack_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(ls.contributeOnGitHubBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // On-demand Selected Scooter Pack Row
            if (selectedSpec != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TwoWheeler,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ls.scooterPackLabel} • ${selectedSpec.fullName}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cachedScooterPack?.let { ls.scooterPackCachedFmt(it.version) }
                                ?: ls.scooterPackNotCached,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (feedback !is PackFeedback.Checking) {
                                feedback = PackFeedback.Checking
                                scope.launch {
                                    feedback = when (
                                        val res = CommunityPackService.fetchScooterPack(
                                            context = context,
                                            scooterId = selectedSpec.id,
                                            scooterDisplayName = selectedSpec.fullName
                                        )
                                    ) {
                                        is PackFetchResult.Success -> {
                                            cacheVersion++
                                            PackFeedback.Success(ls.packDownloadedFmt(res.data.displayName, res.data.version))
                                        }
                                        is PackFetchResult.NotPublishedYet -> {
                                            PackFeedback.Notice(ls.packNotPublishedFmt(res.packLabel))
                                        }
                                        is PackFetchResult.NetworkError -> {
                                            PackFeedback.Error(ls.packNetworkErrorFmt(res.message))
                                        }
                                    }
                                }
                            }
                        },
                        enabled = feedback !is PackFeedback.Checking,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("download_scooter_pack_button")
                    ) {
                        Text(ls.scooterPackCheckBtn, maxLines = 1)
                    }
                }
            }

            // Real HTTP / Cache Feedback Banner
            when (val f = feedback) {
                PackFeedback.Idle -> Unit
                PackFeedback.Checking -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text(ls.checkingPack, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is PackFeedback.Success -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusOkGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, StatusOkGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusOkGreen, modifier = Modifier.size(18.dp))
                            Text(f.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is PackFeedback.Notice -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Text(f.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                is PackFeedback.Error -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusWarningAmber.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = StatusWarningAmber, modifier = Modifier.size(18.dp))
                            Text(f.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Clear Cache Button (only when downloaded packs exist)
            if (totalCachedCount > 0) {
                TextButton(
                    onClick = {
                        val cleared = CommunityPackService.clearPackCache(context)
                        cacheVersion++
                        feedback = PackFeedback.Notice(ls.cacheClearedMsgFmt(cleared))
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(48.dp)
                        .testTag("clear_pack_cache_button")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(ls.clearCacheFmt(totalCachedCount))
                }
            }
        }
    }

    if (showDownloadedSheet && cachedCountryPack != null) {
        DownloadedCountryPackSheet(
            pack = cachedCountryPack,
            onDismiss = { showDownloadedSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DownloadedCountryPackSheet(
    pack: DownloadedCountryPack,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ls = LocalLicenceUiStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(pack.countryName, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${ls.downloadedGuideBadge} • v${pack.version}" +
                        if (pack.updatedAt.isNotBlank()) " • ${pack.updatedAt}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (pack.summary.isNotBlank()) {
                Text(pack.summary, style = MaterialTheme.typography.bodyMedium)
            }
            if (pack.licenceNote.isNotBlank()) {
                ScooterCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = pack.licenceNote,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            pack.sections.forEach { sec ->
                ScooterCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(sec.title, style = MaterialTheme.typography.titleSmall)
                        Text(sec.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (pack.emergencyNumbers.isNotEmpty()) {
                Text(ls.emergencyDialSection, style = MaterialTheme.typography.titleMedium)
                pack.emergencyNumbers.forEach { (number, label) ->
                    OutlinedButton(
                        onClick = {
                            val cleanNumber = number.filter { it.isDigit() || it in "+- " }.trim()
                            if (cleanNumber.isNotEmpty()) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber")))
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = null, tint = StatusOverdueRed, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("$number — $label", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (pack.sourceUrl.startsWith("https://")) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pack.sourceUrl)))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(ls.communitySourceBtn)
                }
            }
        }
    }
}
