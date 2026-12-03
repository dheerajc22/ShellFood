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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val ShellOrange = Color(0xFFFF6B00)
private val ShellDark = Color(0xFF252525)
private val ShellCream = Color(0xFFFFF7F0)

@Composable
fun PhoneNumberScreen(
    onBackClick: () -> Unit,
    onContinue: (String) -> Unit
) {
    var phoneNumber by remember {
        mutableStateOf("")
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
                text = "← Back",
                color = ShellOrange,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(35.dp))
        Text(text = "🍔", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What's your\nphone number?",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ShellDark
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "We'll send you a one-time password to verify your number.",
            fontSize = 15.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { enteredNumber ->
                if (
                    enteredNumber.length <= 10 &&
                    enteredNumber.all { it.isDigit() }
                ) {
                    phoneNumber = enteredNumber
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Phone Number") },
            leadingIcon = {
                Text(
                    text = "+91",
                    fontWeight = FontWeight.Bold,
                    color = ShellDark
                )
            },
            placeholder = {
                Text("Enter 10-digit number")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ShellOrange,
                focusedLabelColor = ShellOrange
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                onContinue(phoneNumber)
            },
            enabled = phoneNumber.length == 10 &&
                    phoneNumber.first() in '6'..'9',
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ShellOrange
            )
        ) {
            Text(
                text = "Continue",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
