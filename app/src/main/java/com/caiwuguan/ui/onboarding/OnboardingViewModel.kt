package com.caiwuguan.ui.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.data.permission.PermissionManager
import com.caiwuguan.data.prefs.UserPrefs
import com.caiwuguan.util.PhoneManufacturer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val isNotificationListenerEnabled: Boolean = false,
    val isNotificationPermissionGranted: Boolean = false,
    val isBatteryOptimizationIgnored: Boolean = false,
    val manufacturer: PhoneManufacturer.Manufacturer = PhoneManufacturer.Manufacturer.OTHER,
    val isAutoStartRestricted: Boolean = false,
    val isCompleted: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPrefs: UserPrefs,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        refreshPermissionStates()
    }

    fun refreshPermissionStates() {
        _uiState.value = _uiState.value.copy(
            isNotificationListenerEnabled = permissionManager.isNotificationListenerEnabled(),
            isNotificationPermissionGranted = permissionManager.hasNotificationPermission(),
            isBatteryOptimizationIgnored = permissionManager.isIgnoringBatteryOptimizations(),
            manufacturer = PhoneManufacturer.detect(),
            isAutoStartRestricted = PhoneManufacturer.isAutoStartProbablyRestricted()
        )
    }

    fun nextStep() {
        val current = _uiState.value.currentStep
        if (current < 2) {
            _uiState.value = _uiState.value.copy(currentStep = current + 1)
            refreshPermissionStates()
        }
    }

    fun previousStep() {
        val current = _uiState.value.currentStep
        if (current > 0) {
            _uiState.value = _uiState.value.copy(currentStep = current - 1)
        }
    }

    fun openNotificationListenerSettings() {
        permissionManager.openNotificationListenerSettings()
    }

    fun openBatteryOptimizationSettings() {
        permissionManager.requestIgnoreBatteryOptimization { }
    }

    fun openAutoStartSettings() {
        PhoneManufacturer.openAutoStartSettings(context)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            userPrefs.setFirstLaunchCompleted()
            _uiState.value = _uiState.value.copy(isCompleted = true)
        }
    }
}
