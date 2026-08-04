package com.nexuspay.feature.profile

data class ProfileUiState(
    val fullName: String = "User NexusPay",
    val phoneNumber: String = "+6281234567890",
    val registrationStatus: String = "VERIFIED",
    val pushNotificationsEnabled: Boolean = true,
    val transactionAlertsEnabled: Boolean = true,
    val isChangePinDialogOpen: Boolean = false,
    val currentPin: String = "",
    val newPin: String = "",
    val confirmNewPin: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
