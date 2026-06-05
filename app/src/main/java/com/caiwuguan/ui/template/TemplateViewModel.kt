package com.caiwuguan.ui.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillTemplate
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.domain.repository.BillTemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TemplateViewModel @Inject constructor(
    private val templateRepository: BillTemplateRepository,
    private val billRepository: BillRepository
) : ViewModel() {

    val templates: StateFlow<List<BillTemplate>> = templateRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _used = MutableStateFlow(false)
    val used: StateFlow<Boolean> = _used.asStateFlow()

    fun useTemplate(template: BillTemplate) {
        viewModelScope.launch {
            val category = try {
                Category.valueOf(template.category)
            } catch (_: Exception) {
                Category.OTHER
            }
            val bill = Bill(
                amount = template.amount,
                type = if (template.isExpense) BillType.EXPENSE else BillType.INCOME,
                category = category,
                merchant = template.merchant,
                description = template.note,
                source = PaymentSource.OTHER,
                timestamp = System.currentTimeMillis()
            )
            billRepository.insertBill(bill)
            templateRepository.incrementUseCount(template.id)
            _used.value = true
        }
    }

    fun deleteTemplate(id: Long) {
        viewModelScope.launch {
            templateRepository.deleteById(id)
        }
    }

    fun resetUsed() {
        _used.value = false
    }
}
