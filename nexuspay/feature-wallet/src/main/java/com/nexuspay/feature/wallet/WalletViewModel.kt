package com.nexuspay.feature.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexuspay.core.network.api.LedgerApiService
import com.nexuspay.core.network.api.TopUpRequest
import com.nexuspay.core.network.api.WebhookRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val ledgerApiService: LedgerApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        fetchAccountData()
    }

    fun fetchAccountData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = ledgerApiService.getAccountMe()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            account = body.account,
                            recentTransactions = body.recent_transactions
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed to load account: ${response.message()}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Network error"
                    )
                }
            }
        }
    }

    fun togglePrivacyMode() {
        _uiState.update { it.copy(isPrivacyMode = !it.isPrivacyMode) }
    }

    fun performQuickTopUp(amount: Double = 100000.0) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, topUpMessage = null, errorMessage = null) }
            try {
                val accountNo = _uiState.value.account?.account_number ?: "880123456789"
                // 1. Request TopUp VA
                val vaResponse = ledgerApiService.requestTopUp(request = TopUpRequest(amount = amount))
                if (vaResponse.isSuccessful && vaResponse.body() != null) {
                    val refId = vaResponse.body()!!.reference_id
                    
                    // 2. Trigger Mock Webhook for Instant Balance Update
                    val webhookResp = ledgerApiService.triggerTopUpWebhook(
                        WebhookRequest(
                            reference_id = refId,
                            account_number = accountNo,
                            amount = amount
                        )
                    )

                    if (webhookResp.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                topUpMessage = "Top up Rp ${String.format("%,.0f", amount)} successful!"
                            )
                        }
                        fetchAccountData()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Webhook trigger failed: ${webhookResp.message()}"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "TopUp request failed: ${vaResponse.message()}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "TopUp error"
                    )
                }
            }
        }
    }

    fun clearTopUpMessage() {
        _uiState.update { it.copy(topUpMessage = null) }
    }
}
