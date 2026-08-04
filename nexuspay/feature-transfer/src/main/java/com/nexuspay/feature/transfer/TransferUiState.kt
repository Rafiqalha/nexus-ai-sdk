package com.nexuspay.feature.transfer

import com.nexuspay.core.network.api.TransferResponse

enum class TransferStep {
    INPUT_FORM,
    CONFIRMATION_SHEET,
    PIN_ENTRY,
    RECEIPT_SUCCESS,
    RECEIPT_FAILED
}

data class TransferUiState(
    val recipientAccountNo: String = "",
    val amountInput: String = "",
    val noteInput: String = "",
    val pinInput: String = "",
    val step: TransferStep = TransferStep.INPUT_FORM,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val transferResult: TransferResponse? = null
)
