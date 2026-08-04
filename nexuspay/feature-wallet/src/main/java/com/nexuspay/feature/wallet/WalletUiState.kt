package com.nexuspay.feature.wallet

import com.nexuspay.core.network.api.AccountDto
import com.nexuspay.core.network.api.TransactionDto

data class WalletUiState(
    val isLoading: Boolean = false,
    val isPrivacyMode: Boolean = false,
    val account: AccountDto? = null,
    val recentTransactions: List<TransactionDto> = emptyList(),
    val errorMessage: String? = null,
    val topUpMessage: String? = null
)
