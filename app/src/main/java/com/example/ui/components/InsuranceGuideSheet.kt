package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.GuaranteeImportance
import com.example.data.catalog.InsuranceKnowledgeCatalog
import com.example.ui.i18n.InsuranceCatalogLocalizer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.i18n.badgeLabel
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceGuideSheet(
    initialTab: Int = 0,
    scooterYear: Int = 2025,
    purchasePrice: Double? = null,
    currencySymbol: String = "MAD",
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ins = LocalInsuranceUiStrings.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf(ins.tabCovers, ins.tabClaims, ins.tabCalc, ins.tabInsurers)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = ins.guideSheetTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = ins.guideSheetSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag("insurance_guide_tab_$idx")
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> GuaranteesTabContent()
                    1 -> ClaimsAndExclusionsTabContent()
                    2 -> PayoutCalculatorTabContent(
                        scooterYear = scooterYear,
                        purchasePrice = purchasePrice,
                        currencySymbol = currencySymbol
                    )
                    else -> AcapsInsurersTabContent()
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ins.disclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun GuaranteesTabContent() {
    val ins = LocalInsuranceUiStrings.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("insurance_cyclomoteur_callout")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = ins.cyclomoteurLawTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = ins.cyclomoteurLawBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StatusWarningAmber.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = ins.r20CalloutTitle,
                style = MaterialTheme.typography.titleSmall,
                color = StatusWarningAmber
            )
            Text(
                text = ins.r20CalloutBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    val lang = LocalAppStrings.current.language
    InsuranceKnowledgeCatalog.guarantees.forEach { rawG ->
        val g = InsuranceCatalogLocalizer.localizeGuarantee(rawG, lang)
        val badgeColor = when (g.importance) {
            GuaranteeImportance.MANDATORY -> MaterialTheme.colorScheme.primary
            GuaranteeImportance.CRITICAL_SCOOTER -> StatusOverdueRed
            GuaranteeImportance.RECOMMENDED -> StatusOkGreen
            GuaranteeImportance.OPTIONAL -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        val badgeText = g.importance.badgeLabel(ins)
        ScooterCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${g.code} • ${g.title}",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = g.subtitleFr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = g.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = g.scooterTip,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    // Two-wheeler specifics
    Text(
        text = ins.twoWheelerFinePrint,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 6.dp)
    )
    InsuranceKnowledgeCatalog.twoWheelerSpecifics.forEach { rawItem ->
        val item = InsuranceCatalogLocalizer.localizeHabit(rawItem, lang)
        ScooterCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = item.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // R20 Age Caps Table (from CG p.34)
    Text(
        text = ins.r20AgeCapsTitle,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 6.dp)
    )
    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(ins.colVictimAge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                Text(ins.colDeath, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                Text(ins.colIpp, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            InsuranceKnowledgeCatalog.r20AgeCaps.forEach { rawRow ->
                val row = InsuranceCatalogLocalizer.localizeAgeBracket(rawRow, lang)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(row.ageBracket, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f))
                    Text("${row.deathCapPercent}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.8f))
                    Text("${row.disabilityCapPercent}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.8f))
                }
            }
        }
    }
}

@Composable
private fun ClaimsAndExclusionsTabContent() {
    val ins = LocalInsuranceUiStrings.current
    val lang = LocalAppStrings.current.language
    Text(text = ins.sceneChecklistTitle, style = MaterialTheme.typography.titleMedium)
    ScooterCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InsuranceKnowledgeCatalog.claimSceneChecklist.forEachIndexed { idx, rawStep ->
                val step = InsuranceCatalogLocalizer.localizeSceneStep(idx, rawStep, lang)
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Text(step, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }

    Text(text = ins.deadlinesTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
    InsuranceKnowledgeCatalog.keyNumbers.forEach { rawD ->
        val d = InsuranceCatalogLocalizer.localizeDeadline(rawD, lang)
        ScooterCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (d.isCritical) StatusOverdueRed else MaterialTheme.colorScheme.primary).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = d.value,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (d.isCritical) StatusOverdueRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(d.title, style = MaterialTheme.typography.titleSmall)
                    Text(d.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    Text(text = ins.fiveHabitsTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
    InsuranceKnowledgeCatalog.fivePayoutHabits.forEachIndexed { idx, rawHabit ->
        val habit = InsuranceCatalogLocalizer.localizeHabit(rawHabit, lang)
        ScooterCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${idx + 1}. ${habit.title}", style = MaterialTheme.typography.titleSmall)
                Text(habit.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    Text(text = ins.exclusionsTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
    InsuranceKnowledgeCatalog.generalExclusions.forEach { rawEx ->
        val ex = InsuranceCatalogLocalizer.localizeHabit(rawEx, lang)
        ScooterCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = StatusOverdueRed.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = StatusOverdueRed,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(ex.title, style = MaterialTheme.typography.titleSmall, color = StatusOverdueRed)
                    Text(ex.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }

    Text(text = ins.nonPaymentTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
    InsuranceKnowledgeCatalog.nonPaymentSteps.forEach { rawStep ->
        val step = InsuranceCatalogLocalizer.localizeDeadline(rawStep, lang)
        ScooterCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${step.value} — ${step.title}", style = MaterialTheme.typography.titleSmall)
                Text(step.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PayoutCalculatorTabContent(
    scooterYear: Int,
    purchasePrice: Double?,
    currencySymbol: String
) {
    val ins = LocalInsuranceUiStrings.current
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val guessedAge = remember(scooterYear) { (currentYear - scooterYear + 1).coerceIn(1, 10) }

    var ageSlider by remember { mutableFloatStateOf(guessedAge.toFloat()) }
    var useOriginalParts by remember { mutableStateOf(true) }
    var useMechanicalParts by remember { mutableStateOf(false) }
    var repairText by remember { mutableStateOf("4000") }
    var franchiseText by remember { mutableStateOf("500") }
    var marketValueText by remember {
        mutableStateOf((purchasePrice?.takeIf { it > 0 }?.times(0.75)?.roundToInt() ?: 10000).toString())
    }

    val ageYear = ageSlider.roundToInt().coerceIn(1, 10)
    val row = InsuranceKnowledgeCatalog.depreciationForYear(ageYear)
    val vetustePct = when {
        useOriginalParts && !useMechanicalParts -> row.origBodyPct
        useOriginalParts && useMechanicalParts -> row.origMechPct
        !useOriginalParts && !useMechanicalParts -> row.adaptBodyPct
        else -> row.adaptMechPct
    }

    val repair = repairText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val franchise = franchiseText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val marketValue = marketValueText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val depreciationLoss = repair * (vetustePct / 100.0)
    val afterDepreciation = (repair - depreciationLoss).coerceAtLeast(0.0)
    val estimatedPayout = (afterDepreciation - franchise).coerceAtLeast(0.0)
    val outOfPocket = (repair - estimatedPayout).coerceAtLeast(0.0)
    val totalLossThreshold = marketValue * (2.0 / 3.0)
    val isEconomicTotalLoss = marketValue > 0 && repair > totalLossThreshold
    val needsExpert = repair > InsuranceKnowledgeCatalog.EXPERT_INSPECTION_THRESHOLD_MAD

    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(ins.calcTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                text = ins.calcSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(ins.scooterAgeLabel, style = MaterialTheme.typography.labelMedium)
                Text(ins.yearVetusteFmt(ageYear, vetustePct), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = ageSlider,
                onValueChange = { ageSlider = it },
                valueRange = 1f..10f,
                steps = 8,
                modifier = Modifier.testTag("insurance_calc_age_slider")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = useOriginalParts,
                    onClick = { useOriginalParts = true },
                    label = { Text(ins.originalNew) }
                )
                FilterChip(
                    selected = !useOriginalParts,
                    onClick = { useOriginalParts = false },
                    label = { Text(ins.adaptableNew) }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !useMechanicalParts,
                    onClick = { useMechanicalParts = false },
                    label = { Text(ins.bodywork) }
                )
                FilterChip(
                    selected = useMechanicalParts,
                    onClick = { useMechanicalParts = true },
                    label = { Text(ins.mechanicalWear) }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = repairText,
                    onValueChange = { repairText = it },
                    label = { Text(ins.repairLabelFmt(currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).testTag("insurance_calc_repair_input")
                )
                OutlinedTextField(
                    value = franchiseText,
                    onValueChange = { franchiseText = it },
                    label = { Text(ins.franchiseLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = marketValueText,
                onValueChange = { marketValueText = it },
                label = { Text(ins.marketValueLabelFmt(currencySymbol)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalcRow(ins.depDeductedFmt(vetustePct), "-${Formatters.currency(depreciationLoss, currencySymbol)}")
                    CalcRow(ins.franchiseDeductible, "-${Formatters.currency(franchise, currencySymbol)}")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    CalcRow(ins.insurerPaysEst, Formatters.currency(estimatedPayout, currencySymbol), highlight = true)
                    CalcRow(ins.yourOutOfPocket, Formatters.currency(outOfPocket, currencySymbol))
                    if (depreciationLoss > 0) {
                        Text(
                            text = ins.rachatTipFmt(Formatters.currency(depreciationLoss, currencySymbol)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (needsExpert) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusWarningAmber.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ins.expertWarning,
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusWarningAmber,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            if (isEconomicTotalLoss) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusOverdueRed.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ins.totalLossWarningFmt(Formatters.currency(totalLossThreshold, currencySymbol)),
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusOverdueRed,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }

    // Monthly Depreciation Checkpoints (Annexe 1)
    Text(
        text = ins.annexe1Title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 4.dp)
    )
    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(ins.colAge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(ins.colDepreciation, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(ins.colRemaining, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            InsuranceKnowledgeCatalog.monthlyDepreciationCheckpoints.forEach { pt ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(ins.monthYearFmt(pt.month, pt.month / 12), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text("${pt.tourism2to8CvPct}%", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text("${((100.0 - pt.tourism2to8CvPct) * 10).roundToInt() / 10.0}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CalcRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AcapsInsurersTabContent() {
    val context = LocalContext.current
    val ins = LocalInsuranceUiStrings.current

    // Rider-focused practical tip: where to subscribe scooter/moto RC
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rider_insurance_buy_tip_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = ins.whereToBuyTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = ins.whereToBuyBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ins.assistancePerkNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Text(text = ins.acapsInsurersTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
    Text(
        text = ins.acapsInsurersSub,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val lang = LocalAppStrings.current.language
    InsuranceKnowledgeCatalog.acapsInsurers.forEach { insurer ->
        ScooterCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsurerLogoMark(
                        shortName = insurer.shortName,
                        size = 44.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(insurer.legalName, style = MaterialTheme.typography.titleSmall)
                        Text(insurer.arabicName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(insurer.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "ACAPS: ${insurer.acapsDecision} • ${insurer.boReference}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = InsuranceCatalogLocalizer.localizeInsurerClassNote(insurer, lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (insurer.phone != null || insurer.websiteUrl != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        insurer.phone?.let { phone ->
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(ins.callHq, maxLines = 1)
                            }
                        }
                        insurer.websiteUrl?.let { url ->
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(ins.website, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    Text(
        text = ins.officialSourcesTitle,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 6.dp)
    )
    InsuranceKnowledgeCatalog.officialSources.forEach { rawSrc ->
        val src = InsuranceCatalogLocalizer.localizeOfficialSource(rawSrc, lang)
        ScooterCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                }
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(src.title, style = MaterialTheme.typography.titleSmall)
                    Text(src.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open official link",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
