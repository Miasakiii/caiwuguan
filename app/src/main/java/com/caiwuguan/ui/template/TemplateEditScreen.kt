@file:OptIn(ExperimentalMaterial3Api::class)

package com.caiwuguan.ui.template

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.BillTemplate
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BillTemplateRepository
import com.caiwuguan.ui.bill.CategoryGrid
import com.caiwuguan.ui.bill.FormCard
import com.caiwuguan.ui.bill.FormDivider
import com.caiwuguan.ui.bill.FormSectionLabel
import com.caiwuguan.ui.bill.FormTextFieldRow
import com.caiwuguan.ui.bill.PrimaryActionButton
import com.caiwuguan.ui.bill.sanitizeAmountInput
import com.caiwuguan.ui.bill.toValidCents
import com.caiwuguan.ui.common.BackTopBar
import com.caiwuguan.ui.common.SegmentedControl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ============================================================
// 财务官 — 新建模板
//   表单小件复用记账表单（BillForm.kt），与记账/编辑账单页保持同一套样式。
// ============================================================

/** 支出可选的分类 */
internal val EXPENSE_CATEGORIES: List<Category> = Category.entries.filter {
    it != Category.SALARY && it != Category.INVESTMENT &&
        it != Category.TRANSFER && it != Category.RED_PACKET
}

/** 收入可选的分类 */
internal val INCOME_CATEGORIES: List<Category> = Category.entries.filter {
    it == Category.SALARY || it == Category.INVESTMENT ||
        it == Category.TRANSFER || it == Category.RED_PACKET || it == Category.OTHER
}

private fun categoriesFor(isExpense: Boolean): List<Category> =
    if (isExpense) EXPENSE_CATEGORIES else INCOME_CATEGORIES

@HiltViewModel
class TemplateEditViewModel @Inject constructor(
    private val templateRepository: BillTemplateRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()

    private val _isExpense = MutableStateFlow(true)
    val isExpense: StateFlow<Boolean> = _isExpense.asStateFlow()

    private val _category = MutableStateFlow(Category.FOOD.name)
    val category: StateFlow<String> = _category.asStateFlow()

    private val _merchant = MutableStateFlow("")
    val merchant: StateFlow<String> = _merchant.asStateFlow()

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun updateName(v: String) { _name.value = v }
    fun updateAmount(v: String) { _amount.value = sanitizeAmountInput(v) }

    fun updateIsExpense(v: Boolean) {
        _isExpense.value = v
        // 切换收支后，原分类不在新类型的可选范围内时回到第一项，避免存出"收入 + 餐饮"这种组合
        if (categoriesFor(v).none { it.name == _category.value }) {
            _category.value = categoriesFor(v).first().name
        }
    }

    fun updateCategory(v: String) { _category.value = v }
    fun updateMerchant(v: String) { _merchant.value = v }
    fun updateNote(v: String) { _note.value = v }

    fun save() {
        val amountStr = _amount.value
        if (amountStr.isBlank()) return
        // 使用 BigDecimal 避免浮点精度问题
        val amountCents = amountStr.toBigDecimalOrNull()
            ?.movePointRight(2)?.toLong() ?: return
        if (amountCents <= 0) return
        if (_name.value.isBlank()) return

        viewModelScope.launch {
            templateRepository.insert(
                BillTemplate(
                    name = _name.value,
                    amount = amountCents,
                    isExpense = _isExpense.value,
                    category = _category.value,
                    merchant = _merchant.value,
                    note = _note.value
                )
            )
            _saved.value = true
        }
    }

    fun resetSaved() { _saved.value = false }
}

@Composable
fun TemplateEditScreen(
    onNavigateBack: () -> Unit,
    viewModel: TemplateEditViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val amount by viewModel.amount.collectAsState()
    val isExpense by viewModel.isExpense.collectAsState()
    val category by viewModel.category.collectAsState()
    val merchant by viewModel.merchant.collectAsState()
    val note by viewModel.note.collectAsState()
    val saved by viewModel.saved.collectAsState()

    LaunchedEffect(saved) {
        if (saved) {
            onNavigateBack()
            viewModel.resetSaved()
        }
    }

    Scaffold(
        topBar = {
            BackTopBar(title = "新建模板", onBack = onNavigateBack)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            FormCard {
                FormTextFieldRow(
                    label = "名称",
                    value = name,
                    onValueChange = viewModel::updateName,
                    placeholder = "如：早餐、地铁、咖啡"
                )
                FormDivider()
                AmountFieldRow(amount = amount, onValueChange = viewModel::updateAmount)
            }

            Spacer(Modifier.height(24.dp))

            SegmentedControl(
                options = listOf("支出", "收入"),
                selectedIndex = if (isExpense) 0 else 1,
                onSelect = { index -> viewModel.updateIsExpense(index == 0) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(20.dp))

            FormSectionLabel("分类")
            FormCard {
                CategoryGrid(
                    selected = Category.entries.firstOrNull { it.name == category } ?: Category.OTHER,
                    onSelect = { viewModel.updateCategory(it.name) },
                    categories = categoriesFor(isExpense)
                )
            }

            Spacer(Modifier.height(24.dp))

            FormCard {
                FormTextFieldRow(
                    label = "商户",
                    value = merchant,
                    onValueChange = viewModel::updateMerchant,
                    placeholder = "选填"
                )
                FormDivider()
                FormTextFieldRow(
                    label = "备注",
                    value = note,
                    onValueChange = viewModel::updateNote,
                    placeholder = "选填",
                    singleLine = false
                )
            }

            Spacer(Modifier.height(24.dp))

            PrimaryActionButton(
                text = "保存模板",
                enabled = name.isNotBlank() && amount.toValidCents() != null,
                onClick = viewModel::save,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** 金额输入行：数字键盘，左侧带 ¥ 前缀 */
@Composable
private fun AmountFieldRow(amount: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "金额",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(60.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = "¥",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(6.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = "0.00",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            },
            // 金额只用数字键盘
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
