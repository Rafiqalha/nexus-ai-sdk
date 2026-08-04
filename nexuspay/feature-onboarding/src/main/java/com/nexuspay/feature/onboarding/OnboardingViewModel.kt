package com.nexuspay.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexuspay.core.network.api.AuthApiService
import com.nexuspay.core.network.api.RegisterDraftRequest
import com.nexuspay.core.network.api.RequestOtpRequest
import com.nexuspay.core.network.api.VerifyOtpRequest
import com.nexuspay.core.security.IdentityState
import com.nexuspay.core.security.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OnboardingStep {
    PHONE_INPUT,
    OTP_INPUT,
    BASIC_DATA_INPUT,
    DRAFT_CREATED
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.PHONE_INPUT,
    val phoneNumber: String = "",
    val otpCode: String = "",
    val fullName: String = "",
    val nik: String = "",
    val dateOfBirth: String = "",
    val mockOtpDisplay: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val draftRegisteredName: String? = null,
    val registrationStatus: String? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChanged(value: String) {
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }
    }

    fun onOtpCodeChanged(value: String) {
        if (value.length <= 6) {
            _uiState.update { it.copy(otpCode = value, errorMessage = null) }
        }
    }

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onNikChanged(value: String) {
        if (value.length <= 16) {
            _uiState.update { it.copy(nik = value, errorMessage = null) }
        }
    }

    fun onDateOfBirthChanged(value: String) {
        _uiState.update { it.copy(dateOfBirth = value, errorMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun requestOtp() {
        val phone = _uiState.value.phoneNumber.trim()
        if (phone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nomor HP wajib diisi") }
            return
        }
        if (!phone.matches(Regex("^(\\+62|62|0)8[1-9][0-9]{7,11}\$"))) {
            _uiState.update { it.copy(errorMessage = "Format nomor HP tidak valid (contoh: 081234567890)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            kotlinx.coroutines.delay(1000)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    step = OnboardingStep.OTP_INPUT,
                    mockOtpDisplay = "123456",
                    successMessage = "Kode OTP berhasil dikirim! (Mocked)"
                )
            }
        }
    }

    fun verifyOtp() {
        val phone = _uiState.value.phoneNumber.trim()
        val otp = _uiState.value.otpCode.trim()

        if (otp.length != 6) {
            _uiState.update { it.copy(errorMessage = "Kode OTP harus 6 digit angka") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            kotlinx.coroutines.delay(1000)
            if (otp == "123456") {
                sessionManager.saveSession(
                    token = "mock_token_123",
                    userId = "usr_mock_123",
                    phone = phone
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        step = OnboardingStep.BASIC_DATA_INPUT,
                        successMessage = "OTP Berhasil Diverifikasi! (Mocked)"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Kode OTP tidak valid atau kadaluarsa"
                    )
                }
            }
        }
    }

    fun validateNikFormat(nik: String): Boolean {
        return nik.matches(Regex("^[1-9][0-9]{15}\$"))
    }

    fun saveDraftRegistration() {
        val name = _uiState.value.fullName.trim()
        val nik = _uiState.value.nik.trim()
        val dob = _uiState.value.dateOfBirth.trim()

        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama lengkap wajib diisi") }
            return
        }

        if (!validateNikFormat(nik)) {
            _uiState.update { it.copy(errorMessage = "Format NIK tidak valid (harus 16 digit angka)") }
            return
        }

        if (dob.isBlank() || !dob.matches(Regex("^\\d{4}-\\d{2}-\\d{2}\$"))) {
            _uiState.update { it.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 1995-05-20)") }
            return
        }

        val token = sessionManager.getFormattedBearerToken()
        if (token == null) {
            _uiState.update { it.copy(errorMessage = "Sesi telah berakhir. Silakan verifikasi OTP kembali.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            kotlinx.coroutines.delay(1000)
            sessionManager.updateDraftRegistration(
                fullName = name,
                status = "PENDING"
            )
            // DO NOT set IdentityState here! Wait for user to click "Mulai Verifikasi Wajah"
            _uiState.update {
                it.copy(
                    isLoading = false,
                    step = OnboardingStep.DRAFT_CREATED,
                    draftRegisteredName = name,
                    registrationStatus = "PENDING",
                    successMessage = "Draft registrasi berhasil disimpan! (Mocked)"
                )
            }
        }
    }

    fun activateAccount(jwsToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // This method might not be used anymore since LivenessScreen talks to IdentityVerificationService directly.
            // But we can keep it as a fallback.
            kotlinx.coroutines.delay(1500)
            
            sessionManager.setIdentityState(IdentityState.AUTHENTICATED)
            
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    registrationStatus = "ACTIVE",
                    successMessage = "Akun berhasil diaktivasi dengan verifikasi NexusAI!"
                )
            }
        }
    }

    fun restartFlow() {
        sessionManager.clearSession()
        _uiState.value = OnboardingUiState()
    }
}
