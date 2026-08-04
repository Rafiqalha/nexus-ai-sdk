package com.nexuspay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import com.nexuspay.feature.profile.ProfileScreen
import com.nexuspay.feature.profile.ProfileViewModel
import com.nexuspay.feature.transfer.TransferScreen
import com.nexuspay.feature.transfer.TransferViewModel
import com.nexuspay.feature.wallet.HistoryScreen
import com.nexuspay.feature.wallet.HistoryViewModel
import com.nexuspay.feature.wallet.WalletScreen
import com.nexuspay.feature.wallet.WalletViewModel
import dagger.hilt.android.AndroidEntryPoint

enum class NavTab {
    WALLET,
    HISTORY,
    TRANSFER,
    PROFILE
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @javax.inject.Inject
    lateinit var sessionManager: com.nexuspay.core.security.SessionManager

    @javax.inject.Inject
    lateinit var verificationService: com.nexuspay.core.security.verification.IdentityVerificationService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var selectedTab by remember { mutableStateOf(NavTab.WALLET) }

                val darkBackground = Color(0xFF0F172A)
                val surfaceDark = Color(0xFF1E293B)
                val primaryAccent = Color(0xFF6366F1)

                // sessionManager injected by Hilt
                val identityState by sessionManager.currentStateFlow.collectAsState()
                android.util.Log.d("NexusPayDEBUG", "MainActivity recomposed! identityState = $identityState, SessionManager(${sessionManager.hashCode()})")

                when (identityState) {
                    com.nexuspay.core.security.IdentityState.NO_ACCOUNT,
                    com.nexuspay.core.security.IdentityState.DRAFT_ACCOUNT -> {
                        val onboardingViewModel: com.nexuspay.feature.onboarding.OnboardingViewModel = hiltViewModel()
                        com.nexuspay.feature.onboarding.OnboardingScreen(
                            viewModel = onboardingViewModel,
                            onSuccess = { 
                                android.util.Log.d("NexusPayDEBUG", "onSuccess called in MainActivity! Setting state to PENDING_ENROLLMENT")
                                sessionManager.setIdentityState(com.nexuspay.core.security.IdentityState.PENDING_ENROLLMENT)
                            }
                        )
                    }
                    com.nexuspay.core.security.IdentityState.PENDING_ENROLLMENT -> {
                        android.util.Log.d("NexusPayDEBUG", "Recomposed to PENDING_ENROLLMENT branch!")
                        val scope = rememberCoroutineScope()
                        var isProcessing by remember { mutableStateOf(false) }

                        if (isProcessing) {
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A)), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color(0xFF06B6D4))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Issuing Biometric Credential...", color = Color.White)
                                }
                            }
                        } else {
                            // Launch LivenessScreen in ENROLLMENT profile
                            com.nexuspay.feature.onboarding.liveness.LivenessScreen(
                                executionProfile = id.nexusai.sdk.ExecutionProfile.IDENTITY_PROOFING,
                                onSuccess = { result ->
                                    scope.launch {
                                        isProcessing = true
                                        val credResult = verificationService.verifyEvidence(result.attestation)
                                        if (credResult.verified && credResult.status == "ACTIVE") {
                                            sessionManager.setCredentialId(credResult.credentialId)
                                            sessionManager.setIdentityState(com.nexuspay.core.security.IdentityState.CREDENTIAL_ISSUED)
                                        } else {
                                            sessionManager.clearSession()
                                        }
                                        isProcessing = false
                                    }
                                },
                                onBack = {
                                    android.util.Log.d("NexusPayDEBUG", "Liveness onBack called")
                                    sessionManager.clearSession()
                                }
                            )
                        }
                    }
                    com.nexuspay.core.security.IdentityState.CREDENTIAL_ISSUED -> {
                        val scope = rememberCoroutineScope()
                        var showLogin by remember { mutableStateOf(false) }
                        var isProcessing by remember { mutableStateOf(false) }

                        if (isProcessing) {
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A)), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color(0xFF06B6D4))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Verifying Credential against Identity Authority...", color = Color.White)
                                }
                            }
                        } else if (showLogin) {
                            // Launch LivenessScreen in AUTHENTICATION profile
                            com.nexuspay.feature.onboarding.liveness.LivenessScreen(
                                executionProfile = id.nexusai.sdk.ExecutionProfile.VERIFICATION,
                                onSuccess = { result ->
                                    scope.launch {
                                        isProcessing = true
                                        val credId = sessionManager.getCredentialId() ?: ""
                                        val matchResult = verificationService.authenticate(credId, result.attestation)
                                        if (matchResult.authenticated) {
                                            sessionManager.setIdentityState(com.nexuspay.core.security.IdentityState.AUTHENTICATED)
                                        }
                                        isProcessing = false
                                    }
                                },
                                onBack = {
                                    showLogin = false
                                }
                            )
                        } else {
                            com.nexuspay.feature.onboarding.CredentialDetailsScreen(
                                credentialId = sessionManager.getCredentialId() ?: "CRD-UNKNOWN",
                                onContinueToLogin = { showLogin = true }
                            )
                        }
                    }
                    com.nexuspay.core.security.IdentityState.AUTHENTICATED -> {
                    Scaffold(
                        bottomBar = {
                            NavigationBar(
                                containerColor = surfaceDark,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = selectedTab == NavTab.WALLET,
                                    onClick = { selectedTab = NavTab.WALLET },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Wallet") },
                                    label = { Text("Wallet") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = primaryAccent,
                                        selectedTextColor = primaryAccent,
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8),
                                        indicatorColor = primaryAccent.copy(alpha = 0.2f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = selectedTab == NavTab.HISTORY,
                                    onClick = { selectedTab = NavTab.HISTORY },
                                    icon = { Icon(Icons.Default.List, contentDescription = "Riwayat") },
                                    label = { Text("Riwayat") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = primaryAccent,
                                        selectedTextColor = primaryAccent,
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8),
                                        indicatorColor = primaryAccent.copy(alpha = 0.2f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = selectedTab == NavTab.TRANSFER,
                                    onClick = { selectedTab = NavTab.TRANSFER },
                                    icon = { Icon(Icons.Default.Send, contentDescription = "Transfer") },
                                    label = { Text("Transfer") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = primaryAccent,
                                        selectedTextColor = primaryAccent,
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8),
                                        indicatorColor = primaryAccent.copy(alpha = 0.2f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = selectedTab == NavTab.PROFILE,
                                    onClick = { selectedTab = NavTab.PROFILE },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                                    label = { Text("Profil") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = primaryAccent,
                                        selectedTextColor = primaryAccent,
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8),
                                        indicatorColor = primaryAccent.copy(alpha = 0.2f)
                                    )
                                )
                            }
                        },
                        containerColor = darkBackground
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (selectedTab) {
                                NavTab.WALLET -> {
                                    val walletViewModel: WalletViewModel = hiltViewModel()
                                    WalletScreen(
                                        viewModel = walletViewModel,
                                        onNavigateToTransfer = { selectedTab = NavTab.TRANSFER }
                                    )
                                }
                                NavTab.HISTORY -> {
                                    val historyViewModel: HistoryViewModel = hiltViewModel()
                                    HistoryScreen(
                                        viewModel = historyViewModel
                                    )
                                }
                                NavTab.TRANSFER -> {
                                    val transferViewModel: TransferViewModel = hiltViewModel()
                                    TransferScreen(
                                        viewModel = transferViewModel,
                                        onNavigateBack = { selectedTab = NavTab.WALLET }
                                    )
                                }
                                NavTab.PROFILE -> {
                                    val profileViewModel: ProfileViewModel = hiltViewModel()
                                    ProfileScreen(
                                        viewModel = profileViewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}
