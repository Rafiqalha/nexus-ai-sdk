package com.nexuspay.feature.wallet

import com.nexuspay.core.network.api.TransactionDto

data class HistoryUiState(
    val isLoading: Boolean = false,
    val selectedTypeFilter: String = "ALL", // ALL | TOPUP | TRANSFER
    val selectedStatusFilter: String = "ALL", // ALL | SUCCESS | FAILED
    val searchQuery: String = "",
    val transactions: List<TransactionDto> = emptyList(),
    val totalCount: Int = 0,
    val errorMessage: String? = null
)
