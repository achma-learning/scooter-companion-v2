package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.BudgetStatus
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.garageStrings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber

/** This month against the target: green, amber when the pace says it will go over, red over. */
@Composable
fun BudgetCard(
    budget: BudgetStatus?,
    currencySymbol: String,
    onSave: (Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    val gs = garageStrings
    var editing by remember { mutableStateOf(false) }

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_budget_card"),
        onClick = { editing = true }
    ) {
        if (budget == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gs.targetTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = gs.targetHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(gs.targetSet, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val color = when {
                budget.isOver -> StatusOverdueRed
                budget.isProjectedOver -> StatusWarningAmber
                else -> StatusOkGreen
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(gs.targetTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (budget.isOver) {
                            gs.targetOverFmt(Formatters.currency(-budget.remaining, currencySymbol))
                        } else {
                            gs.targetLeftFmt(Formatters.currency(budget.remaining, currencySymbol))
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = color
                    )
                }
                LinearProgressIndicator(
                    progress = { budget.fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {}
                )
                Text(
                    text = "${Formatters.currency(budget.spent, currencySymbol)} / ${Formatters.currency(budget.target, currencySymbol)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (budget.projected > budget.spent) {
                    Text(
                        text = gs.targetProjectedFmt(Formatters.currency(budget.projected, currencySymbol)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (editing) {
        var text by remember { mutableStateOf(budget?.target?.cleanNumber().orEmpty()) }
        val value = text.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(gs.targetTitle) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(gs.targetFieldFmt(currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_input")
                )
            },
            confirmButton = {
                Button(
                    enabled = value != null,
                    onClick = { onSave(value); editing = false },
                    modifier = Modifier.testTag("budget_save")
                ) { Text(LocalExtraStrings.current.save) }
            },
            dismissButton = {
                if (budget != null) {
                    TextButton(onClick = { onSave(null); editing = false }) { Text(gs.targetRemove) }
                } else {
                    TextButton(onClick = { editing = false }) { Text(LocalExtraStrings.current.cancel) }
                }
            }
        )
    }
}
