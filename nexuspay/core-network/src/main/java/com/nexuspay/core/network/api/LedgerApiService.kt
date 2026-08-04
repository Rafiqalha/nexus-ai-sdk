package com.nexuspay.core.network.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class AccountDto(
    val id: String,
    val user_id: String,
    val account_number: String,
    val balance: Double,
    val currency: String,
    val status: String
)

data class TransactionDto(
    val id: String,
    val reference_id: String,
    val type: String,        // 'TOPUP' | 'TRANSFER'
    val entry_type: String,  // 'DEBIT' | 'CREDIT'
    val amount: Double,
    val balance_after: Double,
    val description: String?,
    val status: String = "SUCCESS",
    val created_at: String
)

data class AccountMeResponse(
    val status: String,
    val account: AccountDto,
    val recent_transactions: List<TransactionDto>
)

data class TransactionListResponse(
    val status: String,
    val total: Int,
    val limit: Int,
    val offset: Int,
    val transactions: List<TransactionDto>
)

data class TopUpRequest(
    val amount: Double,
    val bank_code: String = "BCA"
)

data class TopUpResponse(
    val status: String,
    val message: String,
    val reference_id: String,
    val virtual_account_number: String,
    val amount: Double,
    val bank_code: String,
    val payment_status: String
)

data class WebhookRequest(
    val reference_id: String,
    val account_number: String,
    val amount: Double,
    val status: String = "PAID"
)

data class WebhookResponse(
    val status: String,
    val message: String,
    val reference_id: String,
    val account_number: String,
    val amount: Double,
    val new_balance: Double
)

data class TransferRequest(
    val recipient_account_number: String,
    val amount: Double,
    val pin: String,
    val note: String? = null
)

data class RecipientInfo(
    val account_number: String,
    val user_id: String?
)

data class TransferResponse(
    val status: String,
    val message: String,
    val reference_id: String,
    val amount: Double,
    val recipient: RecipientInfo?,
    val sender_balance_after: Double
)

interface LedgerApiService {

    @GET("v1/accounts/me")
    suspend fun getAccountMe(): Response<AccountMeResponse>

    @GET("v1/transactions")
    suspend fun getTransactions(
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("limit") limit: Int? = 50,
        @Query("offset") offset: Int? = 0
    ): Response<TransactionListResponse>

    @POST("v1/topup/virtual-account")
    suspend fun requestTopUp(
        @Body request: TopUpRequest
    ): Response<TopUpResponse>

    @POST("v1/topup/webhook")
    suspend fun triggerTopUpWebhook(
        @Body request: WebhookRequest
    ): Response<WebhookResponse>

    @POST("v1/transfer")
    suspend fun transfer(
        @Body request: TransferRequest
    ): Response<TransferResponse>
}
