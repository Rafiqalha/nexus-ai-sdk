package com.nexuspay.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexuspay.core.network.api.AuthApiService
import com.nexuspay.core.network.api.ChangePinRequest
import com.nexuspay.core.network.api.NotificationApiService
import com.nexuspay.core.network.api.UpdateNotificationPreferenceRequest
import com.nexuspay.core.security.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authApiService: AuthApiService,
    private val notificationApiService: NotificationApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
        fetchNotificationPreferences()
    }

    fun loadProfileData() {
        val phone = sessionManager.getPhoneNumber() ?: "+6281234567890"
        val name = sessionManager.getFullName() ?: "User NexusPay"
        val status = sessionManager.getRegistrationStatus() ?: "VERIFIED"

        _uiState.update {
            it.copy(
                phoneNumber = phone,
                fullName = name,
                registrationStatus = status
            )
        }
    }

    fun fetchNotificationPreferences() {
        viewModelScope.launch {
            try {
                val response = notificationApiService.getPreferences()
                if (response.isSuccessful && response.body() != null) {
                    val prefs = response.body()!!.preferences
                    _uiState.update {
                        it.copy(
                            pushNotificationsEnabled = prefs.push_enabled,
                            transactionAlertsEnabled = prefs.transaction_alert
                        )
                    }
                }
            } catch (e: Exception) {
                // Keep default state on network failure
            }
        }
    }

    fun togglePushNotifications(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(pushNotificationsEnabled = enabled) }
            try {
                notificationApiService.updatePreferences(
                    UpdateNotificationPreferenceRequest(push_enabled = enabled)
                )
            } catch (e: Exception) {
                // Handled gracefully
            }
        }
    }

    fun toggleTransactionAlerts(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(transactionAlertsEnabled = enabled) }
            try {
                notificationApiService.updatePreferences(
                    UpdateNotificationPreferenceRequest(transaction_alert = enabled)
                )
            } catch (e: Exception) {
                // Handled gracefully
            }
        }
    }

    fun openChangePinDialog() {
        _uiState.update {
            it.copy(
                isChangePinDialogOpen = true,
                currentPin = "",
                newPin = "",
                confirmNewPin = "",
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun closeChangePinDialog() {
        _uiState.update { it.copy(isChangePinDialogOpen = false) }
    }

    fun updateCurrentPin(pin: String) {
        if (pin.length <= 6) _uiState.update { it.copy(currentPin = pin, errorMessage = null) }
    }

    fun updateNewPin(pin: String) {
        if (pin.length <= 6) _uiState.update { it.copy(newPin = pin, errorMessage = null) }
    }

    fun updateConfirmNewPin(pin: String) {
        if (pin.length <= 6) _uiState.update { it.copy(confirmNewPin = pin, errorMessage = null) }
    }

    fun executeChangePin() {
        val state = _uiState.value
        if (state.currentPin.length != 6) {
            _uiState.update { it.copy(errorMessage = "PIN saat ini harus 6 digit") }
            return
        }
        if (state.newPin.length != 6) {
            _uiState.update { it.copy(errorMessage = "PIN baru harus 6 digit") }
            return
        }
        if (state.newPin != state.confirmNewPin) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi PIN baru tidak sesuai") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = authApiService.changePin(
                    ChangePinRequest(
                        current_pin = state.currentPin,
                        new_pin = state.newPin
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isChangePinDialogOpen = false,
                            successMessage = "PIN Anda berhasil diperbarui!"
                        )
                    }
                } else {
                    val errBody = response.errorBody()?.string() ?: ""
                    val msg = if (errBody.contains("tidak sesuai", ignoreCase = true)) {
                        "PIN saat ini yang Anda masukkan salah"
                    } else {
                        "Gagal mengubah PIN: ${response.message()}"
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = msg
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Gangguan jaringan saat mengubah PIN"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
