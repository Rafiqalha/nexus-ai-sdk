package com.nexuspay.feature.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.activity.ComponentActivity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import com.nexuspay.feature.onboarding.liveness.LivenessScreen
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DarkNavy = Color(0xFF0F172A)
val CardBackground = Color(0xFF1E293B)
val PrimaryCyan = Color(0xFF06B6D4)
val AccentBlue = Color(0xFF2563EB)
val LightText = Color(0xFFF8FAFC)
val MutedText = Color(0xFF94A3B8)
val StatusYellow = Color(0xFFF59E0B)

tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    androidx.compose.runtime.LaunchedEffect(uiState.registrationStatus) {
        if (uiState.registrationStatus == "ACTIVE") {
            onSuccess()
        }
    }

    // Liveness is now handled by MainActivity based on IdentityState

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkNavy
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DarkNavy,
                            Color(0xFF1E1B4B),
                            DarkNavy
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // Header Logo & Branding
                Text(
                    text = "NexusPay",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCyan
                )

                Text(
                    text = "Aplikasi Keuangan Digital Generasi Baru",
                    fontSize = 14.sp,
                    color = MutedText,
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                // Step Indicator Bar
                StepIndicator(step = uiState.step)

                Spacer(modifier = Modifier.height(24.dp))

                // Error Message Banner
                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.clearError() }) {
                                Text("Tutup", color = PrimaryCyan)
                            }
                        }
                    }
                }

                // Step Content Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (uiState.step) {
                            OnboardingStep.PHONE_INPUT -> PhoneInputContent(uiState, viewModel)
                            OnboardingStep.OTP_INPUT -> OtpInputContent(uiState, viewModel)
                            OnboardingStep.BASIC_DATA_INPUT -> BasicDataInputContent(uiState, viewModel)
                            OnboardingStep.DRAFT_CREATED -> DraftCreatedContent(uiState, viewModel) {
                                onSuccess() // Handled by MainActivity now
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(step: OnboardingStep) {
    val currentStepNum = when (step) {
        OnboardingStep.PHONE_INPUT -> 1
        OnboardingStep.OTP_INPUT -> 2
        OnboardingStep.BASIC_DATA_INPUT -> 3
        OnboardingStep.DRAFT_CREATED -> 3
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(1, 2, 3).forEachIndexed { index, i ->
            val isActive = i <= currentStepNum
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = if (isActive) AccentBlue else CardBackground,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = i.toString(),
                    color = if (isActive) LightText else MutedText,
                    fontWeight = FontWeight.Bold
                )
            }

            if (index < 2) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(4.dp)
                        .background(
                            color = if (i < currentStepNum) AccentBlue else Color(0xFF334155)
                        )
                )
            }
        }
    }
}

@Composable
fun PhoneInputContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        text = "Langkah 1: Masukkan Nomor HP",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = LightText
    )
    Text(
        text = "Kami akan mengirimkan kode verifikasi OTP via SMS",
        fontSize = 13.sp,
        color = MutedText,
        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
        textAlign = TextAlign.Center
    )

    OutlinedTextField(
        value = uiState.phoneNumber,
        onValueChange = { viewModel.onPhoneNumberChanged(it) },
        label = { Text("Nomor Handphone", color = MutedText) },
        placeholder = { Text("Contoh: 081234567890", color = MutedText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryCyan,
            unfocusedBorderColor = Color(0xFF475569),
            focusedTextColor = LightText,
            unfocusedTextColor = LightText
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = { viewModel.requestOtp() },
        enabled = !uiState.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text("Kirim OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OtpInputContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        text = "Langkah 2: Verifikasi OTP",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = LightText
    )
    Text(
        text = "Masukkan 6-digit kode OTP yang dikirim ke ${uiState.phoneNumber}",
        fontSize = 13.sp,
        color = MutedText,
        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        textAlign = TextAlign.Center
    )

    // Dev mode OTP indicator box
    uiState.mockOtpDisplay?.let { mockOtp ->
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🛠️ Dev Mock OTP: $mockOtp",
                    color = PrimaryCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                TextButton(onClick = { viewModel.onOtpCodeChanged(mockOtp) }) {
                    Text("Klik untuk Auto-fill OTP", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }

    OutlinedTextField(
        value = uiState.otpCode,
        onValueChange = { viewModel.onOtpCodeChanged(it) },
        label = { Text("Kode OTP 6 Digit", color = MutedText) },
        placeholder = { Text("123456", color = MutedText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryCyan,
            unfocusedBorderColor = Color(0xFF475569),
            focusedTextColor = LightText,
            unfocusedTextColor = LightText
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = { viewModel.verifyOtp() },
        enabled = !uiState.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text("Verifikasi OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BasicDataInputContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        text = "Langkah 3: Data Diri Dasar",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = LightText
    )
    Text(
        text = "Isi data identitas Anda sesuai KTP",
        fontSize = 13.sp,
        color = MutedText,
        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
        textAlign = TextAlign.Center
    )

    OutlinedTextField(
        value = uiState.fullName,
        onValueChange = { viewModel.onFullNameChanged(it) },
        label = { Text("Nama Lengkap", color = MutedText) },
        placeholder = { Text("Sesuai KTP", color = MutedText) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryCyan,
            unfocusedBorderColor = Color(0xFF475569),
            focusedTextColor = LightText,
            unfocusedTextColor = LightText
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = uiState.nik,
        onValueChange = { viewModel.onNikChanged(it) },
        label = { Text("NIK (16 Digit)", color = MutedText) },
        placeholder = { Text("3171012345670001", color = MutedText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryCyan,
            unfocusedBorderColor = Color(0xFF475569),
            focusedTextColor = LightText,
            unfocusedTextColor = LightText
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = uiState.dateOfBirth,
        onValueChange = { viewModel.onDateOfBirthChanged(it) },
        label = { Text("Tanggal Lahir (YYYY-MM-DD)", color = MutedText) },
        placeholder = { Text("1995-05-20", color = MutedText) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryCyan,
            unfocusedBorderColor = Color(0xFF475569),
            focusedTextColor = LightText,
            unfocusedTextColor = LightText
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = { viewModel.saveDraftRegistration() },
        enabled = !uiState.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text("Simpan Draft Registrasi", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DraftCreatedContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel,
    onStartLiveness: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(color = Color(0xFF065F46), shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text("✓", color = PrimaryCyan, fontSize = 32.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Draft Registrasi Tersimpan",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = LightText,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(12.dp))

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Nama:", color = MutedText, fontSize = 14.sp)
                Text(uiState.draftRegisteredName ?: "-", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Nomor HP:", color = MutedText, fontSize = 14.sp)
                Text(uiState.phoneNumber, color = LightText, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Status Akun:", color = MutedText, fontSize = 14.sp)
                Text(
                    text = "${uiState.registrationStatus ?: "PENDING"} (Belum Aktif)",
                    color = StatusYellow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Tahap berikutnya: Verifikasi e-KYC dengan NexusAI Cognitive Defense Engine saat aktivasi akun.",
        fontSize = 13.sp,
        color = MutedText,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(24.dp))

    val context = androidx.compose.ui.platform.LocalContext.current
    Button(
        onClick = {
            android.util.Log.d("NexusPayDEBUG", "Button Mulai Verifikasi Wajah clicked!")
            onStartLiveness()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
    ) {
        Text("Mulai Verifikasi Wajah (e-KYC)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
        onClick = { viewModel.restartFlow() },
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("Daftar Akun Lain (Demo)", color = PrimaryCyan, fontWeight = FontWeight.Bold)
    }
}
