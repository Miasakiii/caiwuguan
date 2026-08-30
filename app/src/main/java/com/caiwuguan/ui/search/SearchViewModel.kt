package com.caiwuguan.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.util.toBillTypeOrDefault
import com.caiwuguan.util.toCategoryOrDefault
import com.caiwuguan.util.toPaymentSourceOrDefault
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val billDao: BillDao
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Bill>>(emptyList())
    val searchResults: StateFlow<List<Bill>> = _searchResults.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _selectedType = MutableStateFlow<BillType?>(null)
    val selectedType: StateFlow<BillType?> = _selectedType.asStateFlow()

    private val _minAmount = MutableStateFlow<Long?>(null)
    val minAmount: StateFlow<Long?> = _minAmount.asStateFlow()

    private val _maxAmount = MutableStateFlow<Long?>(null)
    val maxAmount: StateFlow<Long?> = _maxAmount.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _searchQuery.debounce(300),
                _selectedCategory,
                _selectedType
            ) { query, category, type ->
                Triple(query, category, type)
            }.flatMapLatest { (query, category, type) ->
                if (query.isBlank() && category == null && type == null) {
                    flowOf(emptyList())
                } else if (query.isBlank()) {
                    billDao.getAllBills()
                } else {
                    billDao.search(query)
                }
            }.collect { results ->
                val categoryFilter = _selectedCategory.value
                val typeFilter = _selectedType.value
                _searchResults.value = results
                    .filter { entity ->
                        (categoryFilter == null || entity.category == categoryFilter.name) &&
                        (typeFilter == null || entity.type == typeFilter.name)
                    }
                    .map { entity ->
                        Bill(
                            id = entity.id,
                            amount = entity.amount,
                            type = entity.type.toBillTypeOrDefault(),
                            category = entity.category.toCategoryOrDefault(),
                            merchant = entity.merchant,
                            description = entity.description,
                            source = entity.source.toPaymentSourceOrDefault(),
                            transactionId = entity.transactionId,
                            notificationText = entity.notificationText,
                            isAutoRecorded = entity.isAutoRecorded,
                            timestamp = entity.timestamp
                        )
                    }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun selectType(type: BillType?) {
        _selectedType.value = type
    }

    fun updateMinAmount(amount: Long?) {
        _minAmount.value = amount
    }

    fun updateMaxAmount(amount: Long?) {
        _maxAmount.value = amount
    }

    fun clearFilters() {
        _selectedCategory.value = null
        _selectedType.value = null
        _minAmount.value = null
        _maxAmount.value = null
    }
}
