package com.nexuspay.core.security

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SessionManager @Inject constructor() {
    private var accessToken: String? = null
    private var userId: String? = null
    private var phoneNumber: String? = null
    private var fullName: String? = null
    private var registrationStatus: String? = null
    
    // Default state for testing is NO_ACCOUNT
    private val _currentState = kotlinx.coroutines.flow.MutableStateFlow(IdentityState.NO_ACCOUNT)
    val currentStateFlow: kotlinx.coroutines.flow.StateFlow<IdentityState> = _currentState.asStateFlow()
    
    // Credential tracking
    private var credentialId: String? = null

    fun getIdentityState(): IdentityState = _currentState.value
    
    fun setIdentityState(state: IdentityState) {
        android.util.Log.d("NexusPayDEBUG", "SessionManager(${this.hashCode()}) setIdentityState called with: $state")
        _currentState.value = state
    }
    
    fun setCredentialId(id: String) {
        this.credentialId = id
    }
    
    fun getCredentialId(): String? = credentialId

    fun saveSession(token: String, userId: String, phone: String) {
        this.accessToken = token
        this.userId = userId
        this.phoneNumber = phone
    }

    fun updateDraftRegistration(fullName: String, status: String) {
        this.fullName = fullName
        this.registrationStatus = status
    }

    fun getAuthToken(): String? = accessToken

    fun getFormattedBearerToken(): String? {
        return accessToken?.let { "Bearer $it" }
    }

    fun getUserId(): String? = userId

    fun getPhoneNumber(): String? = phoneNumber

    fun getFullName(): String? = fullName

    fun getRegistrationStatus(): String? = registrationStatus

    fun clearSession() {
        accessToken = null
        userId = null
        phoneNumber = null
        fullName = null
        registrationStatus = null
        credentialId = null
        credentialId = null
        _currentState.value = IdentityState.NO_ACCOUNT
    }

    // Kept for backward compatibility, but state machine is preferred
    fun isLoggedIn(): Boolean = _currentState.value == IdentityState.AUTHENTICATED
}
