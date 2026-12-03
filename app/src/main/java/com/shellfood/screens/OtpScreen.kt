package com.shellfood.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val ShellOrange = Color(0xFFFF6B00)
private val ShellDark = Color(0xFF252525)
private val ShellCream = Color(0xFFFFF7F0)

@Composable
fun OtpScreen(
    phoneNumber: String,
    generatedOtp: String,
    onBackClick: () -> Unit,
    onResendOtp: () -> Unit,
    onVerificationSuccess: () -> Unit
) {
    var otp by remember(generatedOtp) {
        mutableStateOf("")
    }
    var remainingSeconds by remember(generatedOtp) {
        mutableStateOf(30)
    }
    var errorMessage by remember {
        mutableStateOf("")
    }
    LaunchedEffect(generatedOtp) {
        remainingSeconds = 30

        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShellCream)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text(
                text = "OTP: $generatedOtp",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(30.dp))

        Text(text = "🔐", fontSize = 48.sp)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Verify your\nphone number",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ShellDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enter the 6-digit OTP sent to +91 $phoneNumber",
            fontSize = 15.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = { enteredOtp ->
                if (
                    enteredOtp.length <= 6 &&
                    enteredOtp.all { it.isDigit() }
                ) {
                    otp = enteredOtp
                    errorMessage = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Enter OTP")
            },
            placeholder = {
                Text("6-digit code")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ShellOrange,
                focusedLabelColor = ShellOrange
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (remainingSeconds > 0) {
                "OTP expires in 00:%02d".format(remainingSeconds)
            } else {
                "OTP expired"
            },
            color = if (remainingSeconds > 0) {
                ShellOrange
            } else {
                Color.Red
            },
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Demo OTP display
        Text(
            text = "OTP: $generatedOtp",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (remainingSeconds == 0) {
            TextButton(
                onClick = {
                    otp = ""
                    errorMessage = ""
                    onResendOtp()
                }
            ) {
                Text(
                    text = "Resend OTP",
                    color = ShellOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    remainingSeconds == 0 -> {
                        errorMessage =
                            "OTP has expired. Please resend OTP."
                    }

                    otp == generatedOtp -> {
                        onVerificationSuccess()
                    }

                    else -> {
                        errorMessage =
                            "Invalid OTP. Please try again."
                    }
                }
            },
            enabled = otp.length == 6,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ShellOrange
            )
        ) {
            Text(
                text = "Verify OTP",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}