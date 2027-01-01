package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.EvStation
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.GearSuggestionsCatalog
import com.example.data.catalog.SuggestionGroup
import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.ui.components.CultureMotoPartnerBannerCard
import com.example.ui.components.EmptyGarageState
import com.example.ui.components.Formatters
import com.example.ui.components.GearSuggestionCard
import com.example.ui.components.HelmetBuyingGuideCard
import com.example.ui.components.IntercomBuyingGuideCard
import com.example.ui.components.ScooterCard
import com.example.ui.components.SuggestionGroupFilterRow
import com.example.ui.components.SuggestionsIntroCard
import com.example.ui.components.TotalOwnershipCostCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.localized
import com.example.ui.viewmodel.ScooterUiState

@Composable
fun ExpensesScreen(
    uiState: ScooterUiState,
    onAddExpense: () -> Unit,
    onEditExpense: (Expense) -> Unit,
    onLogSuggestion: (Expense) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var selectedSuggestionGroup by remember { mutableStateOf<SuggestionGroup?>(null) }

    val filtered = remember(uiState.expenses, selectedCategory) {
        if (selectedCategory == null) uiState.expenses
        else uiState.expenses.filter { ExpenseCategory.fromName(it.category) == selectedCategory }
    }

    val filteredSuggestions = remember(selectedSuggestionGroup) {
        if (selectedSuggestionGroup == null) GearSuggestionsCatalog.allSuggestions
        else GearSuggestionsCatalog.allSuggestions.filter { it.group == selectedSuggestionGroup }
    }

    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current
    val tabs = listOf(s.expensesTabLogs, s.expensesTabSuggestions)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = s.expensesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.expensesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    val tag = if (index == 0) "expenses_tab_logs" else "expenses_tab_suggestions"
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag(tag)
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // Total Cost of Ownership (Purchase Price + Fuel + Expenses + Insurance)
            item {
                TotalOwnershipCostCard(
                    uiState = uiState,
                    onEditPurchaseDetails = onEditProfile
                )
            }

            // Spend Summary & Category Breakdown
            item {
                ScooterCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = s.totalOtherExpenses,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.currency(uiState.totalExpenseSpend, profile.currencySymbol),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = xs.entriesCountFmt(uiState.expenses.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (uiState.categoryTotals.isNotEmpty()) {
                            val grandTotal = uiState.totalExpenseSpend.coerceAtLeast(1.0)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.categoryTotals.entries.take(4).forEach { (cat, amt) ->
                                    val pct = (amt / grandTotal).toFloat().coerceIn(0f, 1f)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = cat.localized(xs),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = Formatters.currency(amt, profile.currencySymbol),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { pct },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter Row
            if (uiState.expenses.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(s.filterAll) },
                            modifier = Modifier.testTag("filter_cat_all")
                        )
                        ExpenseCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
                                label = { Text(cat.localized(xs)) }
                            )
                        }
                    }
                }
            }

            if (uiState.expenses.isEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    EmptyGarageState(
                        title = xs.expensesEmptyTitle,
                        body = xs.expensesEmptyBody,
                        actionLabel = xs.expensesEmptyAction,
                        onAction = onAddExpense,
                        actionTag = "empty_add_expense_button"
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    ScooterCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = xs.noExpensesInCatFmt(selectedCategory?.localized(xs) ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { expense ->
                    ExpenseCard(
                        expense = expense,
                        currencySymbol = profile.currencySymbol,
                        distanceUnit = profile.distanceUnit,
                        onClick = { onEditExpense(expense) },
                        onDelete = { onDeleteExpense(expense.id) }
                    )
                }
            }
        } else {
            item {
                SuggestionsIntroCard()
            }
            item {
                SuggestionGroupFilterRow(
                    selectedGroup = selectedSuggestionGroup,
                    onSelectGroup = { selectedSuggestionGroup = it }
                )
            }
            if (selectedSuggestionGroup == null || selectedSuggestionGroup == SuggestionGroup.TOP_CASE) {
                item {
                    CultureMotoPartnerBannerCard(
                        selectedSpec = uiState.selectedSpec,
                        odometerKm = profile.odometerKm
                    )
                }
            }
            if (selectedSuggestionGroup == SuggestionGroup.HELMET) {
                item {
                    HelmetBuyingGuideCard()
                }
            }
            if (selectedSuggestionGroup == SuggestionGroup.INTERCOM) {
                item {
                    IntercomBuyingGuideCard()
                }
            }
            items(filteredSuggestions, key = { it.id }) { suggestion ->
                GearSuggestionCard(
                    suggestion = suggestion,
                    profile = profile,
                    selectedSpec = uiState.selectedSpec,
                    onLogPurchase = onLogSuggestion
                )
            }
        }
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
    currencySymbol: String,
    distanceUnit: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val category = ExpenseCategory.fromName(expense.category)
    val xs = LocalExtraStrings.current
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expense_card_${expense.id}"),
        onClick = onClick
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
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.localized(xs),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(category.localized(xs))
                        append(" • ")
                        append(Formatters.shortDate(expense.timestamp))
                        expense.odometerKm?.let {
                            append(" • ")
                            append(Formatters.odometer(it, distanceUnit))
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (expense.notes.isNotBlank()) {
                    Text(
                        text = expense.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.currency(expense.amount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_expense_${expense.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete expense",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun categoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.REPAIR -> Icons.Outlined.Build
    ExpenseCategory.PARTS -> Icons.Outlined.Settings
    ExpenseCategory.GEAR -> Icons.Outlined.Checkroom
    ExpenseCategory.TIRES -> Icons.Outlined.DirectionsCar
    ExpenseCategory.PARKING -> Icons.Outlined.LocalParking
    ExpenseCategory.WASH -> Icons.Outlined.WaterDrop
    ExpenseCategory.ACCESSORY -> Icons.Outlined.AddBox
    ExpenseCategory.FINE -> Icons.Outlined.Gavel
    ExpenseCategory.CHARGING -> Icons.Outlined.EvStation
    ExpenseCategory.TAXES, ExpenseCategory.OTHER -> Icons.Outlined.ReceiptLong
}
