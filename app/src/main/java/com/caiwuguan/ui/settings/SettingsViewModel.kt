package com.caiwuguan.ui.settings

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.data.permission.PermissionManager
import com.caiwuguan.data.prefs.UserPrefs
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.service.KeepAliveService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionManager: PermissionManager,
    private val userPrefs: UserPrefs,
    private val repository: BillRepository
) : ViewModel() {

    val autoRecordEnabled: StateFlow<Boolean> = userPrefs.autoRecordEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val autoAiInsightEnabled: StateFlow<Boolean> = userPrefs.autoAiInsightEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val keepAliveEnabled: StateFlow<Boolean> = userPrefs.keepAliveEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _isNotificationListenerEnabled = MutableStateFlow(false)
    val isNotificationListenerEnabled: StateFlow<Boolean> = _isNotificationListenerEnabled.asStateFlow()

    private val _hasNotificationPermission = MutableStateFlow(false)
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _totalBillCount = MutableStateFlow(0)
    val totalBillCount: StateFlow<Int> = _totalBillCount.asStateFlow()

    private val _currentMonthExpense = MutableStateFlow(0L)
    val currentMonthExpense: StateFlow<Long> = _currentMonthExpense.asStateFlow()

    private val _consecutiveDays = MutableStateFlow(0)
    val consecutiveDays: StateFlow<Int> = _consecutiveDays.asStateFlow()

    init {
        checkPermissions()
        loadBillCount()
        loadCurrentMonthExpense()
        loadConsecutiveDays()
    }

    private fun loadBillCount() {
        viewModelScope.launch {
            repository.getAllBills().collect { bills ->
                _totalBillCount.value = bills.size
            }
        }
    }

    private fun loadCurrentMonthExpense() {
        viewModelScope.launch {
            val (start, end) = getCurrentMonthRange()
            repository.getTotalExpense(start, end).collect { expense ->
                _currentMonthExpense.value = expense
            }
        }
    }

    private fun loadConsecutiveDays() {
        viewModelScope.launch {
            repository.getAllBills().collect { bills ->
                _consecutiveDays.value = calculateConsecutiveDays(bills)
            }
        }
    }

    private fun getCurrentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }

    private fun calculateConsecutiveDays(bills: List<com.caiwuguan.domain.model.Bill>): Int {
        if (bills.isEmpty()) return 0
        val calendar = Calendar.getInstance()
        val today = calendar.run {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            timeInMillis
        }
        val billDates = bills
            .map { bill ->
                calendar.timeInMillis = bill.timestamp
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }
            .toSortedSet()
            .toList()
        if (billDates.isEmpty()) return 0
        // 如果今天没有记账，检查昨天是否有
        val latestDate = billDates.last()
        val oneDayMs = 24 * 60 * 60 * 1000L
        if (latestDate != today && latestDate != today - oneDayMs) return 0
        var consecutive = 1
        for (i in billDates.size - 2 downTo 0) {
            if (billDates[i] == billDates[i + 1] - oneDayMs) {
                consecutive++
            } else if (billDates[i] != billDates[i + 1]) {
                break
            }
        }
        return consecutive
    }

    fun checkPermissions() {
        viewModelScope.launch {
            _isNotificationListenerEnabled.value = permissionManager.isNotificationListenerEnabled()
            _hasNotificationPermission.value = permissionManager.hasNotificationPermission()
        }
    }

    fun setAutoRecordEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.setAutoRecordEnabled(enabled)
        }
    }

    fun setAutoAiInsightEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.setAutoAiInsightEnabled(enabled)
        }
    }

    fun setKeepAliveEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.setKeepAliveEnabled(enabled)
            val intent = Intent(context, KeepAliveService::class.java)
            try {
                if (enabled) {
                    context.startForegroundService(intent)
                } else {
                    context.stopService(intent)
                }
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Failed to change keep-alive service state", e)
            }
        }
    }

    fun openNotificationListenerSettings(onResult: () -> Unit = {}) {
        permissionManager.openNotificationListenerSettings()
        onResult()
    }

    fun requestNotificationPermission(onResult: (Boolean) -> Unit) {
        permissionManager.requestNotificationPermission(onResult)
    }

    fun requestIgnoreBatteryOptimization(onResult: (Boolean) -> Unit) {
        permissionManager.requestIgnoreBatteryOptimization(onResult)
    }
}
