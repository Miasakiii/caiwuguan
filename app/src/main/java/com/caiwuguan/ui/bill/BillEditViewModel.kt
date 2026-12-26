package com.caiwuguan.ui.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillEditViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    private val _bill = MutableStateFlow<Bill?>(null)
    val bill: StateFlow<Bill?> = _bill.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()

    private val _type = MutableStateFlow(BillType.EXPENSE)
    val type: StateFlow<BillType> = _type.asStateFlow()

    private val _category = MutableStateFlow(Category.OTHER)
    val category: StateFlow<Category> = _category.asStateFlow()

    private val _merchant = MutableStateFlow("")
    val merchant: StateFlow<String> = _merchant.asStateFlow()

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()

    private val _timestamp = MutableStateFlow(System.currentTimeMillis())
    val timestamp: StateFlow<Long> = _timestamp.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun loadBill(id: Long) {
        viewModelScope.launch {
            val b = repository.getBillById(id).first()
            if (b != null) {
                _bill.value = b
                _amount.value = centsToInput(b.amount)
                _type.value = b.type
                _category.value = b.category
                _merchant.value = b.merchant
                _note.value = b.description
                _timestamp.value = b.timestamp
            }
        }
    }

    fun updateAmount(value: String) { _amount.value = sanitizeAmountInput(value) }
    fun toggleType() { _type.value = if (_type.value == BillType.EXPENSE) BillType.INCOME else BillType.EXPENSE }
    fun updateCategory(value: Category) { _category.value = value }
    fun updateMerchant(value: String) { _merchant.value = value }
    fun updateNote(value: String) { _note.value = value }

    /** 用户在日期选择器里选了新日期：只换日期，保留账单原有的时间 */
    fun updateDate(pickerUtcMillis: Long) {
        _timestamp.value = DateUtils.withDateOf(_timestamp.value, pickerUtcMillis)
    }

    fun saveBill() {
        val current = _bill.value ?: return
        val amountValue = _amount.value.toValidCents() ?: return

        viewModelScope.launch {
            repository.updateBill(
                current.copy(
                    amount = amountValue,
                    type = _type.value,
                    category = _category.value,
                    merchant = _merchant.value,
                    description = _note.value,
                    timestamp = _timestamp.value
                )
            )
            _saved.value = true
        }
    }

    fun deleteBill() {
        val current = _bill.value ?: return
        viewModelScope.launch {
            repository.deleteBill(current)
            _saved.value = true
        }
    }
}
