package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import com.example.data.catalog.InsuranceKnowledgeCatalog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.InsuranceStatus
import java.util.concurrent.TimeUnit

@Composable
fun InsuranceAttestationBannerCard(
    onOpenGuide: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("insurance_attestation_banner"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
        onClick = { onOpenGuide(0) }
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Gavel,
                        contentDescription = "Mandatory insurance law",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    val s = LocalAppStrings.current
                    Text(
                        text = s.attestationTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.attestationLawSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            val ins = LocalInsuranceUiStrings.current
            Text(
                text = ins.attestationBodyFmt(
                    InsuranceKnowledgeCatalog.BENCHMARK_ANNUAL_MAD.toInt(),
                    InsuranceKnowledgeCatalog.BENCHMARK_MONTHLY_MAD.toInt()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StatusWarningAmber.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = ins.le360PriceNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusWarningAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun InsuranceContinuityCard(
    status: InsuranceStatus,
    modifier: Modifier = Modifier
) {
    val expiry = status.policy.expiryDate
    val cancelDeadline = expiry - TimeUnit.DAYS.toMillis(30)
    val renewHabitDate = expiry - TimeUnit.DAYS.toMillis(15)
    val accent = when {
        status.daysRemaining < 0 -> StatusOverdueRed
        status.daysRemaining <= 30 -> StatusWarningAmber
        else -> MaterialTheme.colorScheme.secondary
    }

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("insurance_continuity_card"),
        containerColor = accent.copy(alpha = 0.09f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = "Loyalty continuity",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                val ins = LocalInsuranceUiStrings.current
                Text(
                    text = ins.loyaltyTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            val ins = LocalInsuranceUiStrings.current
            Text(
                text = ins.loyaltyBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContinuityDatePill(
                    label = ins.j30Cancel,
                    date = Formatters.shortDate(cancelDeadline),
                    modifier = Modifier.weight(1f)
                )
                ContinuityDatePill(
                    label = ins.j15Remind,
                    date = Formatters.shortDate(renewHabitDate),
                    modifier = Modifier.weight(1f)
                )
                ContinuityDatePill(
                    label = ins.expiryLabel,
                    date = Formatters.shortDate(expiry),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ContinuityDatePill(
    label: String,
    date: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = date,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsuranceKeyNumbersCard(
    onOpenGuide: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("insurance_key_numbers_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                val ins = LocalInsuranceUiStrings.current
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ins.wikiTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = ins.wikiSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                InsuranceKnowledgeCatalog.keyNumbers.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.isCritical) {
                            StatusOverdueRed.copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.value,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isCritical) StatusOverdueRed else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = LocalInsuranceUiStrings.current.cpRuleNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenGuide(0) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_insurance_guide_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(LocalAppStrings.current.policyGuideBtn, maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onOpenGuide(2) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_insurance_calc_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(LocalAppStrings.current.calculatorBtn, maxLines = 1)
                }
            }
        }
    }
}
