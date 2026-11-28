package com.example.surroundsound.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.surroundsound.auth.AuthApi
import com.example.surroundsound.auth.AuthUser
import com.example.surroundsound.ui.theme.LocalStudioTokens
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onAuthenticated: (AuthUser) -> Unit, modifier: Modifier = Modifier) {
    val t = LocalStudioTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier.fillMaxSize().background(t.bg).imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(Modifier.widthIn(max = 440.dp).fillMaxWidth()) {
            Text("SurroundSound", color = t.ink, fontSize = 29.sp, fontWeight = FontWeight.Bold,
                fontFamily = t.fontDisplay)
            Spacer(Modifier.height(8.dp))
            Text(if (isRegister) "Create an account to get started in your studio." else "Sign in to enter your studio.",
                color = t.sub, fontSize = 15.sp)
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(t.rInner),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = t.ink, unfocusedTextColor = t.ink,
                    focusedBorderColor = t.accent, unfocusedBorderColor = t.line2,
                    focusedLabelColor = t.accent, unfocusedLabelColor = t.sub,
                    cursorColor = t.accent
                )
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                enabled = !busy,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(t.rInner),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = t.ink, unfocusedTextColor = t.ink,
                    focusedBorderColor = t.accent, unfocusedBorderColor = t.line2,
                    focusedLabelColor = t.accent, unfocusedLabelColor = t.sub,
                    cursorColor = t.accent
                )
            )
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(error.orEmpty(), color = t.bad, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            val user = if (isRegister) AuthApi.register(context, email.trim(), password)
                                else AuthApi.login(context, email.trim(), password)
                            onAuthenticated(user)
                        } catch (failure: Exception) {
                            error = failure.message ?: "Sign-in failed. Please try again."
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy && email.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(t.rInner),
                colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.onAccent)
            ) {
                if (busy) CircularProgressIndicator(color = t.onAccent, strokeWidth = 2.dp)
                else Text(if (isRegister) "Create account" else "Sign in", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { isRegister = !isRegister; error = null }, enabled = !busy,
                modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (isRegister) "Already have an account? Sign in" else "New here? Create an account", color = t.accent)
            }
        }
    }
}
