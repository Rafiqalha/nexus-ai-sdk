package com.nexuspay.feature.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    viewModel: TransferViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    val darkBackground = Color(0xFF0F172A)
    val surfaceDark = Color(0xFF1E293B)
    val primaryAccent = Color(0xFF6366F1)
    val textMuted = Color(0xFF94A3B8)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Transfer Dana",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.step == TransferStep.INPUT_FORM) {
                            onNavigateBack()
                        } else {
                            viewModel.backToInput()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkBackground)
            )
        },
        containerColor = darkBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (uiState.step) {
                TransferStep.INPUT_FORM -> TransferInputStep(
                    uiState = uiState,
                    viewModel = viewModel,
                    surfaceDark = surfaceDark,
                    primaryAccent = primaryAccent,
                    textMuted = textMuted
                )
                TransferStep.CONFIRMATION_SHEET -> TransferConfirmationStep(
                    uiState = uiState,
                    viewModel = viewModel,
                    surfaceDark = surfaceDark,
                    primaryAccent = primaryAccent,
                    textMuted = textMuted
                )
                TransferStep.PIN_ENTRY -> TransferPinStep(
                    uiState = uiState,
                    viewModel = viewModel,
                    surfaceDark = surfaceDark,
                    primaryAccent = primaryAccent
                )
                TransferStep.RECEIPT_SUCCESS -> TransferSuccessStep(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateBack = onNavigateBack,
                    surfaceDark = surfaceDark
                )
                TransferStep.RECEIPT_FAILED -> TransferFailedStep(
                    uiState = uiState,
                    viewModel = viewModel,
                    surfaceDark = surfaceDark
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = primaryAccent)
                }
            }
        }
    }
}

@Composable
fun TransferInputStep(
    uiState: TransferUiState,
    viewModel: TransferViewModel,
    surfaceDark: Color,
    primaryAccent: Color,
    textMuted: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = surfaceDark),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Detail Penerima & Nominal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = uiState.recipientAccountNo,
                        onValueChange = { viewModel.updateRecipient(it) },
                        label = { Text("Nomor Rekening / VA Penerima", color = textMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = primaryAccent,
                            unfocusedBorderColor = textMuted
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.amountInput,
                        onValueChange = { viewModel.updateAmount(it) },
                        label = { Text("Nominal Transfer (Rp)", color = textMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = primaryAccent,
                            unfocusedBorderColor = textMuted
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.noteInput,
                        onValueChange = { viewModel.updateNote(it) },
                        label = { Text("Catatan / Pesan (Opsional)", color = textMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = primaryAccent,
                            unfocusedBorderColor = textMuted
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            uiState.errorMessage?.let { errorMsg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        errorMsg,
                        color = Color(0xFFF87171),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        Button(
            onClick = { viewModel.proceedToConfirmation() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryAccent)
        ) {
            Text("Lanjut Konfirmasi", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }
    }
}

@Composable
fun TransferConfirmationStep(
    uiState: TransferUiState,
    viewModel: TransferViewModel,
    surfaceDark: Color,
    primaryAccent: Color,
    textMuted: Color
) {
    val amountVal = uiState.amountInput.toDoubleOrNull() ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Konfirmasi Transfer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = surfaceDark),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Penerima", color = textMuted, fontSize = 14.sp)
                        Text(uiState.recipientAccountNo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Divider(color = textMuted.copy(alpha = 0.2f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nominal", color = textMuted, fontSize = 14.sp)
                        Text("Rp ${String.format("%,.0f", amountVal)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Admin", color = textMuted, fontSize = 14.sp)
                        Text("GRATIS (Rp 0)", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Divider(color = textMuted.copy(alpha = 0.2f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Pembayaran", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Rp ${String.format("%,.0f", amountVal)}", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    if (uiState.noteInput.isNotBlank()) {
                        Text("Catatan: ${uiState.noteInput}", color = textMuted, fontSize = 13.sp)
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { viewModel.proceedToPinEntry() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryAccent)
            ) {
                Text("Konfirmasi & Masukkan PIN", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }

            OutlinedButton(
                onClick = { viewModel.backToInput() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Ubah Detail", color = Color.White)
            }
        }
    }
}

@Composable
fun TransferPinStep(
    uiState: TransferUiState,
    viewModel: TransferViewModel,
    surfaceDark: Color,
    primaryAccent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Masukkan PIN 6-Digit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Default PIN untuk pengujian: 123456", color = Color(0xFF94A3B8), fontSize = 13.sp)

            Spacer(modifier = Modifier.height(32.dp))

            // PIN Dots Display
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (i in 0 until 6) {
                    val isFilled = i < uiState.pinInput.length
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isFilled) primaryAccent else Color(0xFF334155))
                    )
                }
            }
        }

        // Custom Numeric Keypad
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val keypadKeys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫")
            )

            for (row in keypadKeys) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (key in row) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(if (key.isNotEmpty()) surfaceDark else Color.Transparent)
                                .clickable(enabled = key.isNotEmpty()) {
                                    if (key == "⌫") {
                                        viewModel.removePinDigit()
                                    } else if (key.isNotEmpty()) {
                                        viewModel.appendPinDigit(key)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                key,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransferSuccessStep(
    uiState: TransferUiState,
    viewModel: TransferViewModel,
    onNavigateBack: () -> Unit,
    surfaceDark: Color
) {
    val result = uiState.transferResult

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(56.dp)
                )
            }

            Text("Transfer Berhasil!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = surfaceDark),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Status", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text("BERHASIL", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nominal", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text("Rp ${String.format("%,.0f", result?.amount ?: 0.0)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Penerima", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text(result?.recipient?.account_number ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Ref ID", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text(result?.reference_id ?: "", color = Color.White, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sisa Saldo", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text("Rp ${String.format("%,.0f", result?.sender_balance_after ?: 0.0)}", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.resetState()
                onNavigateBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
        ) {
            Text("Selesai & Kembali ke Wallet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }
    }
}

@Composable
fun TransferFailedStep(
    uiState: TransferUiState,
    viewModel: TransferViewModel,
    surfaceDark: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Failed",
                    tint = Color(0xFFF87171),
                    modifier = Modifier.size(56.dp)
                )
            }

            Text("Transfer Gagal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = surfaceDark),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        uiState.errorMessage ?: "Terjadi kesalahan pada transaksi",
                        color = Color(0xFFF87171),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Button(
            onClick = { viewModel.backToInput() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
        ) {
            Text("Coba Lagi", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }
    }
}
