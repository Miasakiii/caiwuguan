package com.caiwuguan.ui.budget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caiwuguan.R
import com.caiwuguan.domain.model.Budget
import com.caiwuguan.domain.model.Category
import com.caiwuguan.ui.common.CategoryIcon
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

private val INCOME_ONLY_CATEGORIES = setOf(
    Category.SALARY,
    Category.RED_PACKET,
    Category.INVESTMENT
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    bottomPadding: Dp = 0.dp,
    onNavigateBack: () -> Unit = {},
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgets.collectAsState()
    val showAddDialog by viewModel.showAddDialog.collectAsState()
    val editingBudget by viewModel.editingBudget.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.budget_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.budget_add))
            }
        }
    ) { paddingValues ->
        if (budgets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.budget_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.budget_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }
                items(budgets, key = { it.budget.id }) { item ->
                    BudgetItemCard(
                        item = item,
                        onEdit = { viewModel.showEditDialog(item.budget) },
                        onDelete = { viewModel.deleteBudget(item.budget) }
                    )
                }
                item { Spacer(Modifier.height(bottomPadding + 16.dp)) }
            }
        }
    }

    if (showAddDialog) {
        BudgetDialog(
            budget = editingBudget,
            isSaving = isSaving,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { category, amount -> viewModel.saveBudget(category, amount) }
        )
    }
}

@Composable
private fun BudgetItemCard(
    item: BudgetItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (item.isOverBudget) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryIcon(category = item.budget.category, size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = item.budget.category.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (item.isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "预算: ¥${formatAmount(item.budget.amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "已用: ¥${formatAmount(item.spent)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (item.isOverBudget) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "超支: ¥${formatAmount(item.spent - item.budget.amount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetDialog(
    budget: Budget?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Category, Long) -> Unit
) {
    val availableCategories = remember(budget?.category) {
        val expenseCategories = Category.entries.filterNot { it in INCOME_ONLY_CATEGORIES }
        if (budget != null && budget.category !in expenseCategories) {
            listOf(budget.category) + expenseCategories
        } else {
            expenseCategories
        }
    }

    var selectedCategory by remember(budget?.id) {
        mutableStateOf(budget?.category ?: Category.FOOD)
    }
    var amountText by remember(budget?.id) {
        mutableStateOf(if (budget != null) formatAmount(budget.amount) else "")
    }

    val parsedAmount = remember(amountText) { parseAmountToCents(amountText) }
    val isError = amountText.isNotBlank() && (parsedAmount == null || parsedAmount <= 0L)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(if (budget != null) stringResource(R.string.budget_edit) else stringResource(R.string.budget_add)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "支出分类",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { category ->
                        val isSelected = category == selectedCategory
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier.clickable { selectedCategory = category }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryIcon(category = category, size = 24.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.isEmpty() || AMOUNT_INPUT_REGEX.matches(input)) {
                            amountText = input
                        }
                    },
                    label = { Text(stringResource(R.string.budget_amount)) },
                    prefix = { Text("¥") },
                    singleLine = true,
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("请输入大于 0 的有效金额") }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving && parsedAmount != null && parsedAmount > 0L,
                onClick = {
                    val amount = parsedAmount ?: return@TextButton
                    onSave(selectedCategory, amount)
                }
            ) {
                Text(if (isSaving) "保存中…" else stringResource(R.string.budget_save))
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private val AMOUNT_INPUT_REGEX = Regex("^\\d{0,9}(\\.\\d{0,2})?$")

private fun parseAmountToCents(text: String): Long? {
    val clean = text.trim()
    if (clean.isEmpty() || clean == ".") return null
    return try {
        BigDecimal(clean)
            .movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    } catch (_: NumberFormatException) {
        null
    }
}

private fun formatAmount(amountInCents: Long): String {
    return String.format(Locale.US, "%.2f", amountInCents / 100.0)
}
