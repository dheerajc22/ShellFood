package com.shellfood.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ShellOrange = Color(0xFFFF6B00)
private val ShellDark = Color(0xFF252525)
private val ShellCream = Color(0xFFFFF7F0)

@Composable
fun LoginSuccessfulScreen(
    onEnterApplication: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShellCream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🎉",
            fontSize = 80.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Login Successful!",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ShellDark,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Welcome to Shell FoOoOoOd.\nLet's satisfy your cravings!",
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onEnterApplication,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ShellOrange
            )
        ) {
            Text(
                text = "Enter Application",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
