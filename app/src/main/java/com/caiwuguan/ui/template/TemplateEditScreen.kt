@file:OptIn(ExperimentalMaterial3Api::class)

package com.caiwuguan.ui.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.BillTemplate
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BillTemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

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
    fun updateAmount(v: String) {
        // 只允许数字和最多一个小数点，限制小数位数为 2 位
        val filtered = v.filter { it.isDigit() || it == '.' }
            .let { str ->
                val dotIndex = str.indexOf('.')
                if (dotIndex >= 0 && str.length - dotIndex > 3) {
                    str.substring(0, dotIndex + 3)
                } else str
            }
        if (filtered.count { it == '.' } <= 1) {
            _amount.value = filtered
        }
    }

    fun updateIsExpense(v: Boolean) { _isExpense.value = v }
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

@OptIn(ExperimentalLayoutApi::class)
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
            TopAppBar(
                title = { Text("新建模板") },
                navigationIcon = {
                    androidx.compose.material3.TextButton(onClick = onNavigateBack) {
                        Text("取消")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // 模板名称
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("模板名称") },
                placeholder = { Text("如：早餐、地铁、咖啡") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 金额
            OutlinedTextField(
                value = amount,
                onValueChange = { viewModel.updateAmount(it) },
                label = { Text("金额 (元)") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 收支类型
            Text("收支类型", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isExpense,
                    onClick = { viewModel.updateIsExpense(true) },
                    label = { Text("支出") }
                )
                FilterChip(
                    selected = !isExpense,
                    onClick = { viewModel.updateIsExpense(false) },
                    label = { Text("收入") }
                )
            }

            // 分类选择
            Text("分类", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            val categories = if (isExpense) {
                Category.entries.filter {
                    it != Category.SALARY && it != Category.INVESTMENT &&
                    it != Category.TRANSFER && it != Category.RED_PACKET
                }
            } else {
                Category.entries.filter {
                    it == Category.SALARY || it == Category.INVESTMENT ||
                    it == Category.TRANSFER || it == Category.RED_PACKET || it == Category.OTHER
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat.name,
                        onClick = { viewModel.updateCategory(cat.name) },
                        label = { Text(cat.displayName) },
                        leadingIcon = {
                            Icon(
                                imageVector = Category.getMaterialIcon(cat),
                                contentDescription = cat.displayName,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            // 商户
            OutlinedTextField(
                value = merchant,
                onValueChange = { viewModel.updateMerchant(it) },
                label = { Text("商户（选填）") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 备注
            OutlinedTextField(
                value = note,
                onValueChange = { viewModel.updateNote(it) },
                label = { Text("备注（选填）") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            // 保存按钮
            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && amount.isNotBlank()
            ) {
                Text("保存模板")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
