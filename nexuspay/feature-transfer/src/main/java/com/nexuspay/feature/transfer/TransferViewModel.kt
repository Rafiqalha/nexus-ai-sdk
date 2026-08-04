package com.nexuspay.feature.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexuspay.core.network.api.LedgerApiService
import com.nexuspay.core.network.api.TransferRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val ledgerApiService: LedgerApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    fun updateRecipient(accountNo: String) {
        _uiState.update { it.copy(recipientAccountNo = accountNo, errorMessage = null) }
    }

    fun updateAmount(amount: String) {
        _uiState.update { it.copy(amountInput = amount, errorMessage = null) }
    }

    fun updateNote(note: String) {
        _uiState.update { it.copy(noteInput = note) }
    }

    fun appendPinDigit(digit: String) {
        val currentPin = _uiState.value.pinInput
        if (currentPin.length < 6) {
            val newPin = currentPin + digit
            _uiState.update { it.copy(pinInput = newPin, errorMessage = null) }
            if (newPin.length == 6) {
                executeTransfer(newPin)
            }
        }
    }

    fun removePinDigit() {
        val currentPin = _uiState.value.pinInput
        if (currentPin.isNotEmpty()) {
            _uiState.update { it.copy(pinInput = currentPin.dropLast(1), errorMessage = null) }
        }
    }

    fun proceedToConfirmation() {
        val state = _uiState.value
        val recipient = state.recipientAccountNo.trim()
        val amountVal = state.amountInput.toDoubleOrNull() ?: 0.0

        if (recipient.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nomor rekening penerima wajib diisi") }
            return
        }
        if (amountVal <= 0) {
            _uiState.update { it.copy(errorMessage = "Nominal transfer harus lebih besar dari 0") }
            return
        }

        _uiState.update {
            it.copy(
                step = TransferStep.CONFIRMATION_SHEET,
                errorMessage = null
            )
        }
    }

    fun proceedToPinEntry() {
        _uiState.update {
            it.copy(
                step = TransferStep.PIN_ENTRY,
                pinInput = "",
                errorMessage = null
            )
        }
    }

    fun backToInput() {
        _uiState.update {
            it.copy(
                step = TransferStep.INPUT_FORM,
                errorMessage = null
            )
        }
    }

    private fun executeTransfer(pin: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val state = _uiState.value
                val amountVal = state.amountInput.toDoubleOrNull() ?: 0.0

                val response = ledgerApiService.transfer(
                    request = TransferRequest(
                        recipient_account_number = state.recipientAccountNo.trim(),
                        amount = amountVal,
                        pin = pin,
                        note = state.noteInput.ifBlank { null }
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = TransferStep.RECEIPT_SUCCESS,
                            transferResult = result
                        )
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string() ?: ""
                    val displayMsg = when {
                        errorBodyStr.contains("Invalid PIN", ignoreCase = true) -> "PIN yang Anda masukkan salah"
                        errorBodyStr.contains("Insufficient balance", ignoreCase = true) -> "Saldo Anda tidak mencukupi"
                        errorBodyStr.contains("not found", ignoreCase = true) -> "Nomor rekening penerima tidak ditemukan"
                        else -> "Transfer gagal: ${response.message()}"
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = TransferStep.RECEIPT_FAILED,
                            errorMessage = displayMsg,
                            pinInput = ""
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        step = TransferStep.RECEIPT_FAILED,
                        errorMessage = e.localizedMessage ?: "Terjadi kesalahan jaringan",
                        pinInput = ""
                    )
                }
            }
        }
    }

    fun resetState() {
        _uiState.update {
            TransferUiState()
        }
    }
}
