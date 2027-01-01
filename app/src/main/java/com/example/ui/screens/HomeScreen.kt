package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.components.BrandHeaderPill
import com.example.ui.components.BudgetCard
import com.example.ui.components.ImportFromV1Card
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.InsurerLogoMark
import com.example.ui.components.insurerLogoRes
import com.example.ui.components.Formatters
import com.example.ui.components.LiveFuelPriceCard
import com.example.ui.components.MetricTile
import com.example.ui.components.MonthlySpendChart
import com.example.ui.components.ScooterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.shownModel
import com.example.ui.i18n.shownName
import com.example.ui.theme.HeroAccentAmber
import com.example.ui.theme.HeroAccentMint
import com.example.ui.theme.HeroDarkSlate
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.viewmodel.ActivityItem
import com.example.ui.viewmodel.ActivityType
import com.example.ui.viewmodel.InsuranceStatus
import com.example.ui.viewmodel.ReminderUrgency
import com.example.ui.viewmodel.ScooterUiState
import java.io.File

@Composable
fun HomeScreen(
    uiState: ScooterUiState,
    onQuickFuel: () -> Unit,
    onQuickExpense: () -> Unit,
    onQuickService: () -> Unit,
    onQuickInsurance: () -> Unit,
    onUpdateOdometer: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenScooterSelector: () -> Unit,
    onOpenSpecs: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToCare: () -> Unit,
    onNavigateToInsurance: () -> Unit,
    onChangeCountry: () -> Unit,
    onChangeCurrency: () -> Unit,
    onRefreshFuelPrice: () -> Unit,
    onImportBackup: () -> Unit,
    onSaveMonthlyBudget: (Double?) -> Unit,
    scooterPhoto: File?,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = s.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = s.appSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    uiState.selectedSpec?.let { spec ->
                        BrandHeaderPill(
                            brand = spec.brand,
                            onClick = onOpenSpecs
                        )
                    }
                    IconButton(
                        onClick = {
                            val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps")).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            val opened = runCatching { context.startActivity(mapsIntent) }.isSuccess
                            if (!opened) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps"))
                                    )
                                }
                            }
                        },
                        modifier = Modifier.testTag("home_google_maps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NearMe,
                            contentDescription = "Open Google Maps navigation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Open settings",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        if (uiState.isEmptyGarage) {
            item { ImportFromV1Card(onImport = onImportBackup) }
        }

        // Hero Garage Banner Card
        item {
            HeroGarageCard(
                uiState = uiState,
                photo = scooterPhoto,
                onEditProfile = onEditProfile,
                onUpdateOdometer = onUpdateOdometer
            )
        }

        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isElectric = uiState.selectedSpec?.isElectric == true
                QuickActionChip(
                    label = if (isElectric) s.quickCharge else s.quickFuel,
                    icon = if (isElectric) Icons.Rounded.Bolt else Icons.Rounded.LocalGasStation,
                    tint = if (isElectric) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    onClick = if (isElectric) onQuickExpense else onQuickFuel,
                    testTag = "quick_fuel_button",
                    modifier = Modifier.weight(1f)
                )
                QuickActionChip(
                    label = s.quickExpense,
                    icon = Icons.Rounded.ReceiptLong,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onQuickExpense,
                    testTag = "quick_expense_button",
                    modifier = Modifier.weight(1f)
                )
                QuickActionChip(
                    label = s.quickService,
                    icon = Icons.Rounded.Build,
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = onQuickService,
                    testTag = "quick_service_button",
                    modifier = Modifier.weight(1f)
                )
                QuickActionChip(
                    label = s.quickPolicy,
                    icon = Icons.Rounded.Shield,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onQuickInsurance,
                    testTag = "quick_insurance_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            BudgetCard(
                budget = uiState.budget,
                currencySymbol = profile.currencySymbol,
                onSave = onSaveMonthlyBudget
            )
        }

        // Insurance Countdown Card (RED when < 30 days remaining!)
        item {
            HomeInsuranceCountdownCard(
                status = uiState.currentInsurance,
                onOpenInsurance = onNavigateToInsurance,
                onAddInsurance = onQuickInsurance
            )
        }

        // First time: Select Scooter Specs card. After selection: Specs card with bottom blueprint image.
        item {
            ScooterSpecsButtonCard(
                uiState = uiState,
                onSelectScooter = onOpenScooterSelector,
                onOpenSpecs = onOpenSpecs
            )
        }

        // Live Country Fuel / Essence Price Card
        item {
            LiveFuelPriceCard(
                uiState = uiState,
                onChangeCountry = onChangeCountry,
                onChangeCurrency = onChangeCurrency,
                onRefresh = onRefreshFuelPrice
            )
        }

        // 2x2 Key Telemetry Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        label = s.thisMonth,
                        value = Formatters.currency(uiState.thisMonthSpend, profile.currencySymbol),
                        subtitle = "${uiState.rawFuelLogs.size + uiState.expenses.size + uiState.serviceRecords.size} ${s.totalLogsSuffix}",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = s.consumption,
                        value = Formatters.consumption(
                            uiState.avgConsumptionPer100,
                            profile.distanceUnit,
                            profile.volumeUnit
                        ),
                        subtitle = uiState.avgPricePerLiter?.let {
                            "${xs.avgPrefix} ${Formatters.currency(it, profile.currencySymbol)}/${profile.volumeUnit}"
                        } ?: s.needTwoFillups,
                        icon = Icons.Rounded.LocalGasStation,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        label = s.fuelTotal,
                        value = Formatters.currency(uiState.totalFuelSpend, profile.currencySymbol),
                        subtitle = Formatters.volume(uiState.totalLiters, profile.volumeUnit),
                        icon = Icons.Outlined.LocalGasStation,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "${s.costPerUnit} ${profile.distanceUnit}",
                        value = uiState.avgCostPerKm?.let {
                            Formatters.currency(it, profile.currencySymbol)
                        } ?: "—",
                        subtitle = s.fuelPlusExpenses,
                        icon = Icons.Outlined.Speed,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6-Month Spending Chart
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    MonthlySpendChart(
                        bars = uiState.monthlyBars,
                        currencySymbol = profile.currencySymbol
                    )
                }
            }
        }

        // Upcoming Reminders Preview (Maintenance + Insurance)
        item {
            SectionHeader(
                title = s.remindersAndInsurance,
                trailing = {
                    TextButton(onClick = onNavigateToCare) {
                        Text(s.viewAll)
                    }
                }
            )
        }

        val urgentInsurance = uiState.insuranceStatuses.filterNot { it.isHistory }.take(2)
        val urgentTasks = uiState.maintenanceStatuses.take(2)

        if (urgentInsurance.isEmpty() && urgentTasks.isEmpty()) {
            item {
                ScooterCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToCare
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.stayAheadRenewals,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = s.stayAheadRenewalsSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add reminder",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            items(urgentInsurance, key = { "ins_${it.policy.id}" }) { ins ->
                val isUrgentRed = ins.daysRemaining < 30
                val displayUrgency = if (isUrgentRed) ReminderUrgency.OVERDUE else ins.urgency
                val badgeLabel = when {
                    ins.daysRemaining < 0 -> s.expiredDaysAgoFmt(-ins.daysRemaining)
                    ins.daysRemaining == 0 -> s.expiresToday
                    else -> s.daysLeftFmt(ins.daysRemaining)
                }
                ScooterCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isUrgentRed) StatusOverdueRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    onClick = onNavigateToInsurance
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isUrgentRed) StatusOverdueRed.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.tertiaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = "Insurance policy",
                                tint = if (isUrgentRed) StatusOverdueRed else MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ins.policy.provider} ${s.insuranceStatusTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isUrgentRed) StatusOverdueRed else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${s.expiresOnPrefix} ${Formatters.date(ins.policy.expiryDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(urgency = displayUrgency, label = badgeLabel)
                    }
                }
            }

            items(urgentTasks, key = { "task_${it.task.id}" }) { status ->
                val label = when {
                    status.urgency == ReminderUrgency.OVERDUE -> xs.overdue
                    status.remainingKm != null -> xs.distanceLeftFmt(status.remainingKm.toInt(), profile.distanceUnit)
                    status.remainingDays != null -> xs.daysShortLeftFmt(status.remainingDays)
                    else -> xs.onTrack
                }
                ScooterCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToCare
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = "Maintenance task",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = com.example.ui.i18n.MaintenanceLocalizer.localizeTaskTitle(
                                    status.task.title,
                                    LocalAppStrings.current.language
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${xs.lastAtPrefix} ${Formatters.odometer(status.task.lastServiceKm, profile.distanceUnit)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(urgency = status.urgency, label = label)
                    }
                }
            }
        }

        // Recent Activity
        item {
            SectionHeader(title = s.recentActivity)
        }

        if (uiState.recentActivity.isEmpty()) {
            item {
                ScooterCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.noEntriesYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(uiState.recentActivity, key = { it.id }) { item ->
                ActivityRow(
                    item = item,
                    currencySymbol = profile.currencySymbol
                )
            }
        }
    }
}

@Composable
private fun HeroGarageCard(
    uiState: ScooterUiState,
    photo: File?,
    onEditProfile: () -> Unit,
    onUpdateOdometer: () -> Unit
) {
    val profile = uiState.profile
    val xs = LocalExtraStrings.current
    val context = LocalContext.current
    val selectedSpec = uiState.selectedSpec
    val defaultHeroRes = selectedSpec?.heroImageRes ?: R.drawable.img_scooter_hero_1798421209720
    val heroModel: Any = remember(photo, photo?.lastModified(), photo?.length(), defaultHeroRes) {
        if (photo != null) {
            val cacheKey = "${photo.absolutePath}:${photo.lastModified()}:${photo.length()}"
            ImageRequest.Builder(context)
                .data(photo)
                .memoryCacheKey(cacheKey)
                .diskCacheKey(cacheKey)
                .build()
        } else {
            defaultHeroRes
        }
    }
    val heroContentDescription = when {
        photo != null -> profile.name
        selectedSpec?.heroImageRes != null -> selectedSpec.fullName
        else -> "Modern urban scooter parked at dusk"
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(defaultHeroRes)
    } else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp),
        shape = RoundedCornerShape(24.dp),
        color = HeroDarkSlate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = heroModel,
                contentDescription = heroContentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Scrim for crisp high-contrast typography on left side
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                HeroDarkSlate.copy(alpha = 0.94f),
                                HeroDarkSlate.copy(alpha = 0.68f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.shownName(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(profile.shownModel())
                                append(" • ")
                                append(profile.year)
                                if (profile.isUsed) {
                                    append(" • ${xs.usedCondition}")
                                }
                                if (profile.plateNumber.isNotBlank()) {
                                    append(" • ")
                                    append(profile.plateNumber)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onEditProfile)
                            .testTag("hero_edit_profile_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit scooter profile",
                                tint = HeroAccentMint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = LocalAppStrings.current.odometerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = HeroAccentMint,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = Formatters.odometer(profile.odometerKm, profile.distanceUnit),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = onUpdateOdometer,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = HeroAccentAmber.copy(alpha = 0.92f),
                                contentColor = HeroDarkSlate
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_update_odo_button")
                        ) {
                            Text(
                                text = LocalAppStrings.current.updateBtn,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    ScooterCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ScooterSpecsButtonCard(
    uiState: ScooterUiState,
    onSelectScooter: () -> Unit,
    onOpenSpecs: () -> Unit
) {
    val selectedSpec = uiState.selectedSpec
    if (selectedSpec == null) {
        ScooterCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_select_scooter_specs_card"),
            onClick = onSelectScooter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TwoWheeler,
                        contentDescription = "Scooter specs",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = LocalAppStrings.current.selectScooterSpecs,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = LocalAppStrings.current.selectScooterSpecsSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = onSelectScooter,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_select_scooter_specs_button")
                ) {
                    Text(LocalAppStrings.current.selectSpecsBtn)
                }
            }
        }
    } else {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(selectedSpec.blueprintRes)
        } else null

        ScooterCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_scooter_specs_card"),
            onClick = onOpenSpecs
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandLogoMark(
                        brand = selectedSpec.brand,
                        size = 42.dp,
                        circular = false
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedSpec.fullName} (${uiState.profile.year})",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val lang = LocalAppStrings.current.language
                        val xs = LocalExtraStrings.current
                        val p6 = com.example.ui.i18n.pass6Strings
                        Text(
                            text = if (selectedSpec.isElectric) {
                                val rangePart = selectedSpec.estimatedRangeKm?.let { " • ~$it km" } ?: ""
                                "${selectedSpec.shortPowerLabel} • ${selectedSpec.batteryPackSummary}$rangePart"
                            } else {
                                "${selectedSpec.engineCc}cc • ${xs.tankPrefix} ${selectedSpec.tankCapacityLiters} L • ${selectedSpec.frontTireSize} / ${selectedSpec.rearTireSize}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenSpecs,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_view_specs_button")
                    ) {
                        Text(LocalAppStrings.current.specsBtn)
                    }
                }

                // Bottom scooter specs blueprint illustration
                val lang = LocalAppStrings.current.language
                val p6 = com.example.ui.i18n.pass6Strings
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = selectedSpec.blueprintRes,
                        contentDescription = "${selectedSpec.fullName} specs illustration",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = HeroDarkSlate.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (selectedSpec.isElectric) {
                                val rangePart = selectedSpec.estimatedRangeKm?.let { " • ~$it km" } ?: ""
                                "${selectedSpec.batteryPackSummary}$rangePart"
                            } else {
                                "${com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(selectedSpec.cooling, lang)} • ${p6.oilShort} ${selectedSpec.engineOilCapacity.substringBefore(" (")}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = HeroAccentMint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(item: ActivityItem, currencySymbol: String) {
    val (icon, tint) = when (item.type) {
        ActivityType.FUEL -> Icons.Outlined.LocalGasStation to MaterialTheme.colorScheme.secondary
        ActivityType.EXPENSE -> Icons.Outlined.ReceiptLong to MaterialTheme.colorScheme.primary
        ActivityType.SERVICE -> Icons.Outlined.Build to MaterialTheme.colorScheme.tertiary
    }
    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            val lang = LocalAppStrings.current.language
            val xs = LocalExtraStrings.current
            val (locTitle, locSubtitle) = com.example.ui.i18n.MaintenanceLocalizer.localizeActivityItem(item, xs, lang)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = locTitle,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$locSubtitle • ${Formatters.shortDate(item.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (item.amount != null) {
                Text(
                    text = Formatters.currency(item.amount, currencySymbol),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun HomeInsuranceCountdownCard(
    status: InsuranceStatus?,
    onOpenInsurance: () -> Unit,
    onAddInsurance: () -> Unit
) {
    val s = LocalAppStrings.current
    if (status == null) {
        ScooterCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_insurance_empty_card"),
            onClick = onAddInsurance
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = s.insuranceStatusTitle,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.noInsuranceTitle,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = s.noInsuranceSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = onAddInsurance,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_add_insurance_button")
                ) {
                    Text(s.addPolicyBtn)
                }
            }
        }
    } else {
        val isUnder30Days = status.daysRemaining < 30
        val accent = if (isUnder30Days) StatusOverdueRed else StatusOkGreen
        val dayText = when {
            status.daysRemaining < 0 -> s.expiredDaysAgoFmt(-status.daysRemaining)
            status.daysRemaining == 0 -> s.expiresToday
            else -> s.daysLeftFmt(status.daysRemaining)
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_insurance_countdown_card"),
            shape = RoundedCornerShape(18.dp),
            color = accent.copy(alpha = if (isUnder30Days) 0.11f else 0.08f),
            border = BorderStroke(
                width = if (isUnder30Days) 1.25.dp else 1.dp,
                color = accent.copy(alpha = if (isUnder30Days) 0.5f else 0.25f)
            ),
            onClick = onOpenInsurance
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (insurerLogoRes(status.policy.provider) != null) {
                    InsurerLogoMark(
                        shortName = status.policy.provider,
                        size = 44.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = s.insuranceStatusTitle,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${s.insuranceStatusTitle} • ${status.policy.provider}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isUnder30Days) StatusOverdueRed else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isUnder30Days) {
                            s.renewSoonWarning
                        } else {
                            "${s.expiresOnPrefix} ${Formatters.date(status.policy.expiryDate)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isUnder30Days) StatusOverdueRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = dayText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
